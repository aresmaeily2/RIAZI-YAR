#!/usr/bin/env python3
"""Summarise emulator_device_report.sh output into one markdown row (emulator evidence, not a real device)."""
import re, sys, pathlib

out, android, api = pathlib.Path(sys.argv[1]), sys.argv[2], sys.argv[3]

def read(name):
    p = out / name
    return p.read_text(errors="ignore") if p.exists() else ""

starts = [int(x) for x in re.findall(r"TotalTime:\s*(\d+)", read("startup_offline.txt"))]
startup = f"{sum(starts)//len(starts)} (n={len(starts)})" if starts else "n/a"
m = re.search(r"TOTAL(?: PSS)?:?\s+(\d+)", read("meminfo_offline.txt"))
pss = f"{int(m.group(1))/1024:.1f}" if m else "n/a"
cpu = "n/a"
for line in read("cpu_offline.txt").splitlines():
    parts = line.split()
    for i, t in enumerate(parts):
        if re.fullmatch(r"\d+(\.\d+)?", t) and i + 1 < len(parts) and re.fullmatch(r"\d+(\.\d+)?", parts[i + 1]):
            pass
    m2 = re.search(r"\s(\d+\.\d+)\s+\d+\.\d+\s+\S+\s+\S*riazi", line)
    if m2:
        cpu = m2.group(1)
g = read("gfxinfo_offline.txt")
jt = re.search(r"Janky frames:\s*\d+\s*\(([\d.]+)%\)", g)
tf = re.search(r"Total frames rendered:\s*(\d+)", g)
jank = f"{jt.group(1)}% of {tf.group(1)}" if jt and tf else "n/a"
crash_lines = [l for l in read("crash_log.txt").splitlines() if "FATAL EXCEPTION" in l or "riazi" in l.lower()]
crash = "0" if not crash_lines else str(len([l for l in crash_lines if "FATAL" in l]) or len(crash_lines))
uid = (re.search(r"online_uid=(\d+)", read("device_info.txt")) or [None, None])[1]

def rx(text):
    if not uid:
        return 0
    total, inside = 0, False
    for line in text.splitlines():
        if re.search(rf"uid={uid}\b", line):
            inside = True
            continue
        if inside and re.search(r"uid=\d+", line):
            inside = False
        if inside:
            total += sum(int(x) for x in re.findall(r"rb=(\d+)", line))
    return total

data = rx(read("netstats_after.txt")) - rx(read("netstats_before.txt"))
data_s = f"{data/1048576:.2f}" if uid else "n/a"
offline_ok = "yes" if (out / "01_offline_airplane_home.png").exists() and crash == "0" else "check"
row = f"| emulator pixel_6 | {android} (API {api}) | {startup} | {pss} | {cpu} | {jank} | n/a (emulator) | {data_s} | {crash} | {offline_ok} |"
(out / "summary_row.md").write_text(row + "\n")
print(row)
