// Durable storage for the owner auth gate (challenges, grants, sessions, rate/lockout state, audit log).
// Uses Node's built-in SQLite (node:sqlite, Node >= 22.5) — no third-party dependency.
// Secrets are never stored: challenges keep only salt + scrypt hash; sessions keep only SHA-256 of the CSRF token.
import { DatabaseSync } from "node:sqlite";
import fs from "node:fs";
import path from "node:path";

const KINDS = ["challenges", "grants", "sessions", "rate_state"];

/** Map-like view over one table. Values are JSON objects; callers must set() after mutating. */
class SqliteMap {
  constructor(db, table) {
    this.db = db;
    this.table = table;
    this._get = db.prepare(`SELECT value FROM ${table} WHERE id = ?`);
    this._set = db.prepare(
      `INSERT INTO ${table}(id, value, expires_at) VALUES(?, ?, ?) ON CONFLICT(id) DO UPDATE SET value = excluded.value, expires_at = excluded.expires_at`
    );
    this._del = db.prepare(`DELETE FROM ${table} WHERE id = ?`);
    this._count = db.prepare(`SELECT COUNT(*) AS n FROM ${table}`);
  }
  get(id) {
    const row = this._get.get(String(id ?? ""));
    return row ? JSON.parse(row.value) : undefined;
  }
  has(id) {
    return this.get(id) !== undefined;
  }
  set(id, value) {
    const exp = Number.isFinite(value?.expiresAt) ? value.expiresAt : null;
    this._set.run(String(id), JSON.stringify(value), exp);
    return this;
  }
  delete(id) {
    return this._del.run(String(id)).changes > 0;
  }
  get size() {
    return this._count.get().n;
  }
}

export class PersistentStore {
  /** @param {string} file path to the SQLite file, or ":memory:" */
  constructor(file = ":memory:") {
    if (file !== ":memory:") {
      fs.mkdirSync(path.dirname(path.resolve(file)), { recursive: true });
    }
    this.file = file;
    this.db = new DatabaseSync(file);
    this.db.exec("PRAGMA journal_mode = WAL; PRAGMA synchronous = FULL;");
    for (const t of KINDS) {
      this.db.exec(`CREATE TABLE IF NOT EXISTS ${t} (id TEXT PRIMARY KEY, value TEXT NOT NULL, expires_at INTEGER)`);
    }
    this.db.exec("CREATE TABLE IF NOT EXISTS audit (seq INTEGER PRIMARY KEY AUTOINCREMENT, entry TEXT NOT NULL)");
    this.challenges = new SqliteMap(this.db, "challenges");
    this.grants = new SqliteMap(this.db, "grants");
    this.sessions = new SqliteMap(this.db, "sessions");
    this.rateState = new SqliteMap(this.db, "rate_state");
    this._audit = this.db.prepare("INSERT INTO audit(entry) VALUES(?)");
    this._history = this.db.prepare("SELECT entry FROM audit ORDER BY seq DESC LIMIT ?");
    if (file !== ":memory:") {
      try { fs.chmodSync(file, 0o600); } catch { /* best effort */ }
    }
  }

  appendAudit(entry) {
    this._audit.run(JSON.stringify(entry));
  }

  history(limit = 500) {
    return this._history.all(limit).map((r) => JSON.parse(r.entry));
  }

  /** Remove records whose expiry passed more than `graceMs` ago. Audit log is append-only and kept. */
  purgeExpired(now, graceMs = 24 * 60 * 60 * 1000) {
    let removed = 0;
    for (const t of ["challenges", "grants", "sessions"]) {
      removed += this.db.prepare(`DELETE FROM ${t} WHERE expires_at IS NOT NULL AND expires_at < ?`).run(now - graceMs).changes;
    }
    return removed;
  }

  close() {
    this.db.close();
  }
}
