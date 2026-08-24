package com.example.models

import java.util.UUID

enum class AspectRatioOption(val label: String, val ratio: Float, val platformBadge: String) {
    VERTICAL_9_16("9:16", 9f / 16f, "Reels / TikTok / Shorts"),
    WIDESCREEN_16_9("16:9", 16f / 9f, "YouTube / Cinema"),
    SQUARE_1_1("1:1", 1f, "Feed / Carousel"),
    PORTRAIT_4_5("4:5", 4f / 5f, "Instagram Feed")
}

enum class VideoResolution(val label: String, val width: Int, val height: Int) {
    UHD_4K("4K Ultra HD", 3840, 2160),
    FHD_1080P("1080p Full HD", 1920, 1080),
    HD_720P("720p HD", 1280, 720)
}

enum class VideoFrameRate(val label: String, val fps: Int) {
    FPS_60("60 FPS (Fluid / Slow-Mo)", 60),
    FPS_30("30 FPS (Standard Digital)", 30),
    FPS_24("24 FPS (Cinematic Motion Blur)", 24)
}

enum class EditingIntensity(val level: Int, val title: String, val summary: String) {
    LEVEL_1_CLEAN(1, "Level 1 — Clean", "Subtle correction, noise removal, and clean cuts."),
    LEVEL_2_AESTHETIC(2, "Level 2 — Aesthetic", "Color grade + pacing + refined tonal balance."),
    LEVEL_3_CINEMATIC(3, "Level 3 — Cinematic", "Advanced speed ramps + sound design + film LUT."),
    LEVEL_4_COMMERCIAL(4, "Level 4 — Commercial", "Full agency post-production, multi-layer mix & motion."),
    LEVEL_5_CREATIVE(5, "Level 5 — Creative", "Strong artistic transformation respecting locks.")
}

data class PreservationLocks(
    val faceLock: Boolean = true,
    val bodyLock: Boolean = true,
    val skinLock: Boolean = true,
    val cutsLock: Boolean = true,
    val clothingLock: Boolean = true,
    val productLock: Boolean = true,
    val backgroundLock: Boolean = false
) {
    fun getActiveCount(): Int {
        var count = 0
        if (faceLock) count++
        if (bodyLock) count++
        if (skinLock) count++
        if (cutsLock) count++
        if (clothingLock) count++
        if (productLock) count++
        if (backgroundLock) count++
        return count
    }
}

// ----------------------------------------------------
// CapCut: LUTs & Filters
// ----------------------------------------------------
enum class LutPreset(val displayName: String, val category: String) {
    NONE("Original Source", "Raw"),
    DARK_GYM_CUTS("Dark Gym High-Def Cuts", "Fitness"),
    CINEMATIC_TEAL_ORANGE("Blockbuster Teal & Warm Amber", "Cinematic"),
    CLEAN_COMMERCIAL("Clean Studio Luxury", "Commercial"),
    CYBER_STREET("Cyber Street 35mm Film", "Atmospheric"),
    TRAVEL_ORGANIC("Natural Golden Hour", "Documentary"),
    VINTAGE_35MM("Kodak 35mm Analog Grain", "Vintage"),
    RETRO_VHS_90S("90s Retro Camcorder VHS", "Trend"),
    MOODY_NOIR("High-Contrast Moody Noir", "Cinema"),
    GOLDEN_HOUR_REEL("Viral Golden Warmth", "Social")
}

data class ColorGradingConfig(
    val exposure: Float = 0f,         // -100 to 100
    val contrast: Float = 15f,        // -100 to 100
    val highlights: Float = -20f,     // -100 to 100 (tame hot spots)
    val shadows: Float = 5f,          // -100 to 100 (lift detail)
    val temperature: Float = 4f,      // -100 (cool) to 100 (warm)
    val tint: Float = -2f,            // -100 (green) to 100 (magenta)
    val saturation: Float = 5f,       // -100 to 100
    val sharpening: Float = 25f,      // 0 to 100 (natural micro-contrast)
    val vignette: Float = 15f,        // 0 to 100
    val filmGrain: Float = 10f,       // 0 to 100
    val lutPreset: LutPreset = LutPreset.CINEMATIC_TEAL_ORANGE
)

