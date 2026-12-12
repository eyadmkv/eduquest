package com.eyadmkv.eduquest

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.ui.EduQuestApp

/**
 * Single activity, Compose host.
 *
 * Extends [AppCompatActivity] rather than ComponentActivity so per-app locales work on API 30
 * through AppCompat's backport, which is what makes runtime language switching reliable on
 * Android 11 rather than only on Android 13+.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val container = (application as EduQuestApplication).container

        setContent {
            EduQuestTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EduQuestApp(container)
                }
            }
        }

        // Re-apply a stored language choice: AppCompat persists it, this covers a locale that
        // was written before the delegate was ready.
        lifecycleScope.launch {
            val preferences = container.preferencesRepository.current()
            val tag = preferences.localeTag
            if (tag != null && AppLanguage.fromTag(tag) != null) {
                com.eyadmkv.eduquest.core.localization.LocaleController.applyTag(tag)
            }
        }
    }
}
