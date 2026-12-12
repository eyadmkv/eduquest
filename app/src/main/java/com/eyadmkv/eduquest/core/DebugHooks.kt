package com.eyadmkv.eduquest.core

import com.eyadmkv.eduquest.BuildConfig
import kotlinx.coroutines.delay

/**
 * Debug-only switches that let a build prove its loading and failure branches are wired to the
 * real screens. Every read is gated on [BuildConfig.DEBUG], which is a compile-time constant
 * false in release, so R8 removes the branches and nothing here can reach a shipped build.
 */
object DebugHooks {
    @Volatile var loadDelayMs: Long = 0L
    @Volatile var failLoads: Boolean = false

    /** Called at the top of each screen load. No-op outside debug builds. */
    suspend fun beforeLoad() {
        if (!BuildConfig.DEBUG) return
        if (loadDelayMs > 0) delay(loadDelayMs)
        if (failLoads) error("Injected load failure (debug only)")
    }

    fun reset() {
        loadDelayMs = 0L
        failLoads = false
    }
}
