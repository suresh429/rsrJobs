package com.suresh.rsr.validation

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the simplified 6-field job form used in UploadScreen.kt.
 * Also covers the null-auth guard logic added to UploadViewModel.uploadJob().
 *
 * Run with: ./gradlew test
 */
class UploadFormValidationTest {

    // ── Mirrors the submit-button validation in UploadScreen.kt ──────────────

    data class UploadResult(val valid: Boolean, val errors: Map<String, String>)

    private fun validateUploadForm(
        jobTitle: String,
        location: String,
        salaryStr: String,
        vacanciesStr: String,
        interviewDateMillis: Long?,
        description: String
    ): UploadResult {
        val errors = mutableMapOf<String, String>()

        if (jobTitle.isBlank())
            errors["jobTitle"] = "Job title is required"
        if (location.isBlank())
            errors["location"] = "Location is required"

        val salary = salaryStr.toLongOrNull()
        if (salary == null || salary <= 0)
            errors["salary"] = "Enter a valid salary"

        val vacancies = vacanciesStr.toIntOrNull() ?: 0
        if (vacancies <= 0)
            errors["vacancies"] = "Vacancies must be at least 1"

        if (interviewDateMillis == null)
            errors["interviewDate"] = "Select an interview date"

        if (description.isBlank())
            errors["description"] = "Description is required"

        return UploadResult(valid = errors.isEmpty(), errors = errors)
    }

    // ── Null auth guard logic (pure) ──────────────────────────────────────────

    private fun uploadJobAuthCheck(uid: String?): String? =
        if (uid == null) "Session expired. Please sign in again." else null

    @Test
    fun `auth guard returns null error when uid is present`() {
        assertNull(uploadJobAuthCheck("uid_abc123"))
    }

    @Test
    fun `auth guard returns error message when uid is null`() {
        val error = uploadJobAuthCheck(null)
        assertNotNull(error)
        assertTrue(error!!.isNotBlank())
        assertTrue("Error should mention session", error.contains("Session", ignoreCase = true))
    }

    // ── Happy path ────────────────────────────────────────────────────────────

    @Test
    fun `all valid fields pass`() {
        val result = validateUploadForm(
            jobTitle            = "Security Guard",
            location            = "Visakhapatnam",
            salaryStr           = "12000",
            vacanciesStr        = "3",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            description         = "Looking for experienced guards."
        )
        assertTrue(result.valid)
        assertTrue(result.errors.isEmpty())
    }

    // ── jobTitle ──────────────────────────────────────────────────────────────

    @Test
    fun `blank job title fails`() {
        val result = validateUploadForm("", "Vizag", "10000", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("jobTitle"))
    }

    @Test
    fun `whitespace-only job title fails`() {
        val result = validateUploadForm("   ", "Vizag", "10000", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("jobTitle"))
    }

    // ── location ──────────────────────────────────────────────────────────────

    @Test
    fun `blank location fails`() {
        val result = validateUploadForm("Guard", "", "10000", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("location"))
    }

    // ── salary ────────────────────────────────────────────────────────────────

    @Test
    fun `zero salary fails`() {
        val result = validateUploadForm("Guard", "Vizag", "0", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("salary"))
    }

    @Test
    fun `negative salary fails`() {
        val result = validateUploadForm("Guard", "Vizag", "-1000", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("salary"))
    }

    @Test
    fun `non-numeric salary fails`() {
        val result = validateUploadForm("Guard", "Vizag", "abc", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("salary"))
    }

    @Test
    fun `blank salary fails`() {
        val result = validateUploadForm("Guard", "Vizag", "", "2",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("salary"))
    }

    @Test
    fun `valid large salary passes`() {
        val result = validateUploadForm("Guard", "Vizag", "150000", "1",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertTrue(result.valid)
    }

    // ── vacancies ─────────────────────────────────────────────────────────────

    @Test
    fun `zero vacancies fails`() {
        val result = validateUploadForm("Guard", "Vizag", "10000", "0",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("vacancies"))
    }

    @Test
    fun `blank vacancies fails`() {
        val result = validateUploadForm("Guard", "Vizag", "10000", "",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("vacancies"))
    }

    @Test
    fun `single vacancy passes`() {
        val result = validateUploadForm("Guard", "Vizag", "10000", "1",
            System.currentTimeMillis() + 86_400_000L, "Desc")
        assertTrue(result.valid)
    }

    // ── interview date ────────────────────────────────────────────────────────

    @Test
    fun `null interview date fails`() {
        val result = validateUploadForm("Guard", "Vizag", "10000", "2", null, "Desc")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("interviewDate"))
    }

    @Test
    fun `past interview date is accepted by form - business logic allows past dates`() {
        // The form does NOT reject past dates (admin may backfill records);
        // expiry is enforced separately by deleteExpiredJobs().
        val result = validateUploadForm("Guard", "Vizag", "10000", "2",
            System.currentTimeMillis() - 86_400_000L, "Desc")
        assertTrue("Past interview date should not be rejected by the form", result.valid)
    }

    // ── description ──────────────────────────────────────────────────────────

    @Test
    fun `blank description fails`() {
        val result = validateUploadForm("Guard", "Vizag", "10000", "2",
            System.currentTimeMillis() + 86_400_000L, "")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("description"))
    }

    @Test
    fun `whitespace-only description fails`() {
        val result = validateUploadForm("Guard", "Vizag", "10000", "2",
            System.currentTimeMillis() + 86_400_000L, "   ")
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("description"))
    }

    // ── All fields blank ──────────────────────────────────────────────────────

    @Test
    fun `all empty form produces 6 errors`() {
        val result = validateUploadForm("", "", "", "", null, "")
        assertFalse(result.valid)
        assertEquals("Expected exactly 6 errors", 6, result.errors.size)
        listOf("jobTitle", "location", "salary", "vacancies", "interviewDate", "description")
            .forEach { key -> assertTrue("Missing error for '$key'", result.errors.containsKey(key)) }
    }
}
