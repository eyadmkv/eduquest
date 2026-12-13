package com.eyadmkv.eduquest.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.eyadmkv.eduquest.R

/** The splash lockup's canvas, as the vector declares it. */
private val BlockWidth = 230.2447.dp
private val BlockHeight = 225.4368.dp

/**
 * Where the mark's own art sits inside the lockup, measured from the block's top edge.
 *
 * The vector draws the arch and keystone between y 1.93 and y 149.91 of its 225.44 canvas, so the
 * mark's centre is 75.92dp down. The block is placed by that point rather than by its own centre:
 * the system splash draws the mark on the screen's centre, and the handoff only stays still if the
 * app's splash puts it in the same place.
 */
private val MarkCentreFromBlockTop = 75.9211.dp

/**
 * What the launch looks like, for design review and the render suite.
 *
 * The real launch is the system splash window, which a screenshot test cannot capture: it is
 * drawn before the first frame exists. This composes the same two values the starting theme
 * declares - the page colour behind, the lockup centred - so the render shows what a person
 * actually sees on a cold start rather than a guess.
 *
 * The lockup is one block: the mark over the wordmark, sized 230dp x 225dp, with the mark 150dp
 * tall and on the screen's centre point.
 */
@Composable
fun SplashMock() {
    Box(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFFFBFAF6)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_splash_branding),
            contentDescription = null,
            modifier = Modifier
                .size(BlockWidth, BlockHeight)
                // Centred puts the block's middle on the screen's middle; this shifts it down so the
                // mark's middle lands there instead, which is where the system splash draws it.
                .offset(y = BlockHeight / 2 - MarkCentreFromBlockTop),
        )
    }
}
