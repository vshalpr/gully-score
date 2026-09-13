package com.example.gullyscore.components
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gullyscore.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun CoinTossAnimation(
    teamA: String,
    teamB: String,
    onTossComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.5f) }
    var rotationXAxis = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.snapTo(0.5f)
        rotationXAxis.snapTo(0f)

        val winner = if (Random.nextBoolean()) {
            teamA
        } else {
            teamB
        }

        launch {
            scale.animateTo(
                targetValue = 1.3f,
                animationSpec = tween(900)
            )
        }

        launch {
            rotationXAxis.animateTo(
                targetValue = 1440f,
                animationSpec = tween(
                    durationMillis = 1800,
                    easing = LinearEasing
                )
            )
        }

        delay(900)

        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(900)
            )
        }

        delay(900)

        onTossComplete(winner)
    }

    Icon(
        painter = painterResource(R.drawable.rounded_poker_chip),
        contentDescription = stringResource(R.string.toss_content_description),
        modifier = Modifier
            .size(56.dp)
            .graphicsLayer {
                cameraDistance = 12f * density

                scaleX = scale.value
                scaleY = scale.value
                rotationX = rotationXAxis.value
            }
    )
}