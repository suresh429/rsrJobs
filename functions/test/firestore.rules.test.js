/**
 * RSR Jobs – Firestore Security Rules Unit Tests
 *
 * Run with:
 *   cd functions && npm test
 *
 * Requires Firebase Emulator Suite:
 *   firebase emulators:start --only firestore,auth
 */

const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { readFileSync } = require("fs");
const { resolve } = require("path");

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: "rsrjobs-40996",
    firestore: {
      rules: readFileSync(resolve(__dirname, "../../firestore.rules"), "utf8"),
      host: "127.0.0.1",
      port: 8080,
    },
  });
});

after(async () => { await testEnv.cleanup(); });
afterEach(async () => { await testEnv.clearFirestore(); });

// ── Helpers ───────────────────────────────────────────────────────────────────

function adminCtx()               { return testEnv.authenticatedContext("admin-uid"); }
function employeeCtx(uid="emp-uid") { return testEnv.authenticatedContext(uid); }
function candidateCtx(uid="cand-uid") { return testEnv.authenticatedContext(uid); }
function anonCtx()                { return testEnv.unauthenticatedContext(); }

async function seedRoles(roles) {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    for (const [uid, role] of Object.entries(roles)) {
      await db.collection("users").doc(uid).set({ role });
    }
  });
}

async function seedEmployee(uid, status = "active") {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("employees").doc(uid).set({ name: "Test", status });
  });
}

// ── 1. users ──────────────────────────────────────────────────────────────────

describe("users collection", () => {
  it("candidate can read their own role doc", async () => {
    await seedRoles({ "cand-uid": "candidate" });
    const db = candidateCtx().firestore();
    await assertSucceeds(db.collection("users").doc("cand-uid").get());
  });

  it("candidate CANNOT read another user's role doc", async () => {
    await seedRoles({ "other-uid": "candidate", "cand-uid": "candidate" });
    const db = candidateCtx().firestore();
    await assertFails(db.collection("users").doc("other-uid").get());
  });

  it("admin can read any user doc", async () => {
    await seedRoles({ "admin-uid": "admin", "cand-uid": "candidate" });
    const db = adminCtx().firestore();
    await assertSucceeds(db.collection("users").doc("cand-uid").get());
  });

  it("candidate can self-create with minimal fields", async () => {
    const uid = "new-cand-min";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertSucceeds(
      db.collection("users").doc(uid).set({ role: "candidate", createdAt: Date.now() })
    );
  });

  it("candidate can self-create with extra profile fields", async () => {
    // CandidateAuthViewModel writes name, email, phone alongside role and createdAt.
    const uid = "new-cand-full";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertSucceeds(
      db.collection("users").doc(uid).set({
        role: "candidate", createdAt: Date.now(),
        name: "Test", email: "t@t.com", phone: "9876543210",
      })
    );
  });

  it("candidate CANNOT self-create with role=admin", async () => {
    const uid = "evil-uid";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertFails(
      db.collection("users").doc(uid).set({ role: "admin", createdAt: Date.now() })
    );
  });

  it("candidate CANNOT self-create with role=employee", async () => {
    const uid = "evil-uid2";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertFails(
      db.collection("users").doc(uid).set({ role: "employee", createdAt: Date.now() })
    );
  });

  it("jobseeker can self-create with role=jobseeker (new canonical role)", async () => {
    const uid = "new-jobseeker";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertSucceeds(
      db.collection("users").doc(uid).set({
        role: "jobseeker", createdAt: Date.now(),
        name: "Test", email: "t@t.com", phone: "9876543210",
      })
    );
  });

  it("user CANNOT self-create with role=employer", async () => {
    const uid = "evil-uid-emp";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertFails(
      db.collection("users").doc(uid).set({ role: "employer", createdAt: Date.now() })
    );
  });

  it("candidate CANNOT self-create with an unlisted extra field", async () => {
    const uid = "evil-uid3";
    const db = testEnv.authenticatedContext(uid).firestore();
    await assertFails(
      db.collection("users").doc(uid).set({ role: "candidate", createdAt: Date.now(), hack: true })
    );
  });

  it("user can update their own fcmToken", async () => {
    await seedRoles({ "cand-uid": "candidate" });
    const db = candidateCtx().firestore();
    await assertSucceeds(
      db.collection("users").doc("cand-uid").update({ fcmToken: "tok-123" })
    );
  });

  it("user CANNOT update another user's fcmToken", async () => {
    await seedRoles({ "cand-uid": "candidate", "other-uid": "candidate" });
    const db = candidateCtx().firestore();
    await assertFails(
      db.collection("users").doc("other-uid").update({ fcmToken: "stolen" })
    );
  });

  it("candidate CANNOT change their own role", async () => {
    await seedRoles({ "cand-uid": "candidate" });
    const db = candidateCtx().firestore();
    await assertFails(
      db.collection("users").doc("cand-uid").update({ role: "admin" })
    );
  });

  it("jobseeker (new role string) can update their own fcmToken", async () => {
    await seedRoles({ "cand-uid": "jobseeker" });
    const db = candidateCtx().firestore();
    await assertSucceeds(
      db.collection("users").doc("cand-uid").update({ fcmToken: "tok-456" })
    );
  });

  it("jobseeker CANNOT change role to employer", async () => {
    await seedRoles({ "cand-uid": "jobseeker" });
    const db = candidateCtx().firestore();
    await assertFails(
      db.collection("users").doc("cand-uid").update({ role: "employer" })
    );
  });
});

