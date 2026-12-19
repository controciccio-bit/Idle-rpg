package com.aistudio.aethelgard.kxrqzp.ui.arena3d

import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.atan2
import kotlin.math.hypot

@Composable
fun Arena3DView(
    renderState: ArenaRenderState,
    resetCameraSignal: Long,
    onTapAttack: () -> Unit,
    onSwipeSlash: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderer = remember { Arena3DRenderer() }
    val viewHolder = remember { arrayOfNulls<GLSurfaceView>(1) }

    val latestTap by rememberUpdatedState(onTapAttack)
    val latestSwipe by rememberUpdatedState(onSwipeSlash)

    LaunchedEffect(renderState) {
        renderer.state = renderState
    }

    LaunchedEffect(resetCameraSignal) {
        if (resetCameraSignal > 0L) {
            renderer.resetCameraOrbit()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewHolder[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> viewHolder[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewHolder[0]?.onPause()
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { latestTap() }
                )
            }
            .pointerInput(Unit) {
                var accumDx = 0f
                var accumDy = 0f
                var slashTriggeredInDrag = false
                detectDragGestures(
                    onDragStart = {
                        accumDx = 0f
                        accumDy = 0f
                        slashTriggeredInDrag = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumDx += dragAmount.x
                        accumDy += dragAmount.y
                        // Smooth 3D camera orbit while dragging
                        renderer.addCameraOrbit(
                            deltaYawDeg = -dragAmount.x * 0.18f,
                            deltaPitchDeg = dragAmount.y * 0.12f
                        )
                        // Fast swipe unleashes a directional 3D Power Slash!
                        val speed = hypot(dragAmount.x, dragAmount.y)
                        val totalDist = hypot(accumDx, accumDy)
                        if (!slashTriggeredInDrag && speed > 18f && totalDist > 42f) {
                            slashTriggeredInDrag = true
                            val angleDeg = (atan2(accumDy, accumDx) * 180f / Math.PI.toFloat())
                            latestSwipe(angleDeg)
                        }
                    }
                )
            }
    ) {
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(renderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    viewHolder[0] = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
