package com.eyadmkv.eduquest.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Subject glyphs.
 *
 * These are drawn with primitives rather than shipped as emoji or as ten image files: they stay
 * crisp at any size, they inherit the subject tint, and they cannot break when an asset is
 * missing. Each subject has a distinct silhouette so the glyph alone identifies it.
 */
/**
 * One key per subject, whatever a pack called it. Kept in one place so the glyph and the tint
 * can never disagree about which subject a row is.
 */
fun canonicalSubjectKey(raw: String): String = when (raw) {
    "mathematics" -> "math"
    "integrated-science", "general-science" -> "science"
    "egyptian-history", "islamic-history", "world-history" -> "history"
    "programming-ai", "computer-science", "programming-and-ai" -> "programming"
    "business-administration" -> "business"
    "philosophy-and-logic", "logic" -> "philosophy"
    "english-language", "first-foreign-language" -> "english"
    "finance" -> "financial-literacy"
    else -> raw
}

@Composable
fun SubjectGlyph(
    subjectId: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    // Packs name subjects in their own words: "mathematics" here, "math" there,
    // "egyptian-history", "integrated-science", "programming-ai". Without this the longest ids
    // fall through to the neutral mark and three rows in one list wear the same glyph, which
    // reads as a missing asset rather than a design.
    val key = canonicalSubjectKey(com.eyadmkv.eduquest.core.designsystem.theme.subjectKey(subjectId))
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)

        when (key) {
            "math" -> {
                // Calculator: rounded body, display line, four keys.
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.06f),
                    size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.88f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.3f, h * 0.28f), Offset(w * 0.7f, h * 0.28f), w * 0.08f, StrokeCap.Round)
                listOf(0.3f, 0.5f, 0.7f).forEach { x ->
                    listOf(0.48f, 0.7f).forEach { y ->
                        drawCircle(tint, radius = w * 0.045f, center = Offset(w * x, h * y))
                    }
                }
            }
            "science" -> {
                // Conical flask with a liquid line.
                val path = Path().apply {
                    moveTo(w * 0.36f, h * 0.1f)
                    lineTo(w * 0.64f, h * 0.1f)
                    lineTo(w * 0.64f, h * 0.34f)
                    lineTo(w * 0.86f, h * 0.84f)
                    lineTo(w * 0.14f, h * 0.84f)
                    lineTo(w * 0.36f, h * 0.34f)
                    close()
                }
                drawPath(path, tint, style = stroke)
                drawLine(tint, Offset(w * 0.3f, h * 0.66f), Offset(w * 0.7f, h * 0.66f), w * 0.07f, StrokeCap.Round)
            }
            "arabic" -> {
                // Open book: two pages meeting at the spine.
                val left = Path().apply {
                    moveTo(w * 0.1f, h * 0.24f)
                    quadraticTo(w * 0.32f, h * 0.16f, w * 0.5f, h * 0.28f)
                    lineTo(w * 0.5f, h * 0.84f)
                    quadraticTo(w * 0.32f, h * 0.72f, w * 0.1f, h * 0.8f)
                    close()
                }
                val right = Path().apply {
                    moveTo(w * 0.9f, h * 0.24f)
                    quadraticTo(w * 0.68f, h * 0.16f, w * 0.5f, h * 0.28f)
                    lineTo(w * 0.5f, h * 0.84f)
                    quadraticTo(w * 0.68f, h * 0.72f, w * 0.9f, h * 0.8f)
                    close()
                }
                drawPath(left, tint, style = stroke)
                drawPath(right, tint, style = stroke)
            }
            "programming" -> {
                // Angle brackets with a slash.
                drawLine(tint, Offset(w * 0.34f, h * 0.3f), Offset(w * 0.14f, h * 0.5f), w * 0.09f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.5f), Offset(w * 0.34f, h * 0.7f), w * 0.09f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.3f), Offset(w * 0.86f, h * 0.5f), w * 0.09f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.86f, h * 0.5f), Offset(w * 0.66f, h * 0.7f), w * 0.09f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.56f, h * 0.24f), Offset(w * 0.44f, h * 0.76f), w * 0.08f, StrokeCap.Round)
            }
            "history" -> {
                // Scroll: body plus curled ends.
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.2f, h * 0.18f),
                    size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.64f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.68f, h * 0.38f), w * 0.07f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.54f), Offset(w * 0.6f, h * 0.54f), w * 0.07f, StrokeCap.Round)
            }
            "geography" -> {
                // Globe with a meridian and an equator.
                drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.34f, h * 0.14f),
                    size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.72f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.16f, h * 0.5f), Offset(w * 0.84f, h * 0.5f), w * 0.07f, StrokeCap.Round)
            }
            "art" -> {
                // Brush: handle plus ferrule and tip.
                drawLine(tint, Offset(w * 0.72f, h * 0.18f), Offset(w * 0.36f, h * 0.58f), w * 0.1f, StrokeCap.Round)
                val tip = Path().apply {
                    moveTo(w * 0.38f, h * 0.54f)
                    lineTo(w * 0.16f, h * 0.86f)
                    lineTo(w * 0.48f, h * 0.66f)
                    close()
                }
                drawPath(tip, tint, style = stroke)
            }
            "music" -> {
                // Eighth note.
                drawCircle(tint, radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.74f), style = stroke)
                drawLine(tint, Offset(w * 0.46f, h * 0.7f), Offset(w * 0.46f, h * 0.16f), w * 0.09f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.46f, h * 0.18f), Offset(w * 0.76f, h * 0.3f), w * 0.09f, StrokeCap.Round)
            }
            "business" -> {
                // Briefcase: handle and body.
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.34f),
                    size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.46f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.38f, h * 0.34f), Offset(w * 0.38f, h * 0.22f), w * 0.07f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.34f), Offset(w * 0.62f, h * 0.22f), w * 0.07f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.62f, h * 0.22f), w * 0.07f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.14f, h * 0.56f), Offset(w * 0.86f, h * 0.56f), w * 0.05f, StrokeCap.Round)
            }
            "financial-literacy" -> {
                // Coin with a rising line through it.
                drawCircle(tint, radius = w * 0.32f, center = Offset(w * 0.46f, h * 0.56f), style = stroke)
                drawLine(tint, Offset(w * 0.3f, h * 0.62f), Offset(w * 0.62f, h * 0.5f), w * 0.06f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.56f, h * 0.28f), Offset(w * 0.84f, h * 0.2f), w * 0.06f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.84f, h * 0.2f), Offset(w * 0.8f, h * 0.34f), w * 0.06f, StrokeCap.Round)
            }
            "psychology" -> {
                // Head profile with a thought spiral.
                drawCircle(tint, radius = w * 0.28f, center = Offset(w * 0.44f, h * 0.42f), style = stroke)
                drawLine(tint, Offset(w * 0.3f, h * 0.62f), Offset(w * 0.3f, h * 0.82f), w * 0.07f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.3f, h * 0.82f), Offset(w * 0.58f, h * 0.82f), w * 0.07f, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.05f, center = Offset(w * 0.44f, h * 0.42f))
                drawLine(tint, Offset(w * 0.62f, h * 0.3f), Offset(w * 0.76f, h * 0.3f), w * 0.05f, StrokeCap.Round)
            }
            "chemistry" -> {
                // Conical flask with a liquid line.
                drawLine(tint, Offset(w * 0.38f, h * 0.14f), Offset(w * 0.38f, h * 0.4f), w * 0.08f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.14f), Offset(w * 0.62f, h * 0.4f), w * 0.08f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.38f, h * 0.4f), Offset(w * 0.2f, h * 0.82f), w * 0.08f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.4f), Offset(w * 0.8f, h * 0.82f), w * 0.08f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.2f, h * 0.82f), Offset(w * 0.8f, h * 0.82f), w * 0.08f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.33f, h * 0.6f), Offset(w * 0.67f, h * 0.6f), w * 0.06f, StrokeCap.Round)
            }
            "physics" -> {
                // Nucleus with two orbits.
                drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f))
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.1f, h * 0.3f),
                    size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.4f),
                    style = stroke,
                )
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.3f, h * 0.1f),
                    size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.8f),
                    style = stroke,
                )
            }
            "physical-education", "pe" -> {
                // Ball with two seams.
                drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawLine(tint, Offset(w * 0.5f, h * 0.14f), Offset(w * 0.5f, h * 0.36f), w * 0.06f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.64f), Offset(w * 0.5f, h * 0.86f), w * 0.06f, StrokeCap.Round)
            }
            "english" -> {
                // Speech bubble with two text lines: a language you speak, not a book you read.
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.12f, h * 0.16f),
                    size = androidx.compose.ui.geometry.Size(w * 0.76f, h * 0.5f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f),
                    style = stroke,
                )
                // An empty bubble with its tail: at 24dp two lines inside read as an open book,
                // which is the mark the language subjects must not share.
                drawLine(tint, Offset(w * 0.34f, h * 0.66f), Offset(w * 0.24f, h * 0.86f), w * 0.09f, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.38f, h * 0.41f))
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.54f, h * 0.41f))
                drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.7f, h * 0.41f))
            }
            "philosophy" -> {
                // A question mark held in a circle.
                drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawArc(
                    color = tint,
                    startAngle = 200f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(w * 0.36f, h * 0.26f),
                    size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.26f),
                    style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
                )
                drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.58f), w * 0.07f, StrokeCap.Round)
                drawCircle(tint, radius = w * 0.045f, center = Offset(w * 0.5f, h * 0.69f))
            }
            else -> {
                // Neutral: a stacked card mark.
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.24f),
                    size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.56f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.1f),
                    style = stroke,
                )
                drawLine(tint, Offset(w * 0.3f, h * 0.44f), Offset(w * 0.7f, h * 0.44f), w * 0.07f, StrokeCap.Round)
            }
        }
    }
}

/**
 * Mascot presentation slot.
 *
 * docs/mascots/mascots.json defines ten mascot identities, but no production image files are
 * committed, so this renders a monogram tile in the subject tint and never a broken image. When
 * the real art lands, only this composable changes.
 */
@Composable
fun MascotSlot(
    subjectId: String,
    label: String,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Box(
        modifier
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(container),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        SubjectGlyph(
            subjectId = subjectId,
            tint = tint,
            modifier = Modifier.fillMaxSize(0.55f),
        )
    }
}
