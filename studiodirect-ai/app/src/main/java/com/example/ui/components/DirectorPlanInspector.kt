package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.*
import com.example.player.SoundEffectsPlayer
import com.example.ui.theme.*
import com.example.ui.viewmodel.DirectorStudioViewModel
import com.example.ui.viewmodel.StudioTab

@Composable
fun DirectorPlanInspector(
    directorPlan: DirectorPlan,
    activeTab: StudioTab,
    onTabSelected: (StudioTab) -> Unit,
    viewModel: DirectorStudioViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(12.dp)
    ) {
        // Tab Selector Row (Scrollable)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioTab.values().forEach { tab ->
                val isSelected = tab == activeTab
                Surface(
                    color = if (isSelected) StudioPrimaryAmber else StudioSurfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) StudioPrimaryAmberLight else StudioBorder
                    ),
                    modifier = Modifier
                        .clickable { onTabSelected(tab) }
                        .testTag("inspector_tab_${tab.name}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) Color.Black else StudioTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Content Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(max = 280.dp)
                .verticalScroll(rememberScrollState())
        ) {
            when (activeTab) {
                StudioTab.VELOCITY -> VelocityCurvesTab(directorPlan, viewModel)
                StudioTab.CAPTIONS -> AutoCaptionsTab(directorPlan, viewModel)
                StudioTab.EFFECTS -> EffectsCutoutTab(directorPlan, viewModel)
                StudioTab.BEAT_AUDIO -> BeatAudioTab(directorPlan, viewModel)
                StudioTab.COLOR_GRADE -> ColorGradeTab(directorPlan, viewModel)
                StudioTab.KEYFRAMES_PIP -> KeyframesPipTab(directorPlan, viewModel)
                StudioTab.QC_INSPECTOR -> QcInspectorTab(directorPlan)
            }
        }
    }
}

