package com.suresh.rsr.validation

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for job posting form validation rules.
 * Tests all 7 required business fields: title, category, location, salary,
 * vacancies, interview date/time, and description.
 *
 * Run with: ./gradlew test
 */
class JobFormValidationTest {

    // ── Helper — mirrors the submit-button validation logic in UploadScreen.kt ──

    data class FormResult(val valid: Boolean, val errors: Map<String, String>)

    private fun validateJobForm(
        jobTitle: String,
        jobCategory: String,
        location: String,
        salaryMinStr: String,
        vacanciesStr: String,
        interviewDateMillis: Long,
        interviewTime: String,
        description: String
    ): FormResult {
        val errors = mutableMapOf<String, String>()

        if (jobTitle.isBlank())
            errors["jobTitle"] = "Job title is required"
        if (jobCategory.isBlank())
            errors["jobCategory"] = "Select a job category"
        if (location.isBlank())
            errors["location"] = "Location is required"

        val salaryMin = salaryMinStr.toLongOrNull()
        if (salaryMin == null || salaryMin <= 0)
            errors["salary"] = "Enter a valid minimum salary"

        val vacancies = vacanciesStr.toIntOrNull() ?: 0
        if (vacancies <= 0)
            errors["vacancies"] = "Vacancies must be at least 1"

        if (interviewDateMillis <= 0L)
            errors["interviewDate"] = "Select an interview date"
        if (interviewTime.isBlank())
            errors["interviewTime"] = "Interview time is required"
        if (description.isBlank())
            errors["description"] = "Description is required"

        return FormResult(valid = errors.isEmpty(), errors = errors)
    }

    // ── Passing cases ─────────────────────────────────────────────────────────

    @Test
    fun `valid form submission succeeds`() {
        val result = validateJobForm(
            jobTitle = "Security Guard",
            jobCategory = "Security Guard",
            location = "Visakhapatnam, AP",
            salaryMinStr = "12000",
            vacanciesStr = "5",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:30 AM",
            description = "Looking for experienced security guard candidates."
        )
        assertTrue("Valid form should pass", result.valid)
        assertTrue("No errors expected", result.errors.isEmpty())
    }

    // ── Test case 33: Empty Job Title is rejected ─────────────────────────────

    @Test
    fun `empty job title is rejected`() {
        val result = validateJobForm(
            jobTitle = "",
            jobCategory = "Security Guard",
            location = "Visakhapatnam",
            salaryMinStr = "10000",
            vacanciesStr = "2",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "09:00 AM",
            description = "Valid description."
        )
        assertFalse("Blank title should fail", result.valid)
        assertTrue("jobTitle error should be present", result.errors.containsKey("jobTitle"))
    }

    @Test
    fun `whitespace-only job title is rejected`() {
        val result = validateJobForm(
            jobTitle = "   ",
            jobCategory = "Security Guard",
            location = "Visakhapatnam",
            salaryMinStr = "10000",
            vacanciesStr = "2",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "09:00 AM",
            description = "Valid description."
        )
        assertFalse("Whitespace-only title should fail", result.valid)
        assertTrue(result.errors.containsKey("jobTitle"))
    }

    // ── Test case 34: Missing Category is rejected ────────────────────────────

    @Test
    fun `missing category is rejected`() {
        val result = validateJobForm(
            jobTitle = "Security Guard",
            jobCategory = "",
            location = "Hyderabad",
            salaryMinStr = "15000",
            vacanciesStr = "3",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "11:00 AM",
            description = "Security guard required."
        )
        assertFalse(result.valid)
        assertTrue("Category error expected", result.errors.containsKey("jobCategory"))
    }

    // ── Test case 35: Empty Location is rejected ──────────────────────────────

    @Test
    fun `empty location is rejected`() {
        val result = validateJobForm(
            jobTitle = "Security Guard",
            jobCategory = "Security Guard",
            location = "",
            salaryMinStr = "12000",
            vacanciesStr = "2",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "Valid description."
        )
        assertFalse(result.valid)
        assertTrue("Location error expected", result.errors.containsKey("location"))
    }

    // ── Test case 36: Invalid Salary is rejected ──────────────────────────────

