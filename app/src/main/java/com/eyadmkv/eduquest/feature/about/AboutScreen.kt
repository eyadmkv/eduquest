package com.eyadmkv.eduquest.feature.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.BuildConfig
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduCard
import com.eyadmkv.eduquest.core.designsystem.component.EduPrimaryButton
import com.eyadmkv.eduquest.core.designsystem.component.ScreenHeader
import com.eyadmkv.eduquest.core.designsystem.component.SectionHeader
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.designsystem.theme.Radius
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.core.designsystem.theme.numericStyle
import com.eyadmkv.eduquest.ui.component.AppIcons

/**
 * Who made this and what it is.
 *
 * The credit and the honesty belong on the same screen: the person who built the app is also the
 * person telling you that the lessons are a sample, not a syllabus.
 */
@Composable
fun AboutScreen(profileStore: com.eyadmkv.eduquest.data.profile.ProfileStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val portfolioUrl = stringResource(R.string.about_portfolio_url)
    val profile by profileStore.profile.collectAsStateWithLifecycle()
    val profileGate = com.eyadmkv.eduquest.core.designsystem.component.rememberSheetGate()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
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
            ScreenHeader(title = stringResource(R.string.about_title))
        }

        item {
            EduCard(elevated = true) {
                // The name and the picture are the learner's, so the row that shows them is the
                // row that edits them: the card is the profile, not a caption about one.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.card))
                        .clickable(onClick = { profileGate.show() })
                        .semantics(mergeDescendants = true) {}
                        .padding(vertical = Space.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(photoPath = profile.photoPath, size = 60.dp)
                    Spacer(Modifier.width(Space.md))
                    Column(Modifier.weight(1f)) {
                        Text(
                            profile.displayName ?: stringResource(R.string.about_maker_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            stringResource(R.string.about_maker_role),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        AppIcons.ChevronEnd,
                        contentDescription = stringResource(R.string.cd_edit_profile),
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.height(Space.md))
                Text(
                    stringResource(R.string.about_maker_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(Space.lg))
                EduPrimaryButton(
                    text = stringResource(R.string.about_portfolio_cta),
                    onClick = { openUrl(context, portfolioUrl) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = AppIcons.ArrowForward,
                )
                Spacer(Modifier.height(Space.sm))
                Text(
                    portfolioUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { SectionHeader(stringResource(R.string.about_what_title)) }
        item {
            EduCard {
                Text(
                    stringResource(R.string.about_what_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        item { SectionHeader(stringResource(R.string.about_version_title)) }
        item {
            EduCard {
                Text(
                    stringResource(
                        R.string.about_version_line,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(Space.xs))
                Text(
                    stringResource(R.string.about_offline),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (profileGate.visible) {
        ProfileSheet(
            store = profileStore,
            profile = profile,
            onDismiss = { profileGate.hide() },
        )
    }
}

/** Opens the portfolio in the browser. A device without a browser simply does nothing. */
private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
