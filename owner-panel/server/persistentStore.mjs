import fs from "node:fs";
import path from "node:path";

/**
 * Durable, dependency-free JSON file store for the Owner Panel auth gate.
 * Writes are atomic (temp file + rename) and the state file is created with
 * owner-only permissions (0600). Secrets are never stored in plaintext:
 * the 8-digit codes exist only as scrypt hashes and salts.
 */
export class FileStore {
  constructor(filePath) {
    if (!filePath) throw new Error("FileStore requires a filePath");
    this.filePath = filePath;
  }

  load() {
    let raw;
    try {
      raw = fs.readFileSync(this.filePath, "utf8");
    } catch (err) {
      if (err && err.code === "ENOENT") return null;
      throw err;
    }
    try {
      const parsed = JSON.parse(raw);
      return parsed && typeof parsed === "object" ? parsed : null;
    } catch {
      // Keep the corrupt file for forensic review and start from a clean state.
      try {
        fs.renameSync(this.filePath, `${this.filePath}.corrupt-${Date.now()}`);
      } catch {
        /* ignore rename failure */
      }
      return null;
    }
  }

  save(snapshot) {
    const dir = path.dirname(this.filePath);
    fs.mkdirSync(dir, { recursive: true, mode: 0o700 });
    const tmp = `${this.filePath}.${process.pid}.${Date.now()}.tmp`;
    fs.writeFileSync(tmp, JSON.stringify(snapshot), { encoding: "utf8", mode: 0o600 });
    fs.renameSync(tmp, this.filePath);
  }
}