// ----------------------------------------------------
// CapCut: Auto Captions & Karaoke Styles
// ----------------------------------------------------
enum class CaptionStyle(val label: String, val badge: String) {
    KARAOKE_GLOW("Karaoke Glowing Word", "🔥 Trending"),
    VIRAL_BOUNCE("Viral Reel Pop Bounce", "⚡ High Retention"),
    NEON_CYAN("Cyber Neon Outline", "💎 Modern"),
    BOLD_YELLOW("Bebas Bold Yellow Box", "🏆 Creator Favorite"),
    TYPEWRITER_SUB("Cinematic Typewriter", "🎞️ Editorial"),
    MINIMAL_CLEAN("Minimal Sans Subtitles", "✨ Clean")
}

data class AutoCaptionWord(
    val word: String,
    val startMs: Long,
    val endMs: Long,
    val emoji: String = ""
)

data class AutoCaptionSegment(
    val id: String = UUID.randomUUID().toString(),
    val startMs: Long,
    val endMs: Long,
    val fullText: String,
    val words: List<AutoCaptionWord> = emptyList(),
    val style: CaptionStyle = CaptionStyle.KARAOKE_GLOW,
    val positionY: Float = 0.78f // Position normalized 0.0 top to 1.0 bottom
)

// ----------------------------------------------------
// CapCut: Velocity Curves & Optical Flow Smooth Slow-Mo
// ----------------------------------------------------
enum class VelocityPreset(val label: String, val description: String) {
    CUSTOM("Custom Bezier Curve", "AI orchestrated velocity points"),
    HERO_BULLET_TIME("Hero Bullet-Time", "1.5x rush -> 0.3x apex freeze -> 1.2x recovery"),
    MONTAGE_RUSH("Montage Beat Rush", "3.0x snap into instant 0.5x focus"),
    FLASH_IN_DROP("Flash-In Bass Drop", "Fast ramp ending on impactful hit"),
    SMOOTH_60FPS_SLOWMO("Butter Smooth 60fps", "Optical Flow constant 0.4x slow motion"),
    CLEAN_NATURAL("Natural Pace (1.0x)", "Constant standard playback")
}

data class SpeedRampPoint(
    val id: String,
    val timestampMs: Long,
    val speedMultiplier: Float, // 0.2x to 3.5x
    val label: String           // "Prep", "Buildup", "Apex Freeze", "Recovery"
)

data class VelocityConfig(
    val preset: VelocityPreset = VelocityPreset.HERO_BULLET_TIME,
    val opticalFlowEnabled: Boolean = true,
    val motionBlurAmount: Float = 45f, // 0 to 100%
    val ramps: List<SpeedRampPoint> = emptyList()
)

// ----------------------------------------------------
// CapCut: AI Body & Video Effects & Background Cutout
// ----------------------------------------------------
enum class BodyEffectType(val label: String, val icon: String) {
    NONE("No Body Effect", "🚫"),
    GLOWING_AURA_CYAN("Cyan Electric Aura", "⚡"),
    NEON_OUTLINE_GOLD("Golden Muscle Outline", "✨"),
    CYBER_SKELETON("Cyber Kinetic Trails", "🤖"),
    GHOST_SHADOW_TRAIL("Ghost Motion Afterimage", "👻"),
    ENERGY_BURST("Radial Energy Pulse", "💥")
}

enum class VideoEffectType(val label: String, val icon: String) {
    NONE("No Video Effect", "🚫"),
    RGB_SPLIT_GLITCH("RGB Split & Chromatic Shift", "🌈"),
    CAMERA_SHAKE_IMPACT("Bass Drop Camera Shake", "📳"),
    RETRO_VHS_SCANLINES("90s VHS Camcorder Static", "📼"),
    CINEMATIC_LIGHT_LEAKS("Anamorphic Golden Light Leak", "☀️"),
    ZOOM_PULSE_BEAT("Rhythmic Beat Zoom Pulse", "🔍")
}

