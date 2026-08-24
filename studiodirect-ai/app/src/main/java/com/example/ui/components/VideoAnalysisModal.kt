package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.window.Dialog
import com.example.models.VideoClipSample
import com.example.ui.theme.*

@Composable
fun VideoAnalysisModal(
    clip: VideoClipSample,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("video_analysis_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Modal Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = StudioAccentCyanGlow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SOURCE VIDEO ANALYSIS",
                            color = StudioTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = StudioTextSecondary
                        )
                    }
                }

                HorizontalDivider(color = StudioBorder)

                // Technical Specs Grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalysisBadge(label = "Resolution", value = clip.resolution.label, modifier = Modifier.weight(1f))
                    AnalysisBadge(label = "Frame Rate", value = clip.frameRate.label, modifier = Modifier.weight(1f))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnalysisBadge(label = "Duration", value = "${clip.durationMs / 1000}s Total", modifier = Modifier.weight(1f))
                    AnalysisBadge(label = "Category", value = clip.category, modifier = Modifier.weight(1f))
                }

                // AI Motion & Subject Tracking
                AnalysisSection(
                    title = "DETECTED SUBJECT & ACTION",
                    content = clip.detectedSubject,
                    icon = Icons.Default.Person
                )

                AnalysisSection(
                    title = "MOTION & VELOCITY HEATMAP",
                    content = clip.detectedMotion,
                    icon = Icons.Default.Speed
                )

                AnalysisSection(
                    title = "RAW EXPOSURE & DYNAMIC RANGE",
                    content = clip.rawExposureStatus,
                    icon = Icons.Default.WbSunny
                )

                AnalysisSection(
                    title = "OPTIMIZED HOOK (0-3s RETENTION)",
                    content = clip.hookDescription,
                    icon = Icons.Default.Bolt,
                    accentColor = StudioPrimaryAmberLight
                )

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryAmber, contentColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("CLOSE INSPECTOR", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AnalysisBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = StudioSurfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = label, color = StudioTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Medium)
            Text(text = value, color = StudioTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AnalysisSection(
    title: String,
    content: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color = StudioAccentCyanGlow
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurfaceVariant, RoundedCornerShape(8.dp))
            .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = content, color = StudioTextPrimary, fontSize = 11.sp, lineHeight = 15.sp)
    }
}
