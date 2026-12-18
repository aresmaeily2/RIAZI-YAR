import crypto from "node:crypto";

export const CODE_TTL_MS = 15 * 60 * 1000; // 15 minutes max
export const GRANT_TTL_MS = 10 * 60 * 1000; // 10 minutes push window after approval
export const MAX_FAILED_ATTEMPTS = 3;
export const MAX_REQUESTS_PER_WINDOW = 4;
export const RATE_WINDOW_MS = 10 * 60 * 1000;
export const LOCKOUT_DURATION_MS = 15 * 60 * 1000;

function redactSecrets(input) {
  if (!input) return "";
  return String(input)
    .replace(/github_pat_[A-Za-z0-9_]+/g, "[REDACTED_TOKEN]")
    .replace(/gh[pousr]_[A-Za-z0-9_]+/g, "[REDACTED_TOKEN]")
    .replace(/\b\d{8}\b/g, "[REDACTED_8DIGIT_CODE]");
}

function hashCodeWithSalt(code, saltHex) {
  return crypto.scryptSync(code, Buffer.from(saltHex, "hex"), 32).toString("hex");
}

function timingSafeHexEqual(aHex, bHex) {
  const a = Buffer.from(aHex, "hex");
  const b = Buffer.from(bHex, "hex");
  if (a.length !== b.length) return false;
  return crypto.timingSafeEqual(a, b);
}

export const MAX_SESSIONS = 500;
export const MAX_AUDIT_ENTRIES = 2000;
export const RETENTION_AFTER_EXPIRY_MS = 24 * 60 * 60 * 1000; // keep expired records 24h for audit, then prune

export class OwnerAuthGateEngine {
  constructor({ nowFn = () => Date.now(), store = null } = {}) {
    this.nowFn = nowFn;
    this.store = store;
    this.csrfSecret = crypto.randomBytes(32);
    this.sessions = new Map(); // sessionId -> csrfTokenHex
    this.challenges = new Map(); // challengeId -> { saltHex, codeHashHex, expiresAt, consumed, failedAttempts, targetBranch, operation, requestedBy }
    this.grants = new Map(); // grantId -> { challengeId, targetBranch, operation, approver, expiresAt, used }
    this.rateState = new Map(); // actorKey -> { requestTimestamps: number[], lockedUntil: number, consecutiveLockStrikes: number }
    this.auditHistory = [];
    if (this.store) this._hydrate();
  }

  _hydrate() {
    const snap = this.store.load();
    if (!snap) return;
    if (snap.sessions && typeof snap.sessions === "object") {
      for (const [k, v] of Object.entries(snap.sessions)) {
        if (typeof v === "string") this.sessions.set(k, v);
      }
    }
    if (snap.challenges && typeof snap.challenges === "object") {
      for (const [k, v] of Object.entries(snap.challenges)) {
        if (v && typeof v === "object") this.challenges.set(k, v);
      }
    }
    if (snap.grants && typeof snap.grants === "object") {
      for (const [k, v] of Object.entries(snap.grants)) {
        if (v && typeof v === "object") this.grants.set(k, v);
      }
    }
    if (snap.rateState && typeof snap.rateState === "object") {
      for (const [k, v] of Object.entries(snap.rateState)) {
        if (v && typeof v === "object" && Array.isArray(v.requestTimestamps)) this.rateState.set(k, v);
      }
    }
    if (Array.isArray(snap.auditHistory)) {
      this.auditHistory = snap.auditHistory.slice(0, MAX_AUDIT_ENTRIES);
    }
    this._prune(this.nowFn());
  }

  _prune(now) {
    for (const [id, ch] of this.challenges) {
      if (now > ch.expiresAt + RETENTION_AFTER_EXPIRY_MS) this.challenges.delete(id);
    }
    for (const [id, g] of this.grants) {
      if (now > g.expiresAt + RETENTION_AFTER_EXPIRY_MS) this.grants.delete(id);
    }
    for (const [actor, st] of this.rateState) {
      st.requestTimestamps = (st.requestTimestamps || []).filter((ts) => now - ts < RATE_WINDOW_MS);
      if (st.requestTimestamps.length === 0 && st.lockedUntil <= now) this.rateState.delete(actor);
    }
    while (this.sessions.size > MAX_SESSIONS) {
      const oldest = this.sessions.keys().next().value;
      this.sessions.delete(oldest);
    }
    if (this.auditHistory.length > MAX_AUDIT_ENTRIES) {
      this.auditHistory = this.auditHistory.slice(0, MAX_AUDIT_ENTRIES);
    }
  }

