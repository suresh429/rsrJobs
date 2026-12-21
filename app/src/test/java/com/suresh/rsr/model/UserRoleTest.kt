package com.suresh.rsr.model

import com.suresh.rsr.data.model.UserRole
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for UserRole normalisation and helper predicates.
 * Covers the mapping from legacy role strings to canonical values.
 *
 * Run with: ./gradlew test
 */
class UserRoleTest {

    // ── normalise() ───────────────────────────────────────────────────────────

    @Test
    fun `normalise admin returns admin`() {
        assertEquals(UserRole.ADMIN, UserRole.normalise("admin"))
    }

    @Test
    fun `normalise employer returns employer`() {
        assertEquals(UserRole.EMPLOYER, UserRole.normalise("employer"))
    }

    @Test
    fun `normalise jobseeker returns jobseeker`() {
        assertEquals(UserRole.JOBSEEKER, UserRole.normalise("jobseeker"))
    }

    @Test
    fun `normalise legacy employee returns employer`() {
        assertEquals(UserRole.EMPLOYER, UserRole.normalise("employee"))
    }

    @Test
    fun `normalise legacy candidate returns jobseeker`() {
        assertEquals(UserRole.JOBSEEKER, UserRole.normalise("candidate"))
    }

    @Test
    fun `normalise unknown string returns null`() {
        assertNull(UserRole.normalise("manager"))
    }

    @Test
    fun `normalise empty string returns null`() {
        assertNull(UserRole.normalise(""))
    }

    @Test
    fun `normalise null returns null`() {
        assertNull(UserRole.normalise(null))
    }

    @Test
    fun `normalise is case-sensitive - uppercase ADMIN returns null`() {
        assertNull(UserRole.normalise("ADMIN"))
    }

    @Test
    fun `normalise is case-sensitive - mixed case returns null`() {
        assertNull(UserRole.normalise("Admin"))
    }

    // ── isEmployer() ──────────────────────────────────────────────────────────

    @Test
    fun `isEmployer returns true for employer`() {
        assertTrue(UserRole.isEmployer("employer"))
    }

    @Test
    fun `isEmployer returns true for legacy employee`() {
        assertTrue(UserRole.isEmployer("employee"))
    }

    @Test
    fun `isEmployer returns false for admin`() {
        assertFalse(UserRole.isEmployer("admin"))
    }

    @Test
    fun `isEmployer returns false for jobseeker`() {
        assertFalse(UserRole.isEmployer("jobseeker"))
    }

    @Test
    fun `isEmployer returns false for candidate`() {
        assertFalse(UserRole.isEmployer("candidate"))
    }

    @Test
    fun `isEmployer returns false for null`() {
        assertFalse(UserRole.isEmployer(null))
    }

    @Test
    fun `isEmployer returns false for unknown role`() {
        assertFalse(UserRole.isEmployer("manager"))
    }

    // ── isJobSeeker() ─────────────────────────────────────────────────────────

    @Test
    fun `isJobSeeker returns true for jobseeker`() {
        assertTrue(UserRole.isJobSeeker("jobseeker"))
    }

    @Test
    fun `isJobSeeker returns true for legacy candidate`() {
        assertTrue(UserRole.isJobSeeker("candidate"))
    }

    @Test
    fun `isJobSeeker returns false for admin`() {
        assertFalse(UserRole.isJobSeeker("admin"))
    }

    @Test
    fun `isJobSeeker returns false for employer`() {
        assertFalse(UserRole.isJobSeeker("employer"))
    }

    @Test
    fun `isJobSeeker returns false for employee`() {
        assertFalse(UserRole.isJobSeeker("employee"))
    }

    @Test
    fun `isJobSeeker returns false for null`() {
        assertFalse(UserRole.isJobSeeker(null))
    }

    @Test
    fun `isJobSeeker returns false for unknown role`() {
        assertFalse(UserRole.isJobSeeker("guest"))
    }

    // ── Canonical constants ───────────────────────────────────────────────────

    @Test
    fun `ADMIN constant value is admin`() {
        assertEquals("admin", UserRole.ADMIN)
    }

    @Test
    fun `EMPLOYER constant value is employer`() {
        assertEquals("employer", UserRole.EMPLOYER)
    }

    @Test
    fun `JOBSEEKER constant value is jobseeker`() {
        assertEquals("jobseeker", UserRole.JOBSEEKER)
    }

    @Test
    fun `EMPLOYEE legacy constant value is employee`() {
        assertEquals("employee", UserRole.EMPLOYEE)
    }

    @Test
    fun `CANDIDATE legacy constant value is candidate`() {
        assertEquals("candidate", UserRole.CANDIDATE)
    }

    // ── Mutual exclusivity ────────────────────────────────────────────────────

    @Test
    fun `admin is neither employer nor jobseeker`() {
        assertFalse(UserRole.isEmployer("admin"))
        assertFalse(UserRole.isJobSeeker("admin"))
    }

    @Test
    fun `employer normalises to itself and not to jobseeker`() {
        val normalised = UserRole.normalise("employer")
        assertEquals(UserRole.EMPLOYER, normalised)
        assertFalse(UserRole.isJobSeeker(normalised))
    }

    @Test
    fun `legacy employee normalises to employer not jobseeker`() {
        val normalised = UserRole.normalise("employee")
        assertEquals(UserRole.EMPLOYER, normalised)
        assertTrue(UserRole.isEmployer(normalised))
        assertFalse(UserRole.isJobSeeker(normalised))
    }

    @Test
    fun `legacy candidate normalises to jobseeker not employer`() {
        val normalised = UserRole.normalise("candidate")
        assertEquals(UserRole.JOBSEEKER, normalised)
        assertTrue(UserRole.isJobSeeker(normalised))
        assertFalse(UserRole.isEmployer(normalised))
    }
}
