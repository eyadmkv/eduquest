package com.eyadmkv.eduquest.core.localization

import java.util.concurrent.atomic.AtomicBoolean

/**
 * A one-shot signal that the interface direction changed.
 *
 * Applying a locale goes through `AppCompatDelegate.setApplicationLocales`, which recreates the
 * activity: the composition is rebuilt from scratch with the new layout direction, so the screen
 * would reappear mirrored with no motion at all. The screen that comes back asks this flag whether
 * it is arriving after a direction change, and if it is, it plays itself in once instead of being
 * drawn flat. The flag lives in the process, not the activity, because the activity is exactly what
 * the locale change destroys.
 */
object DirectionFlip {

    private val pending = AtomicBoolean(false)

    /** Marks that the next composition follows a direction change. */
    fun request() {
        pending.set(true)
    }

    /** True once, for the composition that follows a direction change. */
    fun consume(): Boolean = pending.getAndSet(false)
}