// ----------------------------------------------------
// 1. Velocity & Speed Curves Tab
// ----------------------------------------------------
@Composable
private fun VelocityCurvesTab(plan: DirectorPlan, viewModel: DirectorStudioViewModel) {
    val velocityConfig = plan.velocityConfig

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "⚡ CAPCUT VELOCITY SPEED CURVES",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = "AI computes smooth Bezier curves with optical flow frame interpolation.",
            color = StudioTextMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Preset chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VelocityPreset.values().forEach { preset ->
                val isSelected = velocityConfig.preset == preset
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setVelocityPreset(preset) },
                    label = {
                        Text(
                            text = preset.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioAccentPurple,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("velocity_preset_${preset.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Optical Flow & Motion Blur Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = velocityConfig.opticalFlowEnabled,
                    onCheckedChange = { viewModel.toggleOpticalFlow() },
                    colors = CheckboxDefaults.colors(checkedColor = StudioAccentCyan)
                )
                Text(
                    text = "AI Optical Flow 60fps Smooth Slow-Mo",
                    color = StudioTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Motion Blur Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Motion Blur: ${velocityConfig.motionBlurAmount.toInt()}%",
                color = StudioTextMuted,
                fontSize = 11.sp,
                modifier = Modifier.width(110.dp)
            )
            Slider(
                value = velocityConfig.motionBlurAmount,
                onValueChange = { viewModel.setMotionBlur(it) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = StudioAccentPurple,
                    activeTrackColor = StudioAccentPurple
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Speed Nodes Readout
        plan.speedRamps.forEach { ramp ->
            Surface(
                color = StudioSurfaceVariant,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatMs(ramp.timestampMs)} — ${ramp.label}",
                        color = StudioTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${String.format("%.2f", ramp.speedMultiplier)}x Velocity",
                        color = if (ramp.speedMultiplier < 1.0f) StudioAccentPurpleLight else StudioWarningOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 2. Auto Captions Tab
// ----------------------------------------------------
@Composable
private fun AutoCaptionsTab(plan: DirectorPlan, viewModel: DirectorStudioViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "💬 AI AUTO CAPTIONS & KARAOKE STYLES",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            text = "Synchronized speech-to-text with viral word-by-word glow highlights.",
            color = StudioTextMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Caption Style Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CaptionStyle.values().forEach { style ->
                val isSelected = plan.autoCaptions.firstOrNull()?.style == style
                Surface(
                    color = if (isSelected) StudioPrimaryAmber else StudioSurfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) StudioPrimaryAmberLight else StudioBorder
                    ),
                    modifier = Modifier
                        .clickable { viewModel.setCaptionStyle(style) }
                        .testTag("caption_style_${style.name}")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = style.label,
                            color = if (isSelected) Color.Black else StudioTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = style.badge,
                            color = if (isSelected) Color.Black.copy(alpha = 0.7f) else StudioTextMuted,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active Captions Segments List
        plan.autoCaptions.forEach { seg ->
            Surface(
                color = StudioSurfaceVariant,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatMs(seg.startMs)} → ${formatMs(seg.endMs)}",
                            color = StudioAccentCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${seg.words.size} Words",
                            color = StudioTextMuted,
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"${seg.fullText}\"",
                        color = StudioTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 3. FX & Cutout Tab
// ----------------------------------------------------
@Composable
private fun EffectsCutoutTab(plan: DirectorPlan, viewModel: DirectorStudioViewModel) {
    val effects = plan.effectsCutout

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🪄 AI BODY EFFECTS & SMART BACKGROUND CUTOUT",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Body Effects Picker
        Text(
            text = "Body Effects:",
            color = StudioTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BodyEffectType.values().forEach { bodyEff ->
                val isSelected = effects.bodyEffect == bodyEff
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setBodyEffect(bodyEff) },
                    label = {
                        Text(
                            text = "${bodyEff.icon} ${bodyEff.label}",
                            fontSize = 10.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioAccentCyan,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.testTag("body_effect_${bodyEff.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Video Effects Picker
        Text(
            text = "Video Effects:",
            color = StudioTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VideoEffectType.values().forEach { vidEff ->
                val isSelected = effects.videoEffect == vidEff
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setVideoEffect(vidEff) },
                    label = {
                        Text(
                            text = "${vidEff.icon} ${vidEff.label}",
                            fontSize = 10.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioAccentPurple,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("video_effect_${vidEff.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Background Cutout & Virtual Studio Backdrop
        Text(
            text = "AI Background Cutout Mode:",
            color = StudioTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BackgroundCutoutMode.values().forEach { mode ->
                val isSelected = effects.cutoutMode == mode
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setCutoutMode(mode) },
                    label = {
                        Text(
                            text = mode.label,
                            fontSize = 10.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioPrimaryAmber,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.testTag("cutout_mode_${mode.name}")
                )
            }
        }
    }
}

// ----------------------------------------------------
// 4. Beat Sync & Audio Tab
// ----------------------------------------------------
@Composable
private fun BeatAudioTab(plan: DirectorPlan, viewModel: DirectorStudioViewModel) {
    val audio = plan.audioMix
    val beat = plan.beatSync

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🎵 BEAT SYNC & STUDIO VOICE ISOLATION",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Beat Sync Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = beat.isBeatSyncActive,
                    onCheckedChange = { viewModel.toggleBeatSync() },
                    colors = CheckboxDefaults.colors(checkedColor = StudioPrimaryAmber)
                )
                Text(
                    text = "Auto Beat Sync (${beat.detectedBpm} BPM)",
                    color = StudioTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                color = StudioSurfaceVariant,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "${beat.beatMarkersMs.size} Drop Points",
                    color = StudioAccentCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        // Voice Isolation & Auto Ducking
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = audio.voiceIsolation,
                    onCheckedChange = { viewModel.toggleVoiceIsolation() },
                    colors = CheckboxDefaults.colors(checkedColor = StudioAccentCyan)
                )
                Text(
                    text = "AI Voice Isolation (-15dB Gate)",
                    color = StudioTextPrimary,
                    fontSize = 11.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = audio.autoDuckingOnSpeech,
                    onCheckedChange = { viewModel.toggleAutoDucking() },
                    colors = CheckboxDefaults.colors(checkedColor = StudioAccentCyan)
                )
                Text(
                    text = "Auto-Ducking",
                    color = StudioTextPrimary,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Voice Pitch Changer Presets
        Text(
            text = "AI Voice Changer Style:",
            color = StudioTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VoicePitchPreset.values().forEach { preset ->
                val isSelected = audio.voicePitchPreset == preset
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.setVoicePitchPreset(preset) },
                    label = {
                        Text(
                            text = preset.label,
                            fontSize = 10.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioAccentCyan,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Sound FX Pad
        Text(
            text = "Interactive SFX Sound Pad:",
            color = StudioTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SfxType.values().forEach { sfx ->
                Button(
                    onClick = { SoundEffectsPlayer.playSfx(sfx, 0.9f) },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioSurfaceVariant),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("sfx_pad_${sfx.name}")
                ) {
                    Text(
                        text = "${sfx.icon} ${sfx.label}",
                        color = StudioTextPrimary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 5. Filters & LUTs Tab
// ----------------------------------------------------
@Composable
private fun ColorGradeTab(plan: DirectorPlan, viewModel: DirectorStudioViewModel) {
    val grading = plan.colorGrading

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🎨 CAPCUT TRENDING LUTS & HSL COLOR GRADING",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // LUT Presets Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LutPreset.values().forEach { lut ->
                val isSelected = grading.lutPreset == lut
                Surface(
                    color = if (isSelected) StudioPrimaryAmber else StudioSurfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) StudioPrimaryAmberLight else StudioBorder
                    ),
                    modifier = Modifier
                        .clickable { viewModel.setLutPreset(lut) }
                        .testTag("lut_preset_${lut.name}")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(
                            text = lut.displayName,
                            color = if (isSelected) Color.Black else StudioTextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lut.category,
                            color = if (isSelected) Color.Black.copy(alpha = 0.7f) else StudioTextMuted,
                            fontSize = 8.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Fine Tuning Sliders
        ColorSliderRow(
            label = "Sharpening / Muscle Cuts",
            value = grading.sharpening,
            range = 0f..100f,
            onValueChange = { viewModel.updateColorGrading { c -> c.copy(sharpening = it) } }
        )
        ColorSliderRow(
            label = "Contrast",
            value = grading.contrast,
            range = -50f..50f,
            onValueChange = { viewModel.updateColorGrading { c -> c.copy(contrast = it) } }
        )
        ColorSliderRow(
            label = "Highlights Roll-off",
            value = grading.highlights,
            range = -50f..50f,
            onValueChange = { viewModel.updateColorGrading { c -> c.copy(highlights = it) } }
        )
        ColorSliderRow(
            label = "Shadows Lift",
            value = grading.shadows,
            range = -50f..50f,
            onValueChange = { viewModel.updateColorGrading { c -> c.copy(shadows = it) } }
        )
        ColorSliderRow(
            label = "35mm Film Grain",
            value = grading.filmGrain,
            range = 0f..100f,
            onValueChange = { viewModel.updateColorGrading { c -> c.copy(filmGrain = it) } }
        )
    }
}

@Composable
private fun ColorSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ${value.toInt()}",
            color = StudioTextSecondary,
            fontSize = 10.sp,
            modifier = Modifier.width(140.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = StudioPrimaryAmber,
                activeTrackColor = StudioPrimaryAmber
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

// ----------------------------------------------------
// 6. Motion & PIP Tab
// ----------------------------------------------------
@Composable
private fun KeyframesPipTab(plan: DirectorPlan, viewModel: DirectorStudioViewModel) {
    val kf = plan.keyframes
    val pip = plan.pipOverlay

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🎯 KEYFRAME MOTION & PIP OVERLAYS",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Dynamic Punch-in
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = kf.dynamicPunchIn,
                    onCheckedChange = { viewModel.toggleDynamicPunchIn() },
                    colors = CheckboxDefaults.colors(checkedColor = StudioAccentCyan)
                )
                Text(
                    text = "Dynamic Keyframe Punch-In Zoom",
                    color = StudioTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // PIP B-Roll Overlay
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = pip.isEnabled,
                    onCheckedChange = { viewModel.togglePipOverlay(it) },
                    colors = CheckboxDefaults.colors(checkedColor = StudioAccentPurple)
                )
                Text(
                    text = "Enable B-Roll PIP Overlay (${pip.title})",
                    color = StudioTextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (pip.isEnabled) {
            Text(
                text = "PIP Blend Mode:",
                color = StudioTextSecondary,
                fontSize = 11.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PipBlendMode.values().forEach { mode ->
                    val isSelected = pip.blendMode == mode
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setPipBlendMode(mode) },
                        label = { Text(mode.label, fontSize = 10.sp) }
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 7. QC Inspector Tab
// ----------------------------------------------------
@Composable
private fun QcInspectorTab(plan: DirectorPlan) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🛡️ QUALITY CONTROL & ANATOMY LOCK INSPECTION",
            color = StudioPrimaryAmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        plan.qualityChecks.forEach { qc ->
            Surface(
                color = StudioSurfaceVariant,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (qc.isPassed) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (qc.isPassed) StudioSuccessGreen else StudioWarningOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = qc.label,
                            color = StudioTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = qc.detail,
                            color = StudioTextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val sec = ms / 1000f
    return String.format("%.1fs", sec)
}
