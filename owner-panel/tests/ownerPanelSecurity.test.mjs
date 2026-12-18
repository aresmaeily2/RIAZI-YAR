import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { OwnerAuthGateEngine, CODE_TTL_MS } from "../server/authGateEngine.mjs";
import { FileStore } from "../server/persistentStore.mjs";
import { createOwnerPanelServer } from "../server/index.mjs";

test("1. Generates strictly 8-digit code and stores ONLY salted hash (never plaintext)", () => {
  const engine = new OwnerAuthGateEngine();
  const { sessionId, csrfToken } = engine.issueSession();
  const res = engine.requestAuthorizationCode({ sessionId, csrfToken, targetBranch: "feat/hana-math-v3.0.0" });

  assert.equal(res.ok, true);
  assert.match(res.ownerDeliveryCode8Digit, /^\d{8}$/);
  assert.equal(res.ownerDeliveryCode8Digit.length, 8);

  const stored = engine.challenges.get(res.challengeId);
  assert.ok(stored.codeHashHex.length === 64);
  assert.equal("ownerDeliveryCode8Digit" in stored, false);
  assert.equal(JSON.stringify(stored).includes(res.ownerDeliveryCode8Digit), false);
});

test("2. Rejects 6-digit codes and accepts valid 8-digit code", () => {
  const engine = new OwnerAuthGateEngine();
  const { sessionId, csrfToken } = engine.issueSession();
  const req = engine.requestAuthorizationCode({ sessionId, csrfToken });

  const reject6 = engine.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    challengeId: req.challengeId,
    submittedCode: "123456",
  });
  assert.equal(reject6.ok, false);
  assert.equal(reject6.errorCode, "INVALID_FORMAT_MUST_BE_8_DIGITS");

  const accept8 = engine.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    challengeId: req.challengeId,
    submittedCode: req.ownerDeliveryCode8Digit,
  });
  assert.equal(accept8.ok, true);
  assert.ok(accept8.grantId);
});

test("3. Enforces 15-minute expiration TTL and single-use consumption", () => {
  let fakeNow = 1_700_000_000_000;
  const engine = new OwnerAuthGateEngine({ nowFn: () => fakeNow });
  const { sessionId, csrfToken } = engine.issueSession();

  // Expired check
  const r1 = engine.requestAuthorizationCode({ sessionId, csrfToken });
  fakeNow += CODE_TTL_MS + 1000; // 15m + 1s
  const exp = engine.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    challengeId: r1.challengeId,
    submittedCode: r1.ownerDeliveryCode8Digit,
  });
  assert.equal(exp.ok, false);
  assert.equal(exp.errorCode, "CODE_EXPIRED");

  // Single-use check
  const r2 = engine.requestAuthorizationCode({ sessionId, csrfToken });
  const firstUse = engine.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    challengeId: r2.challengeId,
    submittedCode: r2.ownerDeliveryCode8Digit,
  });
  assert.equal(firstUse.ok, true);

  const replayUse = engine.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    challengeId: r2.challengeId,
    submittedCode: r2.ownerDeliveryCode8Digit,
  });
  assert.equal(replayUse.ok, false);
  assert.equal(replayUse.errorCode, "CODE_ALREADY_USED");
});

