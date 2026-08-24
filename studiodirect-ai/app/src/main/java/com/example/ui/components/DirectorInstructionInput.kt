package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.EditingIntensity
import com.example.ui.theme.*

@Composable
fun DirectorInstructionInput(
    promptText: String,
    isGenerating: Boolean,
    selectedIntensity: EditingIntensity,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onApplyCorrection: (String) -> Unit,
    onSelectIntensity: (EditingIntensity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .padding(12.dp)
    ) {
        // Natural Language Instruction Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = promptText,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "CapCut AI: Type instructions (Urdu, Hindi, English, Slang)...",
                        color = StudioTextMuted,
                        fontSize = 12.sp
                    )
                },
                trailingIcon = {
                    if (promptText.isNotBlank()) {
                        IconButton(onClick = { onPromptChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = StudioTextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("director_prompt_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StudioPrimaryAmber,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = StudioTextPrimary,
                    unfocusedTextColor = StudioTextPrimary,
                    focusedContainerColor = StudioBackground,
                    unfocusedContainerColor = StudioBackground
                ),
                maxLines = 2
            )

            Spacer(modifier = Modifier.width(8.dp))

            // AI Direct Button
            Button(
                onClick = { onSubmitPrompt(promptText) },
                enabled = promptText.isNotBlank() && !isGenerating,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioPrimaryAmber,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("submit_director_instruction_button")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Direct Video",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AI EDIT",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Intensity Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "INTENSITY:",
                color = StudioTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            EditingIntensity.values().forEach { intensity ->
                val isSelected = intensity == selectedIntensity
                Surface(
                    color = if (isSelected) StudioPrimaryAmber.copy(alpha = 0.2f) else StudioSurfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) StudioPrimaryAmber else StudioBorder
                    ),
                    modifier = Modifier
                        .clickable { onSelectIntensity(intensity) }
                        .testTag("intensity_${intensity.level}")
                ) {
                    Text(
                        text = "L${intensity.level} ${intensity.title.substringAfter("— ")}",
                        color = if (isSelected) StudioPrimaryAmberLight else StudioTextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // CapCut AI Feature Prompt Presets
        Text(
            text = "CAPCUT AI PROMPT PRESETS (URDU / ENGLISH):",
            color = StudioTextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PromptPresetChip(
                label = "⚡ CapCut Velocity + Slow-Mo",
                prompt = "CapCut style velocity edit: 1.4x rush into 0.38x optical flow slow-mo at apex with motion blur.",
                onClick = { onSubmitPrompt(it) }
            )
            PromptPresetChip(
                label = "💬 Viral Karaoke Captions",
                prompt = "Add viral TikTok karaoke auto captions with glowing yellow font and word by word timing.",
                onClick = { onSubmitPrompt(it) }
            )
            PromptPresetChip(
                label = "🪄 Cyan Body Aura + RGB Glitch",
                prompt = "Add electric cyan body aura effect and RGB split glitch on bass drop.",
                onClick = { onSubmitPrompt(it) }
            )
            PromptPresetChip(
                label = "🏙️ Remove BG -> Virtual Studio",
                prompt = "Remove background with AI cutout and replace with dark gym virtual studio backdrop.",
                onClick = { onSubmitPrompt(it) }
            )
            PromptPresetChip(
                label = "💪 Dark Gym + Cuts Graded",
                prompt = "Dark gym cinematic grade. Keep my body and face exact, make muscle cuts visible.",
                onClick = { onSubmitPrompt(it) }
            )
            PromptPresetChip(
                label = "✨ Video ko aesthetic bana do",
                prompt = "Video ko aesthetic bana do with cinematic contrast, warm tones and smooth pacing.",
                onClick = { onSubmitPrompt(it) }
            )
            PromptPresetChip(
                label = "💎 Clean Luxury Product Ad",
                prompt = "Clean luxury commercial edit with crisp lighting, auto ducking, and deep bass impact.",
                onClick = { onSubmitPrompt(it) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // User Correction Loop Section (Priority 1)
        Text(
            text = "USER CORRECTION LOOP (HIGH PRIORITY):",
            color = StudioAccentCyanGlow,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CorrectionChip(
                label = "⚠️ Face change ho gaya",
                correctionPrompt = "Face change ho gaya! Strictly restore 100% original facial structure and natural skin.",
                onClick = { onApplyCorrection(it) }
            )
            CorrectionChip(
                label = "☀️ Bohat zyada white",
                correctionPrompt = "Bohat zyada white ho gaya. Reduce skin brightness and roll-off highlights.",
                onClick = { onApplyCorrection(it) }
            )
            CorrectionChip(
                label = "🌿 Natural nahi lag raha",
                correctionPrompt = "Natural nahi lag raha. Reduce artificial processing and restore organic tone.",
                onClick = { onApplyCorrection(it) }
            )
            CorrectionChip(
                label = "💪 Cuts cover ho gaye",
                correctionPrompt = "Cuts cover ho gaye! Enhance micro-contrast to show natural muscle definition.",
                onClick = { onApplyCorrection(it) }
            )
            CorrectionChip(
                label = "🏙️ Background acha nahi",
                correctionPrompt = "Background acha nahi lag raha. Replace background with virtual studio while preserving subject.",
                onClick = { onApplyCorrection(it) }
            )
        }
    }
}

@Composable
private fun PromptPresetChip(
    label: String,
    prompt: String,
    onClick: (String) -> Unit
) {
    Surface(
        color = StudioSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.clickable { onClick(prompt) }
    ) {
        Text(
            text = label,
            color = StudioTextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CorrectionChip(
    label: String,
    correctionPrompt: String,
    onClick: (String) -> Unit
) {
    Surface(
        color = StudioAccentCyan.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioAccentCyan.copy(alpha = 0.4f)),
        modifier = Modifier.clickable { onClick(correctionPrompt) }
    ) {
        Text(
            text = label,
            color = StudioAccentCyanGlow,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
