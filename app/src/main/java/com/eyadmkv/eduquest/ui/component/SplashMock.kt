package com.eyadmkv.eduquest.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_splash_icon),
            contentDescription = null,
            modifier = Modifier.size(160.dp),
        )
    }
}
