package com.eyadmkv.eduquest.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp

/**
 * EDUQUEST's own icon set.
 *
 * The app previously pulled in `material-icons-extended`, which is roughly thirty thousand
 * classes for the twenty glyphs this product actually uses. That inflated the APK by tens of
 * megabytes and pushed R8 past what a modest machine can do in a build. These are drawn here
 * instead: stroke-based, 24dp grid, 1.8 stroke, round caps, so they share the geometry of the
 * subject glyphs and the launcher mark rather than looking borrowed.
 */
@androidx.compose.runtime.Composable
fun DirectionalIcon(
    icon: ImageVector,
    contentDescription: String?,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    tint: Color = androidx.compose.material3.LocalContentColor.current,
) {
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    androidx.compose.material3.Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = if (rtl) modifier.scale(scaleX = -1f, scaleY = 1f) else modifier,
    )
}

object AppIcons {

    private fun strokeIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        ).build()

    private fun filledIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(
            fill = SolidColor(Color.Black),
            pathBuilder = block,
        ).build()

    /** Open book: the Learn destination and subject rows. */
    val Book: ImageVector = strokeIcon("Book") {
        moveTo(3.5f, 6.2f)
        curveTo(6.5f, 4.8f, 9.5f, 5.2f, 12f, 6.8f)
        curveTo(14.5f, 5.2f, 17.5f, 4.8f, 20.5f, 6.2f)
        lineTo(20.5f, 18.2f)
        curveTo(17.5f, 16.8f, 14.5f, 17.2f, 12f, 18.8f)
        curveTo(9.5f, 17.2f, 6.5f, 16.8f, 3.5f, 18.2f)
        close()
        moveTo(12f, 6.8f)
        lineTo(12f, 18.8f)
    }

    /** Rising bars: the Progress destination. */
    val Insights: ImageVector = strokeIcon("Insights") {
        moveTo(4f, 20f)
        lineTo(20f, 20f)
        moveTo(6.5f, 16.5f)
        lineTo(6.5f, 12.5f)
        moveTo(12f, 16.5f)
        lineTo(12f, 8.5f)
        moveTo(17.5f, 16.5f)
        lineTo(17.5f, 10.5f)
    }

    /** Trophy: the Quests destination. */
    /**
     * A calendar page with a check: a run of consecutive days.
     *
     * A streak is days, not analytics, so it does not borrow the Progress bars. At 16dp a flame
     * silhouette reads as a droplet, which is why this is a calendar with its two rings.
     */
    val Calendar: ImageVector = strokeIcon("Calendar") {
        moveTo(4.5f, 6.5f)
        lineTo(19.5f, 6.5f)
        lineTo(19.5f, 20f)
        lineTo(4.5f, 20f)
        close()
        moveTo(4.5f, 10.5f)
        lineTo(19.5f, 10.5f)
        moveTo(8.5f, 3.8f)
        lineTo(8.5f, 7.6f)
        moveTo(15.5f, 3.8f)
        lineTo(15.5f, 7.6f)
        moveTo(8.2f, 14.6f)
        lineTo(10.6f, 17f)
        lineTo(15.6f, 12f)
    }

    val Trophy: ImageVector = strokeIcon("Trophy") {
        moveTo(7f, 4f)
        lineTo(17f, 4f)
        lineTo(17f, 9f)
        curveTo(17f, 12f, 14.8f, 14f, 12f, 14f)
        curveTo(9.2f, 14f, 7f, 12f, 7f, 9f)
        close()
        moveTo(7f, 5.5f)
        lineTo(4.5f, 5.5f)
        curveTo(4.5f, 9f, 5.8f, 10.5f, 7.6f, 10.8f)
        moveTo(17f, 5.5f)
        lineTo(19.5f, 5.5f)
        curveTo(19.5f, 9f, 18.2f, 10.5f, 16.4f, 10.8f)
        moveTo(12f, 14f)
        lineTo(12f, 17.5f)
        moveTo(8.5f, 20f)
        lineTo(15.5f, 20f)
    }

    /** Shield with a tick: privacy and the safety copy. */
    val Lock: ImageVector = strokeIcon("Lock") {
        moveTo(6.5f, 10.5f)
        lineTo(17.5f, 10.5f)
        lineTo(17.5f, 19.5f)
        lineTo(6.5f, 19.5f)
        close()
        moveTo(9f, 10.5f)
        lineTo(9f, 7.8f)
        curveTo(9f, 6.1f, 10.3f, 4.8f, 12f, 4.8f)
        curveTo(13.7f, 4.8f, 15f, 6.1f, 15f, 7.8f)
        lineTo(15f, 10.5f)
        moveTo(12f, 14f)
        lineTo(12f, 16.2f)
    }

    /** Circle with a slash: no ads, no tracking. */
    val Block: ImageVector = strokeIcon("Block") {
        moveTo(12f, 4.2f)
        curveTo(16.3f, 4.2f, 19.8f, 7.7f, 19.8f, 12f)
        curveTo(19.8f, 16.3f, 16.3f, 19.8f, 12f, 19.8f)
        curveTo(7.7f, 19.8f, 4.2f, 16.3f, 4.2f, 12f)
        curveTo(4.2f, 7.7f, 7.7f, 4.2f, 12f, 4.2f)
        close()
        moveTo(6.6f, 6.6f)
        lineTo(17.4f, 17.4f)
    }

    /** Cloud with a slash: works offline. */
    val CloudOff: ImageVector = strokeIcon("CloudOff") {
        moveTo(7.5f, 17.5f)
        curveTo(5.3f, 17.5f, 3.6f, 15.8f, 3.6f, 13.6f)
        curveTo(3.6f, 11.6f, 5f, 10f, 6.9f, 9.8f)
        curveTo(7.2f, 7.2f, 9.4f, 5.2f, 12f, 5.2f)
        curveTo(13.6f, 5.2f, 15f, 5.9f, 15.9f, 7f)
        moveTo(16.6f, 10.2f)
        curveTo(18.6f, 10.6f, 20.2f, 12.3f, 20.2f, 14.3f)
        curveTo(20.2f, 15.9f, 19.3f, 17.1f, 18.1f, 17.5f)
        moveTo(4.5f, 4.5f)
        lineTo(19.5f, 19.5f)
    }

    /** Tick inside a circle: a correct answer. */
    val CheckCircle: ImageVector = strokeIcon("CheckCircle") {
        moveTo(12f, 4.2f)
        curveTo(16.3f, 4.2f, 19.8f, 7.7f, 19.8f, 12f)
        curveTo(19.8f, 16.3f, 16.3f, 19.8f, 12f, 19.8f)
        curveTo(7.7f, 19.8f, 4.2f, 16.3f, 4.2f, 12f)
        curveTo(4.2f, 7.7f, 7.7f, 4.2f, 12f, 4.2f)
        close()
        moveTo(8.4f, 12.2f)
        lineTo(11f, 14.8f)
        lineTo(15.8f, 9.4f)
    }

    /** Cross inside a circle: an incorrect answer. */
    val Cancel: ImageVector = strokeIcon("Cancel") {
        moveTo(12f, 4.2f)
        curveTo(16.3f, 4.2f, 19.8f, 7.7f, 19.8f, 12f)
        curveTo(19.8f, 16.3f, 16.3f, 19.8f, 12f, 19.8f)
        curveTo(7.7f, 19.8f, 4.2f, 16.3f, 4.2f, 12f)
        curveTo(4.2f, 7.7f, 7.7f, 4.2f, 12f, 4.2f)
        close()
        moveTo(9f, 9f)
        lineTo(15f, 15f)
        moveTo(15f, 9f)
        lineTo(9f, 15f)
    }

    /** Warning triangle: destructive actions and errors. */
    val Warning: ImageVector = strokeIcon("Warning") {
        moveTo(12f, 4.6f)
        lineTo(20.4f, 19f)
        lineTo(3.6f, 19f)
        close()
        moveTo(12f, 9.6f)
        lineTo(12f, 13.6f)
        moveTo(12f, 16.2f)
        lineTo(12f, 16.4f)
    }

    /** Lightbulb: the explanation block. */
    val Lightbulb: ImageVector = strokeIcon("Lightbulb") {
        moveTo(12f, 3.8f)
        curveTo(15f, 3.8f, 17.4f, 6.2f, 17.4f, 9.2f)
        curveTo(17.4f, 11.2f, 16.2f, 12.6f, 15.2f, 13.6f)
        lineTo(15.2f, 15.6f)
        lineTo(8.8f, 15.6f)
        lineTo(8.8f, 13.6f)
        curveTo(7.8f, 12.6f, 6.6f, 11.2f, 6.6f, 9.2f)
        curveTo(6.6f, 6.2f, 9f, 3.8f, 12f, 3.8f)
        close()
        moveTo(9.4f, 18.2f)
        lineTo(14.6f, 18.2f)
        moveTo(10.2f, 20.4f)
        lineTo(13.8f, 20.4f)
    }

    /** Archive box: content packs and empty states. */
    val Inventory: ImageVector = strokeIcon("Inventory") {
        moveTo(3.8f, 6.6f)
        lineTo(20.2f, 6.6f)
        lineTo(20.2f, 10f)
        lineTo(3.8f, 10f)
        close()
        moveTo(5.2f, 10f)
        lineTo(5.2f, 19.4f)
        lineTo(18.8f, 19.4f)
        lineTo(18.8f, 10f)
        moveTo(9.6f, 13.6f)
        lineTo(14.4f, 13.6f)
    }

    /** Filled check mark for selected states. */
    val Check: ImageVector = strokeIcon("Check") {
        moveTo(4.8f, 12.6f)
        lineTo(9.6f, 17.4f)
        lineTo(19.2f, 6.6f)
    }

    /** Arrow pointing forward; mirrored automatically in right-to-left layouts. */
    val ArrowForward: ImageVector = strokeIcon("ArrowForward") {
        moveTo(4.5f, 12f)
        lineTo(19f, 12f)
        moveTo(13f, 6f)
        lineTo(19f, 12f)
        lineTo(13f, 18f)
    }

    /** Arrow pointing back; mirrored automatically in right-to-left layouts. */
    val ArrowBack: ImageVector = strokeIcon("ArrowBack") {
        moveTo(19.5f, 12f)
        lineTo(5f, 12f)
        moveTo(11f, 6f)
        lineTo(5f, 12f)
        lineTo(11f, 18f)
    }

    /** Chevron used on rows that open something. */
    val ChevronEnd: ImageVector = strokeIcon("ChevronEnd") {
        moveTo(9.5f, 5.5f)
        lineTo(16f, 12f)
        lineTo(9.5f, 18.5f)
    }

    /** Information dot used for meta lines. */
    val Info: ImageVector = strokeIcon("Info") {
        moveTo(12f, 4.4f)
        curveTo(16.2f, 4.4f, 19.6f, 7.8f, 19.6f, 12f)
        curveTo(19.6f, 16.2f, 16.2f, 19.6f, 12f, 19.6f)
        curveTo(7.8f, 19.6f, 4.4f, 16.2f, 4.4f, 12f)
        curveTo(4.4f, 7.8f, 7.8f, 4.4f, 12f, 4.4f)
        close()
        moveTo(12f, 11f)
        lineTo(12f, 16.4f)
        moveTo(12f, 8.2f)
        lineTo(12f, 8.4f)
    }

    /** Refresh arrows for the review suggestion. */
    val Refresh: ImageVector = strokeIcon("Refresh") {
        moveTo(19f, 12f)
        curveTo(19f, 15.9f, 15.9f, 19f, 12f, 19f)
        curveTo(8.1f, 19f, 5f, 15.9f, 5f, 12f)
        curveTo(5f, 8.1f, 8.1f, 5f, 12f, 5f)
        curveTo(14.2f, 5f, 16.2f, 6f, 17.5f, 7.5f)
        moveTo(17.6f, 3.8f)
        lineTo(17.6f, 7.6f)
        lineTo(13.8f, 7.6f)
    }

    /** Trash for the reset action. */
    val Delete: ImageVector = strokeIcon("Delete") {
        moveTo(4.8f, 7.2f)
        lineTo(19.2f, 7.2f)
        moveTo(9.4f, 7.2f)
        lineTo(9.4f, 4.8f)
        lineTo(14.6f, 4.8f)
        lineTo(14.6f, 7.2f)
        moveTo(6.4f, 7.2f)
        lineTo(7.4f, 19.4f)
        lineTo(16.6f, 19.4f)
        lineTo(17.6f, 7.2f)
        moveTo(10.4f, 11f)
        lineTo(10.4f, 16f)
        moveTo(13.6f, 11f)
        lineTo(13.6f, 16f)
    }

    /** House for the Home destination. */
    val Home: ImageVector = strokeIcon("Home") {
        moveTo(4.2f, 11.2f)
        lineTo(12f, 4.4f)
        lineTo(19.8f, 11.2f)
        moveTo(6.4f, 9.6f)
        lineTo(6.4f, 19.4f)
        lineTo(17.6f, 19.4f)
        lineTo(17.6f, 9.6f)
        moveTo(10.2f, 19.4f)
        lineTo(10.2f, 14.2f)
        lineTo(13.8f, 14.2f)
        lineTo(13.8f, 19.4f)
    }

    /** Gear for Settings. */
    val Settings: ImageVector = strokeIcon("Settings") {
        moveTo(12f, 9.2f)
        curveTo(13.5f, 9.2f, 14.8f, 10.5f, 14.8f, 12f)
        curveTo(14.8f, 13.5f, 13.5f, 14.8f, 12f, 14.8f)
        curveTo(10.5f, 14.8f, 9.2f, 13.5f, 9.2f, 12f)
        curveTo(9.2f, 10.5f, 10.5f, 9.2f, 12f, 9.2f)
        close()
        moveTo(12f, 3.6f)
        lineTo(13.1f, 5.4f)
        lineTo(15.2f, 5.1f)
        lineTo(15.9f, 7.1f)
        lineTo(17.8f, 8f)
        lineTo(17.3f, 10.1f)
        lineTo(18.6f, 11.8f)
        lineTo(17.3f, 13.5f)
        lineTo(17.8f, 15.6f)
        lineTo(15.9f, 16.5f)
        lineTo(15.2f, 18.5f)
        lineTo(13.1f, 18.2f)
        lineTo(12f, 20f)
        lineTo(10.9f, 18.2f)
        lineTo(8.8f, 18.5f)
        lineTo(8.1f, 16.5f)
        lineTo(6.2f, 15.6f)
        lineTo(6.7f, 13.5f)
        lineTo(5.4f, 11.8f)
        lineTo(6.7f, 10.1f)
        lineTo(6.2f, 8f)
        lineTo(8.1f, 7.1f)
        lineTo(8.8f, 5.1f)
        lineTo(10.9f, 5.4f)
        close()
    }

    /** Small filled dot used in bullets and legends. */
    val Dot: ImageVector = filledIcon("Dot") {
        moveTo(12f, 9.6f)
        curveTo(13.3f, 9.6f, 14.4f, 10.7f, 14.4f, 12f)
        curveTo(14.4f, 13.3f, 13.3f, 14.4f, 12f, 14.4f)
        curveTo(10.7f, 14.4f, 9.6f, 13.3f, 9.6f, 12f)
        curveTo(9.6f, 10.7f, 10.7f, 9.6f, 12f, 9.6f)
        close()
    }
}
