package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.LocalDirectorEngine
import com.example.models.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CinePost AI", appName)
    }

    @Test
    fun `test gym fitness prompt compiles dark gym grade with preserved anatomy`() {
        val clip = SampleClipsData.sampleClips[0]
        val locks = PreservationLocks(
            faceLock = true,
            bodyLock = true,
            skinLock = true,
            cutsLock = true,
            clothingLock = true,
            productLock = true,
            backgroundLock = false
        )

        val plan = LocalDirectorEngine.analyzeAndDirect(
            userPrompt = "Gym video ko dark aesthetic bana do, cuts visible hone chahiye",
            selectedClip = clip,
            currentLocks = locks,
            requestedIntensity = EditingIntensity.LEVEL_3_CINEMATIC
        )

        assertTrue(plan.activeLocks.faceLock)
        assertTrue(plan.activeLocks.bodyLock)
        assertTrue(plan.activeLocks.cutsLock)
        assertTrue(plan.speedRamps.isNotEmpty())
        assertTrue(plan.soundEffects.isNotEmpty())
        assertTrue(plan.qualityChecks.all { it.isPassed })
    }

    @Test
    fun `test capcut velocity and auto captions parsing from text instructions`() {
        val clip = SampleClipsData.sampleClips[0]
        val locks = PreservationLocks()

        val plan = LocalDirectorEngine.analyzeAndDirect(
            userPrompt = "Capcut jaisa velocity edit dalo with viral auto captions, beat sync cuts and cyan body aura",
            selectedClip = clip,
            currentLocks = locks,
            requestedIntensity = EditingIntensity.LEVEL_3_CINEMATIC
        )

        assertTrue(plan.velocityConfig.opticalFlowEnabled)
        assertTrue(plan.autoCaptions.isNotEmpty())
        assertEquals(BodyEffectType.GLOWING_AURA_CYAN, plan.effectsCutout.bodyEffect)
        assertTrue(plan.beatSync.isBeatSyncActive)
        assertNotNull(plan.speedRamps.find { it.speedMultiplier < 0.5f })
    }

    @Test
    fun `test user correction loop restores face structure and adjusts exposure`() {
        val clip = SampleClipsData.sampleClips[0]
        val locks = PreservationLocks()

        val correctedPlan = LocalDirectorEngine.analyzeAndDirect(
            userPrompt = "Face change ho gaya! Strictly restore 100% original face",
            selectedClip = clip,
            currentLocks = locks,
            requestedIntensity = EditingIntensity.LEVEL_3_CINEMATIC
        )

        assertTrue(correctedPlan.activeLocks.faceLock)
        assertTrue(correctedPlan.creativeDirection.contains("Facial geometry and skin tones restored"))
    }
}