test("4. Enforces max 3 failed attempts, temporary lockout, CSRF protection, and blocks unapproved push", () => {
  const engine = new OwnerAuthGateEngine();
  const { sessionId, csrfToken } = engine.issueSession();

  // Block unapproved push
  const blockedPush = engine.authorizeGitHubPush({
    sessionId,
    csrfToken,
    grantId: null,
    targetBranch: "feat/hana-math-v3.0.0",
  });
  assert.equal(blockedPush.ok, false);
  assert.equal(blockedPush.errorCode, "PUSH_UNAUTHORIZED_OWNER_APPROVAL_REQUIRED");

  // Block missing CSRF
  const badCsrf = engine.requestAuthorizationCode({ sessionId, csrfToken: "deadbeef" });
  assert.equal(badCsrf.ok, false);
  assert.equal(badCsrf.errorCode, "CSRF_INVALID");

  // 3 wrong 8-digit attempts trigger lockout
  const req = engine.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "brute_tester" });
  const wrongCode = req.ownerDeliveryCode8Digit === "99999999" ? "88888888" : "99999999";

  assert.equal(engine.verifyAuthorizationCode({ sessionId, csrfToken, actorKey: "brute_tester", challengeId: req.challengeId, submittedCode: wrongCode }).errorCode, "INVALID_CODE");
  assert.equal(engine.verifyAuthorizationCode({ sessionId, csrfToken, actorKey: "brute_tester", challengeId: req.challengeId, submittedCode: wrongCode }).errorCode, "INVALID_CODE");
  const third = engine.verifyAuthorizationCode({ sessionId, csrfToken, actorKey: "brute_tester", challengeId: req.challengeId, submittedCode: wrongCode });
  assert.equal(third.errorCode, "MAX_ATTEMPTS_LOCKED_OUT");

  // Even correct code is now blocked during lockout!
  const afterLock = engine.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    actorKey: "brute_tester",
    challengeId: req.challengeId,
    submittedCode: req.ownerDeliveryCode8Digit,
  });
  assert.equal(afterLock.ok, false);
  assert.equal(afterLock.errorCode, "LOCKED_OUT");

  // Verify audit log never leaks code or tokens
  const serializedHistory = JSON.stringify(engine.getSanitizedHistory());
  assert.equal(serializedHistory.includes(req.ownerDeliveryCode8Digit), false);
  assert.equal(serializedHistory.includes("github_pat_"), false);
});

test("5. Live HTTP API end-to-end test over real TCP socket", async () => {
  const customEngine = new OwnerAuthGateEngine();
  const srv = createOwnerPanelServer(customEngine);
  await new Promise((r) => srv.listen(0, "127.0.0.1", r));
  const port = srv.address().port;
  const base = `http://127.0.0.1:${port}`;

  try {
    const sessRes = await fetch(`${base}/api/session`).then((r) => r.json());
    assert.ok(sessRes.sessionId && sessRes.csrfToken);

    // Push without approval must return 403
    const unauthPush = await fetch(`${base}/api/github/push`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-CSRF-Token": sessRes.csrfToken },
      body: JSON.stringify({ sessionId: sessRes.sessionId, targetBranch: "feat/hana-math-v3.0.0" }),
    });
    assert.equal(unauthPush.status, 403);

    // Request 8-digit code, verify 6-digit fails (400), verify 8-digit succeeds (200), then push succeeds (200)
    const codeReq = await fetch(`${base}/api/auth/request-code`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-CSRF-Token": sessRes.csrfToken },
      body: JSON.stringify({ sessionId: sessRes.sessionId, targetBranch: "feat/hana-math-v3.0.0" }),
    }).then((r) => r.json());
    assert.match(codeReq.ownerDeliveryCode8Digit, /^\d{8}$/);

    const bad6 = await fetch(`${base}/api/auth/verify-code`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-CSRF-Token": sessRes.csrfToken },
      body: JSON.stringify({ sessionId: sessRes.sessionId, challengeId: codeReq.challengeId, code: "654321" }),
    });
    assert.equal(bad6.status, 400);

    const ok8 = await fetch(`${base}/api/auth/verify-code`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-CSRF-Token": sessRes.csrfToken },
      body: JSON.stringify({ sessionId: sessRes.sessionId, challengeId: codeReq.challengeId, code: codeReq.ownerDeliveryCode8Digit }),
    }).then((r) => r.json());
    assert.equal(ok8.ok, true);

    const authPush = await fetch(`${base}/api/github/push`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-CSRF-Token": sessRes.csrfToken },
      body: JSON.stringify({ sessionId: sessRes.sessionId, grantId: ok8.grantId, targetBranch: "feat/hana-math-v3.0.0" }),
    });
    assert.equal(authPush.status, 200);
  } finally {
    srv.close();
  }
});

