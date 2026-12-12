package com.eyadmkv.eduquest.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * EDUQUEST palette: "ink and marigold", taken from the committed app icon
 * (appicon/eduquest-icon.svg): deep navy ink, a gold star, and a warm cream page.
 *
 * Navy carries authority and focus, gold carries the reward without turning the interface
 * into a casino, and surfaces use the icon's cream rather than pure white so long reading
 * sessions feel calmer than a stark dashboard.
 */

// ---- Ink (primary) ----
private val Ink10 = Color(0xFF0A1440)
private val Ink20 = Color(0xFF101F52)
private val Ink30 = Color(0xFF172B66)
private val Ink40 = Color(0xFF22377F)
private val Ink80 = Color(0xFFB3C0F5)
private val Ink90 = Color(0xFFDEE4FF)

// ---- Marigold (secondary) ----
private val Marigold10 = Color(0xFF2A1B00)
private val Marigold20 = Color(0xFF402A00)
private val Marigold40 = Color(0xFF8A5A00)
private val Marigold80 = Color(0xFFF7C763)
private val Marigold90 = Color(0xFFFFE9B5)

// ---- Teal (tertiary) ----
private val Teal10 = Color(0xFF001945)
private val Teal20 = Color(0xFF102A5C)
private val Teal40 = Color(0xFF2E55A0)
private val Teal80 = Color(0xFFAEC6FF)
private val Teal90 = Color(0xFFD9E4FF)

// ---- Paper neutrals ----
private val Paper0 = Color(0xFFFFFFFF)
private val Paper50 = Color(0xFFFBFAF6)
private val Paper100 = Color(0xFFF6F4EE)
private val Paper200 = Color(0xFFEFECE3)
private val Paper300 = Color(0xFFE6E2D8)
private val Paper400 = Color(0xFFD9D5C9)
private val Paper600 = Color(0xFF7C7A70)
private val Paper700 = Color(0xFF4C4A42)
private val Paper900 = Color(0xFF1B1A17)

private val Night0 = Color(0xFF11121A)
private val Night50 = Color(0xFF14151D)
private val Night100 = Color(0xFF191A23)
private val Night200 = Color(0xFF1D1E28)
private val Night300 = Color(0xFF24252F)
private val Night400 = Color(0xFF2B2C37)
private val Night600 = Color(0xFF918F86)
private val Night700 = Color(0xFFC9C6BC)
private val Night900 = Color(0xFFE8E6E1)

private val Error40 = Color(0xFFB3261E)
private val Error80 = Color(0xFFF2B8B5)
private val Error90 = Color(0xFFF9DEDC)
private val Error10 = Color(0xFF410E0B)
private val Error20 = Color(0xFF601410)

/**
 * Semantic roles Material 3 does not model but learning feedback needs.
 * Correctness is never communicated by colour alone; these are always paired with an
 * icon and a word.
 */
@Immutable
data class EduQuestExtraColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val paper: Color,
    val hairline: Color,
    val ink: Color,
)

val LightExtraColors = EduQuestExtraColors(
    success = Color(0xFF1F6B45),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFCDEEDC),
    onSuccessContainer = Color(0xFF06301C),
    warning = Color(0xFF8A5300),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFE7C2),
    onWarningContainer = Color(0xFF2C1700),
    paper = Paper50,
    hairline = Color(0xFFE3DFD3),
    ink = Paper900,
)

val DarkExtraColors = EduQuestExtraColors(
    success = Color(0xFF8CD9AE),
    onSuccess = Color(0xFF00391F),
    successContainer = Color(0xFF1B4D33),
    onSuccessContainer = Color(0xFFC9EED8),
    warning = Color(0xFFFFC97A),
    onWarning = Color(0xFF472A00),
    warningContainer = Color(0xFF5E3B00),
    onWarningContainer = Color(0xFFFFE2C0),
    paper = Night50,
    hairline = Color(0xFF2F303B),
    ink = Night900,
)

val EduQuestLightScheme: ColorScheme = lightColorScheme(
    primary = Ink40,
    onPrimary = Color.White,
    primaryContainer = Ink90,
    onPrimaryContainer = Ink10,
    inversePrimary = Ink80,
    secondary = Marigold40,
    onSecondary = Color.White,
    secondaryContainer = Marigold90,
    onSecondaryContainer = Marigold10,
    tertiary = Teal40,
    onTertiary = Color.White,
    tertiaryContainer = Teal90,
    onTertiaryContainer = Teal10,
    error = Error40,
    onError = Color.White,
    errorContainer = Error90,
    onErrorContainer = Error10,
    background = Paper50,
    onBackground = Paper900,
    surface = Paper0,
    onSurface = Paper900,
    surfaceVariant = Paper200,
    onSurfaceVariant = Paper700,
    surfaceTint = Ink40,
    inverseSurface = Paper900,
    inverseOnSurface = Paper50,
    outline = Paper600,
    outlineVariant = Paper400,
    scrim = Color.Black,
    surfaceBright = Paper0,
    surfaceDim = Paper300,
    surfaceContainerLowest = Paper0,
    surfaceContainerLow = Paper100,
    surfaceContainer = Paper100,
    surfaceContainerHigh = Paper200,
    surfaceContainerHighest = Paper300,
)

