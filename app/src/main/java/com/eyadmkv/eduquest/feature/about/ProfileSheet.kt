package com.eyadmkv.eduquest.feature.about

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.R
import com.eyadmkv.eduquest.core.designsystem.component.EduSheet
import com.eyadmkv.eduquest.core.designsystem.component.SheetActionBar
import com.eyadmkv.eduquest.core.designsystem.theme.Space
import com.eyadmkv.eduquest.data.profile.LearnerProfile
import com.eyadmkv.eduquest.data.profile.ProfileStore
import com.eyadmkv.eduquest.ui.component.AppIcons

/**
 * The name and picture on the About card, made editable.
 *
 * The card used to carry a name and a portrait written into the source. Both are the learner's
 * now: this sheet is where they change them, and the picture is copied into the app so it does not
 * depend on a picker permission that can be revoked later.
 *
 * The sheet edits a draft. Nothing is written until Save, so dismissing it leaves the card as it
 * was; the picture, which is a file operation rather than a field, is applied when chosen and
 * undone by Remove.
 */
@Composable
fun ProfileSheet(
    store: ProfileStore,
    profile: LearnerProfile,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var name by rememberSaveable(profile.displayName) { mutableStateOf(profile.displayName.orEmpty()) }
    var photoPath by remember(profile.photoPath) { mutableStateOf(profile.photoPath) }
    var photoFailed by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val ok = store.setPhoto(uri, context.contentResolver)
            photoFailed = !ok
            if (ok) photoPath = store.profile.value.photoPath
        }
    }

    EduSheet(
        title = stringResource(R.string.profile_edit_title),
        subtitle = stringResource(R.string.profile_edit_subtitle),
        onDismiss = onDismiss,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(photoPath = photoPath, size = 72.dp)
            Spacer(Modifier.width(Space.md))
            Column(Modifier.weight(1f)) {
                TextButton(
                    onClick = {
                        photoFailed = false
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                ) {
                    Icon(
                        AppIcons.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(Space.xs))
                    Text(
                        stringResource(R.string.profile_photo_change),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (photoPath != null) {
                    TextButton(
                        onClick = {
                            store.clearPhoto()
                            photoPath = null
                            photoFailed = false
                        },
                    ) {
                        Text(
                            stringResource(R.string.profile_photo_remove),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
        if (photoFailed) {
            Text(
                stringResource(R.string.profile_photo_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(Space.md))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.profile_name_label)) },
            placeholder = { Text(stringResource(R.string.profile_name_placeholder)) },
            singleLine = true,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {}),
            modifier = Modifier.fillMaxWidth(),
        )
        SheetActionBar(
            primaryLabel = stringResource(R.string.profile_save),
            onPrimary = {
                store.setName(name)
                onDismiss()
            },
            secondaryLabel = stringResource(R.string.common_cancel),
            onSecondary = onDismiss,
            destructive = false,
        )
    }
}

/**
 * The learner's picture: their own photo if they chose one, else the bundled portrait.
 *
 * Initials used to stand in when neither was there, and the learner had already turned them down
 * on this very card, so they are gone: with no picture there is no circle rather than a monogram.
 */
@Composable
fun Avatar(
    photoPath: String?,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(photoPath) {
        photoPath?.let { path -> BitmapFactory.decodeFile(path)?.asImageBitmap() }
    }
    val portrait = AboutPortrait
    if (bitmap == null && portrait == null) return
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = stringResource(R.string.about_portrait_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (portrait != null) {
            Image(
                painter = androidx.compose.ui.res.painterResource(portrait),
                contentDescription = stringResource(R.string.about_portrait_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Whether the avatar has a picture to draw at all, so a caller can skip the circle entirely. */
fun hasAvatar(photoPath: String?): Boolean =
    AboutPortrait != null || photoPath?.let { BitmapFactory.decodeFile(it) != null } == true

/** Kept here so the fallback order is one place: chosen picture, bundled portrait, monogram. */
internal val AboutPortrait: Int? = R.drawable.about_portrait
