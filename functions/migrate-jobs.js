/**
 * One-time migration via Firestore REST API.
 * Sets status = "active" on all job docs missing the status field.
 */
const https = require("https");
const fs    = require("fs");
const path  = require("path");

const PROJECT = "rsrjobs-40996";
const BASE    = `https://firestore.googleapis.com/v1/projects/${PROJECT}/databases/(default)/documents`;

// ── Get access token from Firebase CLI stored credentials ─────────────────────
async function getAccessToken() {
  const cfg = JSON.parse(
    fs.readFileSync(path.join(process.env.HOME, ".config/configstore/firebase-tools.json"), "utf8")
  );
  const token = cfg.tokens.access_token;
  if (!token) throw new Error("No access_token in Firebase CLI config. Run: firebase login");
  return token;
}

// ── Generic REST helper ───────────────────────────────────────────────────────
function restRequest(method, urlPath, token, body) {
  return new Promise((resolve, reject) => {
    const payload = body ? JSON.stringify(body) : null;
    const opts = {
      hostname: "firestore.googleapis.com",
      path:     urlPath,
      method,
      headers: {
        Authorization:  `Bearer ${token}`,
        "Content-Type": "application/json",
        ...(payload ? { "Content-Length": Buffer.byteLength(payload) } : {}),
      },
    };
    const req = https.request(opts, (res) => {
      let data = "";
      res.on("data", (c) => (data += c));
      res.on("end", () => {
        try { resolve(JSON.parse(data)); } catch { resolve(data); }
      });
    });
    req.on("error", reject);
    if (payload) req.write(payload);
    req.end();
  });
}

// ── Fetch all jobs (paginated) ────────────────────────────────────────────────
async function fetchAllJobs(token) {
  const docs = [];
  let pageToken = null;

  do {
    const qs = pageToken ? `?pageToken=${pageToken}` : "";
    const res = await restRequest("GET", `/v1/projects/${PROJECT}/databases/(default)/documents/jobs${qs}`, token);
    if (res.documents) docs.push(...res.documents);
    pageToken = res.nextPageToken || null;
  } while (pageToken);

  return docs;
}

// ── Batch write ───────────────────────────────────────────────────────────────
async function batchUpdate(token, writes) {
  const path = `/v1/projects/${PROJECT}/databases/(default)/documents:batchWrite`;
  return restRequest("POST", path, token, { writes });
}

// ── Main ──────────────────────────────────────────────────────────────────────
async function migrate() {
  console.log("Getting access token...");
  const token = await getAccessToken();
  console.log("Token obtained.");

  console.log("Fetching all jobs...");
  const docs = await fetchAllJobs(token);
  console.log(`Total documents: ${docs.length}`);

  const needsFix = docs.filter(d => !d.fields?.status);
  console.log(`Documents missing status: ${needsFix.length}`);

  if (needsFix.length === 0) {
    console.log("Nothing to migrate.");
    return;
  }

  const now = Date.now();
  const chunkSize = 400;
  for (let i = 0; i < needsFix.length; i += chunkSize) {
    const chunk = needsFix.slice(i, i + chunkSize);
    const writes = chunk.map(doc => ({
      update: {
        name:   doc.name,
        fields: {
          status:    { stringValue: "active" },
          updatedAt: { integerValue: String(now) },
          ...((!doc.fields?.createdAt || doc.fields.createdAt?.integerValue === "0")
              ? { createdAt: { integerValue: String(now) } }
              : {}),
        },
      },
      updateMask: {
        fieldPaths: [
          "status", "updatedAt",
          ...(!doc.fields?.createdAt ? ["createdAt"] : []),
        ],
      },
    }));

    const result = await batchUpdate(token, writes);
    if (result.status) {
      const errors = result.status.filter(s => s.code && s.code !== 0);
      if (errors.length) console.error("Batch errors:", errors);
    }
    console.log(`  Patched ${chunk.length} docs.`);
  }

  console.log(`\nDone — ${needsFix.length} job(s) now have status = "active".`);
}

migrate().catch(e => { console.error(e); process.exit(1); });
