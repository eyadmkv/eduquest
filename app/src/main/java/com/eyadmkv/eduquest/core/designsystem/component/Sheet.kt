package com.eyadmkv.eduquest.core.designsystem.component

import android.os.SystemClock
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.core.designsystem.theme.pressScale

/**
 * The app's one sheet.
 *
 * Every temporary task (a chooser, a confirmation, an edit) opens this rather than a dialog or a
 * stock dropdown, so they all share the same shape: a grabber you can see, a scrim you can tap to
 * dismiss, swipe-down and system back to dismiss, the platform's own spring when it settles, and a
 * title that says what the sheet is for.
 *
 * The sheet never dismisses itself by accident: [dismissible] false blocks the scrim, the swipe
 * and back while something is in flight, so a half-finished action cannot leave an invisible sheet
 * behind.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentDismissible by rememberUpdatedState(dismissible)
    // The lambda keeps a stable identity: a new one per recomposition would rebuild the sheet
    // state and reset the sheet mid-gesture.
    val confirmValueChange = remember {
        { target: SheetValue -> currentDismissible || target != SheetValue.Hidden }
    }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = confirmValueChange,
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = 0.40f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                width = 40.dp,
                height = 5.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                content = content,
            )
        }
    }
}

/**
 * One clear action and one quiet way out, pinned at the foot of a sheet.
 *
 * A destructive action is red and gives a long-press haptic when it fires: the one kind of button
 * in the app where a confirmation in the hand is worth more than a colour.
 */
@Composable
fun SheetActionBar(
    primaryLabel: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val container = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val content = if (destructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
    Row(
        modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = {
                if (destructive) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onPrimary()
            },
            enabled = enabled,
            interactionSource = interaction,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = container,
                contentColor = content,
                disabledContainerColor = container.copy(alpha = 0.35f),
                disabledContentColor = content.copy(alpha = 0.8f),
            ),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .pressScale(interaction),
        ) {
            Text(primaryLabel, fontWeight = FontWeight.Bold)
        }
        if (secondaryLabel != null && onSecondary != null) {
            TextButton(onClick = onSecondary, modifier = Modifier.height(52.dp)) {
                Text(
                    secondaryLabel,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * A question with two answers, asked in a sheet rather than a dialog.
 *
 * Used for anything that destroys something: deleting the learning record, removing a pack. The
 * body says what will go and what will stay, and the action is red and haptic.
 */
@Composable
fun EduConfirmSheet(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
) {
    EduSheet(title = title, onDismiss = onDismiss) {
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        SheetActionBar(
            primaryLabel = confirmLabel,
            onPrimary = onConfirm,
            secondaryLabel = cancelLabel,
            onSecondary = onDismiss,
            destructive = destructive,
        )
    }
}

/**
 * Which sheet is open, with a guard against opening the next one with the tap that closed the last.
 *
 * Tapping the scrim dismisses a sheet. Without a guard, that same tap can reach the row underneath
 * and open the sheet it belongs to, so a dismissal looks like a sheet switching to another one.
 * A gate ignores an open request for a moment after a dismissal; the tap that closed is spent.
 */
@Stable
class SheetGate internal constructor(private val state: androidx.compose.runtime.MutableState<Boolean>) {

    var visible: Boolean
        get() = state.value
        set(value) {
            if (value) show() else hide()
        }

    private var closedAt = 0L

    fun show() {
        if (SystemClock.uptimeMillis() - closedAt < REOPEN_GUARD_MS) return
        state.value = true
    }

    fun hide() {
        state.value = false
        closedAt = SystemClock.uptimeMillis()
    }

    companion object {
        /** Long enough to outlast the tap that dismissed, short enough to feel immediate. */
        const val REOPEN_GUARD_MS = 320L
    }
}

@Composable
fun rememberSheetGate(): SheetGate {
    val state = remember { mutableStateOf(false) }
    return remember { SheetGate(state) }
}