// ── 2. jobs ───────────────────────────────────────────────────────────────────

describe("jobs collection", () => {
  beforeEach(async () => {
    await seedRoles({ "admin-uid": "admin", "emp-uid": "employee",
                      "emp2-uid": "employee", "cand-uid": "candidate" });
    await seedEmployee("emp-uid");
    await seedEmployee("emp2-uid");
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore();
      await db.collection("jobs").doc("job-active").set({
        status: "active", createdByEmployeeId: "emp-uid",
        count: 0, totalApplications: 0, pendingApplications: 0,
      });
      await db.collection("jobs").doc("job-inactive").set({
        status: "inactive", createdByEmployeeId: "emp-uid", count: 0,
      });
      await db.collection("jobs").doc("job-expired").set({
        status: "expired", createdByEmployeeId: "emp-uid", count: 0,
      });
    });
  });

  it("anonymous user can read active jobs", async () => {
    await assertSucceeds(anonCtx().firestore().collection("jobs").doc("job-active").get());
  });

  it("anonymous user CANNOT read inactive jobs", async () => {
    await assertFails(anonCtx().firestore().collection("jobs").doc("job-inactive").get());
  });

  it("anonymous user CANNOT read expired jobs", async () => {
    await assertFails(anonCtx().firestore().collection("jobs").doc("job-expired").get());
  });

  it("candidate can read active jobs", async () => {
    await assertSucceeds(candidateCtx().firestore().collection("jobs").doc("job-active").get());
  });

  it("admin can read all jobs regardless of status", async () => {
    const db = adminCtx().firestore();
    await assertSucceeds(db.collection("jobs").doc("job-inactive").get());
    await assertSucceeds(db.collection("jobs").doc("job-expired").get());
  });

  it("employer can read their own inactive job", async () => {
    await assertSucceeds(employeeCtx().firestore().collection("jobs").doc("job-inactive").get());
  });

  it("employer CANNOT read another employer's inactive job", async () => {
    await assertFails(employeeCtx("emp2-uid").firestore().collection("jobs").doc("job-inactive").get());
  });

  it("inactive employer CANNOT read their own jobs", async () => {
    await seedEmployee("emp-uid", "inactive");
    await assertFails(employeeCtx("emp-uid").firestore().collection("jobs").doc("job-inactive").get());
  });

  it("employer can create a job attributed to themselves", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("jobs").doc("job-new").set({
        status: "active", createdByEmployeeId: "emp-uid", count: 0,
      })
    );
  });

  it("employer CANNOT create a job attributed to another employer", async () => {
    await assertFails(
      employeeCtx().firestore().collection("jobs").doc("job-bad").set({
        status: "active", createdByEmployeeId: "other-uid", count: 0,
      })
    );
  });

  it("employer can edit their own job", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("jobs").doc("job-active").update({ status: "inactive" })
    );
  });

  it("employer CANNOT edit another employer's job", async () => {
    await assertFails(
      employeeCtx("emp2-uid").firestore().collection("jobs").doc("job-active").update({ status: "inactive" })
    );
  });

  it("employer CANNOT change job ownership", async () => {
    await assertFails(
      employeeCtx().firestore().collection("jobs").doc("job-active").update({ createdByEmployeeId: "emp2-uid" })
    );
  });

  it("candidate can increment count, totalApplications, pendingApplications", async () => {
    const db = candidateCtx().firestore();
    await assertSucceeds(
      db.collection("jobs").doc("job-active").update({
        count: 1, totalApplications: 1, pendingApplications: 1,
      })
    );
  });

  it("candidate CANNOT change job status", async () => {
    await assertFails(
      candidateCtx().firestore().collection("jobs").doc("job-active").update({ status: "inactive" })
    );
  });

  it("admin can delete any job", async () => {
    await assertSucceeds(adminCtx().firestore().collection("jobs").doc("job-active").delete());
  });

  it("employer can delete their own job", async () => {
    await assertSucceeds(employeeCtx().firestore().collection("jobs").doc("job-active").delete());
  });

  it("employer CANNOT delete another employer's job", async () => {
    await assertFails(employeeCtx("emp2-uid").firestore().collection("jobs").doc("job-active").delete());
  });

  it("candidate CANNOT delete a job", async () => {
    await assertFails(candidateCtx().firestore().collection("jobs").doc("job-active").delete());
  });

  it("employer with new role string can read their own inactive job", async () => {
    await seedRoles({ "admin-uid": "admin", "emp-uid": "employer",
                      "emp2-uid": "employer", "cand-uid": "jobseeker" });
    await seedEmployee("emp-uid");
    await assertSucceeds(employeeCtx().firestore().collection("jobs").doc("job-inactive").get());
  });
});