enum class BackgroundCutoutMode(val label: String, val description: String) {
    ORIGINAL_BG("Keep Original Background", "Preserves authentic environment"),
    SMART_BG_REMOVED("AI Subject Cutout (Dark Void)", "Removes background cleanly"),
    VIRTUAL_STUDIO_DARK_GYM("Virtual Dark Gym Studio", "Moody neon aesthetic backdrop"),
    VIRTUAL_CYBER_NEON("Virtual Cyber Cityline", "Atmospheric neon bokeh"),
    VIRTUAL_BOKEH_BLUR("DSLR Bokeh Defocus BG", "Blurs original background for subject pop")
}

data class EffectsCutoutConfig(
    val bodyEffect: BodyEffectType = BodyEffectType.NONE,
    val bodyEffectIntensity: Float = 75f,
    val videoEffect: VideoEffectType = VideoEffectType.NONE,
    val videoEffectIntensity: Float = 60f,
    val cutoutMode: BackgroundCutoutMode = BackgroundCutoutMode.ORIGINAL_BG
)

// ----------------------------------------------------
// CapCut: Beat Sync & Auto Audio Beat Detection
// ----------------------------------------------------
data class BeatSyncConfig(
    val isBeatSyncActive: Boolean = true,
    val detectedBpm: Int = 128,
    val beatMarkersMs: List<Long> = listOf(500L, 1000L, 1500L, 2000L, 2500L, 3000L, 3500L, 4000L, 4500L, 5000L),
    val snapCutsToBeats: Boolean = true,
    val autoZoomOnDrop: Boolean = true
)

// ----------------------------------------------------
// CapCut: Keyframe Engine & Dynamic Punch-in
// ----------------------------------------------------
data class KeyframePoint(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long,
    val scale: Float = 1.0f,       // 1.0f to 2.5f zoom
    val translationX: Float = 0f,  // -100 to 100
    val translationY: Float = 0f,  // -100 to 100
    val rotation: Float = 0f       // -45 to 45 deg
)

data class KeyframeMotionConfig(
    val keyframes: List<KeyframePoint> = emptyList(),
    val isAutoFramingActive: Boolean = true,
    val dynamicPunchIn: Boolean = true
)

// ----------------------------------------------------
// CapCut: Audio, Sound FX & AI Voice Isolation
// ----------------------------------------------------
enum class SfxType(val label: String, val icon: String) {
    WHOOSH("Cinematic Whoosh", "💨"),
    IMPACT_BASS("Sub Bass Impact Drop", "💥"),
    RISER("Tension Riser Build", "⚡"),
    CAMERA_CLICK("Shutter Snap", "📸"),
    SWOOSH_SUBTLE("Air Swish", "🌪️"),
    ATMOSPHERE_DRONE("Low Cinematic Drone", "🌌"),
    GLITCH_HIT("Digital Glitch Slice", "👾"),
    CASH_REGISTER("Money Clink Sound", "💵"),
    POP_BUBBLE("Snappy Pop Accent", "🫧"),
    DING_BELL("Crisp Ding Chime", "🔔")
}

data class SoundEffectCue(
    val id: String,
    val timestampMs: Long,
    val type: SfxType,
    val volume: Float = 0.8f
)

enum class VoicePitchPreset(val label: String) {
    STUDIO_NATURAL("Studio Natural / Mastered"),
    DEEP_CINEMA("Deep Movie Trailer Voice"),
    RADIO_MIC("Broadcast Radio Warmth"),
    CRISP_CLARITY("High-Treble Podcast Clarity")
}

data class AudioMixConfig(
    val dialogueClarity: Float = 85f,   // 0 - 100
    val noiseReductionDb: Float = 14f,  // dB reduction
    val voiceIsolation: Boolean = true,
    val voicePitchPreset: VoicePitchPreset = VoicePitchPreset.STUDIO_NATURAL,
    val musicVolume: Float = 0.45f,     // 0.0 - 1.0
    val sfxVolume: Float = 0.75f,
    val autoDuckingOnSpeech: Boolean = true
)

