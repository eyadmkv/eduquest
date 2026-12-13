package com.eyadmkv.eduquest.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 4dp base grid. Screens compose from these steps so rhythm is consistent across features. */
object Space {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
    val huge: Dp = 40.dp

    /** Standard horizontal page inset. Wider on tablets via [pageInset]. */
    val screenInset: Dp = 20.dp
    fun pageInset(expanded: Boolean): Dp = if (expanded) 32.dp else screenInset

    /** Minimum touch target required by the accessibility review. */
    val touchTarget: Dp = 48.dp
}

object Radius {
    val tab: Dp = 6.dp
    val card: Dp = 18.dp
    val cardLarge: Dp = 24.dp
    val button: Dp = 14.dp
    val pill: Dp = 999.dp
}

val EduQuestShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(Radius.button),
    large = RoundedCornerShape(Radius.card),
    extraLarge = RoundedCornerShape(Radius.cardLarge),
)

/**
 * Motion tokens. Durations are short on purpose: this is a study app, and animation should
 * confirm a change, not stage a show. [Motion.enabled] is switched off when the system
 * animator scale is zero, which is how Android exposes "remove animations".
 */
object Motion {
    const val Short = 140
    const val Medium = 240
    const val Long = 380

    val Standard: Easing = FastOutSlowInEasing
    val Enter: Easing = LinearOutSlowInEasing
    val Emphasis: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Page-to-page: small horizontal push, no shared-element theatre. */
    const val ScreenSlide = 24

    /**
     * Springs, for anything that can be interrupted.
     *
     * Position and scale run on springs because a spring keeps its velocity: pressing back
     * mid-push, or catching a sheet while it settles, carries on from where the finger left it
     * instead of restarting. Opacity stays on the eased durations above, because a spring on
     * alpha alone reads as a flicker.
     */
    val SlideSpring: FiniteAnimationSpec<IntOffset> = spring(
        dampingRatio = 0.9f,
        stiffness = 450f,
        visibilityThreshold = IntOffset.VisibilityThreshold,
    )

    /** A whole screen changing size. */
    val ScaleSpring: FiniteAnimationSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 420f)

    /** Something reacting to a finger: snappy, with a touch of bounce on release. */
    val PressSpring: FiniteAnimationSpec<Float> = spring(dampingRatio = 0.55f, stiffness = 900f)

    /** The same springs, collapsed to a cut when the system asks for no motion. */
    fun slide(motionEnabled: Boolean): FiniteAnimationSpec<IntOffset> =
        if (motionEnabled) SlideSpring else snap()

    fun scale(motionEnabled: Boolean): FiniteAnimationSpec<Float> =
        if (motionEnabled) ScaleSpring else snap()

    /** Where a pressed control settles. Small on purpose: a control that shrinks away is a toy. */
    const val PressedScale = 0.97f
}

/**
 * Navigation motion, in one place so every destination agrees.
 *
 * Values are the Material 3 motion tokens rather than numbers chosen by eye: the shared-axis
 * push runs on medium2 with emphasized easing, and the fade-through that separates sibling tabs
 * uses the M3 short pair (90 ms out, 210 ms in, the incoming screen delayed by the outgoing
 * one's duration). [scaled] collapses everything to zero when the system asks for no motion.
 */
object NavMotion {
    /** M3 medium2. */
    const val SharedAxisMs = 300

    /** M3 short4 and short2: the fade-through pair. */
    const val FadeThroughOutMs = 90
    const val FadeThroughInMs = 210

    /** How far the outgoing screen travels, as a fraction of its width (M3 shared axis X). */
    const val OutgoingTravel = 1f / 3f

    /** Fade-through also scales the incoming screen in slightly. */
    const val IncomingScale = 0.92f

    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun scaled(ms: Int, motionEnabled: Boolean): Int = if (motionEnabled) ms else 0
}

object Elevation {
    val card: Dp = 0.dp
    val raised: Dp = 2.dp
    val sticky: Dp = 3.dp
    val sheet: Dp = 6.dp
}
