import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { OwnerAuthGateEngine, LOCKOUT_DURATION_MS } from "../server/authGateEngine.mjs";

function tmpDb() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), "owner-gate-"));
  return path.join(dir, "gate.sqlite");
}
function restart(engine, dbFile, nowFn) {
  engine.store.close();
  return new OwnerAuthGateEngine({ dbFile, nowFn });
}

test("P1. Pending challenge, session and audit survive a server restart", () => {
  const dbFile = tmpDb();
  let e = new OwnerAuthGateEngine({ dbFile });
  const { sessionId, csrfToken } = e.issueSession();
  const req = e.requestAuthorizationCode({ sessionId, csrfToken });
  assert.equal(req.ok, true);

  e = restart(e, dbFile);
  assert.equal(e.verifyCsrf(sessionId, csrfToken), true, "session survives restart");
  const ok = e.verifyAuthorizationCode({ sessionId, csrfToken, challengeId: req.challengeId, submittedCode: req.ownerDeliveryCode8Digit });
  assert.equal(ok.ok, true);
  assert.ok(e.getSanitizedHistory().some((h) => h.result === "CHALLENGE_HASH_STORED_8DIGIT"), "pre-restart audit kept");
  e.store.close();
});

test("P2. Single-use: consumed code and used grant stay consumed after restart", () => {
  const dbFile = tmpDb();
  let e = new OwnerAuthGateEngine({ dbFile });
  const { sessionId, csrfToken } = e.issueSession();
  const req = e.requestAuthorizationCode({ sessionId, csrfToken });
  const v = e.verifyAuthorizationCode({ sessionId, csrfToken, challengeId: req.challengeId, submittedCode: req.ownerDeliveryCode8Digit });
  const p1 = e.authorizeGitHubPush({ sessionId, csrfToken, grantId: v.grantId, targetBranch: v.targetBranch, executeCallback: () => ({ pushed: true }) });
  assert.equal(p1.ok, true);

  e = restart(e, dbFile);
  const again = e.verifyAuthorizationCode({ sessionId, csrfToken, challengeId: req.challengeId, submittedCode: req.ownerDeliveryCode8Digit });
  assert.equal(again.errorCode, "CODE_ALREADY_USED");
  const p2 = e.authorizeGitHubPush({ sessionId, csrfToken, grantId: v.grantId, targetBranch: v.targetBranch });
  assert.equal(p2.ok, false);
  assert.equal(p2.errorCode, "INVALID_OR_EXPIRED_GRANT");
  e.store.close();
});

test("P3. Lockout after 3 failures persists across restart and expires after 15 minutes", () => {
  const dbFile = tmpDb();
  let now = 1_800_000_000_000;
  const nowFn = () => now;
  let e = new OwnerAuthGateEngine({ dbFile, nowFn });
  const { sessionId, csrfToken } = e.issueSession();
  const req = e.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "a" });
  const wrong = req.ownerDeliveryCode8Digit === "11111111" ? "22222222" : "11111111";
  for (let i = 0; i < 3; i++) e.verifyAuthorizationCode({ sessionId, csrfToken, actorKey: "a", challengeId: req.challengeId, submittedCode: wrong });

  e = restart(e, dbFile, nowFn);
  const locked = e.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "a" });
  assert.equal(locked.errorCode, "LOCKED_OUT");
  const stillDead = e.verifyAuthorizationCode({ sessionId, csrfToken, actorKey: "b", challengeId: req.challengeId, submittedCode: req.ownerDeliveryCode8Digit });
  assert.equal(stillDead.ok, false, "invalidated challenge never becomes valid again");

  now += LOCKOUT_DURATION_MS + 1;
  const fresh = e.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "a" });
  assert.equal(fresh.ok, true, "lockout is temporary");
  e.store.close();
});

test("P4. Rate limit window persists across restart", () => {
  const dbFile = tmpDb();
  let e = new OwnerAuthGateEngine({ dbFile });
  const { sessionId, csrfToken } = e.issueSession();
  for (let i = 0; i < 4; i++) assert.equal(e.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "r" }).ok, true);
  e = restart(e, dbFile);
  const fifth = e.requestAuthorizationCode({ sessionId, csrfToken, actorKey: "r" });
  assert.equal(fifth.errorCode, "RATE_LIMITED");
  e.store.close();
});

test("P5. Database file never contains a plaintext code, CSRF token or GitHub token", () => {
  const dbFile = tmpDb();
  const e = new OwnerAuthGateEngine({ dbFile });
  const { sessionId, csrfToken } = e.issueSession();
  const req = e.requestAuthorizationCode({ sessionId, csrfToken });
  e.verifyAuthorizationCode({ sessionId, csrfToken, challengeId: req.challengeId, submittedCode: "12345678" });
  e._recordEvent({ action: "TEST", status: "X", result: "token ghp_ABCDEFGHIJKLMNOPQRSTUVWXYZ0123 code 87654321" });
  e.store.close();
  const raw = Buffer.concat([dbFile, dbFile + "-wal"].filter((f) => fs.existsSync(f)).map((f) => fs.readFileSync(f))).toString("latin1");
  assert.equal(raw.includes(req.ownerDeliveryCode8Digit), false, "issued code not stored");
  assert.equal(raw.includes(csrfToken), false, "csrf token not stored");
  assert.equal(raw.includes("ghp_ABCDEFGHIJKLMNOPQRSTUVWXYZ0123"), false, "github token redacted");
  assert.equal(raw.includes("87654321"), false, "8-digit codes redacted in audit");
});

test("P6. Expired sessions are rejected and purged", () => {
  const dbFile = tmpDb();
  let now = 1_800_000_000_000;
  const e = new OwnerAuthGateEngine({ dbFile, nowFn: () => now });
  const s = e.issueSession();
  now += 13 * 60 * 60 * 1000;
  assert.equal(e.verifyCsrf(s.sessionId, s.csrfToken), false);
  now += 24 * 60 * 60 * 1000;
  e.issueSession(); // triggers purge
  assert.equal(e.sessions.has(s.sessionId), false);
  e.store.close();
});
