package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.*
import com.example.ui.theme.*

@Composable
fun MultiTrackTimelineView(
    clip: VideoClipSample,
    directorPlan: DirectorPlan,
    currentPositionMs: Long,
    isPlaying: Boolean,
    isSplitScreen: Boolean,
    activeAspectRatio: AspectRatioOption,
    onPlayPauseToggle: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleSplitScreen: () -> Unit,
    onSelectAspectRatio: (AspectRatioOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val durationMs = clip.durationMs.coerceAtLeast(1L)
    val progress = (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(12.dp)
    ) {
        // Timeline Header: Transport Controls & Timecodes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timecode Readout
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = StudioSurfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
                ) {
                    Text(
                        text = formatTimecode(currentPositionMs),
                        color = StudioPrimaryAmberLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = " / ${formatTimecode(durationMs)}",
                    color = StudioTextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            // Transport Buttons: Jog -1 Frame, Play/Pause, Jog +1 Frame, Split-Screen Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Jog Back
                IconButton(
                    onClick = { onSeek((currentPositionMs - 100L).coerceAtLeast(0L)) },
                    modifier = Modifier
                        .size(34.dp)
                        .background(StudioSurfaceVariant, CircleShape)
                        .testTag("jog_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FastRewind,
                        contentDescription = "Jog -1 Frame",
                        tint = StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Master Play/Pause
                IconButton(
                    onClick = onPlayPauseToggle,
                    modifier = Modifier
                        .size(42.dp)
                        .background(StudioPrimaryAmber, CircleShape)
                        .testTag("timeline_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Jog Forward
                IconButton(
                    onClick = { onSeek((currentPositionMs + 100L).coerceAtMost(durationMs)) },
                    modifier = Modifier
                        .size(34.dp)
                        .background(StudioSurfaceVariant, CircleShape)
                        .testTag("jog_forward_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Jog +1 Frame",
                        tint = StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Split Screen Compare Toggle
                FilledIconToggleButton(
                    checked = isSplitScreen,
                    onCheckedChange = { onToggleSplitScreen() },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("split_screen_toggle"),
                    colors = IconButtonDefaults.filledIconToggleButtonColors(
                        containerColor = StudioSurfaceVariant,
                        checkedContainerColor = StudioAccentCyan
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Compare,
                        contentDescription = "Split-Screen Before/After",
                        tint = if (isSplitScreen) Color.Black else StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 5-Track Multi-Layer NLE Timeline Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StudioBackground)
                .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / size.width).coerceIn(0f, 1f)
                        onSeek((ratio * durationMs).toLong())
                    }
                }
                .pointerInput(durationMs) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val ratio = (change.position.x / size.width).coerceIn(0f, 1f)
                        onSeek((ratio * durationMs).toLong())
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val totalW = size.width
                val totalH = size.height

                // Track Y Positions
                val trackVideoY = 4.dp.toPx()
                val trackVideoH = 34.dp.toPx()

                val trackSpeedY = trackVideoY + trackVideoH + 4.dp.toPx()
                val trackSpeedH = 30.dp.toPx()

                val trackAudioY = trackSpeedY + trackSpeedH + 4.dp.toPx()
                val trackAudioH = 32.dp.toPx()

                val trackSfxY = trackAudioY + trackAudioH + 4.dp.toPx()
                val trackSfxH = 20.dp.toPx()

                val trackTextY = trackSfxY + trackSfxH + 4.dp.toPx()
                val trackTextH = 18.dp.toPx()

                // Draw Track 1: Video Track with clip blocks & transition cut markers
                drawRoundRect(
                    color = TrackVideoColor.copy(alpha = 0.25f),
                    topLeft = Offset(0f, trackVideoY),
                    size = Size(totalW, trackVideoH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Draw thumbnail simulated divisions
                val numDivisions = 8
                for (i in 1 until numDivisions) {
                    val divX = totalW * (i.toFloat() / numDivisions)
                    drawLine(
                        color = Color.White.copy(alpha = 0.15f),
                        start = Offset(divX, trackVideoY),
                        end = Offset(divX, trackVideoY + trackVideoH),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                // Transition Markers
                directorPlan.transitions.forEach { tr ->
                    val trX = totalW * (tr.timestampMs.toFloat() / durationMs.toFloat())
                    drawCircle(
                        color = StudioPrimaryAmber,
                        radius = 4.dp.toPx(),
                        center = Offset(trX, trackVideoY + trackVideoH / 2)
                    )
                }

                // Draw Track 2: Speed Ramp Velocity Polyline
                drawRoundRect(
                    color = TrackSpeedColor.copy(alpha = 0.15f),
                    topLeft = Offset(0f, trackSpeedY),
                    size = Size(totalW, trackSpeedH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                val speedPath = Path()
                val ramps = directorPlan.speedRamps.sortedBy { it.timestampMs }
                if (ramps.isNotEmpty()) {
                    ramps.forEachIndexed { i, ramp ->
                        val rX = totalW * (ramp.timestampMs.toFloat() / durationMs.toFloat())
                        // Map 0.4x -> 1.6x multiplier to height
                        val normSpeed = ((ramp.speedMultiplier - 0.4f) / 1.2f).coerceIn(0f, 1f)
                        val rY = trackSpeedY + trackSpeedH - (normSpeed * (trackSpeedH - 4.dp.toPx())) - 2.dp.toPx()
                        if (i == 0) {
                            speedPath.moveTo(0f, rY)
                            speedPath.lineTo(rX, rY)
                        } else {
                            speedPath.lineTo(rX, rY)
                        }
                        // Ramp Node dot
                        drawCircle(
                            color = TrackSpeedColor,
                            radius = 3.5.dp.toPx(),
                            center = Offset(rX, rY)
                        )
                    }
                    val lastX = totalW * (ramps.last().timestampMs.toFloat() / durationMs.toFloat())
                    val lastY = trackSpeedY + trackSpeedH - (((ramps.last().speedMultiplier - 0.4f) / 1.2f) * (trackSpeedH - 4.dp.toPx()))
                    speedPath.lineTo(totalW, lastY)
                    drawPath(
                        path = speedPath,
                        color = TrackSpeedColor,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Draw Track 3: Audio Waveform Bars & Voice Isolation
                drawRoundRect(
                    color = TrackAudioColor.copy(alpha = 0.15f),
                    topLeft = Offset(0f, trackAudioY),
                    size = Size(totalW, trackAudioH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                val numBars = 50
                for (b in 0 until numBars) {
                    val barX = totalW * (b.toFloat() / numBars) + 2.dp.toPx()
                    // Simulated waveform height profile
                    val waveAmp = kotlin.math.abs(kotlin.math.sin(b * 0.45) * 0.7 + kotlin.math.cos(b * 1.2) * 0.3)
                    val barH = (trackAudioH * 0.8f * waveAmp.toFloat()).coerceAtLeast(3.dp.toPx())
                    val barY = trackAudioY + (trackAudioH - barH) / 2
                    drawRect(
                        color = TrackAudioColor.copy(alpha = 0.75f),
                        topLeft = Offset(barX, barY),
                        size = Size(3.dp.toPx(), barH)
                    )
                }

                // Draw Track 4: SFX Cues (Whoosh, Impact Drops)
                drawRoundRect(
                    color = TrackSfxColor.copy(alpha = 0.15f),
                    topLeft = Offset(0f, trackSfxY),
                    size = Size(totalW, trackSfxH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                directorPlan.soundEffects.forEach { sfx ->
                    val sfxX = totalW * (sfx.timestampMs.toFloat() / durationMs.toFloat())
                    drawCircle(
                        color = TrackSfxColor,
                        radius = 4.dp.toPx(),
                        center = Offset(sfxX, trackSfxY + trackSfxH / 2)
                    )
                }

                // Draw Track 5: Motion Typography Overlays
                drawRoundRect(
                    color = TrackTextColor.copy(alpha = 0.15f),
                    topLeft = Offset(0f, trackTextY),
                    size = Size(totalW, trackTextH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                directorPlan.textOverlays.forEach { txt ->
                    val startX = totalW * (txt.startMs.toFloat() / durationMs.toFloat())
                    val endX = totalW * ((txt.startMs + txt.durationMs).toFloat() / durationMs.toFloat()).coerceAtMost(totalW)
                    val txtW = (endX - startX).coerceAtLeast(10.dp.toPx())
                    drawRoundRect(
                        color = TrackTextColor.copy(alpha = 0.75f),
                        topLeft = Offset(startX, trackTextY + 2.dp.toPx()),
                        size = Size(txtW, trackTextH - 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }

                // Master Playhead Needle
                val playheadX = totalW * progress
                drawLine(
                    color = StudioPrimaryAmberLight,
                    start = Offset(playheadX, 0f),
                    end = Offset(playheadX, totalH),
                    strokeWidth = 2.5.dp.toPx()
                )
                // Playhead Head Triangle
                val headPath = Path().apply {
                    moveTo(playheadX - 6.dp.toPx(), 0f)
                    lineTo(playheadX + 6.dp.toPx(), 0f)
                    lineTo(playheadX, 9.dp.toPx())
                    close()
                }
                drawPath(headPath, color = StudioPrimaryAmberLight)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Track Legend & Aspect Ratio Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Track Color Legend
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TrackBadge(label = "Video", color = TrackVideoColor)
                TrackBadge(label = "Speed Ramp", color = TrackSpeedColor)
                TrackBadge(label = "Audio Mix", color = TrackAudioColor)
                TrackBadge(label = "SFX", color = TrackSfxColor)
                TrackBadge(label = "Text", color = TrackTextColor)
            }

            // Aspect Ratio Quick Picker
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                AspectRatioOption.values().forEach { option ->
                    val isSelected = option == activeAspectRatio
                    Surface(
                        color = if (isSelected) StudioPrimaryAmber else StudioSurfaceVariant,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .clickable { onSelectAspectRatio(option) }
                            .testTag("aspect_ratio_${option.label}")
                    ) {
                        Text(
                            text = option.label,
                            color = if (isSelected) Color.Black else StudioTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackBadge(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = StudioTextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatTimecode(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val hundredths = (ms % 1000) / 10
    return String.format("%02d:%02d.%02d", minutes, seconds, hundredths)
}
