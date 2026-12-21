package com.suresh.rsr.data.model

/**
 * Employee account created by Admin.
 * The document ID equals the Firebase Auth UID of the employee.
 * Note: "id" is stored explicitly in the document (see AdminEmployeesViewModel.createEmployee),
 * so @DocumentId is NOT used here — using it alongside a stored "id" field causes a
 * Firestore deserialization conflict.
 */
data class Employee(
    var id: String? = null,               // Firebase Auth UID (stored as field in Firestore)
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var employeeId: String = "",          // company-assigned ID (e.g. RSR-001)
    var status: String = "active",        // active | inactive
    var createdAt: Long = 0L,
    var createdBy: String = "",           // admin UID

    // Denormalized stats (maintained by Cloud Functions)
    var totalJobsCreated: Long = 0L,
    var activeJobs: Long = 0L,
    var totalApplicationsReceived: Long = 0L
)
