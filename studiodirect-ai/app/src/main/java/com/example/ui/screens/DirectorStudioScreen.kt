package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.models.SampleClipsData
import com.example.models.VideoClipSample
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.DirectorStudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectorStudioScreen(
    viewModel: DirectorStudioViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            StudioTopBar(
                availableClips = uiState.availableClips,
                selectedClip = uiState.selectedClip,
                onClipSelected = { viewModel.selectClip(it) },
                onOpenBrowseMedia = { viewModel.toggleBrowseMediaDialog(true) },
                onOpenInspector = { viewModel.toggleVideoInspector(true) },
                onSaveProject = { viewModel.saveCurrentProject() },
                onOpenProjects = { viewModel.toggleProjectsDrawer(true) },
                onOpenExport = { viewModel.toggleExportDialog(true) }
            )
        },
        containerColor = StudioBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Import Notification Banner (if newly imported file)
            if (uiState.importNotification != null) {
                Surface(
                    color = StudioAccentCyan.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioAccentCyanGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StudioAccentCyanGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${uiState.importNotification} • AI Director Plan Ready",
                                color = StudioTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { viewModel.dismissImportNotification() },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = StudioTextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 1. Central Video Monitor (Real-time Color Matrix & Motion Titles)
            VideoPlayerView(
                clip = uiState.selectedClip,
                directorPlan = uiState.directorPlan,
                currentPositionMs = uiState.currentPositionMs,
                playbackSpeed = uiState.currentPlaybackSpeed,
                isSplitScreen = uiState.isSplitScreenCompare,
                splitSliderPosition = uiState.splitScreenSliderPosition,
                activeAspectRatio = uiState.activeAspectRatio,
                onSplitSliderChange = { viewModel.updateSplitSlider(it) }
            )

            // 2. Multi-Track NLE Timeline Canvas
            MultiTrackTimelineView(
                clip = uiState.selectedClip,
                directorPlan = uiState.directorPlan,
                currentPositionMs = uiState.currentPositionMs,
                isPlaying = uiState.isPlaying,
                isSplitScreen = uiState.isSplitScreenCompare,
                activeAspectRatio = uiState.activeAspectRatio,
                onPlayPauseToggle = { viewModel.togglePlayPause() },
                onSeek = { viewModel.seekTo(it) },
                onToggleSplitScreen = { viewModel.toggleSplitScreen() },
                onSelectAspectRatio = { viewModel.setAspectRatio(it) }
            )

            // 3. Preservation Locks Strip (Face, Body, Skin, Cuts, Product, Background)
            PreservationLockBar(
                locks = uiState.directorPlan.activeLocks,
                onToggleLock = { viewModel.toggleLock(it) }
            )

            // 4. Natural Language Instruction Input & Fast Correction Loops
            DirectorInstructionInput(
                promptText = uiState.promptInputText,
                isGenerating = uiState.isPromptGenerating,
                selectedIntensity = uiState.selectedIntensity,
                onPromptChange = { viewModel.updatePromptInput(it) },
                onSubmitPrompt = { viewModel.submitInstruction(it) },
                onApplyCorrection = { viewModel.applyCorrection(it) },
                onSelectIntensity = { viewModel.setIntensity(it) }
            )

            // 5. Senior Director Plan Inspector (Velocity, Captions, Effects, Beat Sync, LUTs, Motion, QC)
            DirectorPlanInspector(
                directorPlan = uiState.directorPlan,
                activeTab = uiState.activeTab,
                onTabSelected = { viewModel.setTab(it) },
                viewModel = viewModel
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Modals & Dialogs
        if (uiState.showVideoInspector) {
            VideoAnalysisModal(
                clip = uiState.selectedClip,
                onDismiss = { viewModel.toggleVideoInspector(false) }
            )
        }

        if (uiState.showExportDialog) {
            ExportDialog(
                isExporting = uiState.isExporting,
                exportProgress = uiState.exportProgress,
                exportedArtifact = uiState.exportedArtifactTitle,
                onStartExport = { res, fps -> viewModel.startExportSimulation(res, fps) },
                onDismiss = { viewModel.toggleExportDialog(false) }
            )
        }

        if (uiState.showProjectsDrawer) {
            ProjectLibraryModal(
                savedProjects = savedProjects,
                onSelectProject = { viewModel.loadSavedProject(it) },
                onDismiss = { viewModel.toggleProjectsDrawer(false) }
            )
        }

        if (uiState.showBrowseMediaDialog) {
            BrowseMediaModal(
                availableClips = uiState.availableClips,
                selectedClipId = uiState.selectedClip.id,
                onImportMedia = { uri, name, mimeType ->
                    viewModel.importCustomMedia(uri, name, mimeType)
                },
                onSelectClip = { viewModel.selectClip(it) },
                onRemoveClip = { viewModel.removeCustomClip(it) },
                onDismiss = { viewModel.toggleBrowseMediaDialog(false) }
            )
        }
    }
}

@Composable
private fun StudioTopBar(
    availableClips: List<VideoClipSample>,
    selectedClip: VideoClipSample,
    onClipSelected: (VideoClipSample) -> Unit,
    onOpenBrowseMedia: () -> Unit,
    onOpenInspector: () -> Unit,
    onSaveProject: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenExport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(1.dp, StudioBorder)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Brand Identity
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(StudioPrimaryAmber, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MovieFilter,
                        contentDescription = "CinePost Logo",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "CINEPOST AI",
                        color = StudioTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "DIRECTOR POST-PRODUCTION ENGINE",
                        color = StudioPrimaryAmberLight,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            // Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Browse / Import Media File Button
                Button(
                    onClick = onOpenBrowseMedia,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioAccentCyan.copy(alpha = 0.2f),
                        contentColor = StudioAccentCyanGlow
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioAccentCyanGlow.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("open_browse_media_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Browse Media",
                        tint = StudioAccentCyanGlow,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BROWSE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Source Inspector Button
                IconButton(
                    onClick = onOpenInspector,
                    modifier = Modifier
                        .size(32.dp)
                        .background(StudioSurfaceVariant, CircleShape)
                        .testTag("open_source_inspector_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Inspect Source Footage",
                        tint = StudioAccentCyanGlow,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Save Project Button
                IconButton(
                    onClick = onSaveProject,
                    modifier = Modifier
                        .size(32.dp)
                        .background(StudioSurfaceVariant, CircleShape)
                        .testTag("save_project_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = "Save Project",
                        tint = StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Open Library Button
                IconButton(
                    onClick = onOpenProjects,
                    modifier = Modifier
                        .size(32.dp)
                        .background(StudioSurfaceVariant, CircleShape)
                        .testTag("open_library_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = "Saved Projects",
                        tint = StudioTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Export Button
                Button(
                    onClick = onOpenExport,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioPrimaryAmber,
                        contentColor = Color.Black
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("open_export_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "EXPORT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Clip Switcher Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Browse File Action Chip
            Surface(
                color = StudioAccentCyan.copy(alpha = 0.18f),
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioAccentCyanGlow),
                modifier = Modifier
                    .clickable { onOpenBrowseMedia() }
                    .testTag("browse_file_chip")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Browse New File",
                        tint = StudioAccentCyanGlow,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BROWSE FILE",
                        color = StudioAccentCyanGlow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            availableClips.forEach { clip ->
                val isSelected = clip.id == selectedClip.id
                Surface(
                    color = if (isSelected) StudioPrimaryAmber.copy(alpha = 0.2f) else StudioSurfaceVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) StudioPrimaryAmber else StudioBorder
                    ),
                    modifier = Modifier
                        .clickable { onClipSelected(clip) }
                        .testTag("clip_select_${clip.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (isSelected) StudioPrimaryAmber
                                    else if (clip.isCustomImport) StudioAccentCyanGlow
                                    else StudioTextMuted,
                                    CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (clip.isCustomImport) "📁 ${clip.title.take(14)}" else "${clip.title} • ${clip.resolution.label.take(2)}",
                            color = if (isSelected) StudioPrimaryAmberLight else StudioTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (clip.isCustomImport) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Surface(
                                color = StudioAccentCyan.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Text(
                                    text = "USER",
                                    color = StudioAccentCyanGlow,
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
