package com.eyadmkv.eduquest.feature.settings

import androidx.compose.foundation.background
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
    var showReset by remember { mutableStateOf(false) }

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
                    Icon(AppIcons.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            }
            ScreenHeader(title = stringResource(R.string.settings_title))
        }

        item { SectionHeader(stringResource(R.string.settings_language)) }
        items(AppLanguage.ALL, key = { it.tag }) { language ->
            SettingRow(
                title = stringResource(language.labelResId),
                subtitle = stringResource(language.descriptionResId),
                selected = state.language == language,
                onClick = {
                    viewModel.setLanguage(language)
                    onPreferencesChanged()
                },
            )
        }

        item { SectionHeader(stringResource(R.string.settings_learning)) }
        item {
            EduCard {
                Text(
                    stringResource(R.string.settings_stage),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.sm))
                state.stages.forEach { stage ->
                    val selected = stage.id == state.stageId
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.button))
                            .clickable { viewModel.setStage(stage.id); onPreferencesChanged() }
                            .padding(vertical = Space.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stage.title.resolve(state.contentLocale),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Icon(
                                AppIcons.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(Space.sm))
                Hairline()
                Spacer(Modifier.height(Space.sm))
                Text(
                    stringResource(R.string.settings_grade),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.sm))
                state.grades.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
                        row.forEach { grade ->
                            val selected = grade.id == state.gradeId
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(Radius.button))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerLow,
                                    )
                                    .semantics(mergeDescendants = true) {}
                                    .selectable(
                                        selected = selected,
                                        role = Role.RadioButton,
                                    ) {
                                        viewModel.setStageAndGrade(grade.stageId, grade.id)
                                        onPreferencesChanged()
                                    }
                                    .padding(horizontal = Space.md, vertical = Space.sm),
                            ) {
                                Text(
                                    grade.shortTitle.resolve(state.contentLocale),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(Space.sm))
                }
                Spacer(Modifier.height(Space.xs))
                Text(
                    stringResource(R.string.settings_change_grade_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (state.availableSubjects.isNotEmpty()) {
            item {
                EduCard {
                    Text(
                        stringResource(R.string.settings_subjects),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(Space.sm))
                    state.availableSubjects.forEach { subject ->
                        val checked = subject.id in state.selectedSubjects
                        Row(
                            // The whole row is the switch. A bare Switch node has no name, so a
                            // screen reader would read "switch, off" without saying which subject.
                            Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {}
                                .toggleable(
                                    value = checked,
                                    role = Role.Switch,
                                    onValueChange = { value ->
                                        viewModel.toggleSubject(subject.id, value)
                                        onPreferencesChanged()
                                    },
                                )
                                .padding(vertical = Space.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                subject.title.resolve(state.contentLocale),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(checked = checked, onCheckedChange = null)
                        }
                    }
                }
            }
        }

        item { SectionHeader(stringResource(R.string.settings_content)) }
        item {
            EduCard(onClick = onOpenPacks) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        AppIcons.Inventory,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(Space.md))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.settings_content_packs),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${state.packs.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        AppIcons.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (state.hasSampleContent) {
                    Spacer(Modifier.height(Space.sm))
                    Text(
                        stringResource(R.string.settings_sample_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { SectionHeader(stringResource(R.string.settings_about)) }
        item {
            EduCard(onClick = onOpenAbout) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        AppIcons.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(Space.md))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.about_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            stringResource(R.string.about_settings_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        AppIcons.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        item { SectionHeader(stringResource(R.string.settings_privacy)) }
        item {
            EduCard {
                Text(
                    stringResource(R.string.settings_privacy_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(Space.md))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.button))
                        .clickable { showReset = true }
                        .padding(vertical = Space.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        AppIcons.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(Space.sm))
                    Text(
                        stringResource(R.string.settings_reset),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        item {
            EduCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        AppIcons.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(Space.sm))
                    Text(
                        stringResource(R.string.settings_about),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(Space.xs))
                MetaLabel(stringResource(R.string.settings_version, state.versionName))
            }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(stringResource(R.string.settings_reset_title)) },
            text = { Text(stringResource(R.string.settings_reset_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetLearningData()
                    showReset = false
                    onPreferencesChanged()
                }) {
                    Text(stringResource(R.string.settings_reset_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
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
            AlertDialog(
                onDismissRequest = { pendingRemoval = null },
                title = { Text(stringResource(R.string.packs_remove_title)) },
                text = { Text(stringResource(R.string.packs_remove_body)) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.removePack(packId)
                        pendingRemoval = null
                    }) {
                        Text(stringResource(R.string.packs_remove), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingRemoval = null }) {
                        Text(stringResource(R.string.common_cancel))
                    }
                },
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
                needsReimport -> androidx.compose.foundation.layout.Box(
                    Modifier.testTag("pack-badge-reimport"),
                ) {
                    Badge(
                        stringResource(R.string.packs_reimport_badge),
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.onErrorContainer,
                    )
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
                modifier = Modifier.heightIn(min = 40.dp),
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