test("6. Challenges, grants, lockouts and audit history survive a server restart via durable FileStore", () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), "hana-owner-panel-"));
  const storePath = path.join(dir, "state.json");

  const e1 = new OwnerAuthGateEngine({ store: new FileStore(storePath) });
  const { sessionId, csrfToken } = e1.issueSession();
  const req = e1.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "restart_check" });

  // Plaintext 8-digit code must never be written to the durable store
  const onDisk = fs.readFileSync(storePath, "utf8");
  assert.equal(onDisk.includes(req.ownerDeliveryCode8Digit), false);
  assert.equal(onDisk.includes("ownerDeliveryCode8Digit"), false);

  // Simulated restart: brand-new engine instance reads the same state file
  const e2 = new OwnerAuthGateEngine({ store: new FileStore(storePath) });
  assert.ok(e2.getSanitizedHistory().length >= 1);
  assert.ok(e2.verifyCsrf(sessionId, csrfToken));
  const ok = e2.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    actorKey: "restart_check",
    challengeId: req.challengeId,
    submittedCode: req.ownerDeliveryCode8Digit,
  });
  assert.equal(ok.ok, true);

  // Grant issued before restart is honored once after restart, then replay is blocked
  const e3 = new OwnerAuthGateEngine({ store: new FileStore(storePath) });
  const push = e3.authorizeGitHubPush({
    sessionId,
    csrfToken,
    grantId: ok.grantId,
    targetBranch: "feat/hana-math-v3.0.0",
    executeCallback: () => ({ pushed: true }),
  });
  assert.equal(push.ok, true);
  const replay = e3.authorizeGitHubPush({ sessionId, csrfToken, grantId: ok.grantId, targetBranch: "feat/hana-math-v3.0.0" });
  assert.equal(replay.ok, false);

  // Lockout survives restart: brute-force on one engine, correct code blocked on a new engine
  const b1 = new OwnerAuthGateEngine({ store: new FileStore(storePath) });
  const bReq = b1.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "restart_brute" });
  const wrong = bReq.ownerDeliveryCode8Digit === "99999999" ? "88888888" : "99999999";
  for (let i = 0; i < 3; i += 1) {
    b1.verifyAuthorizationCode({ sessionId, csrfToken, actorKey: "restart_brute", challengeId: bReq.challengeId, submittedCode: wrong });
  }
  const b2 = new OwnerAuthGateEngine({ store: new FileStore(storePath) });
  const lockedAfterRestart = b2.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    actorKey: "restart_brute",
    challengeId: bReq.challengeId,
    submittedCode: bReq.ownerDeliveryCode8Digit,
  });
  assert.equal(lockedAfterRestart.ok, false);
  assert.equal(lockedAfterRestart.errorCode, "LOCKED_OUT");

  fs.rmSync(dir, { recursive: true, force: true });
});

test("7. Prunes expired challenges and grants after retention window when reloaded", () => {
  let now = 1_700_000_000_000;
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), "hana-owner-panel-prune-"));
  const storePath = path.join(dir, "state.json");
  const e1 = new OwnerAuthGateEngine({ nowFn: () => now, store: new FileStore(storePath) });
  const { sessionId, csrfToken } = e1.issueSession();
  const req = e1.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "prune_actor" });

  now += CODE_TTL_MS + 25 * 60 * 60 * 1000; // 15m TTL + 25h retention
  const e2 = new OwnerAuthGateEngine({ nowFn: () => now, store: new FileStore(storePath) });
  assert.equal(e2.challenges.has(req.challengeId), false);
  const afterPrune = e2.verifyAuthorizationCode({
    sessionId,
    csrfToken,
    actorKey: "prune_actor",
    challengeId: req.challengeId,
    submittedCode: req.ownerDeliveryCode8Digit,
  });
  assert.equal(afterPrune.ok, false);
  assert.equal(afterPrune.errorCode, "CHALLENGE_NOT_FOUND");

  fs.rmSync(dir, { recursive: true, force: true });
});
