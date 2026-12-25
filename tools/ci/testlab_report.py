#!/usr/bin/env python3
"""Turn a finished Firebase Test Lab matrix into a per-device markdown table.

Reads the matrix (Testing API), each device's step, perfMetricsSummary and perfSampleSeries
(Tool Results API v1beta3) and the downloaded GCS results (logcat) for crash counts.
Usage: testlab_report.py PROJECT MATRIX_ID RESULTS_LOCAL_DIR FLAVOR OUT_DIR
Writes OUT_DIR/testlab_report.md, OUT_DIR/testlab_metrics.json, OUT_DIR/testlab_status.txt.
"""
import json, pathlib, re, subprocess, sys, urllib.request, urllib.error
from datetime import datetime

project, matrix_id, local, flavor, outdir = sys.argv[1:6]
local, outdir = pathlib.Path(local), pathlib.Path(outdir)
outdir.mkdir(parents=True, exist_ok=True)
token = subprocess.check_output(["gcloud", "auth", "print-access-token"], text=True).strip()
PKG = "com.mathmvp.riazi_yar" + (".online" if flavor == "online" else "") + ".debug"
TR = "https://toolresults.googleapis.com/toolresults/v1beta3"


def get(url):
    req = urllib.request.Request(url, headers={"Authorization": f"Bearer {token}"})
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        print(f"WARN {e.code} {url}: {e.read()[:300]!r}", file=sys.stderr)
        return {}


def secs(d):
    if not d:
        return None
    return float(d.get("seconds", 0)) + float(d.get("nanos", 0)) / 1e9


def ts(s):
    # RFC3339 or {seconds,nanos}
    if isinstance(s, dict):
        return secs(s)
    return datetime.fromisoformat(s.replace("Z", "+00:00")).timestamp()