// ----------------------------------------------------
// CapCut: PIP (Picture-in-Picture) & Transitions
// ----------------------------------------------------
enum class TransitionType(val label: String) {
    CLEAN_CUT("Clean Hard Cut"),
    MATCH_CUT("Match Action Cut"),
    MOTION_CUT("Subject Motion Cut"),
    WHIP_PAN("Dynamic Whip Pan"),
    ZOOM_BLUR("Optical Zoom Blur"),
    DIRECTIONAL_WIPE("Directional Light Wipe"),
    FLASH_WHITE("Impact Flash White"),
    GLITCH_SLICE("Digital Glitch Slice")
}

data class TransitionCue(
    val id: String,
    val timestampMs: Long,
    val type: TransitionType,
    val durationMs: Long = 300L
)

enum class PipBlendMode(val label: String) {
    NORMAL("Normal / Cutout"),
    SCREEN("Screen / Light Leaks"),
    OVERLAY("Overlay / Texture"),
    MULTIPLY("Multiply / Shadows")
}

data class PipOverlayCue(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val startMs: Long,
    val durationMs: Long = 3000L,
    val blendMode: PipBlendMode = PipBlendMode.NORMAL,
    val scale: Float = 0.35f,
    val positionX: Float = 0.75f,
    val positionY: Float = 0.25f,
    val isEnabled: Boolean = false
)

// ----------------------------------------------------
// Typography & Quality Control
// ----------------------------------------------------
enum class TypographyStyle(val label: String) {
    CLEAN_SANS("Modern Clean Sans"),
    EDITORIAL_SERIF("Editorial Cinema Serif"),
    BOLD_ATHLETIC("Bold Athletic Impact"),
    MINIMALIST_LOWERCASE("Minimalist Aesthetic"),
    COMMERCIAL_LUXURY("Luxury Brand Spaced")
}

data class TextOverlayCue(
    val id: String,
    val text: String,
    val subtitle: String = "",
    val startMs: Long,
    val durationMs: Long = 3000L,
    val style: TypographyStyle = TypographyStyle.CLEAN_SANS,
    val isHookHeader: Boolean = false
)

data class QualityCheckItem(
    val id: String,
    val label: String,
    val detail: String,
    val isPassed: Boolean = true,
    val category: String
)

data class VideoClipSample(
    val id: String,
    val title: String,
    val category: String,
    val durationMs: Long,
    val resolution: VideoResolution,
    val frameRate: VideoFrameRate,
    val thumbnailDrawableName: String,
    val detectedSubject: String,
    val detectedMotion: String,
    val hookDescription: String,
    val rawExposureStatus: String,
    val samplePrompt: String,
    val initialLocks: PreservationLocks,
    val customMediaUri: String? = null,
    val isCustomImport: Boolean = false
)

