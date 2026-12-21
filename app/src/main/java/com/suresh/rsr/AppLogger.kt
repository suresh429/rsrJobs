package com.suresh.rsr

import android.util.Log

/**
 * Centralised debug logger for RSR Jobs.
 *
 * All output is gated on BuildConfig.DEBUG — zero overhead in release builds.
 *
 * Usage in Logcat (Android Studio filter bar):
 *   tag:RSR         → everything
 *   tag:RSR/NAV     → screen navigation
 *   tag:RSR/SHEET   → bottom-sheet lifecycle
 *   tag:RSR/KB      → keyboard show / hide
 *   tag:RSR/BACK    → back-press handling
 *   tag:RSR/VM      → ViewModel state changes
 *   tag:RSR/FIRE    → Firestore / Auth / Functions calls
 *   tag:RSR/AUTH    → sign-in / sign-out / role resolution
 *   tag:RSR/UPLOAD  → job upload / edit
 *   tag:RSR/APP     → general lifecycle
 */
object AppLogger {

    // ── Log level shortcuts ───────────────────────────────────────────────────

    /** Screen navigation — route changes, pop-back-stack. */
    fun nav(msg: String)                              = d("RSR/NAV",    msg)

    /** Bottom-sheet open / close / swipe-dismiss. */
    fun sheet(msg: String)                            = d("RSR/SHEET",  msg)

    /** Software keyboard visibility changes. */
    fun keyboard(msg: String)                         = d("RSR/KB",     msg)

    /** Back-press handling — which handler fired, what action was taken. */
    fun back(msg: String)                             = d("RSR/BACK",   msg)

    /** ViewModel state: loading start/end, success, failure. */
    fun vm(screen: String, msg: String)               = d("RSR/VM",     "[$screen] $msg")

    /** Firestore reads / writes / Cloud Function calls. */
    fun firebase(msg: String)                         = d("RSR/FIRE",   msg)

    /** Firebase Auth sign-in, sign-out, role read. */
    fun auth(msg: String)                             = d("RSR/AUTH",   msg)

    /** Job upload / edit form events. */
    fun upload(msg: String)                           = d("RSR/UPLOAD", msg)

    /** General lifecycle — activity, composable enter/exit. */
    fun app(msg: String)                              = d("RSR/APP",    msg)

    /** Errors — always logged regardless of build type. */
    fun error(tag: String, msg: String, e: Throwable? = null) =
        Log.e("RSR/ERR/$tag", msg, e)

    /** Warnings — always logged. */
    fun warn(tag: String, msg: String) = Log.w("RSR/$tag", msg)

    // ── Internal ──────────────────────────────────────────────────────────────

    private fun d(tag: String, msg: String) {
        if (BuildConfig.DEBUG) Log.d(tag, msg)
    }
}
