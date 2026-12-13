package com.eyadmkv.eduquest.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.R

/**
 * What the launch looks like, for design review and the render suite.
 *
 * The real launch is the system splash window, which a screenshot test cannot capture: it is
 * drawn before the first frame exists. This composes the same two values the starting theme
 * declares - the page colour behind, the launcher mark centred - so the render shows what a
 * person actually sees on a cold start rather than a guess.
 */
@Composable
fun SplashMock() {
    // Direction C: a cream field in both modes, the mark with no plate, the wordmark at the bottom.
    Box(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFFFBFAF6)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_splash_mark),
            contentDescription = null,
            modifier = Modifier.size(160.dp),
        )
        Image(
            painter = painterResource(R.drawable.splash_branding),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 56.dp),
        )
    }
}
