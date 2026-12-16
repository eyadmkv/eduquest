package com.eyadmkv.eduquest.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import com.eyadmkv.eduquest.ui.component.AppIcons
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EmptyState
import com.eyadmkv.eduquest.core.designsystem.component.Hairline
import com.eyadmkv.eduquest.core.designsystem.component.ListSkeleton
import com.eyadmkv.eduquest.core.designsystem.component.LoadingState
import com.eyadmkv.eduquest.core.designsystem.component.MetaLabel
import com.eyadmkv.eduquest.core.designsystem.component.ScreenHeader
import com.eyadmkv.eduquest.core.designsystem.component.SectionHeader
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.domain.model.ContentPack
import com.eyadmkv.eduquest.domain.model.PackHeading
import com.eyadmkv.eduquest.domain.model.PackHeadings
import com.eyadmkv.eduquest.domain.model.ReviewStatus

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenPacks: () -> Unit,
    onOpenAbout: () -> Unit,
    onPreferencesChanged: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // A gate, not a bare flag: the tap that dismisses a sheet cannot also open the next one.
    val stageGate = com.eyadmkv.eduquest.core.designsystem.component.rememberSheetGate()
    val resetGate = com.eyadmkv.eduquest.core.designsystem.component.rememberSheetGate()
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    val resetDoneMessage = stringResource(R.string.settings_reset_done)
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    if (state.hasError) {
        com.eyadmkv.eduquest.core.designsystem.component.ErrorState(
            title = stringResource(R.string.error_load_title),
            body = stringResource(R.string.error_load_body),
            retryLabel = stringResource(R.string.common_retry),
            onRetry = viewModel::retry,
        )
        return
    }
    if (state.isLoading) {
        ListSkeleton(
            heights = listOf(72.dp, 72.dp, 72.dp, 72.dp),
            modifier = Modifier.fillMaxSize().padding(top = Space.lg),
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Space.screenInset,
            end = Space.screenInset,
            top = Space.md,
            bottom = Space.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(Space.md),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    // An arrow, not a chevron: the owner's correction to the drawn direction.
                    Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            }
            ScreenHeader(title = stringResource(R.string.settings_title))
        }

        // Language stays on the page as rows. The chosen one is marked with the tick and a quiet
        // tint, never a filled slab: the row is a choice, not a banner.
        item { SettingsSectionHeader(stringResource(R.string.settings_language), AppIcons.Book) }
        item {
            SettingsCard {
                AppLanguage.ALL.forEachIndexed { index, language ->
                    if (index > 0) Hairline()
                    SettingsRow(
                        icon = AppIcons.Book,
                        title = stringResource(language.labelResId),
                        supporting = stringResource(language.descriptionResId),
                        selected = state.language == language,
                        tick = state.language == language,
                        onClick = {
                            viewModel.setLanguage(language)
                            onPreferencesChanged()
                        },
                    )
                }
            }
        }

        item { SettingsSectionHeader(stringResource(R.string.settings_learning), AppIcons.Insights) }
        item {
            SettingsCard {
                // Stage and grade are one choice with two parts, so they open one sheet.
                SettingsRow(
                    icon = AppIcons.Calendar,
                    title = stringResource(R.string.settings_stage),
                    supporting = stageAndGrade(state),
                    chevron = true,
                    onClick = { stageGate.show() },
                )
                if (state.availableSubjects.isNotEmpty()) {
                    Hairline()
                    state.availableSubjects.forEach { subject ->
                        val checked = subject.id in state.selectedSubjects
                        SettingsRow(
                            icon = AppIcons.CheckCircle,
                            subjectId = subject.id,
                            title = subject.title.resolve(state.contentLocale),
                            supporting = null,
                            selected = checked,
                            tick = checked,
                            onClick = {
                                viewModel.toggleSubject(subject.id, !checked)
                                onPreferencesChanged()
                            },
                        )
                    }
                }
            }
        }

        item { SettingsSectionHeader(stringResource(R.string.settings_content), AppIcons.Inventory) }
        item {
            SettingsCard {
                SettingsRow(
                    icon = AppIcons.Inventory,
                    title = stringResource(R.string.settings_content_packs),
                    supporting = state.packs.size.toString(),
                    chevron = true,
                    onClick = onOpenPacks,
                )
                if (state.hasSampleContent) {
                    Hairline()
                    Text(
                        stringResource(R.string.settings_sample_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Space.lg, vertical = Space.md),
                    )
                }
            }
        }

        item { SettingsSectionHeader(stringResource(R.string.settings_privacy), AppIcons.Lock) }
        item {
            SettingsCard {
                Text(
                    stringResource(R.string.settings_privacy_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = Space.lg, vertical = Space.md),
                )
                Hairline()
                SettingsRow(
                    icon = AppIcons.Delete,
                    title = stringResource(R.string.settings_reset),
                    supporting = null,
                    tint = MaterialTheme.colorScheme.error,
                    chevron = true,
                    onClick = { resetGate.show() },
                )
            }
        }

        item { SettingsSectionHeader(stringResource(R.string.settings_about), AppIcons.Info) }
        item {
            SettingsCard {
                SettingsRow(
                    icon = AppIcons.Info,
                    title = stringResource(R.string.about_title),
                    supporting = stringResource(R.string.settings_version, state.versionName),
                    chevron = true,
                    onClick = onOpenAbout,
                )
            }
        }
    }
        com.eyadmkv.eduquest.core.designsystem.component.EduSnackbarHost(
            snackbarHostState,
            Modifier.align(Alignment.BottomCenter).padding(bottom = Space.lg),
        )
    }

    if (stageGate.visible) {
        @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
        com.eyadmkv.eduquest.core.designsystem.component.EduPickerSheet(
            title = stringResource(R.string.settings_stage),
            onDismiss = { stageGate.hide() },
        ) {
            state.stages.forEach { stage ->
                val stageSelected = stage.id == state.stageId
                com.eyadmkv.eduquest.core.designsystem.component.EduPickerRow(
                    label = stage.title.resolve(state.contentLocale),
                    selected = stageSelected,
                    onClick = {
                        viewModel.setStage(stage.id)
                        onPreferencesChanged()
                    },
                )
            }
            Hairline()
            state.grades.forEach { grade ->
                com.eyadmkv.eduquest.core.designsystem.component.EduPickerRow(
                    label = grade.shortTitle.resolve(state.contentLocale),
                    selected = grade.id == state.gradeId,
                    onClick = {
                        viewModel.setStageAndGrade(grade.stageId, grade.id)
                        onPreferencesChanged()
                        stageGate.hide()
                    },
                )
            }
        }
    }

    if (resetGate.visible) {
        com.eyadmkv.eduquest.core.designsystem.component.EduConfirmSheet(
            title = stringResource(R.string.settings_reset_title),
            body = stringResource(R.string.settings_reset_body),
            confirmLabel = stringResource(R.string.settings_reset_confirm),
            cancelLabel = stringResource(R.string.common_cancel),
            onConfirm = {
                resetGate.hide()
                viewModel.resetLearningData()
                onPreferencesChanged()
                // The record is gone; saying so once is the difference between a delete and a
                // screen that merely looks emptier than before.
                scope.launch { snackbarHostState.showSnackbar(resetDoneMessage) }
            },
            onDismiss = { resetGate.hide() },
        )
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = Space.lg, vertical = Space.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selected) {
            Icon(
                AppIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun ContentPacksScreen(
    viewModel: ContentPacksViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Removing a pack deletes its lessons from the device, so it asks first. The dialog has to
    // live beside the list, not inside it: a dialog composed as a lazy item would only exist
    // once that item had been scrolled into view.
    var pendingRemoval by remember { mutableStateOf<String?>(null) }
    // The picker is the only way a pack arrives from outside the app, so it opens a folder rather
    // than a file: a pack is five JSON files and an assets folder, and asking for one of them
    // would make the learner guess which.
    val context = androidx.compose.ui.platform.LocalContext.current
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) viewModel.importPack(uri, context.contentResolver)
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            // Tagged so a test can scroll the list to a row it needs instead of waiting for copy
            // that a lazy list has not composed yet.
            modifier = Modifier.fillMaxSize().testTag("packs-list"),
            contentPadding = PaddingValues(
                start = Space.screenInset,
                end = Space.screenInset,
                top = Space.md,
                bottom = Space.xxxl,
            ),
            verticalArrangement = Arrangement.spacedBy(Space.md),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
                ScreenHeader(
                    title = stringResource(R.string.packs_title),
                    subtitle = stringResource(R.string.packs_install_hint2),
                )
            }

            item {
                Button(
                    onClick = { picker.launch(null) },
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(
                            if (state.busy) R.string.packs_install_reading else R.string.packs_install,
                        ),
                    )
                }
            }

            if (state.isLoading) {
                item { LoadingState() }
            } else if (state.packs.isEmpty()) {
                item {
                    EmptyState(
                        icon = AppIcons.Inventory,
                        title = stringResource(R.string.packs_empty_title),
                        body = stringResource(R.string.packs_empty_body),
                    )
                }
            } else {
                // A badge on every card says nothing. When every pack is a draft, the fact belongs
                // in one line above the list, and the badge is kept for a pack that stands out.
                val reviewStates = state.packs.map { it.reviewStatus }.distinct()
                val allDrafts = reviewStates.size == 1 && reviewStates.first() != ReviewStatus.APPROVED
                if (allDrafts) {
                    item {
                        Text(
                            stringResource(R.string.packs_all_drafts),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(state.packs, key = { it.packId }) { pack ->
                    PackCard(
                        pack = pack,
                        subjects = state.subjectsByPack[pack.packId].orEmpty(),
                        showReviewBadge = !allDrafts,
                        onRemove = { pendingRemoval = pack.packId },
                    )
                }
            }

            state.lastResult?.let { result ->
                item {
                    EduCard {
                        Text(
                            when {
                                result.startsWith("installed:") ->
                                    stringResource(R.string.packs_install_success)
                                result.startsWith("problem:") ->
                                    stringResource(R.string.packs_install_unreadable, result.removePrefix("problem:"))
                                else -> stringResource(R.string.packs_install_failed)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (result.startsWith("rejected:")) {
                            Spacer(Modifier.height(Space.sm))
                            Text(
                                result.removePrefix("rejected:"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        pendingRemoval?.let { packId ->
            // Removing a pack deletes its lessons from the device, so it asks in the app's own
            // shape: a sheet, a red action, and a cancel that is just as easy to reach.
            com.eyadmkv.eduquest.core.designsystem.component.EduConfirmSheet(
                title = stringResource(R.string.packs_remove_title),
                body = stringResource(R.string.packs_remove_body),
                confirmLabel = stringResource(R.string.packs_remove),
                cancelLabel = stringResource(R.string.common_cancel),
                onConfirm = {
                    viewModel.removePack(packId)
                    pendingRemoval = null
                },
                onDismiss = { pendingRemoval = null },
            )
        }
    }
}

@Composable
private fun PackCard(
    pack: ContentPack,
    subjects: List<String>,
    showReviewBadge: Boolean,
    onRemove: () -> Unit,
) {
    val heading = remember(pack.packId, pack.curriculumId, pack.region, pack.academicYear) {
        PackHeadings.of(pack)
    }
    // The card is what a learner reads; the ids, versions and rights are what a maintainer reads.
    // They stay one tap away rather than gone, so provenance is never hidden.
    var detailsShown by rememberSaveable(pack.packId) { mutableStateOf(false) }
    val needsReimport = pack.layoutVersion < com.eyadmkv.eduquest.data.repository.CONTENT_LAYOUT_VERSION
    EduCard(accent = if (pack.isSample) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                packTitle(heading, subjects),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            // A chain of else-if ended in an unconditional else, so a pack with no badge to show
            // fell through to the approved badge and every draft pack claimed to be reviewed.
            // Now each state says its own thing and "nothing to say" says nothing.
            when {
                // Honest, not silent: these rows were written by an older content layout and only
                // the original pack file can produce correct ones.
                needsReimport -> com.eyadmkv.eduquest.core.designsystem.component.EduTooltip(
                    text = stringResource(R.string.packs_reimport_body),
                ) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.testTag("pack-badge-reimport"),
                    ) {
                        Badge(
                            stringResource(R.string.packs_reimport_badge),
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
                pack.isSample -> Badge(
                    stringResource(R.string.packs_sample_badge),
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer,
                )
                showReviewBadge && pack.reviewStatus == ReviewStatus.APPROVED -> Badge(
                    stringResource(R.string.packs_approved_badge),
                    EduQuestTheme.colors.successContainer,
                    EduQuestTheme.colors.onSuccessContainer,
                )
                showReviewBadge -> Badge(
                    stringResource(R.string.packs_draft_badge),
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (needsReimport) {
            Spacer(Modifier.height(Space.sm))
            Text(
                stringResource(R.string.packs_reimport_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        contextLine(heading)?.let { context ->
            Spacer(Modifier.height(2.dp))
            MetaLabel(context)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetaLabel(
                pluralStringResource(
                    R.plurals.noun_pack_items,
                    pack.itemCount,
                    EduQuestTheme.number(pack.itemCount),
                ),
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = { detailsShown = !detailsShown },
                contentPadding = PaddingValues(horizontal = Space.sm, vertical = Space.xs),
                // Tagged with its own pack id so a test can open one pack's details by identity
                // rather than by position: the list's length and order depend on what is
                // installed, and "the first Details button" is a different row from run to run.
                modifier = Modifier.heightIn(min = 40.dp).testTag("pack-details-${pack.packId}"),
            ) {
                Text(
                    stringResource(if (detailsShown) R.string.packs_details_hide else R.string.packs_details_show),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            TextButton(onClick = onRemove) {
                Text(stringResource(R.string.packs_remove), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }
        }
        if (detailsShown) {
            Spacer(Modifier.height(Space.xs))
            DetailLine(stringResource(R.string.packs_version, pack.packVersion))
            DetailLine(
                stringResource(
                    R.string.packs_curriculum,
                    pack.curriculumId.ifBlank { stringResource(R.string.packs_unconfirmed) },
                ),
            )
            DetailLine(stringResource(R.string.packs_pack_id, pack.packId))
            DetailLine(stringResource(R.string.packs_region, pack.region.ifBlank { stringResource(R.string.packs_unconfirmed) }))
            DetailLine(
                stringResource(
                    R.string.packs_rights,
                    // Stored values are machine words. "UNCONFIRMED" is a status, not a licence.
                    if (pack.license.isBlank() || pack.license.equals("UNCONFIRMED", ignoreCase = true)) {
                        stringResource(R.string.packs_unconfirmed)
                    } else {
                        pack.license
                    },
                ),
            )
            DetailLine(stringResource(R.string.packs_locales, pack.locales.joinToString(", ").ifBlank { stringResource(R.string.packs_unconfirmed) }))
        }
    }
}

/**
 * The pack's own name in a learner's words: the grade it covers, then the curriculum and years.
 * The grade leads because it is what tells two packs of the same curriculum apart.
 * Falls back to a plain noun rather than to an id when the metadata gives nothing usable.
 */
@Composable
private fun packTitle(heading: PackHeading, subjects: List<String>): String {
    // A pack teaches one subject, so the subject is its name. The grade and curriculum go
    // underneath, because that is the part a learner already knows.
    if (subjects.isNotEmpty()) return subjects.joinToString(" · ")
    return contextLine(heading) ?: stringResource(R.string.packs_untitled)
}

/** Grade and curriculum in a learner's words, or null when the pack carried neither. */
@Composable
private fun contextLine(heading: PackHeading): String? {
    val regionName = when (heading.region.uppercase()) {
        "EG" -> stringResource(R.string.packs_country_eg)
        else -> heading.region.ifBlank { null }
    }
    val curriculum = heading.curriculum?.let { listOfNotNull(it, heading.year).joinToString(" ") }
    val parts = listOfNotNull(heading.stage, curriculum ?: regionName)
    return if (parts.isEmpty()) null else parts.joinToString(" · ")
}

/** One line of the details panel. Long dotted ids break at their dots, never mid-word. */
@Composable
private fun DetailLine(text: String) {
    Spacer(Modifier.height(2.dp))
    MetaLabel(breakableId(text))
}

/** Inserts a zero-width space after each separator so a long id wraps at a boundary. */
internal fun breakableId(text: String): String =
    text.replace(".", ".\u200B").replace("/", "/\u200B").replace("-", "-\u200B")

@Composable
private fun Badge(text: String, container: androidx.compose.ui.graphics.Color, content: androidx.compose.ui.graphics.Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(container)
            .padding(horizontal = Space.md, vertical = 3.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = content)
    }
}

/** The stage and the grade as one supporting line, because they are one choice. */
@Composable
private fun stageAndGrade(state: SettingsState): String {
    val stage = state.stages.firstOrNull { it.id == state.stageId }
        ?.title?.resolve(state.contentLocale).orEmpty()
    val grade = state.grades.firstOrNull { it.id == state.gradeId }
        ?.shortTitle?.resolve(state.contentLocale).orEmpty()
    return listOf(stage, grade).filter { it.isNotEmpty() }.joinToString(" · ")
}

/** A section label with the small mark that says what the group is about. */
@Composable
private fun SettingsSectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier.fillMaxWidth().padding(top = Space.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(Space.sm))
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

/** One group of rows, divided by hairlines rather than by separate cards per row. */
@Composable
private fun SettingsCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    androidx.compose.foundation.layout.Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(MaterialTheme.colorScheme.surface)
            .then(
                Modifier.border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(Radius.card),
                ),
            ),
        content = content,
    )
}

/**
 * A settings row: a tinted round icon, a bold label, an optional quiet supporting line, and at most
 * one trailing mark. A selected row is marked with a tick and the label in the accent colour; it is
 * never filled, because a filled row outweighs every other row on the screen.
 */
@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    supporting: String?,
    onClick: () -> Unit,
    selected: Boolean = false,
    tick: Boolean = false,
    chevron: Boolean = false,
    // A subject row wears the subject's own glyph, the one the home screen draws, so the row
    // says which subject it is without a second check mark beside the selection tick.
    subjectId: String? = null,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = Space.lg, vertical = Space.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (subjectId != null) {
            val subjectTint = com.eyadmkv.eduquest.core.designsystem.theme.SubjectTints.forSubject(subjectId)
            Box(
                Modifier
                    .size(38.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(subjectTint.container),
                contentAlignment = Alignment.Center,
            ) {
                com.eyadmkv.eduquest.ui.component.SubjectGlyph(
                    subjectId = subjectId,
                    tint = subjectTint.onContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(tint.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(Space.md))
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else tint,
            )
            if (!supporting.isNullOrBlank()) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (tick) {
            Icon(
                AppIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        } else if (chevron) {
            Icon(
                AppIcons.ChevronEnd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