val EduQuestDarkScheme: ColorScheme = darkColorScheme(
    primary = Ink80,
    onPrimary = Ink20,
    primaryContainer = Ink30,
    onPrimaryContainer = Ink90,
    inversePrimary = Ink40,
    secondary = Marigold80,
    onSecondary = Marigold20,
    secondaryContainer = Color(0xFF5C3D00),
    onSecondaryContainer = Marigold90,
    tertiary = Teal80,
    onTertiary = Teal20,
    tertiaryContainer = Color(0xFF24447F),
    onTertiaryContainer = Teal90,
    error = Error80,
    onError = Error20,
    errorContainer = Error20,
    onErrorContainer = Error90,
    background = Night0,
    onBackground = Night900,
    surface = Night50,
    onSurface = Night900,
    surfaceVariant = Night300,
    onSurfaceVariant = Night700,
    surfaceTint = Ink80,
    inverseSurface = Night900,
    inverseOnSurface = Night0,
    outline = Night600,
    outlineVariant = Color(0xFF46464F),
    scrim = Color.Black,
    surfaceBright = Night300,
    surfaceDim = Night0,
    surfaceContainerLowest = Night0,
    surfaceContainerLow = Night100,
    surfaceContainer = Night200,
    surfaceContainerHigh = Night300,
    surfaceContainerHighest = Night400,
)

/**
 * Per-subject accent tints for subject tabs, unit headers and mascot backdrops.
 * Each container/on-container pair keeps at least 4.5:1 contrast.
 */
@Immutable
data class SubjectTint(val container: Color, val onContainer: Color, val accent: Color)

/** The subject a stored id belongs to: strip the pack namespace, then any dotted suffix. */
fun subjectKey(subjectId: String): String =
    subjectId.substringAfterLast(':').substringBefore('.').lowercase()

object SubjectTints {
    val math = SubjectTint(Color(0xFFDEE4FF), Color(0xFF0A1440), Color(0xFF22377F))
    val science = SubjectTint(Color(0xFFCDEFE7), Color(0xFF04322B), Color(0xFF0F6E63))
    val english = SubjectTint(Color(0xFFF6E0EC), Color(0xFF3D1130), Color(0xFF9B2E74))
    val arabic = SubjectTint(Color(0xFFFFE2D2), Color(0xFF3F1600), Color(0xFFA8430A))
    val business = SubjectTint(Color(0xFFE7E3D6), Color(0xFF2A2418), Color(0xFF6B5A2E))
    val finance = SubjectTint(Color(0xFFDCEFE2), Color(0xFF0A2A18), Color(0xFF1F6B45))
    val psychology = SubjectTint(Color(0xFFF6DEEA), Color(0xFF3A0F28), Color(0xFF8E2E63))
    val chemistry = SubjectTint(Color(0xFFD6F0EA), Color(0xFF00201C), Color(0xFF14695C))
    val physics = SubjectTint(Color(0xFFE3DDFB), Color(0xFF1B0F3D), Color(0xFF4B3393))
    val programming = SubjectTint(Color(0xFFD9E9FF), Color(0xFF001B3D), Color(0xFF1D5FA8))
    val history = SubjectTint(Color(0xFFF1E4D0), Color(0xFF322311), Color(0xFF7A5A2E))
    val geography = SubjectTint(Color(0xFFDDEEDA), Color(0xFF0C2A10), Color(0xFF2C6B36))
    val art = SubjectTint(Color(0xFFFBE0E0), Color(0xFF3D0A0A), Color(0xFFA32B2B))
    val music = SubjectTint(Color(0xFFE8E2F8), Color(0xFF241436), Color(0xFF5B3F94))
    val physicalEducation = SubjectTint(Color(0xFFE3EEDC), Color(0xFF152A0C), Color(0xFF3F6B22))
    val neutral = SubjectTint(Color(0xFFEFECE3), Color(0xFF2B2A24), Color(0xFF5E5C50))

    val philosophy = SubjectTint(Color(0xFFE9E2F4), Color(0xFF241633), Color(0xFF5C3F86))

    fun forSubject(subjectId: String): SubjectTint = when (
        com.eyadmkv.eduquest.ui.component.canonicalSubjectKey(subjectKey(subjectId))
    ) {
        "math", "mathematics" -> math
        "science" -> science
        "chemistry" -> chemistry
        "business", "business-administration" -> business
        "financial-literacy", "finance" -> finance
        "psychology" -> psychology
        "philosophy" -> philosophy
        "physics" -> physics
        "english" -> english
        "arabic" -> arabic
        "programming" -> programming
        "history" -> history
        "geography" -> geography
        "art" -> art
        "music" -> music
        "physical-education", "pe" -> physicalEducation
        else -> neutral
    }
}
