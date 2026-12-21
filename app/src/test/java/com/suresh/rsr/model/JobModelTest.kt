package com.suresh.rsr.model

import com.suresh.rsr.data.model.APPLICATION_STATUSES
import com.suresh.rsr.data.model.Job
import com.suresh.rsr.data.model.toStatusLabel
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the Job data model and associated extensions.
 * All functions tested here are pure (no Android or Firebase deps).
 *
 * Run with: ./gradlew test
 */
class JobModelTest {

    // ── displayTitle() ────────────────────────────────────────────────────────

    @Test
    fun `displayTitle prefers jobTitle over jobType`() {
        val job = Job(jobTitle = "Security Officer", jobType = "Guard")
        assertEquals("Security Officer", job.displayTitle())
    }

    @Test
    fun `displayTitle falls back to jobType when jobTitle is null`() {
        val job = Job(jobTitle = null, jobType = "Security Guard")
        assertEquals("Security Guard", job.displayTitle())
    }

    @Test
    fun `displayTitle falls back to jobType when jobTitle is blank`() {
        val job = Job(jobTitle = "   ", jobType = "Security Guard")
        assertEquals("Security Guard", job.displayTitle())
    }

    @Test
    fun `displayTitle returns default when both jobTitle and jobType are null`() {
        val job = Job(jobTitle = null, jobType = null)
        assertEquals("Job Opening", job.displayTitle())
    }

    @Test
    fun `displayTitle returns default when both jobTitle and jobType are blank`() {
        val job = Job(jobTitle = "", jobType = "")
        assertEquals("Job Opening", job.displayTitle())
    }

    // ── isActive() ────────────────────────────────────────────────────────────

    @Test
    fun `isActive returns true when status is active`() {
        assertTrue(Job(status = "active").isActive())
    }

    @Test
    fun `isActive returns false when status is inactive`() {
        assertFalse(Job(status = "inactive").isActive())
    }

    @Test
    fun `isActive returns false when status is expired`() {
        assertFalse(Job(status = "expired").isActive())
    }

    @Test
    fun `isActive is case-sensitive - uppercase ACTIVE is not active`() {
        assertFalse(Job(status = "ACTIVE").isActive())
    }

    // ── isExpired() ───────────────────────────────────────────────────────────

    @Test
    fun `isExpired returns false when applicationDeadline is null`() {
        assertFalse(Job(applicationDeadline = null).isExpired())
    }

    @Test
    fun `isExpired returns true when applicationDeadline is in the past`() {
        val pastMillis = System.currentTimeMillis() - 86_400_000L // 1 day ago
        assertTrue(Job(applicationDeadline = pastMillis).isExpired())
    }

    @Test
    fun `isExpired returns false when applicationDeadline is in the future`() {
        val futureMillis = System.currentTimeMillis() + 86_400_000L // 1 day ahead
        assertFalse(Job(applicationDeadline = futureMillis).isExpired())
    }

    // ── salaryDisplay() ───────────────────────────────────────────────────────

    @Test
    fun `salaryDisplay returns null when salaryMin is null`() {
        assertNull(Job(salaryMin = null).salaryDisplay())
    }

    @Test
    fun `salaryDisplay shows monthly range when both min and max are set`() {
        val job = Job(salaryMin = 15_000L, salaryMax = 20_000L)
        assertEquals("₹15K–₹20K/month", job.salaryDisplay())
    }

    @Test
    fun `salaryDisplay shows single value when salaryMax is null`() {
        val job = Job(salaryMin = 12_000L, salaryMax = null)
        assertEquals("₹12K/month", job.salaryDisplay())
    }

    @Test
    fun `salaryDisplay shows single value when salaryMax is zero`() {
        val job = Job(salaryMin = 10_000L, salaryMax = 0L)
        assertEquals("₹10K/month", job.salaryDisplay())
    }

    @Test
    fun `salaryDisplay formats lakhs correctly`() {
        val job = Job(salaryMin = 100_000L, salaryMax = 150_000L)
        assertEquals("₹1.0L–₹1.5L/month", job.salaryDisplay())
    }

    @Test
    fun `salaryDisplay formats thousands correctly`() {
        val job = Job(salaryMin = 8_000L)
        assertEquals("₹8K/month", job.salaryDisplay())
    }

    @Test
    fun `salaryDisplay formats amounts below 1000 as plain number`() {
        val job = Job(salaryMin = 500L)
        assertEquals("₹500/month", job.salaryDisplay())
    }

    // ── toStatusLabel() ───────────────────────────────────────────────────────

    @Test
    fun `toStatusLabel returns Applied for applied`() {
        assertEquals("Applied", "applied".toStatusLabel())
    }

    @Test
    fun `toStatusLabel returns Under Review for under_review`() {
        assertEquals("Under Review", "under_review".toStatusLabel())
    }

    @Test
    fun `toStatusLabel returns Interview Scheduled for interview_scheduled`() {
        assertEquals("Interview Scheduled", "interview_scheduled".toStatusLabel())
    }

    @Test
    fun `toStatusLabel returns Interview Completed for interview_completed`() {
        assertEquals("Interview Completed", "interview_completed".toStatusLabel())
    }

    @Test
    fun `toStatusLabel returns Selected for selected`() {
        assertEquals("Selected", "selected".toStatusLabel())
    }

    @Test
    fun `toStatusLabel returns Rejected for rejected`() {
        assertEquals("Rejected", "rejected".toStatusLabel())
    }

    @Test
    fun `toStatusLabel capitalises first char for unknown status`() {
        assertEquals("Pending", "pending".toStatusLabel())
    }

    // ── APPLICATION_STATUSES list ─────────────────────────────────────────────

    @Test
    fun `APPLICATION_STATUSES contains all 6 expected values`() {
        assertEquals(6, APPLICATION_STATUSES.size)
        assertTrue(APPLICATION_STATUSES.contains("applied"))
        assertTrue(APPLICATION_STATUSES.contains("under_review"))
        assertTrue(APPLICATION_STATUSES.contains("interview_scheduled"))
        assertTrue(APPLICATION_STATUSES.contains("interview_completed"))
        assertTrue(APPLICATION_STATUSES.contains("selected"))
        assertTrue(APPLICATION_STATUSES.contains("rejected"))
    }

    @Test
    fun `every APPLICATION_STATUSES value maps to a non-blank label`() {
        APPLICATION_STATUSES.forEach { status ->
            val label = status.toStatusLabel()
            assertTrue("Status '$status' produced blank label", label.isNotBlank())
            assertTrue("Status '$status' label should start with uppercase",
                label.first().isUpperCase())
        }
    }

    // ── Job defaults ──────────────────────────────────────────────────────────

    @Test
    fun `default Job has active status`() {
        assertEquals("active", Job().status)
    }

    @Test
    fun `default Job has zero count`() {
        assertEquals(0L, Job().count)
    }

    @Test
    fun `default Job has 1 vacancy`() {
        assertEquals(1, Job().vacancies)
    }

    @Test
    fun `default Job has empty skills list`() {
        assertTrue(Job().skills.isEmpty())
    }

    @Test
    fun `default Job totalApplications is zero`() {
        assertEquals(0L, Job().totalApplications)
    }
}