// ── 3. applications ───────────────────────────────────────────────────────────

describe("applications collection", () => {
  beforeEach(async () => {
    await seedRoles({
      "admin-uid": "admin", "emp-uid": "employee",
      "cand-uid": "candidate", "cand2-uid": "candidate",
    });
    await seedEmployee("emp-uid");
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore();
      await db.collection("jobs").doc("job-active").set({
        status: "active", createdByEmployeeId: "emp-uid",
      });
      await db.collection("jobs").doc("job-expired").set({
        status: "expired", createdByEmployeeId: "emp-uid",
      });
      await db.collection("applications").doc("app-1").set({
        candidateId: "cand-uid", ownerEmployeeId: "emp-uid",
        jobId: "job-active", appliedAt: Date.now(), status: "applied",
      });
    });
  });

  it("candidate can read their own application", async () => {
    await assertSucceeds(candidateCtx().firestore().collection("applications").doc("app-1").get());
  });

  it("candidate CANNOT read another candidate's application", async () => {
    await assertFails(candidateCtx("cand2-uid").firestore().collection("applications").doc("app-1").get());
  });

  it("owning employer can read the application", async () => {
    await assertSucceeds(employeeCtx().firestore().collection("applications").doc("app-1").get());
  });

  it("admin can read all applications", async () => {
    await assertSucceeds(adminCtx().firestore().collection("applications").doc("app-1").get());
  });

  it("candidate can apply to an active job", async () => {
    await assertSucceeds(
      candidateCtx().firestore().collection("applications").doc("app-new").set({
        candidateId: "cand-uid", ownerEmployeeId: "emp-uid",
        jobId: "job-active", appliedAt: Date.now(),
      })
    );
  });

  it("candidate CANNOT apply to an expired job", async () => {
    await assertFails(
      candidateCtx().firestore().collection("applications").doc("app-exp").set({
        candidateId: "cand-uid", ownerEmployeeId: "emp-uid",
        jobId: "job-expired", appliedAt: Date.now(),
      })
    );
  });

  it("candidate CANNOT apply on behalf of another candidate", async () => {
    await assertFails(
      candidateCtx().firestore().collection("applications").doc("app-bad").set({
        candidateId: "cand2-uid", ownerEmployeeId: "emp-uid",
        jobId: "job-active", appliedAt: Date.now(),
      })
    );
  });

  it("candidate CANNOT spoof ownerEmployeeId to a different employer", async () => {
    await assertFails(
      candidateCtx().firestore().collection("applications").doc("app-spoof").set({
        candidateId: "cand-uid", ownerEmployeeId: "other-emp",
        jobId: "job-active", appliedAt: Date.now(),
      })
    );
  });

  it("employer can update application status", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("applications").doc("app-1").update({
        status: "under_review", updatedAt: Date.now(),
      })
    );
  });

  it("employer can update application with interview details", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("applications").doc("app-1").update({
        status: "interview_scheduled", interviewDate: Date.now() + 86400000,
        interviewTime: "10:30 AM", interviewVenue: "RSR Office",
        interviewAddress: "123 Main St", updatedAt: Date.now(),
      })
    );
  });

  it("employer CANNOT change candidateId on an application", async () => {
    await assertFails(
      employeeCtx().firestore().collection("applications").doc("app-1").update({
        candidateId: "cand2-uid",
      })
    );
  });

  it("candidate CANNOT update their own application status", async () => {
    await assertFails(
      candidateCtx().firestore().collection("applications").doc("app-1").update({ status: "selected" })
    );
  });
});

