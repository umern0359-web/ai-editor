package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiDirectorService
import com.example.ai.LocalDirectorEngine
import com.example.data.db.AppDatabase
import com.example.data.db.ProjectEntity
import com.example.data.repository.ProjectRepository
import com.example.models.*
import com.example.player.SoundEffectsPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class StudioUiState(
    val availableClips: List<VideoClipSample> = SampleClipsData.sampleClips,
    val selectedClip: VideoClipSample = SampleClipsData.sampleClips[0],
    val directorPlan: DirectorPlan = DirectorPlan.defaultPlan(),
    val currentPositionMs: Long = 0L,
    val isPlaying: Boolean = false,
    val currentPlaybackSpeed: Float = 1.0f,
    val isSplitScreenCompare: Boolean = false,
    val splitScreenSliderPosition: Float = 0.5f, // 0.0 to 1.0
    val isPromptGenerating: Boolean = false,
    val promptInputText: String = "",
    val activeAspectRatio: AspectRatioOption = AspectRatioOption.VERTICAL_9_16,
    val selectedIntensity: EditingIntensity = EditingIntensity.LEVEL_3_CINEMATIC,
    val showVideoInspector: Boolean = false,
    val showExportDialog: Boolean = false,
    val showBrowseMediaDialog: Boolean = false,
    val importNotification: String? = null,
    val exportProgress: Float = 0f,
    val isExporting: Boolean = false,
    val exportedArtifactTitle: String? = null,
    val showProjectsDrawer: Boolean = false,
    val isAudioMuted: Boolean = false,
    val lastTriggeredSfxId: String? = null,
    val activeTab: StudioTab = StudioTab.VELOCITY
)

enum class StudioTab(val label: String, val iconBadge: String) {
    VELOCITY("⚡ Velocity Curves", "Pacing"),
    CAPTIONS("💬 Auto Captions", "Viral Text"),
    EFFECTS("🪄 FX & Cutout", "AI Magic"),
    BEAT_AUDIO("🎵 Beat & Audio", "Sound"),
    COLOR_GRADE("🎨 Filters & LUTs", "Color"),
    KEYFRAMES_PIP("🎯 Motion & PIP", "Camera"),
    QC_INSPECTOR("🛡️ Quality (QC)", "Verify")
}

class DirectorStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ProjectRepository(database.projectDao())
    private val geminiService = GeminiDirectorService()

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    val savedProjects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var playbackJob: Job? = null

    init {
        selectClip(SampleClipsData.sampleClips[0])
    }

    fun selectClip(clip: VideoClipSample) {
        val initialPlan = LocalDirectorEngine.analyzeAndDirect(
            userPrompt = clip.samplePrompt,
            selectedClip = clip,
            currentLocks = clip.initialLocks,
            requestedIntensity = EditingIntensity.LEVEL_3_CINEMATIC
        )
        _uiState.update {
            it.copy(
                selectedClip = clip,
                directorPlan = initialPlan,
                currentPositionMs = 0L,
                isPlaying = false,
                promptInputText = clip.samplePrompt
            )
        }
    }

    fun importCustomMedia(uri: android.net.Uri, displayName: String? = null, mimeType: String? = null) {
        val cleanName = displayName?.takeIf { it.isNotBlank() } ?: "User_Clip_${System.currentTimeMillis() % 10000}"
        val isVideo = mimeType?.startsWith("video") == true || 
            cleanName.endsWith(".mp4", ignoreCase = true) || 
            cleanName.endsWith(".mov", ignoreCase = true) || 
            cleanName.endsWith(".mkv", ignoreCase = true)
        
        val customClip = VideoClipSample(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = cleanName.substringBeforeLast("."),
            category = if (isVideo) "User Footage / Video" else "User Media / Photo",
            durationMs = 12000L,
            resolution = VideoResolution.FHD_1080P,
            frameRate = VideoFrameRate.FPS_30,
            thumbnailDrawableName = "",
            detectedSubject = "Imported Media: $cleanName",
            detectedMotion = "Dynamic pacing, motion action, subject tracking",
            hookDescription = "Opening hook moment with dynamic pacing",
            rawExposureStatus = "Imported raw color profile",
            samplePrompt = "CapCut style velocity edit: 1.4x rush into 0.38x optical flow slow-mo with auto captions, beat sync cuts, and cinematic grade.",
            initialLocks = PreservationLocks(
                faceLock = true,
                bodyLock = true,
                skinLock = true,
                cutsLock = true,
                clothingLock = true,
                productLock = true,
                backgroundLock = false
            ),
            customMediaUri = uri.toString(),
            isCustomImport = true
        )

        val updatedList = _uiState.value.availableClips + customClip
        _uiState.update {
            it.copy(
                availableClips = updatedList,
                importNotification = "Imported: $cleanName",
                showBrowseMediaDialog = false
            )
        }
        selectClip(customClip)
    }

    fun toggleBrowseMediaDialog(show: Boolean) {
        _uiState.update { it.copy(showBrowseMediaDialog = show) }
    }

    fun dismissImportNotification() {
        _uiState.update { it.copy(importNotification = null) }
    }

    fun removeCustomClip(clipId: String) {
        val updatedList = _uiState.value.availableClips.filter { it.id != clipId }
        val fallbackClip = updatedList.firstOrNull() ?: SampleClipsData.sampleClips[0]
        _uiState.update { it.copy(availableClips = updatedList) }
        if (_uiState.value.selectedClip.id == clipId) {
            selectClip(fallbackClip)
        }
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlaying = true) }

        playbackJob = viewModelScope.launch {
            val updateInterval = 25L // ~40 fps UI update
            var lastTriggeredSfxIndex = -1

            while (_uiState.value.isPlaying) {
                val currentMs = _uiState.value.currentPositionMs
                val duration = _uiState.value.selectedClip.durationMs

                // Calculate dynamic speed ramp at current position
                val effectiveSpeed = calculateSpeedAtTime(currentMs, _uiState.value.directorPlan.speedRamps)
                val stepMs = (updateInterval * effectiveSpeed).toLong()
                val nextMs = currentMs + stepMs

                // Check and trigger SFX cues
                _uiState.value.directorPlan.soundEffects.forEachIndexed { idx, sfx ->
                    if (currentMs <= sfx.timestampMs && nextMs > sfx.timestampMs && idx != lastTriggeredSfxIndex) {
                        lastTriggeredSfxIndex = idx
                        if (!_uiState.value.isAudioMuted) {
                            SoundEffectsPlayer.playSfx(sfx.type, sfx.volume)
                        }
                    }
                }

                if (nextMs >= duration) {
                    _uiState.update { it.copy(currentPositionMs = 0L, isPlaying = true) }
                    lastTriggeredSfxIndex = -1
                } else {
                    _uiState.update {
                        it.copy(
                            currentPositionMs = nextMs,
                            currentPlaybackSpeed = effectiveSpeed
                        )
                    }
                }
                delay(updateInterval)
            }
        }
    }

    fun pause() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun seekTo(positionMs: Long) {
        val bounded = positionMs.coerceIn(0L, _uiState.value.selectedClip.durationMs)
        val effectiveSpeed = calculateSpeedAtTime(bounded, _uiState.value.directorPlan.speedRamps)
        _uiState.update {
            it.copy(
                currentPositionMs = bounded,
                currentPlaybackSpeed = effectiveSpeed
            )
        }
    }

    private fun calculateSpeedAtTime(timestampMs: Long, ramps: List<SpeedRampPoint>): Float {
        if (ramps.isEmpty()) return 1.0f
        val sorted = ramps.sortedBy { it.timestampMs }
        if (timestampMs <= sorted.first().timestampMs) return sorted.first().speedMultiplier
        if (timestampMs >= sorted.last().timestampMs) return sorted.last().speedMultiplier

        for (i in 0 until sorted.size - 1) {
            val cur = sorted[i]
            val next = sorted[i + 1]
            if (timestampMs in cur.timestampMs..next.timestampMs) {
                val progress = (timestampMs - cur.timestampMs).toFloat() / (next.timestampMs - cur.timestampMs).toFloat()
                // Smooth cosine interpolation
                val easedProgress = (1.0f - kotlin.math.cos(progress * Math.PI.toFloat())) / 2.0f
                return cur.speedMultiplier + (next.speedMultiplier - cur.speedMultiplier) * easedProgress
            }
        }
        return 1.0f
    }

    fun toggleLock(lockKey: String) {
        val current = _uiState.value.directorPlan.activeLocks
        val newLocks = when (lockKey) {
            "FACE" -> current.copy(faceLock = !current.faceLock)
            "BODY" -> current.copy(bodyLock = !current.bodyLock)
            "SKIN" -> current.copy(skinLock = !current.skinLock)
            "CUTS" -> current.copy(cutsLock = !current.cutsLock)
            "CLOTHING" -> current.copy(clothingLock = !current.clothingLock)
            "PRODUCT" -> current.copy(productLock = !current.productLock)
            "BACKGROUND" -> current.copy(backgroundLock = !current.backgroundLock)
            else -> current
        }
        _uiState.update {
            it.copy(directorPlan = it.directorPlan.copy(activeLocks = newLocks))
        }
    }

    fun updatePromptInput(text: String) {
        _uiState.update { it.copy(promptInputText = text) }
    }

    fun submitInstruction(promptText: String = _uiState.value.promptInputText) {
        if (promptText.isBlank()) return
        pause()
        _uiState.update { it.copy(isPromptGenerating = true) }

        viewModelScope.launch {
            try {
                val newPlan = geminiService.generateDirectorPlan(
                    userPrompt = promptText,
                    selectedClip = _uiState.value.selectedClip,
                    currentLocks = _uiState.value.directorPlan.activeLocks,
                    intensity = _uiState.value.selectedIntensity
                )
                _uiState.update {
                    it.copy(
                        directorPlan = newPlan,
                        isPromptGenerating = false,
                        promptInputText = promptText
                    )
                }
            } catch (e: Exception) {
                val fallback = LocalDirectorEngine.analyzeAndDirect(
                    userPrompt = promptText,
                    selectedClip = _uiState.value.selectedClip,
                    currentLocks = _uiState.value.directorPlan.activeLocks,
                    requestedIntensity = _uiState.value.selectedIntensity
                )
                _uiState.update {
                    it.copy(
                        directorPlan = fallback,
                        isPromptGenerating = false
                    )
                }
            }
        }
    }

    fun applyCorrection(correctionPrompt: String) {
        _uiState.update { it.copy(promptInputText = correctionPrompt) }
        submitInstruction(correctionPrompt)
    }

    // ------------------------------------------------
    // CapCut Tool Mutations
    // ------------------------------------------------

    // 1. Color Grading & LUTs
    fun updateColorGrading(update: (ColorGradingConfig) -> ColorGradingConfig) {
        val currentPlan = _uiState.value.directorPlan
        val newGrading = update(currentPlan.colorGrading)
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(colorGrading = newGrading))
        }
    }

    fun setLutPreset(preset: LutPreset) {
        updateColorGrading { it.copy(lutPreset = preset) }
    }

    // 2. Velocity & Speed Curves
    fun setVelocityPreset(preset: VelocityPreset) {
        val clipDuration = _uiState.value.selectedClip.durationMs
        val ramps = when (preset) {
            VelocityPreset.HERO_BULLET_TIME -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 0.9f, "Setup"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.25f).toLong(), 1.40f, "Fast In"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.45f).toLong(), 0.38f, "Slow-Mo Freeze"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.75f).toLong(), 0.90f, "Recovery")
            )
            VelocityPreset.MONTAGE_RUSH -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 2.5f, "Hyper Rush"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.30f).toLong(), 0.5f, "Beat Hit Freeze"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.60f).toLong(), 2.8f, "Speed Cut"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.85f).toLong(), 0.6f, "Settle")
            )
            VelocityPreset.SMOOTH_60FPS_SLOWMO -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 0.40f, "Optical Flow 0.4x Slow-Mo"),
                SpeedRampPoint(UUID.randomUUID().toString(), clipDuration, 0.40f, "Constant Fluid Motion")
            )
            VelocityPreset.FLASH_IN_DROP -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 1.0f, "Approach"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.35f).toLong(), 1.30f, "Sweep"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.60f).toLong(), 0.60f, "Drop Hit"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.85f).toLong(), 1.0f, "Lockup")
            )
            else -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 1.0f, "Standard Speed")
            )
        }
        val currentPlan = _uiState.value.directorPlan
        _uiState.update {
            it.copy(
                directorPlan = currentPlan.copy(
                    speedRamps = ramps,
                    velocityConfig = currentPlan.velocityConfig.copy(preset = preset, ramps = ramps)
                )
            )
        }
    }

    fun toggleOpticalFlow() {
        val currentPlan = _uiState.value.directorPlan
        val newEnabled = !currentPlan.velocityConfig.opticalFlowEnabled
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(velocityConfig = currentPlan.velocityConfig.copy(opticalFlowEnabled = newEnabled)))
        }
    }

    fun setMotionBlur(amount: Float) {
        val currentPlan = _uiState.value.directorPlan
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(velocityConfig = currentPlan.velocityConfig.copy(motionBlurAmount = amount)))
        }
    }

    // 3. Auto Captions
    fun setCaptionStyle(style: CaptionStyle) {
        val currentPlan = _uiState.value.directorPlan
        val updatedCaptions = currentPlan.autoCaptions.map { it.copy(style = style) }
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(autoCaptions = updatedCaptions))
        }
    }

    // 4. AI Body Effects, Video FX & Background Cutout
    fun setBodyEffect(effect: BodyEffectType, intensity: Float? = null) {
        val currentPlan = _uiState.value.directorPlan
        val currentEffects = currentPlan.effectsCutout
        _uiState.update {
            it.copy(
                directorPlan = currentPlan.copy(
                    effectsCutout = currentEffects.copy(
                        bodyEffect = effect,
                        bodyEffectIntensity = intensity ?: currentEffects.bodyEffectIntensity
                    )
                )
            )
        }
    }

    fun setVideoEffect(effect: VideoEffectType, intensity: Float? = null) {
        val currentPlan = _uiState.value.directorPlan
        val currentEffects = currentPlan.effectsCutout
        _uiState.update {
            it.copy(
                directorPlan = currentPlan.copy(
                    effectsCutout = currentEffects.copy(
                        videoEffect = effect,
                        videoEffectIntensity = intensity ?: currentEffects.videoEffectIntensity
                    )
                )
            )
        }
    }

    fun setCutoutMode(mode: BackgroundCutoutMode) {
        val currentPlan = _uiState.value.directorPlan
        val currentEffects = currentPlan.effectsCutout
        _uiState.update {
            it.copy(
                directorPlan = currentPlan.copy(
                    effectsCutout = currentEffects.copy(cutoutMode = mode)
                )
            )
        }
    }

    // 5. Beat Sync & Audio Mix
    fun toggleBeatSync() {
        val currentPlan = _uiState.value.directorPlan
        val newActive = !currentPlan.beatSync.isBeatSyncActive
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(beatSync = currentPlan.beatSync.copy(isBeatSyncActive = newActive)))
        }
    }

    fun setBpm(bpm: Int) {
        val currentPlan = _uiState.value.directorPlan
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(beatSync = currentPlan.beatSync.copy(detectedBpm = bpm)))
        }
    }

    fun setVoicePitchPreset(preset: VoicePitchPreset) {
        val currentPlan = _uiState.value.directorPlan
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(audioMix = currentPlan.audioMix.copy(voicePitchPreset = preset)))
        }
    }

    fun toggleVoiceIsolation() {
        val currentPlan = _uiState.value.directorPlan
        val currentAudio = currentPlan.audioMix
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(audioMix = currentAudio.copy(voiceIsolation = !currentAudio.voiceIsolation)))
        }
    }

    fun toggleAutoDucking() {
        val currentPlan = _uiState.value.directorPlan
        val currentAudio = currentPlan.audioMix
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(audioMix = currentAudio.copy(autoDuckingOnSpeech = !currentAudio.autoDuckingOnSpeech)))
        }
    }

    // 6. Keyframes & Dynamic Punch-in & PIP
    fun toggleDynamicPunchIn() {
        val currentPlan = _uiState.value.directorPlan
        val currentKf = currentPlan.keyframes
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(keyframes = currentKf.copy(dynamicPunchIn = !currentKf.dynamicPunchIn)))
        }
    }

    fun togglePipOverlay(enabled: Boolean) {
        val currentPlan = _uiState.value.directorPlan
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(pipOverlay = currentPlan.pipOverlay.copy(isEnabled = enabled)))
        }
    }

    fun setPipBlendMode(mode: PipBlendMode) {
        val currentPlan = _uiState.value.directorPlan
        _uiState.update {
            it.copy(directorPlan = currentPlan.copy(pipOverlay = currentPlan.pipOverlay.copy(blendMode = mode)))
        }
    }

    // General Studio Controls
    fun setIntensity(intensity: EditingIntensity) {
        _uiState.update { it.copy(selectedIntensity = intensity) }
        submitInstruction(_uiState.value.promptInputText)
    }

    fun setAspectRatio(option: AspectRatioOption) {
        _uiState.update { it.copy(activeAspectRatio = option) }
    }

    fun setTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleSplitScreen() {
        _uiState.update { it.copy(isSplitScreenCompare = !it.isSplitScreenCompare) }
    }

    fun updateSplitSlider(pos: Float) {
        _uiState.update { it.copy(splitScreenSliderPosition = pos.coerceIn(0f, 1f)) }
    }

    fun toggleVideoInspector(show: Boolean) {
        _uiState.update { it.copy(showVideoInspector = show) }
    }

    fun toggleExportDialog(show: Boolean) {
        _uiState.update { it.copy(showExportDialog = show) }
    }

    fun toggleProjectsDrawer(show: Boolean) {
        _uiState.update { it.copy(showProjectsDrawer = show) }
    }

    fun toggleMute() {
        _uiState.update { it.copy(isAudioMuted = !it.isAudioMuted) }
    }

    fun saveCurrentProject() {
        viewModelScope.launch {
            val plan = _uiState.value.directorPlan
            val clip = _uiState.value.selectedClip
            val entity = ProjectEntity(
                id = UUID.randomUUID().toString(),
                title = plan.title,
                clipId = clip.id,
                prompt = _uiState.value.promptInputText,
                creativeDirection = plan.creativeDirection,
                lutPresetName = plan.colorGrading.lutPreset.name,
                intensityLevel = plan.intensity.level,
                durationMs = clip.durationMs,
                faceLock = plan.activeLocks.faceLock,
                bodyLock = plan.activeLocks.bodyLock,
                cutsLock = plan.activeLocks.cutsLock,
                backgroundLock = plan.activeLocks.backgroundLock
            )
            repository.saveProject(entity)
        }
    }

    fun loadSavedProject(project: ProjectEntity) {
        val matchedClip = SampleClipsData.sampleClips.find { it.id == project.clipId } ?: SampleClipsData.sampleClips[0]
        val locks = PreservationLocks(
            faceLock = project.faceLock,
            bodyLock = project.bodyLock,
            skinLock = true,
            cutsLock = project.cutsLock,
            clothingLock = true,
            productLock = true,
            backgroundLock = project.backgroundLock
        )
        val plan = LocalDirectorEngine.analyzeAndDirect(
            userPrompt = project.prompt,
            selectedClip = matchedClip,
            currentLocks = locks,
            requestedIntensity = EditingIntensity.values().find { it.level == project.intensityLevel }
        )
        _uiState.update {
            it.copy(
                selectedClip = matchedClip,
                directorPlan = plan,
                promptInputText = project.prompt,
                showProjectsDrawer = false,
                currentPositionMs = 0L,
                isPlaying = false
            )
        }
    }

    fun startExportSimulation(resolution: VideoResolution, frameRate: VideoFrameRate) {
        pause()
        _uiState.update { it.copy(isExporting = true, exportProgress = 0f) }

        viewModelScope.launch {
            for (step in 1..20) {
                delay(120)
                _uiState.update { it.copy(exportProgress = step / 20f) }
            }
            delay(200)
            _uiState.update {
                it.copy(
                    isExporting = false,
                    exportedArtifactTitle = "${_uiState.value.directorPlan.title}_${resolution.label.take(2)}_${frameRate.fps}fps.mp4"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
    }
}
