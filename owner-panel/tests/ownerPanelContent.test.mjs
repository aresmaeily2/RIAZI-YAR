import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { createHash } from "node:crypto";
import { contentStatus, contentHealth } from "../server/index.mjs";

function fixture() {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), "hana-content-"));
  const rel = "app/src/main/assets/content_v2/a.json";
  fs.mkdirSync(path.join(root, path.dirname(rel)), { recursive: true });
  fs.writeFileSync(path.join(root, rel), "{\"x\":1}");
  const sha = createHash("sha256").update("{\"x\":1}").digest("hex");
  const manifest = { schema: 1, content_version: "2026.12.19.1", files: [{ kind: "content", local: "content_v2/a.json", path: rel, size: 7, sha256: sha }] };
  fs.writeFileSync(path.join(root, "app/src/main/assets/content_manifest.json"), JSON.stringify(manifest));
  fs.writeFileSync(path.join(root, "app/build.gradle.kts"), 'versionCode = 30\nversionName = "3.0.0"\n');
  return { root, rel };
}

test("content status reports content and app versions", () => {
  const { root } = fixture();
  const s = contentStatus(root);
  assert.equal(s.contentVersion, "2026.12.19.1");
  assert.equal(s.appVersionName, "3.0.0");
  assert.equal(s.appVersionCode, 30);
  assert.equal(s.files, 1);
});

test("health check detects a corrupted file", () => {
  const { root, rel } = fixture();
  assert.equal(contentHealth(root).ok, true);
  fs.writeFileSync(path.join(root, rel), "{\"x\":2}");
  const h = contentHealth(root);
  assert.equal(h.ok, false);
  assert.equal(h.problems[0].problem, "SHA256");
});

test("repository manifest is healthy", () => {
  const h = contentHealth();
  assert.equal(h.ok, true, JSON.stringify(h.problems?.slice(0, 3)));
});