// ----------------------------------------------------
// Complete Master Director Plan with Full CapCut Toolset
// ----------------------------------------------------
data class DirectorPlan(
    val id: String,
    val title: String,
    val creativeDirection: String,
    val visualMood: String,
    val styleCategory: String,
    val pacingStrategy: String,
    val intensity: EditingIntensity,
    val targetPlatform: AspectRatioOption,
    val activeLocks: PreservationLocks,
    val trimmedSectionsSummary: String,
    val hookStrategy: String,
    val speedRamps: List<SpeedRampPoint>,
    val velocityConfig: VelocityConfig = VelocityConfig(),
    val transitions: List<TransitionCue>,
    val colorGrading: ColorGradingConfig,
    val autoCaptions: List<AutoCaptionSegment> = emptyList(),
    val effectsCutout: EffectsCutoutConfig = EffectsCutoutConfig(),
    val beatSync: BeatSyncConfig = BeatSyncConfig(),
    val keyframes: KeyframeMotionConfig = KeyframeMotionConfig(),
    val audioMix: AudioMixConfig,
    val soundEffects: List<SoundEffectCue>,
    val pipOverlay: PipOverlayCue = PipOverlayCue(title = "B-Roll Close-up", startMs = 1200L, durationMs = 2500L, isEnabled = false),
    val textOverlays: List<TextOverlayCue>,
    val qualityChecks: List<QualityCheckItem>,
    val directorNotes: String,
    val userPromptEcho: String,
    val isAiGenerated: Boolean
) {
    companion object {
        fun defaultPlan(): DirectorPlan {
            val clipDuration = 5200L
            return DirectorPlan(
                id = UUID.randomUUID().toString(),
                title = "Fitness Cinematic Velocity Master",
                creativeDirection = "AI CapCut Director: Dark Gym high-contrast grade, dynamic speed curves with 0.4x slow-mo at apex, beat-sync sound design and karaoke auto captions.",
                visualMood = "High Contrast, Moody, Electric, Punchy",
                styleCategory = "Dark Gym / Velocity Edit",
                pacingStrategy = "0.9x Setup -> 1.35x Accel -> 0.40x Apex Lockout -> 0.90x Settle",
                intensity = EditingIntensity.LEVEL_3_CINEMATIC,
                targetPlatform = AspectRatioOption.VERTICAL_9_16,
                activeLocks = PreservationLocks(
                    faceLock = true,
                    bodyLock = true,
                    skinLock = true,
                    cutsLock = true,
                    clothingLock = true,
                    productLock = true,
                    backgroundLock = false
                ),
                trimmedSectionsSummary = "Trimmed dead frames before barbell grip (0.3s) and post-settle rack jitter.",
                hookStrategy = "Instant movement snap at 0.2s with whoosh SFX to hook audience in first 3 seconds.",
                speedRamps = listOf(
                    SpeedRampPoint(UUID.randomUUID().toString(), 0L, 0.9f, "Barbell Setup"),
                    SpeedRampPoint(UUID.randomUUID().toString(), 1300L, 1.35f, "Explosive Ascent"),
                    SpeedRampPoint(UUID.randomUUID().toString(), 2400L, 0.40f, "Apex Lockout (Slow-Mo)"),
                    SpeedRampPoint(UUID.randomUUID().toString(), 3900L, 0.90f, "Barbell Return")
                ),
                velocityConfig = VelocityConfig(
                    preset = VelocityPreset.HERO_BULLET_TIME,
                    opticalFlowEnabled = true,
                    motionBlurAmount = 50f
                ),
                transitions = listOf(
                    TransitionCue(UUID.randomUUID().toString(), 1300L, TransitionType.WHIP_PAN),
                    TransitionCue(UUID.randomUUID().toString(), 2400L, TransitionType.ZOOM_BLUR),
                    TransitionCue(UUID.randomUUID().toString(), 3900L, TransitionType.FLASH_WHITE)
                ),
                colorGrading = ColorGradingConfig(
                    exposure = 1f,
                    contrast = 24f,
                    highlights = -28f,
                    shadows = 6f,
                    temperature = -2f,
                    tint = 0f,
                    saturation = -4f,
                    sharpening = 34f,
                    vignette = 22f,
                    filmGrain = 12f,
                    lutPreset = LutPreset.DARK_GYM_CUTS
                ),
                autoCaptions = listOf(
                    AutoCaptionSegment(
                        startMs = 300L,
                        endMs = 2200L,
                        fullText = "LIGHT WEIGHT BABY! 🔥",
                        words = listOf(
                            AutoCaptionWord("LIGHT", 300L, 700L),
                            AutoCaptionWord("WEIGHT", 700L, 1200L),
                            AutoCaptionWord("BABY!", 1200L, 2200L, "🔥")
                        ),
                        style = CaptionStyle.KARAOKE_GLOW,
                        positionY = 0.76f
                    ),
                    AutoCaptionSegment(
                        startMs = 2300L,
                        endMs = 4800L,
                        fullText = "PURE DISCIPLINE & GRIND ⚡",
                        words = listOf(
                            AutoCaptionWord("PURE", 2300L, 2900L),
                            AutoCaptionWord("DISCIPLINE", 2900L, 3800L),
                            AutoCaptionWord("&", 3800L, 4100L),
                            AutoCaptionWord("GRIND", 4100L, 4800L, "⚡")
                        ),
                        style = CaptionStyle.BOLD_YELLOW,
                        positionY = 0.76f
                    )
                ),
                effectsCutout = EffectsCutoutConfig(
                    bodyEffect = BodyEffectType.GLOWING_AURA_CYAN,
                    bodyEffectIntensity = 70f,
                    videoEffect = VideoEffectType.RGB_SPLIT_GLITCH,
                    videoEffectIntensity = 45f,
                    cutoutMode = BackgroundCutoutMode.ORIGINAL_BG
                ),
                beatSync = BeatSyncConfig(
                    isBeatSyncActive = true,
                    detectedBpm = 132,
                    beatMarkersMs = listOf(400L, 1000L, 1600L, 2400L, 3000L, 3600L, 4200L, 4800L),
                    snapCutsToBeats = true,
                    autoZoomOnDrop = true
                ),
                keyframes = KeyframeMotionConfig(
                    keyframes = listOf(
                        KeyframePoint(timestampMs = 0L, scale = 1.0f, translationX = 0f, translationY = 0f, rotation = 0f),
                        KeyframePoint(timestampMs = 1300L, scale = 1.08f, translationX = 0f, translationY = 0f, rotation = 0f),
                        KeyframePoint(timestampMs = 2400L, scale = 1.18f, translationX = 0f, translationY = -15f, rotation = 0f),
                        KeyframePoint(timestampMs = 4200L, scale = 1.0f, translationX = 0f, translationY = 0f, rotation = 0f)
                    ),
                    isAutoFramingActive = true,
                    dynamicPunchIn = true
                ),
                audioMix = AudioMixConfig(
                    dialogueClarity = 88f,
                    noiseReductionDb = 15f,
                    voiceIsolation = true,
                    voicePitchPreset = VoicePitchPreset.STUDIO_NATURAL,
                    musicVolume = 0.42f,
                    sfxVolume = 0.85f,
                    autoDuckingOnSpeech = true
                ),
                soundEffects = listOf(
                    SoundEffectCue(UUID.randomUUID().toString(), 300L, SfxType.WHOOSH, 0.75f),
                    SoundEffectCue(UUID.randomUUID().toString(), 1300L, SfxType.RISER, 0.65f),
                    SoundEffectCue(UUID.randomUUID().toString(), 2400L, SfxType.IMPACT_BASS, 0.95f),
                    SoundEffectCue(UUID.randomUUID().toString(), 3900L, SfxType.SWOOSH_SUBTLE, 0.55f)
                ),
                pipOverlay = PipOverlayCue(
                    title = "B-Roll Close-up",
                    startMs = 1200L,
                    durationMs = 2500L,
                    blendMode = PipBlendMode.NORMAL,
                    scale = 0.32f,
                    positionX = 0.72f,
                    positionY = 0.22f,
                    isEnabled = false
                ),
                textOverlays = listOf(
                    TextOverlayCue(
                        id = UUID.randomUUID().toString(),
                        text = "PR DAY // RAW STRENGTH",
                        subtitle = "DIRECTOR MASTER • VELOCITY CUT",
                        startMs = 300L,
                        durationMs = 3500L,
                        style = TypographyStyle.BOLD_ATHLETIC,
                        isHookHeader = true
                    )
                ),
                qualityChecks = listOf(
                    QualityCheckItem("qc_capcut_sync", "CapCut Multi-Tool Sync", "Auto captions, speed curves, beat sync & body effects aligned on single master timeline.", true, "AI_ORCHESTRATION"),
                    QualityCheckItem("qc_face", "Face Identity Lock", "Face morphology preserved 100% with original geometry.", true, "FACE_BODY"),
                    QualityCheckItem("qc_body", "Body Anatomy & Proportion", "Zero artificial distortion or slimming; authentic physique maintained.", true, "FACE_BODY"),
                    QualityCheckItem("qc_cuts", "Muscle Cuts & Detail Visibility", "Micro-contrast sharpened without skin plastic blur; genuine striations maintained.", true, "DETAIL"),
                    QualityCheckItem("qc_audio", "Audio Mix & Studio Isolation", "Dialogue isolated with auto-ducking on music, 15dB noise gate applied.", true, "AUDIO"),
                    QualityCheckItem("qc_safe", "Platform Safe Margins", "Key subjects and typography strictly framed within 9:16 safe zones.", true, "PLATFORM")
                ),
                directorNotes = "AI CapCut Studio: Master plan generated. All tools under natural language AI control.",
                userPromptEcho = "Fitness velocity edit with dark gym aesthetic, auto captions, and beat sync",
                isAiGenerated = true
            )
        }
    }
}