// ── 4. employees ──────────────────────────────────────────────────────────────

describe("employees collection", () => {
  beforeEach(async () => {
    await seedRoles({ "admin-uid": "admin", "emp-uid": "employee", "cand-uid": "candidate" });
    await seedEmployee("emp-uid");
  });

  it("admin can read all employees", async () => {
    await assertSucceeds(adminCtx().firestore().collection("employees").doc("emp-uid").get());
  });

  it("employer can read their own profile", async () => {
    await assertSucceeds(employeeCtx().firestore().collection("employees").doc("emp-uid").get());
  });

  it("candidate CANNOT read employee profiles", async () => {
    await assertFails(candidateCtx().firestore().collection("employees").doc("emp-uid").get());
  });

  it("admin can delete an employee", async () => {
    await assertSucceeds(adminCtx().firestore().collection("employees").doc("emp-uid").delete());
  });

  it("employer CANNOT delete their own employee profile", async () => {
    await assertFails(employeeCtx().firestore().collection("employees").doc("emp-uid").delete());
  });

  it("candidate CANNOT delete an employee profile", async () => {
    await assertFails(candidateCtx().firestore().collection("employees").doc("emp-uid").delete());
  });

  it("employer can update their own name and phone", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("employees").doc("emp-uid").update({
        name: "New Name", phone: "9876543210",
      })
    );
  });

  it("inactive employer CANNOT update their own profile", async () => {
    await seedEmployee("emp-uid", "inactive");
    await assertFails(
      employeeCtx().firestore().collection("employees").doc("emp-uid").update({ name: "X" })
    );
  });

  it("employer CANNOT change their own status", async () => {
    await assertFails(
      employeeCtx().firestore().collection("employees").doc("emp-uid").update({ status: "inactive" })
    );
  });

  it("employer CANNOT escalate their role via users collection", async () => {
    await assertFails(
      employeeCtx().firestore().collection("users").doc("emp-uid").update({ role: "admin" })
    );
  });
});

// ── 5. interviews ─────────────────────────────────────────────────────────────

describe("interviews collection", () => {
  beforeEach(async () => {
    await seedRoles({
      "admin-uid": "admin", "emp-uid": "employee",
      "emp2-uid": "employee", "cand-uid": "candidate",
    });
    await seedEmployee("emp-uid");
    await seedEmployee("emp2-uid");
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("interviews").doc("iv-1").set({
        employeeId: "emp-uid",   // actual field name in Interview.kt
        candidateId: "cand-uid",
        jobId: "job-active",
        applicationId: "app-1",
        status: "scheduled",
      });
    });
  });

  it("employer can read their own interview", async () => {
    await assertSucceeds(employeeCtx().firestore().collection("interviews").doc("iv-1").get());
  });

  it("candidate can read their own interview", async () => {
    await assertSucceeds(candidateCtx().firestore().collection("interviews").doc("iv-1").get());
  });

  it("admin can read all interviews", async () => {
    await assertSucceeds(adminCtx().firestore().collection("interviews").doc("iv-1").get());
  });

  it("another employer CANNOT read a different employer's interview", async () => {
    await assertFails(employeeCtx("emp2-uid").firestore().collection("interviews").doc("iv-1").get());
  });

  it("employer can create an interview attributed to themselves", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("interviews").doc("iv-new").set({
        employeeId: "emp-uid", candidateId: "cand-uid",
        jobId: "job-active", applicationId: "app-2", status: "scheduled",
      })
    );
  });

  it("employer CANNOT create an interview attributed to another employer", async () => {
    await assertFails(
      employeeCtx().firestore().collection("interviews").doc("iv-bad").set({
        employeeId: "emp2-uid", candidateId: "cand-uid",
        jobId: "job-active", applicationId: "app-2", status: "scheduled",
      })
    );
  });

  it("employer can update their own interview", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("interviews").doc("iv-1").update({
        status: "completed", updatedAt: Date.now(),
        employeeId: "emp-uid", candidateId: "cand-uid",
      })
    );
  });

  it("employer CANNOT change the candidateId on an interview", async () => {
    await assertFails(
      employeeCtx().firestore().collection("interviews").doc("iv-1").update({
        candidateId: "other-cand", employeeId: "emp-uid",
      })
    );
  });

  it("another employer CANNOT update a different employer's interview", async () => {
    await assertFails(
      employeeCtx("emp2-uid").firestore().collection("interviews").doc("iv-1").update({
        status: "cancelled", employeeId: "emp-uid", candidateId: "cand-uid",
      })
    );
  });
});

