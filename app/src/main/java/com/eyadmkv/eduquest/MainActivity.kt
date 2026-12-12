package com.eyadmkv.eduquest

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.core.localization.AppLanguage
import com.eyadmkv.eduquest.ui.EduQuestApp
import com.eyadmkv.eduquest.ui.navigation.EduQuestViewModelFactory
import com.eyadmkv.eduquest.ui.navigation.RootViewModel

/**
 * Single activity, Compose host.
 *
 * Extends [AppCompatActivity] rather than ComponentActivity so per-app locales work on API 30
 * through AppCompat's backport, which is what makes runtime language switching reliable on
 * Android 11 rather than only on Android 13+.
 */
class MainActivity : AppCompatActivity() {

    private val container get() = (application as EduQuestApplication).container

    /**
     * Where the app starts (onboarding or home) lives here, in a ViewModel that survives
     * recreation. Compose asks for the same instance through the activity's store.
     */
    private val rootViewModel: RootViewModel by viewModels { EduQuestViewModelFactory(container) }

    override fun onCreate(savedInstanceState: Bundle?) {
        // The starting theme is installed before the first frame, and the bundled packs are read
        // and installed off the main thread. Holding the splash until that finishes means the
        // first thing drawn is a real screen rather than an empty one, and the exit is the
        // system's own animation, not a timer in an activity.
        val container = container
        val splash = installSplashScreen()
        // Also wait for the start destination: without it the splash leaves, a spinner shows for
        // a few frames while preferences load, and only then does the first real screen arrive.
        splash.setKeepOnScreenCondition {
            !container.contentReady.value || rootViewModel.state.value.isLoading
        }
        splash.setOnExitAnimationListener { provider ->
            provider.view.animate()
                .alpha(0f)
                .setDuration(160L)
                .withEndAction { provider.remove() }
                .start()
        }

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            EduQuestTheme {
                // The page background, not the card surface: the subject, lesson and quiz routes sit
                // outside MainShell's Scaffold, so without this they would show the card colour.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background,
                ) {
                    EduQuestApp(container)
                }
            }
        }

        // Re-apply a stored language choice: AppCompat persists it, this covers a locale that
        // was written before the delegate was ready.
        // Only on a fresh launch, and only when it differs from what is already in effect: a
        // redundant set would recreate the activity on every start.
        if (savedInstanceState != null) return
        lifecycleScope.launch {
            val preferences = container.preferencesRepository.current()
            val tag = preferences.localeTag
            val wanted = AppLanguage.fromTag(tag)
            if (tag != null && wanted != null && wanted != AppLanguage.current()) {
                com.eyadmkv.eduquest.core.localization.LocaleController.applyTag(tag)
            }
        }
    }
}
