package com.suresh.rsr.ui.navigation

sealed class NavRoutes(val route: String) {

    // ── Splash / Entry ────────────────────────────────────────────────────
    object Splash            : NavRoutes("splash")

    // ── Guest / Public ────────────────────────────────────────────────────
    object UserMain          : NavRoutes("user_main")
    object Home              : NavRoutes("home")

    // ── Candidate ─────────────────────────────────────────────────────────
    /** Candidate bottom-nav shell: Jobs + My Applications. */
    object CandidateMain     : NavRoutes("candidate_main")

    /** Unified login / register screen.
     *  jobId is forwarded so the app can redirect to ResumeForm after sign-in. */
    object UnifiedAuth       : NavRoutes("unified_auth?jobId={jobId}") {
        fun route(jobId: String = "none") = "unified_auth?jobId=$jobId"
    }

    /** Forgot / reset password screen. */
    object ForgotPassword    : NavRoutes("forgot_password")

    /** Login / Register screen for candidates (legacy — redirects to UnifiedAuth).
     *  jobId is forwarded so the app can redirect back to the job after auth. */
    object CandidateAuth     : NavRoutes("candidate_auth/{jobId}") {
        fun route(jobId: String = "none") = "candidate_auth/$jobId"
    }

    /** Full job detail view + Apply Now. */
    object JobDetail         : NavRoutes("job_detail/{jobId}") {
        fun route(jobId: String) = "job_detail/$jobId"
    }

    /** Resume form — requires candidate authentication. */
    object ResumeForm        : NavRoutes("resume_form/{jobId}") {
        fun route(jobId: String) = "resume_form/$jobId"
    }

    /** Candidate's application history. */
    object MyApplications    : NavRoutes("my_applications")

    // ── Admin ─────────────────────────────────────────────────────────────
    object Login             : NavRoutes("login")
    object AdminMain         : NavRoutes("admin_main")
    object AdminShell        : NavRoutes("admin_shell")
    object UserLeads         : NavRoutes("user_leads")
    object Profile           : NavRoutes("profile")
    object ServiceEnquiries  : NavRoutes("service_enquiries")

    /** Admin employee management (create / view / activate / deactivate). */
    object AdminEmployees    : NavRoutes("admin_employees")

    // ── Employee ──────────────────────────────────────────────────────────
    /** Employee bottom-nav shell: Dashboard + Jobs + Applicants + Profile. */
    object EmployeeShell     : NavRoutes("employee_shell")

    /** Applicants for a specific job, or "all" to show all for this employee. */
    object EmployeeApplicants: NavRoutes("employee_applicants/{jobId}") {
        fun route(jobId: String = "all") = "employee_applicants/$jobId"
    }

    /** Schedule / update interview for an application. */
    object ScheduleInterview : NavRoutes("schedule_interview/{applicationId}") {
        fun route(applicationId: String) = "schedule_interview/$applicationId"
    }
}
