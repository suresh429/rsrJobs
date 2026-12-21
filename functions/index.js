const { onCall, HttpsError }  = require("firebase-functions/v2/https");
const { onSchedule }          = require("firebase-functions/v2/scheduler");
const { onDocumentWritten }   = require("firebase-functions/v2/firestore");
const { logger }              = require("firebase-functions");
const admin                   = require("firebase-admin");

admin.initializeApp();

const db  = admin.firestore();
const auth = admin.auth();

// ── Helpers ───────────────────────────────────────────────────────────────────

/**
 * Verify that the caller has the given role in the `users` collection.
 * Throws an HttpsError if the check fails.
 */
async function requireRole(uid, ...roles) {
  const snap = await db.collection("users").doc(uid).get();
  if (!snap.exists) throw new HttpsError("permission-denied", "No role document found.");
  const role = snap.data().role;
  if (!roles.includes(role)) {
    throw new HttpsError("permission-denied", `Requires role: ${roles.join(" or ")}`);
  }
}

// ── createEmployee ────────────────────────────────────────────────────────────
/**
 * Called by the Admin to create a new employee Firebase Auth account without
 * signing the admin out on their own device (which `createUserWithEmailAndPassword`
 * on the client would do).
 *
 * Request data:
 *   name, email, phone, employeeId, tempPassword, createdBy (admin uid)
 */
exports.createEmployee = onCall(async (request) => {
  const callerUid = request.auth?.uid;
  if (!callerUid) throw new HttpsError("unauthenticated", "Must be signed in.");
  await requireRole(callerUid, "admin");

  const { name, email, phone, employeeId, tempPassword } = request.data;
  if (!email || !tempPassword || !name) {
    throw new HttpsError("invalid-argument", "name, email and tempPassword are required.");
  }

  // Validate email format
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email.trim())) {
    throw new HttpsError("invalid-argument", "Invalid email address format.");
  }

  // Enforce minimum password complexity (≥ 8 chars, at least one digit)
  if (tempPassword.length < 8) {
    throw new HttpsError("invalid-argument", "Temporary password must be at least 8 characters.");
  }
  if (!/\d/.test(tempPassword)) {
    throw new HttpsError("invalid-argument", "Temporary password must contain at least one number.");
  }

  // 1. Create Firebase Auth user
  let userRecord;
  try {
    userRecord = await auth.createUser({
      email:         email.trim(),
      password:      tempPassword,
      displayName:   name.trim(),
      emailVerified: false,
    });
  } catch (err) {
    logger.error("createEmployee: auth.createUser failed", err);
    throw new HttpsError("already-exists", err.message);
  }

  const uid = userRecord.uid;
  const now = Date.now();

  // 2. Write full role/profile doc
  await db.collection("users").doc(uid).set({
    role:       "employer",
    name:       name.trim(),
    email:      email.trim().toLowerCase(),
    phone:      (phone || "").trim(),
    employeeId: (employeeId || "").trim(),
    createdAt:  now,
    createdBy:  callerUid,
  });

  // 3. Write employee profile
  await db.collection("employees").doc(uid).set({
    id:          uid,
    name:        name.trim(),
    email:       email.trim().toLowerCase(),
    phone:       (phone || "").trim(),
    employeeId:  (employeeId || "").trim(),
    status:      "active",
    createdAt:   now,
    createdBy:   callerUid,
    totalJobsCreated:          0,
    activeJobs:                0,
    totalApplicationsReceived: 0,
  });

  logger.info(`createEmployee: created uid=${uid} email=${email}`);
  return { success: true, uid };
});

// ── expireOldJobs ─────────────────────────────────────────────────────────────
/**
 * Daily scheduled function (00:30 IST = 19:00 UTC) that marks jobs as
 * "expired" when their interviewDate has passed. Jobs are NOT deleted —
 * admin can still view them. The status change hides them from the public
 * jobs list (which queries status == "active" only).
 */
exports.expireOldJobs = onSchedule("0 19 * * *", async (_event) => {
  // Midnight today IST — expire jobs whose interview day has fully passed.
  const startOfToday = new Date();
  startOfToday.setHours(0, 0, 0, 0);
  const startOfTodayMs = startOfToday.getTime();

  const snapshot = await db.collection("jobs")
    .where("status", "==", "active")
    .where("interviewDate", "<", startOfTodayMs)
    .get();

  if (snapshot.empty) {
    logger.info("expireOldJobs: no jobs to expire.");
    return;
  }

  // Mark as expired — preserved for admin, hidden from public list.
  const CHUNK = 490;
  const docs  = snapshot.docs;
  for (let i = 0; i < docs.length; i += CHUNK) {
    const batch = db.batch();
    docs.slice(i, i + CHUNK).forEach((doc) =>
      batch.update(doc.ref, { status: "expired" })
    );
    await batch.commit();
  }

  logger.info(`expireOldJobs: marked ${docs.length} job(s) as expired.`);
});

// ── sendNotification ──────────────────────────────────────────────────────────
/**
 * Callable function to send an FCM notification to a specific user.
 * Can be called by admin or employee to notify a candidate.
 *
 * Request data:
 *   targetUserId: string — uid of the recipient
 *   title: string
 *   body: string
 *   data: object (optional key-value pairs forwarded to the app)
 */