// ── 6. notifications ──────────────────────────────────────────────────────────

describe("notifications collection", () => {
  beforeEach(async () => {
    await seedRoles({ "admin-uid": "admin", "cand-uid": "candidate", "cand2-uid": "candidate" });
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("notifications").doc("notif-1").set({
        userId: "cand-uid", title: "Interview scheduled",
        body: "Monday 10AM", read: false,
      });
    });
  });

  it("user can read their own notification", async () => {
    await assertSucceeds(candidateCtx().firestore().collection("notifications").doc("notif-1").get());
  });

  it("user CANNOT read another user's notification", async () => {
    await assertFails(candidateCtx("cand2-uid").firestore().collection("notifications").doc("notif-1").get());
  });

  it("admin can read all notifications", async () => {
    await assertSucceeds(adminCtx().firestore().collection("notifications").doc("notif-1").get());
  });

  it("user can mark their notification read", async () => {
    await assertSucceeds(
      candidateCtx().firestore().collection("notifications").doc("notif-1").update({ read: true })
    );
  });

  it("user CANNOT create notifications directly", async () => {
    await assertFails(
      candidateCtx().firestore().collection("notifications").doc("notif-bad").set({
        userId: "cand-uid", title: "Fake", body: "Injected", read: false,
      })
    );
  });

  it("user CANNOT change the userId on a notification", async () => {
    await assertFails(
      candidateCtx().firestore().collection("notifications").doc("notif-1").update({
        userId: "cand2-uid", read: true,
      })
    );
  });
});

// ── 7. service_enquiries ──────────────────────────────────────────────────────

describe("service_enquiries collection", () => {
  beforeEach(async () => {
    await seedRoles({ "admin-uid": "admin", "cand-uid": "candidate" });
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("service_enquiries").doc("enq-1").set({
        name: "Guest", email: "g@g.com", phone: "9000000000",
        subject: "Query", message: "Hi", createdAt: Date.now(),
      });
    });
  });

  it("unauthenticated guest can submit a service enquiry", async () => {
    await assertSucceeds(
      anonCtx().firestore().collection("service_enquiries").doc().set({
        name: "Guest", email: "g@g.com", phone: "9000000001",
        subject: "Job query", message: "Hello", createdAt: Date.now(),
      })
    );
  });

  it("authenticated candidate can submit a service enquiry", async () => {
    await assertSucceeds(
      candidateCtx().firestore().collection("service_enquiries").doc().set({
        name: "Cand", email: "c@c.com", phone: "9000000002",
        subject: "Query", message: "Hello", createdAt: Date.now(),
      })
    );
  });

  it("guest CANNOT read enquiries", async () => {
    await assertFails(anonCtx().firestore().collection("service_enquiries").doc("enq-1").get());
  });

  it("candidate CANNOT read enquiries", async () => {
    await assertFails(candidateCtx().firestore().collection("service_enquiries").doc("enq-1").get());
  });

  it("admin can read all enquiries", async () => {
    await assertSucceeds(adminCtx().firestore().collection("service_enquiries").doc("enq-1").get());
  });

  it("employer can read enquiries", async () => {
    await seedRoles({ "admin-uid": "admin", "cand-uid": "candidate", "emp-uid": "employee" });
    await seedEmployee("emp-uid");
    await assertSucceeds(employeeCtx().firestore().collection("service_enquiries").doc("enq-1").get());
  });

  it("employer CANNOT delete an enquiry", async () => {
    await seedRoles({ "admin-uid": "admin", "cand-uid": "candidate", "emp-uid": "employee" });
    await seedEmployee("emp-uid");
    await assertFails(employeeCtx().firestore().collection("service_enquiries").doc("enq-1").delete());
  });

  it("admin can delete an enquiry", async () => {
    await assertSucceeds(adminCtx().firestore().collection("service_enquiries").doc("enq-1").delete());
  });
});

