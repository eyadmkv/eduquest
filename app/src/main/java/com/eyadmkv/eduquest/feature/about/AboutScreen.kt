package com.eyadmkv.eduquest.feature.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
 * The portrait on the About card, or null to draw the monogram instead. Kept as one nullable
 * constant so the fallback is a real code path rather than dead weight: clear it and the card
 * shows the initials.
 */
private val AboutPortrait: Int? = R.drawable.about_portrait

/**
 * Who made this and what it is.
 *
 * The credit and the honesty belong on the same screen: the person who built the app is also the
 * person telling you that the lessons are a sample, not a syllabus.
 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val portfolioUrl = stringResource(R.string.about_portfolio_url)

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        val portrait = AboutPortrait
                        if (portrait != null) {
                            Image(
                                painter = painterResource(portrait),
                                contentDescription = stringResource(R.string.about_portrait_cd),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            // The fallback, not a placeholder: with no picture set the card still
                            // says who made the app.
                            Text(
                                stringResource(R.string.about_monogram),
                                style = numericStyle(20, EduQuestTheme.isArabic),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(Modifier.width(Space.md))
                    Column {
                        Text(
                            stringResource(R.string.about_maker_name),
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
}

/** Opens the portfolio in the browser. A device without a browser simply does nothing. */
private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
