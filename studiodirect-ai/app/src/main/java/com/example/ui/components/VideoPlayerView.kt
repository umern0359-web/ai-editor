package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.models.*
import com.example.ui.theme.*

@Composable
fun VideoPlayerView(
    clip: VideoClipSample,
    directorPlan: DirectorPlan,
    currentPositionMs: Long,
    playbackSpeed: Float,
    isSplitScreen: Boolean,
    splitSliderPosition: Float,
    activeAspectRatio: AspectRatioOption,
    onSplitSliderChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val grading = directorPlan.colorGrading
    val effects = directorPlan.effectsCutout

    // Dynamic camera shake calculation if active
    val shakeOffset = remember(currentPositionMs, effects.videoEffect) {
        if (effects.videoEffect == VideoEffectType.CAMERA_SHAKE_IMPACT && (currentPositionMs % 800L < 250L)) {
            val intensity = (effects.videoEffectIntensity / 100f) * 6f
            Offset(
                (kotlin.math.sin(currentPositionMs * 0.1).toFloat()) * intensity,
                (kotlin.math.cos(currentPositionMs * 0.15).toFloat()) * intensity
            )
        } else {
            Offset.Zero
        }
    }

    // Dynamic Keyframe Zoom & Scale
    val currentScale = remember(currentPositionMs, directorPlan.keyframes) {
        val kfs = directorPlan.keyframes.keyframes.sortedBy { it.timestampMs }
        if (kfs.isEmpty() || !directorPlan.keyframes.dynamicPunchIn) 1.0f
        else {
            if (currentPositionMs <= kfs.first().timestampMs) kfs.first().scale
            else if (currentPositionMs >= kfs.last().timestampMs) kfs.last().scale
            else {
                var calculated = 1.0f
                for (i in 0 until kfs.size - 1) {
                    val k1 = kfs[i]
                    val k2 = kfs[i + 1]
                    if (currentPositionMs in k1.timestampMs..k2.timestampMs) {
                        val frac = (currentPositionMs - k1.timestampMs).toFloat() / (k2.timestampMs - k1.timestampMs).toFloat()
                        calculated = k1.scale + (k2.scale - k1.scale) * frac
                        break
                    }
                }
                calculated
            }
        }
    }

    // Dynamic Color Grading Matrix
    val colorFilter = remember(grading, isSplitScreen, effects.videoEffect) {
        val contrastFactor = 1f + (grading.contrast / 100f) * 0.8f
        val expFactor = 1f + (grading.exposure / 100f) * 0.5f
        val satFactor = 1f + (grading.saturation / 100f) * 0.8f
        val tempWarmth = (grading.temperature / 100f) * 20f

        var rScale = (contrastFactor * expFactor * satFactor).coerceIn(0f, 3f)
        var gScale = (contrastFactor * expFactor * (satFactor * 0.95f)).coerceIn(0f, 3f)
        var bScale = (contrastFactor * expFactor * (satFactor * 0.9f) - (tempWarmth * 0.005f)).coerceIn(0f, 3f)

        // RGB Split Chromatic shift enhancement
        if (effects.videoEffect == VideoEffectType.RGB_SPLIT_GLITCH) {
            rScale *= 1.15f
            bScale *= 1.25f
        }

        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    rScale, 0f, 0f, 0f, tempWarmth * 1.5f,
                    0f, gScale, 0f, 0f, 0f,
                    0f, 0f, bScale, 0f, -tempWarmth * 1.2f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    // Active Auto Caption Segment & Highlighted Word
    val activeCaptionSegment = remember(currentPositionMs, directorPlan.autoCaptions) {
        directorPlan.autoCaptions.firstOrNull {
            currentPositionMs >= it.startMs && currentPositionMs <= it.endMs
        }
    }

    // Active Text Title Hook
    val activeText = remember(currentPositionMs, directorPlan.textOverlays) {
        directorPlan.textOverlays.firstOrNull {
            currentPositionMs >= it.startMs && currentPositionMs <= (it.startMs + it.durationMs)
        }
    }

    // Resolve resource ID for thumbnail
    val drawableResId = remember(clip.thumbnailDrawableName) {
        val resId = context.resources.getIdentifier(
            clip.thumbnailDrawableName,
            "drawable",
            context.packageName
        )
        if (resId != 0) resId else com.example.R.drawable.sample_gym_thumb_1787564368234
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioBackground)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Aspect ratio container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(activeAspectRatio.ratio)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .offset(shakeOffset.x.dp, shakeOffset.y.dp),
            contentAlignment = Alignment.Center
        ) {
            // Virtual Backdrop for Cutout Mode if active
            if (effects.cutoutMode == BackgroundCutoutMode.VIRTUAL_STUDIO_DARK_GYM) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF0F141C), Color(0xFF070A0F), Color(0xFF1E1528))
                            )
                        )
                )
            } else if (effects.cutoutMode == BackgroundCutoutMode.VIRTUAL_CYBER_NEON) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF00384D), Color(0xFF16052B), Color(0xFF000000))
                            )
                        )
                )
            }

            // Primary Video Canvas Layer
            if (isSplitScreen) {
                // Split view: Left = Original Raw, Right = AI Master Graded
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(splitSliderPosition)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        if (!clip.customMediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = clip.customMediaUri,
                                contentDescription = "Original Raw Footage",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = drawableResId),
                                contentDescription = "Original Raw Footage",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .padding(8.dp)
                                .align(Alignment.TopStart)
                        ) {
                            Text(
                                text = "RAW SOURCE",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f - splitSliderPosition)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        if (!clip.customMediaUri.isNullOrBlank()) {
                            AsyncImage(
                                model = clip.customMediaUri,
                                contentDescription = "AI Graded Footage",
                                contentScale = ContentScale.Crop,
                                colorFilter = colorFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = drawableResId),
                                contentDescription = "AI Graded Footage",
                                contentScale = ContentScale.Crop,
                                colorFilter = colorFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            color = StudioPrimaryAmber.copy(alpha = 0.95f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .padding(8.dp)
                                .align(Alignment.TopEnd)
                        ) {
                            Text(
                                text = "CAPCUT AI MASTER",
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Interactive Split Slider Line
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val newPos = change.position.x / size.width
                                onSplitSliderChange(newPos.coerceIn(0.05f, 0.95f))
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(3.dp)
                            .align(Alignment.CenterStart)
                            .offset(x = (splitSliderPosition * 340).dp)
                            .background(StudioPrimaryAmber)
                    )
                }
            } else {
                // Full Screen Graded Playback with Scale Transform
                if (!clip.customMediaUri.isNullOrBlank()) {
                    AsyncImage(
                        model = clip.customMediaUri,
                        contentDescription = "Graded Video Clip",
                        contentScale = ContentScale.Crop,
                        colorFilter = colorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = currentScale,
                                scaleY = currentScale
                            )
                    )
                } else {
                    Image(
                        painter = painterResource(id = drawableResId),
                        contentDescription = "Graded Video Clip",
                        contentScale = ContentScale.Crop,
                        colorFilter = colorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = currentScale,
                                scaleY = currentScale
                            )
                    )
                }
            }

            // AI Body Effects Live Shader Layer
            Canvas(modifier = Modifier.fillMaxSize()) {
                val auraIntensity = effects.bodyEffectIntensity / 100f
                when (effects.bodyEffect) {
                    BodyEffectType.GLOWING_AURA_CYAN -> {
                        // Radiant Electric Cyan Pulse
                        val pulse = (kotlin.math.sin(currentPositionMs * 0.008) * 0.2f + 0.8f).toFloat()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF00E5FF).copy(alpha = 0.35f * auraIntensity * pulse),
                                    Color(0xFF00B0FF).copy(alpha = 0.15f * auraIntensity),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.45f),
                                radius = size.minDimension * 0.65f
                            )
                        )
                    }
                    BodyEffectType.NEON_OUTLINE_GOLD -> {
                        // Golden Muscle Striation Glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD700).copy(alpha = 0.30f * auraIntensity),
                                    Color(0xFFFF9100).copy(alpha = 0.12f * auraIntensity),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.42f),
                                radius = size.minDimension * 0.60f
                            )
                        )
                    }
                    BodyEffectType.CYBER_SKELETON -> {
                        // Cyber Kinetic Trail Grid
                        val gridAlpha = 0.25f * auraIntensity
                        drawLine(
                            color = Color(0xFF00FFA3).copy(alpha = gridAlpha),
                            start = Offset(size.width * 0.3f, size.height * 0.2f),
                            end = Offset(size.width * 0.7f, size.height * 0.7f),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawLine(
                            color = Color(0xFF00FFA3).copy(alpha = gridAlpha),
                            start = Offset(size.width * 0.7f, size.height * 0.2f),
                            end = Offset(size.width * 0.3f, size.height * 0.7f),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    else -> {}
                }

                // Retro VHS Scanlines or Film Grain
                if (effects.videoEffect == VideoEffectType.RETRO_VHS_SCANLINES) {
                    val scanSpacing = 6.dp.toPx()
                    var scanY = 0f
                    while (scanY < size.height) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(0f, scanY),
                            end = Offset(size.width, scanY),
                            strokeWidth = 1.dp.toPx()
                        )
                        scanY += scanSpacing
                    }
                }

                // Cinematic Vignette
                if (grading.vignette > 0f) {
                    val radius = size.minDimension * 0.75f
                    val vignetteColor = Color.Black.copy(alpha = (grading.vignette / 100f) * 0.65f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, vignetteColor),
                            center = center,
                            radius = radius
                        ),
                        size = size
                    )
                }
            }

            // CapCut Auto Captions / Dynamic Karaoke Text Layer
            if (activeCaptionSegment != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = (activeCaptionSegment.positionY * 80).dp, start = 16.dp, end = 16.dp)
                ) {
                    when (activeCaptionSegment.style) {
                        CaptionStyle.KARAOKE_GLOW -> {
                            // Karaoke: Word-by-word active glow highlight
                            Row(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                                    .border(1.5.dp, StudioPrimaryAmber.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                activeCaptionSegment.words.forEach { wordObj ->
                                    val isWordActive = currentPositionMs in wordObj.startMs..wordObj.endMs
                                    Text(
                                        text = "${wordObj.word} ",
                                        color = if (isWordActive) Color(0xFFFFEA00) else Color.White.copy(alpha = 0.6f),
                                        fontSize = if (isWordActive) 17.sp else 15.sp,
                                        fontWeight = if (isWordActive) FontWeight.Black else FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }
                        }
                        CaptionStyle.BOLD_YELLOW -> {
                            // Creator Favorite: High-contrast yellow box with punchy black text
                            Surface(
                                color = Color(0xFFFFD600),
                                shape = RoundedCornerShape(6.dp),
                                shadowElevation = 8.dp
                            ) {
                                Text(
                                    text = activeCaptionSegment.fullText,
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        CaptionStyle.NEON_CYAN -> {
                            // Cyber Neon Cyan
                            Surface(
                                color = Color(0xFF001B2E).copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF00E5FF))
                            ) {
                                Text(
                                    text = activeCaptionSegment.fullText,
                                    color = Color(0xFF00E5FF),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        else -> {
                            // Minimal Clean Subtitle
                            Surface(
                                color = Color.Black.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = activeCaptionSegment.fullText,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Motion Title Hook Overlay
            AnimatedVisibility(
                visible = activeText != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp, start = 16.dp, end = 16.dp)
            ) {
                if (activeText != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(
                                Color.Black.copy(alpha = 0.65f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = activeText.text,
                            color = StudioPrimaryAmberLight,
                            fontSize = if (activeText.style == TypographyStyle.BOLD_ATHLETIC) 16.sp else 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 1.5.sp,
                            textAlign = TextAlign.Center
                        )
                        if (activeText.subtitle.isNotBlank()) {
                            Text(
                                text = activeText.subtitle,
                                color = StudioTextPrimary.copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.5.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Picture-in-Picture (PIP) B-Roll Overlay if enabled
            if (directorPlan.pipOverlay.isEnabled && currentPositionMs in directorPlan.pipOverlay.startMs..(directorPlan.pipOverlay.startMs + directorPlan.pipOverlay.durationMs)) {
                Box(
                    modifier = Modifier
                        .size(100.dp, 60.dp)
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, StudioAccentCyanGlow, RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E2430)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PIP: ${directorPlan.pipOverlay.title}",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }

            // Speed Ramp Velocity Badge
            if (playbackSpeed != 1.0f) {
                Surface(
                    color = if (playbackSpeed < 0.85f) StudioAccentPurple.copy(alpha = 0.92f) else StudioWarningOrange.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .shadow(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (playbackSpeed < 1.0f) Icons.Default.SlowMotionVideo else Icons.Default.FastForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${String.format("%.2f", playbackSpeed)}x VELOCITY CURVE",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Platform Safe Guides Indicator (9:16 safe margins)
            if (activeAspectRatio == AspectRatioOption.VERTICAL_9_16) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val topSafe = size.height * 0.08f
                    val bottomSafe = size.height * 0.82f
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(0f, topSafe),
                        end = Offset(size.width, topSafe),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(0f, bottomSafe),
                        end = Offset(size.width, bottomSafe),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // Active LUT & Effect Watermark Badge
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = "${grading.lutPreset.displayName}${if (effects.bodyEffect != BodyEffectType.NONE) " • ${effects.bodyEffect.label.take(12)}" else ""}",
                    color = StudioAccentCyanGlow,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}