  _persist() {
    if (!this.store) return;
    const now = this.nowFn();
    this._prune(now);
    this.store.save({
      schemaVersion: 1,
      savedAtMs: now,
      sessions: Object.fromEntries(this.sessions),
      challenges: Object.fromEntries(this.challenges),
      grants: Object.fromEntries(this.grants),
      rateState: Object.fromEntries(this.rateState),
      auditHistory: this.auditHistory,
    });
  }

  _recordEvent({ action, status, result, approver = "owner", targetBranch = "feat/hana-math-v3.0.0", operation = "git_push", detail = "" }) {
    const entry = {
      eventId: crypto.randomUUID(),
      timestampIso: new Date(this.nowFn()).toISOString(),
      action,
      status,
      result: redactSecrets(result),
      approver: redactSecrets(approver),
      targetBranch: redactSecrets(targetBranch),
      operation: redactSecrets(operation),
      detail: redactSecrets(detail),
    };
    this.auditHistory.unshift(entry);
    this._persist();
    return entry;
  }

  issueSession(sessionId = crypto.randomUUID()) {
    const csrfToken = crypto
      .createHmac("sha256", this.csrfSecret)
      .update(`${sessionId}:${crypto.randomBytes(16).toString("hex")}`)
      .digest("hex");
    this.sessions.set(sessionId, csrfToken);
    this._persist();
    return { sessionId, csrfToken };
  }

  verifyCsrf(sessionId, csrfToken) {
    if (!sessionId || !csrfToken) return false;
    const expected = this.sessions.get(sessionId);
    if (!expected || expected.length !== csrfToken.length) return false;
    return timingSafeHexEqual(expected, csrfToken);
  }

  _getActorState(actorKey) {
    if (!this.rateState.has(actorKey)) {
      this.rateState.set(actorKey, { requestTimestamps: [], lockedUntil: 0, consecutiveFailures: 0 });
    }
    return this.rateState.get(actorKey);
  }

  requestAuthorizationCode({
    sessionId,
    csrfToken,
    actorKey = "owner_primary",
    targetBranch = "feat/hana-math-v3.0.0",
    operation = "git_push_and_release",
  }) {
    const now = this.nowFn();
    if (!this.verifyCsrf(sessionId, csrfToken)) {
      this._recordEvent({ action: "REQUEST_AUTH_CODE", status: "REJECTED", result: "CSRF_INVALID", targetBranch, operation });
      return { ok: false, httpStatus: 403, errorCode: "CSRF_INVALID" };
    }

    const st = this._getActorState(actorKey);
    if (st.lockedUntil > now) {
      this._recordEvent({ action: "REQUEST_AUTH_CODE", status: "BLOCKED", result: "ACCOUNT_TEMPORARILY_LOCKED", targetBranch, operation });
      return { ok: false, httpStatus: 429, errorCode: "LOCKED_OUT", lockedUntilMs: st.lockedUntil };
    }

    st.requestTimestamps = st.requestTimestamps.filter((ts) => now - ts < RATE_WINDOW_MS);
    if (st.requestTimestamps.length >= MAX_REQUESTS_PER_WINDOW) {
      st.lockedUntil = now + LOCKOUT_DURATION_MS;
      this._recordEvent({ action: "REQUEST_AUTH_CODE", status: "BLOCKED", result: "RATE_LIMIT_EXCEEDED_LOCKOUT", targetBranch, operation });
      return { ok: false, httpStatus: 429, errorCode: "RATE_LIMITED", lockedUntilMs: st.lockedUntil };
    }
    st.requestTimestamps.push(now);

    // Strictly 8 digits: 10,000,000 .. 99,999,999
    const eightDigitCode = crypto.randomInt(10_000_000, 100_000_000).toString();
    const saltHex = crypto.randomBytes(16).toString("hex");
    const codeHashHex = hashCodeWithSalt(eightDigitCode, saltHex);
    const challengeId = crypto.randomUUID();
    const expiresAt = now + CODE_TTL_MS;

    // Store ONLY salted cryptographic hash — NEVER store eightDigitCode!
    this.challenges.set(challengeId, {
      challengeId,
      saltHex,
      codeHashHex,
      createdAt: now,
      expiresAt,
      consumed: false,
      invalidated: false,
      failedAttempts: 0,
      targetBranch,
      operation,
      actorKey,
    });

    this._recordEvent({
      action: "REQUEST_AUTH_CODE",
      status: "ISSUED",
      result: "CHALLENGE_HASH_STORED_8DIGIT",
      targetBranch,
      operation,
      detail: `challenge=${challengeId.slice(0, 8)} ttl=900s`,
    });

    return {
      ok: true,
      httpStatus: 200,
      challengeId,
      expiresAt,
      ttlSeconds: CODE_TTL_MS / 1000,
      // Returned once over secure authenticated channel to owner delivery transport, never persisted on server
      ownerDeliveryCode8Digit: eightDigitCode,
    };
  }

