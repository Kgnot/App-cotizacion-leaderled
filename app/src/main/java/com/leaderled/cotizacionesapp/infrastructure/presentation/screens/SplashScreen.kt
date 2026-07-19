package com.leaderled.cotizacionesapp.infrastructure.presentation.screens


import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.leaderled.cotizacionesapp.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(true) }
    val alpha by animateFloatAsState(
        if (visible) 1f else 0f,
        animationSpec = tween(600),
        label = "splashFade"
    )

    LaunchedEffect(Unit) {
        delay(900.milliseconds)
        visible = false
        delay(600.milliseconds) // wait for the fade-out to finish before navigating
        onFinished()
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.logo_leaderled),
                contentDescription = "Leader Led",
                modifier = Modifier
                    .size(120.dp)
                    .alpha(alpha),
            )
        }
    }
}