import http from "node:http";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import { OwnerAuthGateEngine } from "./authGateEngine.mjs";
import { FileStore } from "./persistentStore.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const manifestPath = path.join(__dirname, "..", "release-manifest.json");
// Durable state so challenges, sessions, lockouts and audit history survive a server restart.
const defaultStorePath = process.env.OWNER_PANEL_STORE || path.join(__dirname, "..", "data", "owner-panel-state.json");
const repoRoot = process.env.OWNER_PANEL_REPO_ROOT || path.join(__dirname, "..", "..");
const contentManifestRel = "app/src/main/assets/content_manifest.json";

export function readContentManifest(root = repoRoot) {
  const p = path.join(root, contentManifestRel);
  if (!fs.existsSync(p)) return null;
  return JSON.parse(fs.readFileSync(p, "utf8"));
}

export function contentStatus(root = repoRoot) {
  const m = readContentManifest(root);
  if (!m) return { available: false };
  const appGradle = path.join(root, "app", "build.gradle.kts");
  const g = fs.existsSync(appGradle) ? fs.readFileSync(appGradle, "utf8") : "";
  return {
    available: true,
    contentVersion: m.content_version,
    schema: m.schema,
    appVersionName: (g.match(/versionName\s*=\s*"([^"]+)"/) || [])[1] || null,
    appVersionCode: Number((g.match(/versionCode\s*=\s*(\d+)/) || [])[1] || 0),
    files: m.files.length,
    videos: m.files.filter((f) => f.kind === "video").length,
    bytes: m.files.reduce((a, f) => a + f.size, 0),
  };
}

/** Re-hashes every file listed in the content manifest (read-only). */
export function contentHealth(root = repoRoot) {
  const m = readContentManifest(root);
  if (!m) return { ok: false, error: "NO_MANIFEST" };
  const bad = [];
  for (const f of m.files) {
    if (f.path.includes("..")) { bad.push({ path: f.path, problem: "UNSAFE_PATH" }); continue; }
    const p = path.join(root, f.path);
    if (!fs.existsSync(p)) { bad.push({ path: f.path, problem: "MISSING" }); continue; }
    const buf = fs.readFileSync(p);
    if (buf.length !== f.size) { bad.push({ path: f.path, problem: "SIZE" }); continue; }
    if (createHash("sha256").update(buf).digest("hex") !== f.sha256) bad.push({ path: f.path, problem: "SHA256" });
  }
  return { ok: bad.length === 0, checked: m.files.length, problems: bad };
}

const gate = new OwnerAuthGateEngine({ store: new FileStore(defaultStorePath) });

function sendJson(res, status, payload) {
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "X-Content-Type-Options": "nosniff",
    "Cache-Control": "no-store",
  });
  res.end(JSON.stringify(payload));
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let raw = "";
    req.on("data", (chunk) => {
      raw += chunk;
      if (raw.length > 32_768) reject(new Error("Payload too large"));
    });
    req.on("end", () => {
      try {
        resolve(raw ? JSON.parse(raw) : {});
      } catch (err) {
        reject(err);
      }
    });
  });
}

export function createOwnerPanelServer(customGate = gate) {
  return http.createServer(async (req, res) => {
    const url = new URL(req.url || "/", "http://localhost");

    if (req.method === "GET" && url.pathname === "/api/session") {
      return sendJson(res, 200, customGate.issueSession());
    }

    if (req.method === "GET" && url.pathname === "/api/releases/latest") {
      const data = fs.existsSync(manifestPath)
        ? JSON.parse(fs.readFileSync(manifestPath, "utf8"))
        : { version: "3.0.0", artifacts: [] };
      return sendJson(res, 200, data);
    }

    if (req.method === "GET" && url.pathname === "/api/content/status") {
      return sendJson(res, 200, contentStatus());
    }

    if (req.method === "GET" && url.pathname === "/api/content/health") {
      return sendJson(res, 200, contentHealth());
    }

    if (req.method === "GET" && url.pathname === "/api/report/export") {
      const release = fs.existsSync(manifestPath) ? JSON.parse(fs.readFileSync(manifestPath, "utf8")) : null;
      return sendJson(res, 200, {
        generatedAt: new Date().toISOString(),
        release,
        content: contentStatus(),
        health: contentHealth(),
        authEvents: customGate.getSanitizedHistory().length,
      });
    }

    if (req.method === "GET" && url.pathname === "/api/auth/history") {
      return sendJson(res, 200, { history: customGate.getSanitizedHistory() });
    }

    if (req.method === "POST" && url.pathname === "/api/auth/request-code") {
      const body = await readJsonBody(req);
      const csrfToken = req.headers["x-csrf-token"];
      const result = customGate.requestAuthorizationCode({
        sessionId: body.sessionId,
        csrfToken,
        actorKey: req.socket.remoteAddress || "owner_local",
        targetBranch: body.targetBranch || "feat/hana-math-v3.0.0",
        operation: body.operation || "git_push_and_release",
      });
      return sendJson(res, result.httpStatus, result);
    }

    if (req.method === "POST" && url.pathname === "/api/auth/verify-code") {
      const body = await readJsonBody(req);
      const csrfToken = req.headers["x-csrf-token"];
      const result = customGate.verifyAuthorizationCode({
        sessionId: body.sessionId,
        csrfToken,
        actorKey: req.socket.remoteAddress || "owner_local",
        challengeId: body.challengeId,
        submittedCode: body.code,
        approver: body.approver || "aresmaeily2",
      });
      return sendJson(res, result.httpStatus, result);
    }

    if (req.method === "POST" && url.pathname === "/api/github/push") {
      const body = await readJsonBody(req);
      const csrfToken = req.headers["x-csrf-token"];
      const targetBranch = body.targetBranch || "feat/hana-math-v3.0.0";
      const result = customGate.authorizeGitHubPush({
        sessionId: body.sessionId,
        csrfToken,
        grantId: body.grantId,
        targetBranch,
        executeCallback: () => {
          // Uses GITHUB_TOKEN exclusively from secure runtime environment — never stored in code or logs
          if (!process.env.GITHUB_TOKEN) {
            return { dryRunVerified: true, note: "GITHUB_TOKEN not set in runtime environment; push command gated safely." };
          }
          const out = execFileSync("git", ["status", "--short", "--branch"], { encoding: "utf8" });
          return { gitBranchVerified: out.trim() };
        },
      });
      return sendJson(res, result.httpStatus, result);
    }

    return sendJson(res, 404, { error: "NOT_FOUND" });
  });
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const port = Number(process.env.OWNER_PANEL_PORT || 4179);
  createOwnerPanelServer().listen(port, "127.0.0.1", () => {
    console.log(`Hana Math 3.0.0 Owner Panel API listening on http://127.0.0.1:${port}`);
  });
}
