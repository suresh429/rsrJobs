/**
 * RSR Jobs — Firestore Seed Script
 *
 * Creates one admin, one employer, and one candidate account in
 * Firebase Auth + Firestore with complete profile data.
 *
 * Run from the functions/ directory:
 *   node seed.js
 *
 * Requirements:
 *   1. Install deps: npm install  (already done if functions work)
 *   2. Authenticate: firebase login
 *   3. Set application credentials:
 *      export GOOGLE_APPLICATION_CREDENTIALS="/path/to/serviceAccountKey.json"
 *      Download from: Firebase Console → Project Settings → Service Accounts
 *                     → Generate new private key
 */

const admin = require("firebase-admin");

admin.initializeApp({
  credential: admin.credential.applicationDefault(),
  projectId:  "rsrjobs-40996",
});

const db   = admin.firestore();
const auth = admin.auth();

// ── Seed Data — change these before running ───────────────────────────────────

const ACCOUNTS = [
  {
    type:       "admin",
    name:       "RSR Admin",
    email:      "rsr7702959468@gmail.com",
    phone:      "7702959468",
    password:   "Admin@1234",
    role:       "admin",
  },
  {
    type:       "employer",
    name:       "Employee One",             // update with real name before running
    email:      "employee1@gmail.com",
    phone:      "",                         // update with real phone before running
    password:   "Emp@12345",
    role:       "employer",
    employeeId: "RSR-001",
  },
  {
    type:       "employer",
    name:       "Employee Two",             // update with real name before running
    email:      "employee2@gmail.com",
    phone:      "",                         // update with real phone before running
    password:   "Emp@12345",
    role:       "employer",
    employeeId: "RSR-002",
  },
  {
    type:       "candidate",
    name:       "Suresh K",
    email:      "ksuresh.unique@gmail.com",
    phone:      "",
    password:   "Cand@1234",
    role:       "jobseeker",
  },
];

// ── Helpers ───────────────────────────────────────────────────────────────────

async function getOrCreateAuthUser(account) {
  try {
    const existing = await auth.getUserByEmail(account.email);
    console.log(`  ✓ Auth user already exists: ${account.email} (uid: ${existing.uid})`);
    return existing.uid;
  } catch (err) {
    if (err.code !== "auth/user-not-found") throw err;
    const user = await auth.createUser({
      email:         account.email,
      password:      account.password,
      displayName:   account.name,
      emailVerified: true,
    });
    console.log(`  ✓ Auth user created: ${account.email} (uid: ${user.uid})`);
    return user.uid;
  }
}

async function seedAdmin(account) {
  const uid = await getOrCreateAuthUser(account);
  const now = Date.now();

  await db.collection("users").doc(uid).set({
    role:      "admin",
    name:      account.name,
    email:     account.email.toLowerCase(),
    phone:     account.phone,
    createdAt: now,
  }, { merge: true });

  console.log(`  ✓ users/${uid} written (admin)`);
  return uid;
}

async function seedEmployer(account, adminUid) {
  const uid = await getOrCreateAuthUser(account);
  const now = Date.now();

  // users collection — full profile
  await db.collection("users").doc(uid).set({
    role:       "employer",
    name:       account.name,
    email:      account.email.toLowerCase(),
    phone:      account.phone,
    employeeId: account.employeeId,
    createdAt:  now,
    createdBy:  adminUid,
  }, { merge: true });

  // employees collection
  await db.collection("employees").doc(uid).set({
    id:                        uid,
    name:                      account.name,
    email:                     account.email.toLowerCase(),
    phone:                     account.phone,
    employeeId:                account.employeeId,
    status:                    "active",
    createdAt:                 now,
    createdBy:                 adminUid,
    totalJobsCreated:          0,
    activeJobs:                0,
    totalApplicationsReceived: 0,
  }, { merge: true });

  console.log(`  ✓ users/${uid} written (employer)`);
  console.log(`  ✓ employees/${uid} written`);
  return uid;
}

async function seedCandidate(account) {
  const uid = await getOrCreateAuthUser(account);
  const now = Date.now();

  // users collection — full profile
  await db.collection("users").doc(uid).set({
    role:      "jobseeker",
    name:      account.name,
    email:     account.email.toLowerCase(),
    phone:     account.phone,
    createdAt: now,
  }, { merge: true });

  // candidates collection
  await db.collection("candidates").doc(uid).set({
    id:        uid,
    name:      account.name,
    email:     account.email.toLowerCase(),
    phone:     account.phone,
    createdAt: now,
  }, { merge: true });

  console.log(`  ✓ users/${uid} written (jobseeker)`);
  console.log(`  ✓ candidates/${uid} written`);
  return uid;
}

// ── Main ──────────────────────────────────────────────────────────────────────

async function main() {
  console.log("\n🚀 RSR Jobs — Seeding Firestore\n");

  const admin_account     = ACCOUNTS.find(a => a.type === "admin");
  const employer_accounts = ACCOUNTS.filter(a => a.type === "employer");
  const candidate_account = ACCOUNTS.find(a => a.type === "candidate");

  console.log("── Admin ─────────────────────────────");
  const adminUid = await seedAdmin(admin_account);

  for (const emp of employer_accounts) {
    console.log(`\n── Employer: ${emp.email} ──────────────────────────`);
    await seedEmployer(emp, adminUid);
  }

  console.log("\n── Candidate ─────────────────────────");
  await seedCandidate(candidate_account);

  console.log("\n✅ Seed complete!\n");
  console.log("Login credentials:");
  console.log(`  Admin     → ${admin_account.email}  /  ${admin_account.password}`);
  employer_accounts.forEach(e => {
    console.log(`  Employee  → ${e.email}  /  ${e.password}`);
  });
  console.log(`  Candidate → ${candidate_account.email}  /  ${candidate_account.password}`);
  console.log();

  process.exit(0);
}

main().catch(err => {
  console.error("\n❌ Seed failed:", err.message);
  process.exit(1);
});
