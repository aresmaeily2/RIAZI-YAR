import http from "node:http";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { execFileSync } from "node:child_process";
import { OwnerAuthGateEngine } from "./authGateEngine.mjs";
import { FileStore } from "./persistentStore.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const manifestPath = path.join(__dirname, "..", "release-manifest.json");
// Durable state so challenges, sessions, lockouts and audit history survive a server restart.
const defaultStorePath = process.env.OWNER_PANEL_STORE || path.join(__dirname, "..", "data", "owner-panel-state.json");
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