// ── 8. admin CANNOT update job content ───────────────────────────────────────
// Critical: admin may delete any job but must NOT be able to edit job content.
// This prevents an admin from inadvertently changing salary, vacancies, etc.

describe("admin job update restriction", () => {
  beforeEach(async () => {
    await seedRoles({ "admin-uid": "admin", "emp-uid": "employee" });
    await seedEmployee("emp-uid");
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("jobs").doc("job-active").set({
        status: "active", createdByEmployeeId: "emp-uid",
        jobTitle: "Security Guard", salaryMin: 12000, vacancies: 5,
        count: 0, totalApplications: 0, pendingApplications: 0,
      });
    });
  });

  it("admin CANNOT update job title", async () => {
    await assertFails(
      adminCtx().firestore().collection("jobs").doc("job-active").update({ jobTitle: "Fake Title" })
    );
  });

  it("admin CANNOT update job salary", async () => {
    await assertFails(
      adminCtx().firestore().collection("jobs").doc("job-active").update({ salaryMin: 1 })
    );
  });

  it("admin CANNOT update job status to inactive", async () => {
    await assertFails(
      adminCtx().firestore().collection("jobs").doc("job-active").update({ status: "inactive" })
    );
  });

  it("admin CAN delete any job", async () => {
    await assertSucceeds(adminCtx().firestore().collection("jobs").doc("job-active").delete());
  });

  it("owning employer CAN still update their own job", async () => {
    await assertSucceeds(
      employeeCtx().firestore().collection("jobs").doc("job-active").update({
        jobTitle: "Updated Title", createdByEmployeeId: "emp-uid",
      })
    );
  });
});

// ── 9. audit_logs ─────────────────────────────────────────────────────────────
// Written exclusively by Cloud Functions (Admin SDK — bypasses rules).
// Admin may read; no client writes permitted under any role.

describe("audit_logs collection", () => {
  beforeEach(async () => {
    await seedRoles({ "admin-uid": "admin", "emp-uid": "employee", "cand-uid": "candidate" });
    await seedEmployee("emp-uid");
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("audit_logs").doc("log-1").set({
        action: "job_created", jobId: "job-active",
        actorUid: "emp-uid", timestamp: Date.now(),
      });
    });
  });

  it("admin can read audit logs", async () => {
    await assertSucceeds(adminCtx().firestore().collection("audit_logs").doc("log-1").get());
  });

  it("employer CANNOT read audit logs", async () => {
    await assertFails(employeeCtx().firestore().collection("audit_logs").doc("log-1").get());
  });

  it("candidate CANNOT read audit logs", async () => {
    await assertFails(candidateCtx().firestore().collection("audit_logs").doc("log-1").get());
  });

  it("admin CANNOT create audit log directly (write: if false)", async () => {
    // Even the admin role is blocked from creating audit records client-side.
    // Only the Admin SDK (Cloud Functions) can write here.
    await assertFails(
      adminCtx().firestore().collection("audit_logs").doc("log-new").set({
        action: "job_deleted", jobId: "job-active",
        actorUid: "admin-uid", timestamp: Date.now(),
      })
    );
  });

  it("employer CANNOT create audit log directly", async () => {
    await assertFails(
      employeeCtx().firestore().collection("audit_logs").doc("log-forge").set({
        action: "job_updated", jobId: "job-active",
        actorUid: "emp-uid", timestamp: Date.now(),
      })
    );
  });

  it("candidate CANNOT create audit log directly", async () => {
    await assertFails(
      candidateCtx().firestore().collection("audit_logs").doc("log-forge").set({
        action: "application_submitted", applicationId: "app-1",
        actorUid: "cand-uid", timestamp: Date.now(),
      })
    );
  });

  it("anonymous user CANNOT read audit logs", async () => {
    await assertFails(anonCtx().firestore().collection("audit_logs").doc("log-1").get());
  });

  it("admin CANNOT update an existing audit log (immutable)", async () => {
    await assertFails(
      adminCtx().firestore().collection("audit_logs").doc("log-1").update({ action: "tampered" })
    );
  });

  it("admin CANNOT delete an audit log", async () => {
    await assertFails(adminCtx().firestore().collection("audit_logs").doc("log-1").delete());
  });
});
