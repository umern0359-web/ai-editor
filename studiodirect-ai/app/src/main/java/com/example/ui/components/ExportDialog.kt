package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.models.VideoFrameRate
import com.example.models.VideoResolution
import com.example.ui.theme.*

@Composable
fun ExportDialog(
    isExporting: Boolean,
    exportProgress: Float,
    exportedArtifact: String?,
    onStartExport: (VideoResolution, VideoFrameRate) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedRes by remember { mutableStateOf(VideoResolution.UHD_4K) }
    var selectedFps by remember { mutableStateOf(VideoFrameRate.FPS_60) }

    Dialog(onDismissRequest = { if (!isExporting) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("export_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = StudioPrimaryAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "STUDIO POST-PRODUCTION EXPORT",
                            color = StudioTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    if (!isExporting) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = StudioTextSecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = StudioBorder)

                if (exportedArtifact != null) {
                    // Export Completed Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(StudioSurfaceVariant, RoundedCornerShape(10.dp))
                            .border(1.dp, StudioSuccessGreen, RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(StudioSuccessGreen.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StudioSuccessGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "EXPORT COMPLETE & VERIFIED",
                            color = StudioSuccessGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = exportedArtifact,
                            color = StudioTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = "Preservation locks active: 100% Raw Anatomy & Micro-Contrast preserved.",
                            color = StudioTextMuted,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioSuccessGreen,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text("DONE & RETURN TO STUDIO", fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (isExporting) {
                    // Rendering Progress Animation
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { exportProgress },
                            color = StudioPrimaryAmber,
                            strokeWidth = 6.dp,
                            modifier = Modifier.size(64.dp)
                        )

                        Text(
                            text = "RENDERING DIRECTOR CUT (${(exportProgress * 100).toInt()}%)",
                            color = StudioPrimaryAmberLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            text = when {
                                exportProgress < 0.25f -> "Rasterizing Cinematic LUT & Micro-Sharpening..."
                                exportProgress < 0.55f -> "Interpolating Dynamic Speed Ramp Velocity Curves..."
                                exportProgress < 0.80f -> "Mixing Audio Waveform, Voice Isolation & SFX Cues..."
                                else -> "Executing 15-Point Quality Control & MP4 Packaging..."
                            },
                            color = StudioTextSecondary,
                            fontSize = 10.sp
                        )

                        LinearProgressIndicator(
                            progress = { exportProgress },
                            color = StudioPrimaryAmber,
                            trackColor = StudioSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                    }
                } else {
                    // Export Configurations Selection
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "EXPORT RESOLUTION:",
                            color = StudioTextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VideoResolution.values().forEach { res ->
                                val isSelected = res == selectedRes
                                Surface(
                                    color = if (isSelected) StudioPrimaryAmber.copy(alpha = 0.2f) else StudioSurfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) StudioPrimaryAmber else StudioBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedRes = res }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = res.label.take(2) + if (res == VideoResolution.UHD_4K) "K" else "",
                                            color = if (isSelected) StudioPrimaryAmberLight else StudioTextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${res.width}p",
                                            color = StudioTextMuted,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "FRAME RATE (FPS):",
                            color = StudioTextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VideoFrameRate.values().forEach { fps ->
                                val isSelected = fps == selectedFps
                                Surface(
                                    color = if (isSelected) StudioAccentCyan.copy(alpha = 0.2f) else StudioSurfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) StudioAccentCyan else StudioBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedFps = fps }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "${fps.fps} FPS",
                                            color = if (isSelected) StudioAccentCyanGlow else StudioTextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { onStartExport(selectedRes, selectedFps) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioPrimaryAmber,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_export_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.MovieCreation, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "RENDER & EXPORT MASTER",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
