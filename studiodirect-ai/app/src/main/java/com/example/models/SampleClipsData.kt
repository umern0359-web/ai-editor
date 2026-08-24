package com.example.models

object SampleClipsData {
    val sampleClips = listOf(
        VideoClipSample(
            id = "clip_gym_01",
            title = "Heavy Deadlift & Muscle Striations",
            category = "Fitness / Dark Gym",
            durationMs = 12000L,
            resolution = VideoResolution.UHD_4K,
            frameRate = VideoFrameRate.FPS_60,
            thumbnailDrawableName = "sample_gym_thumb_1787564368234",
            detectedSubject = "Athlete / Strength Training",
            detectedMotion = "Heavy pull barbell ascent (fast), peak lock (0.6s), controlled descent",
            hookDescription = "Explosive barbell lift off floor with chalk burst at 0.3s",
            rawExposureStatus = "Slightly underexposed shadows (-0.8 EV), flat studio contrast",
            samplePrompt = "Gym video ko dark cinematic aesthetic bana do. Face aur body bilkul change mat karna, cuts visible hone chahiye.",
            initialLocks = PreservationLocks(
                faceLock = true,
                bodyLock = true,
                skinLock = true,
                cutsLock = true,
                clothingLock = true,
                productLock = true,
                backgroundLock = false
            )
        ),
        VideoClipSample(
            id = "clip_product_02",
            title = "Acoustic ANC Flagship Headphones",
            category = "Commercial / Product",
            durationMs = 10000L,
            resolution = VideoResolution.UHD_4K,
            frameRate = VideoFrameRate.FPS_24,
            thumbnailDrawableName = "sample_product_thumb_1787564382310",
            detectedSubject = "Matte Black Headphones with Metallic Pivot",
            detectedMotion = "Smooth orbit camera pan, macro pivot tilt, soft light sweep",
            hookDescription = "Macro metallic sheen reveal with deep bass drop at 0.5s",
            rawExposureStatus = "Balanced commercial lighting, clean high dynamic range",
            samplePrompt = "Clean luxury commercial edit for Instagram Reels. Make it look like a high-budget tech advertisement.",
            initialLocks = PreservationLocks(
                faceLock = true,
                bodyLock = true,
                skinLock = true,
                cutsLock = true,
                clothingLock = true,
                productLock = true,
                backgroundLock = true
            )
        ),
        VideoClipSample(
            id = "clip_street_03",
            title = "Tokyo Midnight Neon Rain",
            category = "Cinematic / Street",
            durationMs = 14000L,
            resolution = VideoResolution.FHD_1080P,
            frameRate = VideoFrameRate.FPS_30,
            thumbnailDrawableName = "sample_street_thumb_1787564395897",
            detectedSubject = "Pedestrian with umbrella walking past neon signs",
            detectedMotion = "Steady tracking forward, water splash impact, neon reflection tilt",
            hookDescription = "Puddle splash in 0.5x slow-mo reflecting cyberpunk neon signs",
            rawExposureStatus = "High contrast night scene, bright neon highlights",
            samplePrompt = "Video ko aesthetic 35mm film look do with warm teal orange grade and rain sound design.",
            initialLocks = PreservationLocks(
                faceLock = true,
                bodyLock = true,
                skinLock = true,
                cutsLock = true,
                clothingLock = true,
                productLock = true,
                backgroundLock = false
            )
        )
    )
}
