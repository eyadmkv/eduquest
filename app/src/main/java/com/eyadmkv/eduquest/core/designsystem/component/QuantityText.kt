package com.eyadmkv.eduquest.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.core.localization.ArzQuantity

/**
 * A counted noun in the learner's language.
 *
 * Every screen goes through here rather than calling the plural resource directly, so Egyptian
 * Arabic gets its own quantity selection in one place instead of eleven screens each getting it
 * wrong in the same way.
 */
@Composable
fun quantityText(pluralRes: Int, count: Int, vararg args: Any): String {
    val locale = AppLanguage.current().contentLocale
    val resources = LocalContext.current.resources
    return if (ArzQuantity.applies(locale)) {
        val text = ArzQuantity.text(pluralRes, count, resources)
        // The chosen Egyptian form is a plain string, so its own placeholders are filled here.
        if (args.isEmpty()) text else java.lang.String.format(text, *args)
    } else {
        pluralStringResource(pluralRes, count, *args)
    }
}
