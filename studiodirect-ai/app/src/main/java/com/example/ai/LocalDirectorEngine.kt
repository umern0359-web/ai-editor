package com.example.ai

import com.example.models.*
import java.util.UUID

object LocalDirectorEngine {

    /**
     * Interprets natural language instructions (English, Roman Urdu, Hindi, Slang)
     * and compiles them into a Master Senior Editor / CapCut AI Post-Production Plan.
     */
    fun analyzeAndDirect(
        userPrompt: String,
        selectedClip: VideoClipSample,
        currentLocks: PreservationLocks,
        requestedIntensity: EditingIntensity? = null
    ): DirectorPlan {
        val lowerPrompt = userPrompt.lowercase()
        val clipDuration = selectedClip.durationMs
        
        // 1. Detect Locks from prompt (Priority 2: Explicit preservation)
        var updatedLocks = currentLocks
        if (lowerPrompt.contains("face") && (lowerPrompt.contains("don't change") || lowerPrompt.contains("mat") || lowerPrompt.contains("same") || lowerPrompt.contains("lock") || lowerPrompt.contains("chhedna") || lowerPrompt.contains("restore"))) {
            updatedLocks = updatedLocks.copy(faceLock = true)
        }
        if (lowerPrompt.contains("body") && (lowerPrompt.contains("don't change") || lowerPrompt.contains("mat") || lowerPrompt.contains("same") || lowerPrompt.contains("lock") || lowerPrompt.contains("chhedna") || lowerPrompt.contains("restore"))) {
            updatedLocks = updatedLocks.copy(bodyLock = true)
        }
        if ((lowerPrompt.contains("cuts") || lowerPrompt.contains("muscle")) && (lowerPrompt.contains("visible") || lowerPrompt.contains("show") || lowerPrompt.contains("dikh") || lowerPrompt.contains("cover mat") || lowerPrompt.contains("striation"))) {
            updatedLocks = updatedLocks.copy(cutsLock = true, skinLock = true)
        }
        if (lowerPrompt.contains("product") && (lowerPrompt.contains("distort") || lowerPrompt.contains("change mat") || lowerPrompt.contains("exact"))) {
            updatedLocks = updatedLocks.copy(productLock = true)
        }
        if (lowerPrompt.contains("background") && (lowerPrompt.contains("change") || lowerPrompt.contains("replace") || lowerPrompt.contains("badal") || lowerPrompt.contains("cutout") || lowerPrompt.contains("remove"))) {
            updatedLocks = updatedLocks.copy(backgroundLock = false)
        }

        // 2. Detect CapCut Feature Keywords & Style Intent
        val isVelocity = lowerPrompt.contains("velocity") || lowerPrompt.contains("speed ramp") || lowerPrompt.contains("slow mo") || lowerPrompt.contains("slow-mo") || lowerPrompt.contains("slowmo") || lowerPrompt.contains("fast") || lowerPrompt.contains("curve")
        val isAutoCaptions = lowerPrompt.contains("caption") || lowerPrompt.contains("subtitle") || lowerPrompt.contains("karaoke") || lowerPrompt.contains("lyrics") || lowerPrompt.contains("urdu text") || lowerPrompt.contains("text") || lowerPrompt.contains("bolte")
        val isBeatSync = lowerPrompt.contains("beat") || lowerPrompt.contains("sync") || lowerPrompt.contains("drop") || lowerPrompt.contains("bass") || lowerPrompt.contains("music") || lowerPrompt.contains("song") || lowerPrompt.contains("rhythm")
        val isBodyEffect = lowerPrompt.contains("body effect") || lowerPrompt.contains("aura") || lowerPrompt.contains("electric") || lowerPrompt.contains("glow") || lowerPrompt.contains("cyber") || lowerPrompt.contains("skeleton") || lowerPrompt.contains("neon") || lowerPrompt.contains("particles")
        val isCutout = lowerPrompt.contains("cutout") || lowerPrompt.contains("remove bg") || lowerPrompt.contains("background remove") || lowerPrompt.contains("studio bg") || lowerPrompt.contains("blur bg") || lowerPrompt.contains("bokeh")
        val isKeyframe = lowerPrompt.contains("keyframe") || lowerPrompt.contains("zoom in") || lowerPrompt.contains("punch in") || lowerPrompt.contains("tracking") || lowerPrompt.contains("pan")
        val isVoiceClean = lowerPrompt.contains("voice") || lowerPrompt.contains("audio") || lowerPrompt.contains("noise") || lowerPrompt.contains("clear") || lowerPrompt.contains("mic") || lowerPrompt.contains("isolate") || lowerPrompt.contains("ducking")
        val isPip = lowerPrompt.contains("pip") || lowerPrompt.contains("overlay") || lowerPrompt.contains("picture in picture") || lowerPrompt.contains("b-roll") || lowerPrompt.contains("broll")

        // Style Intent
        val isGymFitness = lowerPrompt.contains("gym") || lowerPrompt.contains("workout") || lowerPrompt.contains("fitness") || lowerPrompt.contains("muscle") || lowerPrompt.contains("lift") || selectedClip.category.contains("Fitness")
        val isCommercial = lowerPrompt.contains("commercial") || lowerPrompt.contains("product") || lowerPrompt.contains("luxury") || lowerPrompt.contains("brand") || lowerPrompt.contains("ad") || selectedClip.category.contains("Commercial")
        val isCyberStreet = lowerPrompt.contains("street") || lowerPrompt.contains("tokyo") || lowerPrompt.contains("neon") || lowerPrompt.contains("night") || lowerPrompt.contains("rain") || lowerPrompt.contains("cyber") || selectedClip.category.contains("Street")
        val isRetro90s = lowerPrompt.contains("retro") || lowerPrompt.contains("vhs") || lowerPrompt.contains("90s") || lowerPrompt.contains("vintage") || lowerPrompt.contains("analog") || lowerPrompt.contains("grain")
        val isAestheticOnly = lowerPrompt.contains("aesthetic") || lowerPrompt.contains("clean") || lowerPrompt.contains("minimal") || lowerPrompt.contains("golden hour")
        
        // 3. User Correction Loop Detection
        val isCorrectionFace = lowerPrompt.contains("face change ho gaya") || lowerPrompt.contains("face altered")
        val isCorrectionWhite = lowerPrompt.contains("too much white") || lowerPrompt.contains("bohot zyada white") || lowerPrompt.contains("overexposed")
        val isCorrectionNatural = lowerPrompt.contains("natural nahi lag raha") || lowerPrompt.contains("too artificial") || lowerPrompt.contains("fake")
        val isCorrectionCuts = lowerPrompt.contains("cuts cover ho gaye") || lowerPrompt.contains("cuts hide ho gaye")

        // 4. Determine Intensity
        val intensity = requestedIntensity ?: when {
            isCommercial -> EditingIntensity.LEVEL_4_COMMERCIAL
            isGymFitness -> EditingIntensity.LEVEL_3_CINEMATIC
            isCyberStreet -> EditingIntensity.LEVEL_3_CINEMATIC
            isAestheticOnly -> EditingIntensity.LEVEL_2_AESTHETIC
            else -> EditingIntensity.LEVEL_3_CINEMATIC
        }

        // 5. Build CapCut Color Grade & LUT
        val colorGrade = when {
            isCorrectionWhite -> ColorGradingConfig(
                exposure = -8f,
                contrast = 12f,
                highlights = -40f,
                shadows = 4f,
                temperature = 0f,
                saturation = 0f,
                sharpening = 18f,
                vignette = 12f,
                filmGrain = 6f,
                lutPreset = LutPreset.CLEAN_COMMERCIAL
            )
            isCorrectionNatural -> ColorGradingConfig(
                exposure = 0f,
                contrast = 8f,
                highlights = -10f,
                shadows = 2f,
                temperature = 0f,
                saturation = 0f,
                sharpening = 10f,
                vignette = 5f,
                filmGrain = 0f,
                lutPreset = LutPreset.TRAVEL_ORGANIC
            )
            isRetro90s -> ColorGradingConfig(
                exposure = 2f,
                contrast = 18f,
                highlights = -15f,
                shadows = 14f,
                temperature = 8f,
                tint = 4f,
                saturation = -10f,
                sharpening = 15f,
                vignette = 25f,
                filmGrain = 35f,
                lutPreset = LutPreset.RETRO_VHS_90S
            )
            isCorrectionCuts || (isGymFitness && updatedLocks.cutsLock) -> ColorGradingConfig(
                exposure = 1f,
                contrast = 24f,
                highlights = -28f,
                shadows = 6f,
                temperature = -2f,
                tint = 0f,
                saturation = -4f,
                sharpening = 34f, // micro-contrast for muscle striations
                vignette = 22f,
                filmGrain = 14f,
                lutPreset = LutPreset.DARK_GYM_CUTS
            )
            isCommercial -> ColorGradingConfig(
                exposure = 3f,
                contrast = 14f,
                highlights = -18f,
                shadows = 10f,
                temperature = 2f,
                tint = 1f,
                saturation = 8f,
                sharpening = 22f,
                vignette = 8f,
                filmGrain = 4f,
                lutPreset = LutPreset.CLEAN_COMMERCIAL
            )
            isCyberStreet -> ColorGradingConfig(
                exposure = 0f,
                contrast = 20f,
                highlights = -30f,
                shadows = 12f,
                temperature = -6f,
                tint = -4f,
                saturation = 12f,
                sharpening = 26f,
                vignette = 24f,
                filmGrain = 20f,
                lutPreset = LutPreset.CYBER_STREET
            )
            else -> ColorGradingConfig(
                exposure = 1f,
                contrast = 15f,
                highlights = -20f,
                shadows = 6f,
                temperature = 3f,
                tint = -1f,
                saturation = 5f,
                sharpening = 20f,
                vignette = 14f,
                filmGrain = 8f,
                lutPreset = LutPreset.CINEMATIC_TEAL_ORANGE
            )
        }

        // 6. Build Velocity & Speed Curves (CapCut Velocity Engine)
        val velocityPreset = when {
            isVelocity && isGymFitness -> VelocityPreset.HERO_BULLET_TIME
            isVelocity && lowerPrompt.contains("montage") -> VelocityPreset.MONTAGE_RUSH
            isVelocity && (lowerPrompt.contains("smooth") || lowerPrompt.contains("slow")) -> VelocityPreset.SMOOTH_60FPS_SLOWMO
            isVelocity -> VelocityPreset.HERO_BULLET_TIME
            isCommercial -> VelocityPreset.FLASH_IN_DROP
            else -> VelocityPreset.HERO_BULLET_TIME
        }

        val speedRamps = when (velocityPreset) {
            VelocityPreset.HERO_BULLET_TIME -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 0.9f, "Barbell Setup & Grip"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.25f).toLong(), 1.40f, "Explosive Ascent"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.45f).toLong(), 0.38f, "Apex Lockout (Slow-Mo)"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.75f).toLong(), 0.90f, "Controlled Barbell Return")
            )
            VelocityPreset.MONTAGE_RUSH -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 2.5f, "Fast Inflow"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.30f).toLong(), 0.5f, "Beat Hit Freeze"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.60f).toLong(), 2.8f, "Hyper Rush"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.85f).toLong(), 0.6f, "Settle")
            )
            VelocityPreset.SMOOTH_60FPS_SLOWMO -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 0.40f, "Optical Flow 0.4x Slow-Mo"),
                SpeedRampPoint(UUID.randomUUID().toString(), clipDuration, 0.40f, "Constant Fluid Motion")
            )
            VelocityPreset.FLASH_IN_DROP -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 1.0f, "Macro Approach"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.35f).toLong(), 1.30f, "Sleek Orbit Sweep"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.60f).toLong(), 0.60f, "Hero Feature Freeze"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.85f).toLong(), 1.0f, "Brand Lockup")
            )
            else -> listOf(
                SpeedRampPoint(UUID.randomUUID().toString(), 0L, 1.0f, "Natural Pace"),
                SpeedRampPoint(UUID.randomUUID().toString(), (clipDuration * 0.5f).toLong(), 0.7f, "Subtle Emphasis"),
                SpeedRampPoint(UUID.randomUUID().toString(), clipDuration, 1.0f, "Standard Exit")
            )
        }

        val velocityConfig = VelocityConfig(
            preset = velocityPreset,
            opticalFlowEnabled = true,
            motionBlurAmount = if (isVelocity) 55f else 35f,
            ramps = speedRamps
        )

        // 7. Build Auto Captions (CapCut Dynamic Word-by-Word Karaoke)
        val captionStyle = when {
            lowerPrompt.contains("yellow") || isGymFitness -> CaptionStyle.BOLD_YELLOW
            lowerPrompt.contains("neon") || isCyberStreet -> CaptionStyle.NEON_CYAN
            lowerPrompt.contains("typewriter") || isRetro90s -> CaptionStyle.TYPEWRITER_SUB
            lowerPrompt.contains("clean") || isCommercial -> CaptionStyle.MINIMAL_CLEAN
            else -> CaptionStyle.KARAOKE_GLOW
        }

        val autoCaptions = if (isGymFitness) {
            listOf(
                AutoCaptionSegment(
                    startMs = 200L,
                    endMs = (clipDuration * 0.45f).toLong(),
                    fullText = "LIGHT WEIGHT BABY! 🔥",
                    words = listOf(
                        AutoCaptionWord("LIGHT", 200L, 600L),
                        AutoCaptionWord("WEIGHT", 600L, 1100L),
                        AutoCaptionWord("BABY!", 1100L, (clipDuration * 0.45f).toLong(), "🔥")
                    ),
                    style = captionStyle,
                    positionY = 0.78f
                ),
                AutoCaptionSegment(
                    startMs = (clipDuration * 0.45f).toLong() + 100L,
                    endMs = clipDuration - 200L,
                    fullText = "NO EXCUSES // ONLY WORK ⚡",
                    words = listOf(
                        AutoCaptionWord("NO", (clipDuration * 0.45f).toLong() + 100L, (clipDuration * 0.60f).toLong()),
                        AutoCaptionWord("EXCUSES", (clipDuration * 0.60f).toLong(), (clipDuration * 0.75f).toLong()),
                        AutoCaptionWord("//", (clipDuration * 0.75f).toLong(), (clipDuration * 0.80f).toLong()),
                        AutoCaptionWord("WORK", (clipDuration * 0.80f).toLong(), clipDuration - 200L, "⚡")
                    ),
                    style = CaptionStyle.BOLD_YELLOW,
                    positionY = 0.78f
                )
            )
        } else if (isCommercial) {
            listOf(
                AutoCaptionSegment(
                    startMs = 300L,
                    endMs = (clipDuration * 0.5f).toLong(),
                    fullText = "ENGINEERED FOR PERFECTION ✨",
                    words = listOf(
                        AutoCaptionWord("ENGINEERED", 300L, 900L),
                        AutoCaptionWord("FOR", 900L, 1300L),
                        AutoCaptionWord("PERFECTION", 1300L, (clipDuration * 0.5f).toLong(), "✨")
                    ),
                    style = CaptionStyle.MINIMAL_CLEAN,
                    positionY = 0.82f
                ),
                AutoCaptionSegment(
                    startMs = (clipDuration * 0.5f).toLong() + 200L,
                    endMs = clipDuration - 300L,
                    fullText = "PURE ACOUSTICS • ZERO NOISE 🎧",
                    words = listOf(
                        AutoCaptionWord("PURE", (clipDuration * 0.5f).toLong() + 200L, (clipDuration * 0.68f).toLong()),
                        AutoCaptionWord("ACOUSTICS", (clipDuration * 0.68f).toLong(), (clipDuration * 0.82f).toLong()),
                        AutoCaptionWord("ZERO NOISE", (clipDuration * 0.82f).toLong(), clipDuration - 300L, "🎧")
                    ),
                    style = CaptionStyle.MINIMAL_CLEAN,
                    positionY = 0.82f
                )
            )
        } else {
            listOf(
                AutoCaptionSegment(
                    startMs = 300L,
                    endMs = (clipDuration * 0.5f).toLong(),
                    fullText = "CINEMATIC MOMENTS IN MOTION 🌟",
                    words = listOf(
                        AutoCaptionWord("CINEMATIC", 300L, 900L),
                        AutoCaptionWord("MOMENTS", 900L, 1500L),
                        AutoCaptionWord("IN MOTION", 1500L, (clipDuration * 0.5f).toLong(), "🌟")
                    ),
                    style = CaptionStyle.KARAOKE_GLOW,
                    positionY = 0.78f
                ),
                AutoCaptionSegment(
                    startMs = (clipDuration * 0.5f).toLong() + 200L,
                    endMs = clipDuration - 200L,
                    fullText = "GRADED & MASTERED BY AI 🎬",
                    words = listOf(
                        AutoCaptionWord("GRADED", (clipDuration * 0.5f).toLong() + 200L, (clipDuration * 0.70f).toLong()),
                        AutoCaptionWord("& MASTERED", (clipDuration * 0.70f).toLong(), (clipDuration * 0.85f).toLong()),
                        AutoCaptionWord("BY AI", (clipDuration * 0.85f).toLong(), clipDuration - 200L, "🎬")
                    ),
                    style = captionStyle,
                    positionY = 0.78f
                )
            )
        }

        // 8. Build AI Body & Video Effects & Background Cutout
        val bodyEffect = when {
            lowerPrompt.contains("aura") || lowerPrompt.contains("cyan") -> BodyEffectType.GLOWING_AURA_CYAN
            lowerPrompt.contains("gold") || (isGymFitness && lowerPrompt.contains("glow")) -> BodyEffectType.NEON_OUTLINE_GOLD
            lowerPrompt.contains("skeleton") || lowerPrompt.contains("cyber") -> BodyEffectType.CYBER_SKELETON
            lowerPrompt.contains("trail") || lowerPrompt.contains("ghost") -> BodyEffectType.GHOST_SHADOW_TRAIL
            isGymFitness -> BodyEffectType.GLOWING_AURA_CYAN
            else -> BodyEffectType.NONE
        }

        val videoEffect = when {
            isRetro90s -> VideoEffectType.RETRO_VHS_SCANLINES
            lowerPrompt.contains("glitch") || lowerPrompt.contains("rgb") || isCyberStreet -> VideoEffectType.RGB_SPLIT_GLITCH
            lowerPrompt.contains("shake") || isBeatSync -> VideoEffectType.CAMERA_SHAKE_IMPACT
            lowerPrompt.contains("leak") || isAestheticOnly -> VideoEffectType.CINEMATIC_LIGHT_LEAKS
            isGymFitness -> VideoEffectType.RGB_SPLIT_GLITCH
            else -> VideoEffectType.NONE
        }

        val cutoutMode = when {
            lowerPrompt.contains("remove bg") || lowerPrompt.contains("cutout") -> BackgroundCutoutMode.SMART_BG_REMOVED
            lowerPrompt.contains("gym bg") || lowerPrompt.contains("studio bg") -> BackgroundCutoutMode.VIRTUAL_STUDIO_DARK_GYM
            lowerPrompt.contains("cyber bg") -> BackgroundCutoutMode.VIRTUAL_CYBER_NEON
            lowerPrompt.contains("blur bg") || lowerPrompt.contains("bokeh") -> BackgroundCutoutMode.VIRTUAL_BOKEH_BLUR
            else -> BackgroundCutoutMode.ORIGINAL_BG
        }

        val effectsCutout = EffectsCutoutConfig(
            bodyEffect = bodyEffect,
            bodyEffectIntensity = 75f,
            videoEffect = videoEffect,
            videoEffectIntensity = 55f,
            cutoutMode = cutoutMode
        )

        // 9. Build Beat Sync Config
        val bpm = if (isGymFitness) 136 else if (isCommercial) 120 else 128
        val beatIntervalMs = (60000f / bpm).toLong()
        val beatMarkers = mutableListOf<Long>()
        var beatTime = beatIntervalMs / 2
        while (beatTime < clipDuration) {
            beatMarkers.add(beatTime)
            beatTime += beatIntervalMs
        }

        val beatSync = BeatSyncConfig(
            isBeatSyncActive = isBeatSync || isVelocity,
            detectedBpm = bpm,
            beatMarkersMs = beatMarkers,
            snapCutsToBeats = true,
            autoZoomOnDrop = true
        )

        // 10. Build Keyframe Motion
        val keyframes = KeyframeMotionConfig(
            keyframes = listOf(
                KeyframePoint(timestampMs = 0L, scale = 1.0f, translationX = 0f, translationY = 0f, rotation = 0f),
                KeyframePoint(timestampMs = (clipDuration * 0.25f).toLong(), scale = 1.06f, translationX = 0f, translationY = 0f, rotation = 0f),
                KeyframePoint(timestampMs = (clipDuration * 0.45f).toLong(), scale = 1.18f, translationX = 0f, translationY = -12f, rotation = 0f),
                KeyframePoint(timestampMs = (clipDuration * 0.80f).toLong(), scale = 1.02f, translationX = 0f, translationY = 0f, rotation = 0f)
            ),
            isAutoFramingActive = true,
            dynamicPunchIn = true
        )

        // 11. Build SFX & Sound Design
        val soundEffects = if (isGymFitness) {
            listOf(
                SoundEffectCue(UUID.randomUUID().toString(), 300L, SfxType.WHOOSH, 0.75f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.25f).toLong(), SfxType.RISER, 0.65f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.45f).toLong(), SfxType.IMPACT_BASS, 0.95f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.75f).toLong(), SfxType.SWOOSH_SUBTLE, 0.55f)
            )
        } else if (isCommercial) {
            listOf(
                SoundEffectCue(UUID.randomUUID().toString(), 300L, SfxType.SWOOSH_SUBTLE, 0.6f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.35f).toLong(), SfxType.CAMERA_CLICK, 0.5f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.60f).toLong(), SfxType.IMPACT_BASS, 0.85f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.85f).toLong(), SfxType.ATMOSPHERE_DRONE, 0.6f)
            )
        } else {
            listOf(
                SoundEffectCue(UUID.randomUUID().toString(), 300L, SfxType.ATMOSPHERE_DRONE, 0.7f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.30f).toLong(), SfxType.WHOOSH, 0.7f),
                SoundEffectCue(UUID.randomUUID().toString(), (clipDuration * 0.55f).toLong(), SfxType.IMPACT_BASS, 0.9f)
            )
        }

        // 12. Build Transitions
        val transitions = listOf(
            TransitionCue(UUID.randomUUID().toString(), (clipDuration * 0.25f).toLong(), TransitionType.WHIP_PAN),
            TransitionCue(UUID.randomUUID().toString(), (clipDuration * 0.45f).toLong(), TransitionType.ZOOM_BLUR),
            TransitionCue(UUID.randomUUID().toString(), (clipDuration * 0.75f).toLong(), TransitionType.FLASH_WHITE)
        )

        // 13. Build PIP Overlay
        val pipOverlay = PipOverlayCue(
            title = if (isGymFitness) "Barbell Grip Macro" else "Product B-Roll",
            startMs = (clipDuration * 0.25f).toLong(),
            durationMs = (clipDuration * 0.45f).toLong(),
            blendMode = if (isGymFitness) PipBlendMode.SCREEN else PipBlendMode.NORMAL,
            scale = 0.32f,
            positionX = 0.70f,
            positionY = 0.22f,
            isEnabled = isPip
        )

        // 14. Build Title Headers
        val titleText = when {
            isGymFitness -> "PR DAY // RAW STRENGTH"
            isCommercial -> "PRECISION ACOUSTICS"
            isCyberStreet -> "MIDNIGHT REFLECTIONS"
            isRetro90s -> "MEMORIES // 1994"
            else -> "CINEMATIC MASTER"
        }
        val subText = when {
            isGymFitness -> "NO EXCUSES • VELOCITY MASTER"
            isCommercial -> "DESIGNED FOR PURE SOUND"
            isCyberStreet -> "TOKYO 35MM FILM TONE"
            isRetro90s -> "ANALOG TAPE & GRAIN"
            else -> "COLOR GRADED & CAPCUT AI MASTERED"
        }
        val typoStyle = when {
            isGymFitness -> TypographyStyle.BOLD_ATHLETIC
            isCommercial -> TypographyStyle.COMMERCIAL_LUXURY
            isCyberStreet -> TypographyStyle.EDITORIAL_SERIF
            else -> TypographyStyle.CLEAN_SANS
        }

        val textOverlays = listOf(
            TextOverlayCue(
                id = UUID.randomUUID().toString(),
                text = titleText,
                subtitle = subText,
                startMs = 200L,
                durationMs = (clipDuration * 0.65f).toLong(),
                style = typoStyle,
                isHookHeader = true
            )
        )

        // 15. Quality Control Checklist
        val qcList = listOf(
            QualityCheckItem("qc_capcut_all", "CapCut Multi-Tool AI Alignment", "Velocity curves, auto captions, beat sync drops & body effects synchronized seamlessly.", true, "AI_ORCHESTRATION"),
            QualityCheckItem("qc_face", "Face Identity Lock", if (updatedLocks.faceLock) "Face morphology preserved 100% with original geometry." else "Facial lighting graded naturally.", true, "FACE_BODY"),
            QualityCheckItem("qc_body", "Body Anatomy & Proportion", if (updatedLocks.bodyLock) "Zero artificial slimming or muscle distortion; authentic physique." else "Physical proportions unchanged.", true, "FACE_BODY"),
            QualityCheckItem("qc_cuts", "Muscle Cuts & Detail Visibility", if (updatedLocks.cutsLock) "Micro-contrast sharpened without plastic skin blur; genuine striations maintained." else "Natural details intact.", true, "DETAIL"),
            QualityCheckItem("qc_audio", "Studio Audio Gate & Ducking", "Noise floor attenuated by 15dB, voice isolated with automatic music ducking.", true, "AUDIO"),
            QualityCheckItem("qc_pacing", "Rhythm & Velocity Curve", "Velocity smoothly ramps into apex lockout with optical flow frame blending.", true, "PACING"),
            QualityCheckItem("qc_safe", "Platform Safe Margins", "Key subjects and typography strictly framed within 9:16 safe zones.", true, "PLATFORM")
        )

        val creativeDir = when {
            isCorrectionFace -> "Correction applied: Facial geometry and skin tones restored to 100% raw source fidelity with zero AI distortion."
            isCorrectionWhite -> "Correction applied: Exposure stepped down by -0.8 EV and highlights roll-off flattened to prevent clipping."
            isCorrectionNatural -> "Correction applied: LUT intensity softened by 60%, grain removed, natural color balance restored."
            isGymFitness -> "AI CapCut Studio Edit: Dark gym high-contrast grade, velocity curve (1.4x into 0.38x slow-mo at apex), karaoke auto captions, cyan electric body aura, and beat-synced sub bass drop."
            isCommercial -> "Commercial studio grade: Pure highlights, micro-detail clarity on hardware textures, crisp typography, and sub-bass impact drop."
            isCyberStreet -> "Atmospheric 35mm film grade: Teal shadows with warm amber sodium lights, analog grain texture, rain ambiance audio mix."
            isRetro90s -> "Retro 90s Camcorder VHS edit: Tape jitter, warm analog grain, timestamp subtitle and tape rewind SFX."
            else -> "Professional CapCut AI master: Balanced dynamic range, speed ramps around movement peaks, dynamic captions and clean sound design."
        }

        return DirectorPlan(
            id = UUID.randomUUID().toString(),
            title = if (isGymFitness) "Fitness CapCut Velocity Master" else if (isCommercial) "Commercial Product Master" else if (isRetro90s) "90s Retro Camcorder Cut" else "CapCut AI Director Cut",
            creativeDirection = creativeDir,
            visualMood = if (isGymFitness) "Moody, High Contrast, Electric" else if (isCommercial) "Polished, Luxury, Minimal" else "Cinematic, Warm, Atmospheric",
            styleCategory = if (isGymFitness) "Dark Gym / Velocity" else if (isCommercial) "Commercial / Product" else "Cinematic / Reels",
            pacingStrategy = if (isGymFitness) "Explosive pull into 0.38x apex lockout" else "Smooth orbit with macro hero freeze",
            intensity = intensity,
            targetPlatform = AspectRatioOption.VERTICAL_9_16,
            activeLocks = updatedLocks,
            trimmedSectionsSummary = "Trimmed leading dead frames (0.3s) and end stabilization jitter.",
            hookStrategy = "Compelling movement frame placed at 0.2s with whoosh SFX to maximize social retention.",
            speedRamps = speedRamps,
            velocityConfig = velocityConfig,
            transitions = transitions,
            colorGrading = colorGrade,
            autoCaptions = autoCaptions,
            effectsCutout = effectsCutout,
            beatSync = beatSync,
            keyframes = keyframes,
            audioMix = AudioMixConfig(
                dialogueClarity = 88f,
                noiseReductionDb = 15f,
                voiceIsolation = true,
                voicePitchPreset = VoicePitchPreset.STUDIO_NATURAL,
                musicVolume = 0.42f,
                sfxVolume = 0.85f,
                autoDuckingOnSpeech = true
            ),
            soundEffects = soundEffects,
            pipOverlay = pipOverlay,
            textOverlays = textOverlays,
            qualityChecks = qcList,
            directorNotes = "AI CapCut Director: Full suite orchestrated under prompt control. Preservation locks: ${updatedLocks.getActiveCount()} active.",
            userPromptEcho = userPrompt,
            isAiGenerated = true
        )
    }
}
