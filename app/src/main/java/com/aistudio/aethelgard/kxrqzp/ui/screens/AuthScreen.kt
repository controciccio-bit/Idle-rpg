package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.auth.attemptAutoSignIn
import com.aistudio.aethelgard.kxrqzp.auth.onGoogleSignInClicked
import com.aistudio.aethelgard.kxrqzp.data.local.GameSettingsStore
import com.aistudio.aethelgard.kxrqzp.ui.theme.AntiqueBrass
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary
import kotlinx.coroutines.Job
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class CitadelEmber(
    val seedX: Float,
    val seedY: Float,
    val speed: Float,
    val radius: Float,
    val phase: Float,
    val isGold: Boolean
)

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val reduceEffects = remember(context) {
        GameSettingsStore(context).settings.value.reduceEffects
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    val embers = remember(reduceEffects) {
        if (reduceEffects) emptyList()
        else List(18) {
            CitadelEmber(
                seedX = Random.nextFloat(),
                seedY = Random.nextFloat(),
                speed = 0.025f + Random.nextFloat() * 0.04f,
                radius = 1.8f + Random.nextFloat() * 3.0f,
                phase = Random.nextFloat() * 6.28f,
                isGold = Random.nextFloat() < 0.72f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "welcomeCitadel")
    val drift by if (!reduceEffects) {
        infinite.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(14000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "citadelDrift"
        )
    } else remember { mutableFloatStateOf(0f) }

    val emberClock by if (!reduceEffects) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing)),
            label = "citadelEmbers"
        )
    } else remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        autoSignInJob = attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_welcome_citadel),
            contentDescription = stringResource(R.string.cd_welcome_citadel),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val zoom = if (reduceEffects) 1.02f else 1.09f + drift * 0.025f
                    scaleX = zoom
                    scaleY = zoom
                    translationX = drift * 18f
                },
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.78f),
                            ObsidianVoid.copy(alpha = 0.14f),
                            ObsidianVoid.copy(alpha = 0.56f),
                            ObsidianVoid.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        if (!reduceEffects) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (e in embers) {
                    var yNorm = (e.seedY - emberClock * e.speed * 10f) % 1f
                    if (yNorm < 0f) yNorm += 1f
                    val xNorm = (e.seedX + sin(emberClock * 6.28f + e.phase) * 0.035f).coerceIn(0f, 1f)
                    val alpha = (sin(yNorm * PI).toFloat() * 0.62f).coerceIn(0f, 0.62f)
                    drawCircle(
                        color = (if (e.isGold) BrightGold else ArcaneCyan).copy(alpha = alpha),
                        radius = e.radius,
                        center = Offset(xNorm * w, yNorm * h)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Icon(
                    imageVector = GothicIcons.CrownHall,
                    contentDescription = null,
                    tint = BrightGold,
                    modifier = Modifier.size(34.dp)
                )
                Box(
                    modifier = Modifier
                        .widthIn(max = 220.dp)
                        .fillMaxWidth(0.6f)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, AntiqueBrass, BrightGold, AntiqueBrass, Color.Transparent))
                        )
                )
                Text(
                    text = stringResource(R.string.auth_title),
                    style = MaterialTheme.typography.displayLarge.copy(letterSpacing = 1.6.sp),
                    color = BrightGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.auth_chronicles_upper),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.4.sp),
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .widthIn(max = 220.dp)
                        .fillMaxWidth(0.6f)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, AntiqueBrass, BrightGold, AntiqueBrass, Color.Transparent))
                        )
                )
            }

            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.90f),
                        border = BorderStroke(1.2.dp, CrimsonBoss.copy(alpha = 0.78f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                GothicButton(
                    onClick = {
                        autoSignInJob?.cancel()
                        autoSignInJob = null
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { msg ->
                                isLoading = false
                                errorMessage = msg
                            }
                        )
                    },
                    enabled = !isLoading,
                    containerColor = BurnishedGold,
                    contentColor = ObsidianVoid,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = ObsidianVoid,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = GothicIcons.CrossedBlades,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = stringResource(R.string.auth_sign_in_google),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