exports.sendNotification = onCall(async (request) => {
  const callerUid = request.auth?.uid;
  if (!callerUid) throw new HttpsError("unauthenticated", "Must be signed in.");
  await requireRole(callerUid, "admin", "employer", "employee");

  const { targetUserId, title, body, data = {} } = request.data;
  if (!targetUserId || !title || !body) {
    throw new HttpsError("invalid-argument", "targetUserId, title and body are required.");
  }

  // Look up the FCM token stored on the user's profile
  const userDoc = await db.collection("users").doc(targetUserId).get();
  const fcmToken = userDoc.data()?.fcmToken;
  if (!fcmToken) {
    logger.warn(`sendNotification: no fcmToken for uid=${targetUserId}`);
    return { success: false, reason: "no_token" };
  }

  const message = {
    token: fcmToken,
    notification: { title, body },
    data: { ...data, targetUserId },
    android: {
      priority: "high",
      notification: { channelId: "rsr_jobs" },
    },
  };

  try {
    const response = await admin.messaging().send(message);
    logger.info(`sendNotification: sent to ${targetUserId}`, response);

    // Store notification in Firestore for in-app display
    await db.collection("notifications").add({
      userId:    targetUserId,
      title,
      body,
      data,
      sentBy:    callerUid,
      sentAt:    Date.now(),
      read:      false,
    });

    return { success: true, messageId: response };
  } catch (err) {
    logger.error("sendNotification: messaging.send failed", err);
    throw new HttpsError("internal", err.message);
  }
});

// ── auditJobChanges ───────────────────────────────────────────────────────────
/**
 * Firestore trigger that writes an immutable audit record whenever a job document
 * is created, updated, or deleted. Because this is a Cloud Function with Admin SDK,
 * clients cannot forge or modify these records.
 *
 * Fields stored: action, jobId, actorUid, jobTitle, previousStatus, newStatus, timestamp.
 */
exports.auditJobChanges = onDocumentWritten("jobs/{jobId}", async (event) => {
  const jobId  = event.params.jobId;
  const before = event.data?.before?.exists ? event.data.before.data() : null;
  const after  = event.data?.after?.exists  ? event.data.after.data()  : null;

  let action;
  if (!before && after)       action = "job_created";
  else if (before && !after)  action = "job_deleted";
  else if (before && after)   action = "job_updated";
  else return null;

  try {
    await db.collection("audit_logs").add({
      action,
      jobId,
      actorUid:       after?.createdByEmployeeId || before?.createdByEmployeeId || null,
      jobTitle:       after?.jobTitle || after?.jobType || before?.jobTitle || before?.jobType || null,
      previousStatus: before?.status || null,
      newStatus:      after?.status  || null,
      timestamp:      Date.now(),
    });
  } catch (err) {
    logger.error("auditJobChanges: failed to write audit log", err);
  }
  return null;
});

// ── auditApplicationChanges ───────────────────────────────────────────────────
/**
 * Firestore trigger for application document changes.
 * Logs application submissions and status updates.
 */
exports.auditApplicationChanges = onDocumentWritten("applications/{applicationId}", async (event) => {
  const applicationId = event.params.applicationId;
  const before = event.data?.before?.exists ? event.data.before.data() : null;
  const after  = event.data?.after?.exists  ? event.data.after.data()  : null;

  let action;
  if (!before && after)       action = "application_submitted";
  else if (before && after)   action = "application_updated";
  else return null;

  try {
    await db.collection("audit_logs").add({
      action,
      applicationId,
      jobId:          after?.jobId    || before?.jobId    || null,
      actorUid:       after?.candidateId || before?.candidateId || null,
      ownerEmployeeId: after?.ownerEmployeeId || null,
      previousStatus: before?.status  || null,
      newStatus:      after?.status   || null,
      timestamp:      Date.now(),
    });
  } catch (err) {
    logger.error("auditApplicationChanges: failed to write audit log", err);
  }
  return null;
});

// ── deleteEmployee ────────────────────────────────────────────────────────────
/**
 * Called by Admin to permanently delete an employee:
 *   1. Deletes Firebase Auth account
 *   2. Deletes employees/{uid} and users/{uid} Firestore docs
 *
 * Request data:
 *   uid: string — the employee's Firebase Auth UID
 */
exports.deleteEmployee = onCall(async (request) => {
  const callerUid = request.auth?.uid;
  if (!callerUid) throw new HttpsError("unauthenticated", "Must be signed in.");
  await requireRole(callerUid, "admin");

  const { uid } = request.data;
  if (!uid) throw new HttpsError("invalid-argument", "uid is required.");

  // 1. Delete Firebase Auth account (best-effort — may already be gone)
  try {
    await auth.deleteUser(uid);
  } catch (err) {
    if (err.code !== "auth/user-not-found") {
      logger.error("deleteEmployee: auth.deleteUser failed", err);
      throw new HttpsError("internal", err.message);
    }
  }

  // 2. Delete Firestore docs
  const batch = db.batch();
  batch.delete(db.collection("employees").doc(uid));
  batch.delete(db.collection("users").doc(uid));
  await batch.commit();

  logger.info(`deleteEmployee: deleted uid=${uid}`);
  return { success: true };
});
