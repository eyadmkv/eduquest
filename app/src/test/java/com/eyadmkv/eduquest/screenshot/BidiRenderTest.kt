package com.eyadmkv.eduquest.screenshot

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import com.eyadmkv.eduquest.core.localization.BidiText
import com.eyadmkv.eduquest.core.designsystem.theme.EduQuestTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Where the digits of a fraction actually land on screen, in a right-to-left layout.
 *
 * Reading a capture is not evidence: Arabic-Indic digits are easy to misread, and this file exists
 * because that mistake was made twice. The text layout itself is asked for the position of each
 * character, so "the numerator is to the left of the denominator" is a measurement rather than an
 * opinion.
 */
@org.junit.runner.RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BidiRenderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun leftOf(text: String, firstIndex: Int, secondIndex: Int): Boolean {
        var result = false
        composeRule.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                EduQuestTheme(dynamicColor = false) {
                    Text(text = text, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        composeRule.waitForIdle()
        val node = composeRule.onNodeWithText(text).fetchSemanticsNode()
        val results = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        val layout = results.firstOrNull() ?: error("no text layout for $text")
        result = layout.getBoundingBox(firstIndex).left < layout.getBoundingBox(secondIndex).left
        return result
    }

    @Test
    fun theNumeratorIsLeftOfTheDenominatorInArabic() {
        // ١/٢ wrapped in an LTR isolate: the one is at index 1 and the two at index 3.
        val isolated = BidiText.isolateFractions("١/٢")
        assertTrue(
            "the numerator should be left of the denominator in $isolated",
            leftOf(isolated, firstIndex = 1, secondIndex = 3),
        )
    }
}
