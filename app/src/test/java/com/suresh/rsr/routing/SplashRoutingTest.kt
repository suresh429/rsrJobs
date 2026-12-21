package com.suresh.rsr.routing

import com.suresh.rsr.data.model.UserRole
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the role→destination mapping logic used by SplashViewModel.
 *
 * SplashViewModel.resolveDestination() uses a when-expression keyed on role
 * strings. These tests exercise the same decision tree with pure logic so we
 * catch regressions without needing Firebase or a device.
 *
 * Run with: ./gradlew test
 */
class SplashRoutingTest {

    // ── Helpers that mirror the SplashViewModel when-expression ──────────────

    sealed class Destination {
        object AdminShell    : Destination()
        object EmployeeShell : Destination()
        object CandidateMain : Destination()
        object UserMain      : Destination()
    }

    private fun resolveDestination(rawRole: String?): Destination = when {
        rawRole == UserRole.ADMIN     -> Destination.AdminShell
        UserRole.isEmployer(rawRole)  -> Destination.EmployeeShell
        UserRole.isJobSeeker(rawRole) -> Destination.CandidateMain
        else                          -> Destination.UserMain
    }

    // ── Admin routing ─────────────────────────────────────────────────────────

    @Test
    fun `admin role routes to AdminShell`() {
        assertEquals(Destination.AdminShell, resolveDestination(UserRole.ADMIN))
    }

    @Test
    fun `literal admin string routes to AdminShell`() {
        assertEquals(Destination.AdminShell, resolveDestination("admin"))
    }

    // ── Employer routing ──────────────────────────────────────────────────────

    @Test
    fun `employer role routes to EmployeeShell`() {
        assertEquals(Destination.EmployeeShell, resolveDestination(UserRole.EMPLOYER))
    }

    @Test
    fun `legacy employee role routes to EmployeeShell`() {
        assertEquals(Destination.EmployeeShell, resolveDestination(UserRole.EMPLOYEE))
    }

    @Test
    fun `literal employer string routes to EmployeeShell`() {
        assertEquals(Destination.EmployeeShell, resolveDestination("employer"))
    }

    @Test
    fun `literal employee string routes to EmployeeShell`() {
        assertEquals(Destination.EmployeeShell, resolveDestination("employee"))
    }

    // ── Jobseeker routing ─────────────────────────────────────────────────────

    @Test
    fun `jobseeker role routes to CandidateMain`() {
        assertEquals(Destination.CandidateMain, resolveDestination(UserRole.JOBSEEKER))
    }

    @Test
    fun `legacy candidate role routes to CandidateMain`() {
        assertEquals(Destination.CandidateMain, resolveDestination(UserRole.CANDIDATE))
    }

    @Test
    fun `literal jobseeker string routes to CandidateMain`() {
        assertEquals(Destination.CandidateMain, resolveDestination("jobseeker"))
    }

    @Test
    fun `literal candidate string routes to CandidateMain`() {
        assertEquals(Destination.CandidateMain, resolveDestination("candidate"))
    }

    // ── Disabled / unknown roles route to guest ───────────────────────────────

    @Test
    fun `disabled role routes to UserMain`() {
        assertEquals(Destination.UserMain, resolveDestination("disabled"))
    }

    @Test
    fun `null role routes to UserMain`() {
        assertEquals(Destination.UserMain, resolveDestination(null))
    }

    @Test
    fun `empty string role routes to UserMain`() {
        assertEquals(Destination.UserMain, resolveDestination(""))
    }

    @Test
    fun `unknown role routes to UserMain`() {
        assertEquals(Destination.UserMain, resolveDestination("manager"))
    }

    @Test
    fun `uppercase ADMIN routes to UserMain - case-sensitive check`() {
        // Role strings are always lowercase in Firestore; uppercase means corrupted data
        assertEquals(Destination.UserMain, resolveDestination("ADMIN"))
    }

    // ── Mutual exclusivity checks ─────────────────────────────────────────────

    @Test
    fun `admin is NOT routed to EmployeeShell`() {
        assertNotEquals(Destination.EmployeeShell, resolveDestination("admin"))
    }

    @Test
    fun `employer is NOT routed to AdminShell`() {
        assertNotEquals(Destination.AdminShell, resolveDestination("employer"))
    }

    @Test
    fun `jobseeker is NOT routed to AdminShell`() {
        assertNotEquals(Destination.AdminShell, resolveDestination("jobseeker"))
    }
}