matrix = get(f"https://testing.googleapis.com/v1/projects/{project}/testMatrices/{matrix_id}")
(outdir / "matrix.json").write_text(json.dumps(matrix, indent=1))
rows, metrics, all_pass = [], [], True
for ex in matrix.get("testExecutions", []):
    dev = ex.get("environment", {}).get("androidDevice", {})
    model, ver = dev.get("androidModelId", "?"), dev.get("androidVersionId", "?")
    st = ex.get("toolResultsStep", {})
    base = f"{TR}/projects/{st.get('projectId', project)}/histories/{st.get('historyId')}/executions/{st.get('executionId')}/steps/{st.get('stepId')}"
    step = get(base) if st else {}
    outcome = (step.get("outcome") or {}).get("summary", ex.get("state", "?"))
    fd = (step.get("outcome") or {}).get("failureDetail") or {}
    suites = (step.get("testExecutionStep") or {}).get("testSuiteOverviews") or []
    total = sum(int(s.get("totalCount", 0)) for s in suites)
    failed = sum(int(s.get("failureCount", 0)) + int(s.get("errorCount", 0)) for s in suites)
    tests = f"{total - failed}/{total} pass" if total else outcome
    # Crash count from the device logcat in the results bucket
    crashes, displayed, gfx = 0, [], {}
    devdirs = [p for p in local.rglob("logcat") if f"{model}-{ver}-" in str(p)]
    for p in devdirs:
        txt = p.read_text(errors="ignore")
        blocks = re.findall(r"FATAL EXCEPTION[^\n]*\n(?:[^\n]*\n){0,3}", txt)
        crashes += sum(1 for b in blocks if PKG in b or "riazi_yar" in b)
        g = "\n".join(re.findall(r"RiaziGfx\s*:\s*(.*)", txt))
        for key, rx_ in (("total", r"Total frames rendered:\s*(\d+)"), ("janky", r"Janky frames:\s*(\d+)"),
                         ("p50", r"50th percentile:\s*(\d+)ms"), ("p90", r"90th percentile:\s*(\d+)ms")):
            mm = re.search(rx_, g)
            if mm:
                gfx[key] = int(mm.group(1))
        for m in re.finditer(rf"Displayed {re.escape(PKG)}/\S+(?: for user \d+)?: \+(?:(\d+)s)?(\d+)ms", txt):
            displayed.append(int(m.group(1) or 0) * 1000 + int(m.group(2)))
    if fd.get("crashed") and crashes == 0:
        crashes = 1
    summ = get(f"{base}/perfMetricsSummary") if st else {}
    ast = summ.get("appStartTime") or {}
    start = secs(ast.get("fullyDrawnTime")) or secs(ast.get("initialDisplayTime"))
    start_src = "Test Lab appStartTime" if start else None
    if not start and displayed:
        start, start_src = displayed[0] / 1000.0, "logcat Displayed (first launch)"
    gs = summ.get("graphicsStats") or {}
    series = (get(f"{base}/perfSampleSeries") if st else {}).get("perfSampleSeries", [])
    vals = {}
    for s in series:
        b = s.get("basicPerfSampleSeries") or {}
        label = b.get("sampleSeriesLabel") or b.get("perfMetricType")
        samples, tok = [], ""
        while True:
            r = get(f"{base}/perfSampleSeries/{s['sampleSeriesId']}/samples?pageSize=5000" + (f"&pageToken={tok}" if tok else ""))
            samples += r.get("perfSamples", [])
            tok = r.get("nextPageToken")
            if not tok:
                break
        pts = []
        for x in samples:
            try:
                pts.append((ts(x["sampleTime"]), float(x["value"])))
            except Exception:
                pass
        pts.sort()
        vals[label] = {"unit": b.get("perfUnit"), "type": b.get("perfMetricType"), "points": pts}

    def stat(label, fn):
        p = vals.get(label, {}).get("points")
        return fn([v for _, v in p]) if p else None

    def integ(label):
        p = vals.get(label, {}).get("points")
        if not p or len(p) < 2:
            return None
        return sum(p[i][1] * (p[i + 1][0] - p[i][0]) for i in range(len(p) - 1))

    mem_label = next((l for l in ("memoryTotal", "memoryRssTotal", "memoryRssPrivate") if l in vals), None)
    mem_avg = stat(mem_label, lambda a: sum(a) / len(a)) if mem_label else None
    mem_peak = stat(mem_label, max) if mem_label else None
    cpu_label = next((l for l in ("cpuTotal", "cpuUser") if l in vals), None)
    cpu_avg = stat(cpu_label, lambda a: sum(a) / len(a)) if cpu_label else None
    fps_label = next((l for l in vals if "graphics" in l.lower() or "frame" in l.lower()), None)
    fps_avg = stat(fps_label, lambda a: sum(a) / len(a)) if fps_label else None
    rx, tx = integ("networkReceived"), integ("networkSent")
    net_unit = vals.get("networkReceived", {}).get("unit") or ""
    mult = 1024 if "kibi" in net_unit.lower() else 1
    net = None if rx is None and tx is None else ((rx or 0) + (tx or 0)) * mult
    if net is None and ("networkReceived" in vals or "networkSent" in vals):
        net = 0.0  # series present but Test Lab recorded no traffic samples
    jank = None
    if gfx.get("total"):
        jank = f"{gfx.get('janky', 0)}/{gfx['total']} ({100*gfx.get('janky', 0)/gfx['total']:.1f}%), p50 {gfx.get('p50','?')} ms, p90 {gfx.get('p90','?')} ms"
    elif gs.get("totalFrames"):
        jank = f"{int(gs.get('jankyFrames', 0))}/{int(gs['totalFrames'])} ({100*int(gs.get('jankyFrames',0))/int(gs['totalFrames']):.1f}%)"
    ok = outcome == "success" and failed == 0 and crashes == 0
    all_pass &= ok

    def f(v, fmt, scale=1):
        return "n/a" if v is None else fmt.format(v / scale)
    fps_jank = (f(fps_avg, "{:.0f} fps, ") if fps_avg is not None else "") + (f"jank {jank}" if jank else "n/a")
    row = [model, f"API {ver}", "PASS" if ok else f"FAIL ({outcome})", tests, str(crashes),
           f(start, "{:.0f}", 0.001) if start else "n/a",
           f(mem_avg, "{:.1f}", 1024), f(mem_peak, "{:.1f}", 1024), f(cpu_avg, "{:.1f}"),
           fps_jank, (f(net, "{:.2f}", 1048576) if flavor == "online" else (f(net, "{:.3f}", 1048576) + " (offline, no INTERNET)" if net is not None else "n/a (offline, no INTERNET)"))]
    rows.append(row)
    metrics.append({"model": model, "version": ver, "outcome": outcome, "tests_total": total, "tests_failed": failed,
                    "crashes": crashes, "gfxinfo": gfx, "startup_s": start, "startup_source": start_src, "logcat_displayed_ms": displayed, "graphicsStats": gs, "mem_label": mem_label,
                    "series": {k: {"unit": v["unit"], "n": len(v["points"])} for k, v in vals.items()},
                    "mem_avg_kib": mem_avg, "mem_peak_kib": mem_peak, "cpu_avg_pct": cpu_avg, "fps_avg": fps_avg,
                    "net_bytes": net, "step": st, "summary_raw": summ})

hdr = ["Model", "Android", "Result", "Tests", "Crashes", "Startup ms", "Mem avg MB", "Mem peak MB", "CPU avg %", "FPS / jank", "Network MB"]
md = [f"## Firebase Test Lab — {flavor} edition, matrix `{matrix_id}`", "",
      f"Matrix state: {matrix.get('state')} / outcome: {matrix.get('outcomeSummary', '?')}", "",
      "| " + " | ".join(hdr) + " |", "|" + "---|" * len(hdr)]
md += ["| " + " | ".join(r) + " |" for r in rows]
md += ["", "Startup = Test Lab app start time (fully drawn, else initial display); if Test Lab reports none, the first `ActivityTaskManager: Displayed` time of MainActivity in the device logcat (cold launch by the test). Memory/CPU/FPS/network = Test Lab performance samples during the instrumented UI test (Tool Results API perfSampleSeries); Test Lab gives no FPS for instrumentation runs, so jank and frame-time percentiles come from `dumpsys gfxinfo` logged by the UI test (tag RiaziGfx) over the whole flow. Network 0 = Test Lab network series present with no traffic samples."]
(outdir / "testlab_report.md").write_text("\n".join(md) + "\n")
(outdir / "testlab_metrics.json").write_text(json.dumps(metrics, indent=1))
(outdir / "testlab_status.txt").write_text("PASS\n" if all_pass and rows else "FAIL\n")
print("\n".join(md))