  verifyAuthorizationCode({
    sessionId,
    csrfToken,
    actorKey = "owner_primary",
    challengeId,
    submittedCode,
    approver = "aresmaeily2",
  }) {
    const now = this.nowFn();
    if (!this.verifyCsrf(sessionId, csrfToken)) {
      this._recordEvent({ action: "VERIFY_AUTH_CODE", status: "REJECTED", result: "CSRF_INVALID", approver });
      return { ok: false, httpStatus: 403, errorCode: "CSRF_INVALID" };
    }

    const st = this._getActorState(actorKey);
    if (st.lockedUntil > now) {
      this._recordEvent({ action: "VERIFY_AUTH_CODE", status: "BLOCKED", result: "LOCKED_OUT", approver });
      return { ok: false, httpStatus: 429, errorCode: "LOCKED_OUT" };
    }

    // Strict 8-digit enforcement (rejects 6-digit, 7-digit, 9-digit, alpha, etc.)
    const cleanCode = String(submittedCode ?? "").trim();
    if (!/^\d{8}$/.test(cleanCode)) {
      this._recordEvent({
        action: "VERIFY_AUTH_CODE",
        status: "REJECTED",
        result: "INVALID_CODE_LENGTH_MUST_BE_EXACTLY_8_DIGITS",
        approver,
      });
      return { ok: false, httpStatus: 400, errorCode: "INVALID_FORMAT_MUST_BE_8_DIGITS" };
    }

    const ch = this.challenges.get(challengeId);
    if (!ch) {
      this._recordEvent({ action: "VERIFY_AUTH_CODE", status: "REJECTED", result: "CHALLENGE_NOT_FOUND", approver });
      return { ok: false, httpStatus: 404, errorCode: "CHALLENGE_NOT_FOUND" };
    }

    if (ch.consumed) {
      this._recordEvent({ action: "VERIFY_AUTH_CODE", status: "REJECTED", result: "CODE_ALREADY_CONSUMED", approver, targetBranch: ch.targetBranch, operation: ch.operation });
      return { ok: false, httpStatus: 409, errorCode: "CODE_ALREADY_USED" };
    }

    if (ch.invalidated) {
      this._recordEvent({ action: "VERIFY_AUTH_CODE", status: "REJECTED", result: "CHALLENGE_INVALIDATED", approver, targetBranch: ch.targetBranch, operation: ch.operation });
      return { ok: false, httpStatus: 403, errorCode: "CHALLENGE_LOCKED" };
    }

    if (now > ch.expiresAt) {
      ch.invalidated = true;
      this._recordEvent({ action: "VERIFY_AUTH_CODE", status: "REJECTED", result: "CODE_EXPIRED_TTL_15M", approver, targetBranch: ch.targetBranch, operation: ch.operation });
      return { ok: false, httpStatus: 410, errorCode: "CODE_EXPIRED" };
    }

    const candidateHash = hashCodeWithSalt(cleanCode, ch.saltHex);
    if (!timingSafeHexEqual(candidateHash, ch.codeHashHex)) {
      ch.failedAttempts += 1;
      st.consecutiveFailures += 1;
      if (ch.failedAttempts >= MAX_FAILED_ATTEMPTS) {
        ch.invalidated = true;
        st.lockedUntil = now + LOCKOUT_DURATION_MS;
        this._recordEvent({
          action: "VERIFY_AUTH_CODE",
          status: "LOCKED",
          result: "MAX_3_ATTEMPTS_EXCEEDED_TEMPORARY_LOCKOUT",
          approver,
          targetBranch: ch.targetBranch,
          operation: ch.operation,
        });
        return { ok: false, httpStatus: 429, errorCode: "MAX_ATTEMPTS_LOCKED_OUT" };
      }
      this._recordEvent({
        action: "VERIFY_AUTH_CODE",
        status: "FAILED",
        result: `HASH_MISMATCH_ATTEMPT_${ch.failedAttempts}_OF_${MAX_FAILED_ATTEMPTS}`,
        approver,
        targetBranch: ch.targetBranch,
        operation: ch.operation,
      });
      return { ok: false, httpStatus: 401, errorCode: "INVALID_CODE", remainingAttempts: MAX_FAILED_ATTEMPTS - ch.failedAttempts };
    }

    // Valid 8-digit code! Consume immediately (single-use)
    ch.consumed = true;
    st.consecutiveFailures = 0;
    const grantId = crypto.randomUUID();
    this.grants.set(grantId, {
      grantId,
      challengeId,
      targetBranch: ch.targetBranch,
      operation: ch.operation,
      approver,
      issuedAt: now,
      expiresAt: now + GRANT_TTL_MS,
      used: false,
    });

    this._recordEvent({
      action: "VERIFY_AUTH_CODE",
      status: "APPROVED",
      result: "SINGLE_USE_GRANT_ISSUED",
      approver,
      targetBranch: ch.targetBranch,
      operation: ch.operation,
    });

    return {
      ok: true,
      httpStatus: 200,
      grantId,
      targetBranch: ch.targetBranch,
      operation: ch.operation,
      expiresAt: now + GRANT_TTL_MS,
    };
  }

