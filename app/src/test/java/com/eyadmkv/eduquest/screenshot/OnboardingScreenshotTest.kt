package com.eyadmkv.eduquest.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.eyadmkv.eduquest.EduQuestApplication
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import com.eyadmkv.eduquest.feature.onboarding.OnboardingFlow
import com.eyadmkv.eduquest.feature.onboarding.OnboardingViewModel
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real onboarding composables on the JVM and writes PNGs.
 *
 * This exists because the CI box has no emulator: Roborazzi draws Compose through layoutlib, so
 * the screenshots are produced by the same composables the app ships, not by a mock-up.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OnboardingScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun container() =
        ApplicationProvider.getApplicationContext<EduQuestApplication>().container

    @Test
    @Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
    fun welcomeArabicRtl() {
        composeRule.setContent {
            EduQuestTheme(dynamicColor = false) {
                OnboardingFlow(viewModel = OnboardingViewModel(container()), onFinished = {})
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/02-onboarding-welcome-ar.png")
    }

    @Test
    fun welcome() {
        composeRule.setContent {
            EduQuestTheme(dynamicColor = false) {
                OnboardingFlow(viewModel = OnboardingViewModel(container()), onFinished = {})
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/01-onboarding-welcome.png")
    }
}