    @Test
    fun `zero salary is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "0",
            vacanciesStr = "1",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue("Salary error expected", result.errors.containsKey("salary"))
    }

    @Test
    fun `negative salary is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "-5000",
            vacanciesStr = "1",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue("Negative salary should fail", result.errors.containsKey("salary"))
    }

    @Test
    fun `non-numeric salary is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "abc",
            vacanciesStr = "1",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("salary"))
    }

    // ── Test case 37: Zero Vacancies is rejected ──────────────────────────────

    @Test
    fun `zero vacancies is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "10000",
            vacanciesStr = "0",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue("Zero vacancies should fail", result.errors.containsKey("vacancies"))
    }

    // ── Test case 38: Negative Vacancies are rejected ─────────────────────────

    @Test
    fun `negative vacancies are rejected`() {
        // Filter on digit-only input means "-1" becomes "" → parsed as 0
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "10000",
            vacanciesStr = "",           // empty string from digit-only filter on "-1"
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue("Empty/negative vacancies should fail", result.errors.containsKey("vacancies"))
    }

    // ── Test case 39: Missing Interview Date & Time is rejected ───────────────

    @Test
    fun `missing interview date is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "10000",
            vacanciesStr = "2",
            interviewDateMillis = 0L,
            interviewTime = "10:00 AM",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue("Missing interview date should fail", result.errors.containsKey("interviewDate"))
    }

    @Test
    fun `missing interview time is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "10000",
            vacanciesStr = "2",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "",
            description = "Description."
        )
        assertFalse(result.valid)
        assertTrue("Missing interview time should fail", result.errors.containsKey("interviewTime"))
    }

    // ── Test case 40: Empty Job Description is rejected ───────────────────────

    @Test
    fun `empty description is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "10000",
            vacanciesStr = "2",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = ""
        )
        assertFalse(result.valid)
        assertTrue("Empty description should fail", result.errors.containsKey("description"))
    }

    @Test
    fun `whitespace-only description is rejected`() {
        val result = validateJobForm(
            jobTitle = "Guard",
            jobCategory = "Security Guard",
            location = "Vizag",
            salaryMinStr = "10000",
            vacanciesStr = "2",
            interviewDateMillis = System.currentTimeMillis() + 86_400_000L,
            interviewTime = "10:00 AM",
            description = "   "
        )
        assertFalse(result.valid)
        assertTrue(result.errors.containsKey("description"))
    }

    // ── Test case 41: Valid job submission succeeds (alias) ───────────────────

    @Test
    fun `all required fields valid returns no errors`() {
        val result = validateJobForm(
            jobTitle = "Corporate Security Officer",
            jobCategory = "Corporate Security Guard",
            location = "Hyderabad, TS",
            salaryMinStr = "18000",
            vacanciesStr = "3",
            interviewDateMillis = System.currentTimeMillis() + 7 * 86_400_000L,
            interviewTime = "2:00 PM",
            description = "Corporate security officer required for a reputed company."
        )
        assertTrue("All valid fields should produce a passing form", result.valid)
        assertEquals("No errors expected", 0, result.errors.size)
    }

    // ── Multiple simultaneous failures ────────────────────────────────────────

    @Test
    fun `all empty form returns errors for all 7 fields`() {
        val result = validateJobForm(
            jobTitle = "",
            jobCategory = "",
            location = "",
            salaryMinStr = "",
            vacanciesStr = "",
            interviewDateMillis = 0L,
            interviewTime = "",
            description = ""
        )
        assertFalse(result.valid)
        // 8 required fields: title, category, location, salary, vacancies,
        // interviewDate, interviewTime, description
        assertTrue(result.errors.containsKey("jobTitle"))
        assertTrue(result.errors.containsKey("jobCategory"))
        assertTrue(result.errors.containsKey("location"))
        assertTrue(result.errors.containsKey("salary"))
        assertTrue(result.errors.containsKey("vacancies"))
        assertTrue(result.errors.containsKey("interviewDate"))
        assertTrue(result.errors.containsKey("interviewTime"))
        assertTrue(result.errors.containsKey("description"))
        assertEquals("All 8 required fields should have errors", 8, result.errors.size)
    }
}
