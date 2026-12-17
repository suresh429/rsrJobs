package com.suresh.rsr

object Constants {
    // ── Firestore collections ─────────────────────────────────────────────
    const val FIRESTORE_JOBS_COLLECTION        = "jobs"
    const val FIRESTORE_LEADS_COLLECTION       = "leads"           // legacy leads
    const val FIRESTORE_ENQUIRIES_COLLECTION   = "service_enquiries"
    const val FIRESTORE_USERS_COLLECTION       = "users"           // role docs
    const val FIRESTORE_EMPLOYEES_COLLECTION   = "employees"
    const val FIRESTORE_APPLICATIONS_COLLECTION = "applications"
    const val FIRESTORE_INTERVIEWS_COLLECTION  = "interviews"
    const val FIRESTORE_NOTIFICATIONS_COLLECTION = "notifications"
    const val FIRESTORE_CANDIDATES_COLLECTION   = "candidates"
    const val FIRESTORE_CONFIG_COLLECTION      = "config"

    // ── Company ───────────────────────────────────────────────────────────
    const val COMPANY_PHONE = "+917702959468"
    const val COMPANY_NAME  = "RSR Consultancy"

    // ── Cloud Function names ──────────────────────────────────────────────
    const val FUNCTION_CREATE_EMPLOYEE = "createEmployee"
    const val FUNCTION_DELETE_EMPLOYEE = "deleteEmployee"
    const val FUNCTION_SEND_NOTIFICATION = "sendNotification"

    // ── Firebase Web API key (public — same key bundled in google-services.json) ─
    const val FIREBASE_WEB_API_KEY = "AIzaSyBtQzukQMdmf8Zc48YkK23iL1dg8GNLN4E"
}