  authorizeGitHubPush({ sessionId, csrfToken, grantId, targetBranch, executeCallback }) {
    const now = this.nowFn();
    if (!this.verifyCsrf(sessionId, csrfToken)) {
      this._recordEvent({ action: "GITHUB_PUSH", status: "REJECTED", result: "CSRF_INVALID", targetBranch });
      return { ok: false, httpStatus: 403, errorCode: "CSRF_INVALID" };
    }

    if (!grantId) {
      this._recordEvent({ action: "GITHUB_PUSH", status: "BLOCKED", result: "NO_OWNER_APPROVAL_GRANT", targetBranch });
      return { ok: false, httpStatus: 403, errorCode: "PUSH_UNAUTHORIZED_OWNER_APPROVAL_REQUIRED" };
    }

    const grant = this.grants.get(grantId);
    if (!grant || grant.used || now > grant.expiresAt || grant.targetBranch !== targetBranch) {
      this._recordEvent({ action: "GITHUB_PUSH", status: "BLOCKED", result: "INVALID_OR_EXPIRED_OR_USED_GRANT", targetBranch });
      return { ok: false, httpStatus: 403, errorCode: "INVALID_OR_EXPIRED_GRANT" };
    }

    // Consume push grant strictly once
    grant.used = true;
    const outcome = typeof executeCallback === "function" ? executeCallback() : { pushed: true };
    this._recordEvent({
      action: "GITHUB_PUSH",
      status: "EXECUTED",
      result: "AUTHORIZED_PUSH_COMPLETED",
      approver: grant.approver,
      targetBranch,
      operation: grant.operation,
    });

    return { ok: true, httpStatus: 200, outcome };
  }

  getSanitizedHistory() {
    return this.auditHistory.map((item) => ({ ...item }));
  }
}
