package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.models.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiDirectorService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    suspend fun generateDirectorPlan(
        userPrompt: String,
        selectedClip: VideoClipSample,
        currentLocks: PreservationLocks,
        intensity: EditingIntensity
    ): DirectorPlan = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Throwable) {
            ""
        }

        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d("GeminiDirectorService", "Using Intelligent Local CapCut AI Engine (No API key set).")
            return@withContext LocalDirectorEngine.analyzeAndDirect(
                userPrompt = userPrompt,
                selectedClip = selectedClip,
                currentLocks = currentLocks,
                requestedIntensity = intensity
            )
        }

        try {
            val systemPrompt = """
                You are an AI Senior Video Editor & CapCut Pro Master Director.
                The user gives instructions in English, Roman Urdu, Hindi, or editing slang.
                You have full control over all CapCut tools:
                - Auto Captions & Karaoke word animations
                - Velocity Curve Speed Ramps & Optical Flow Smooth Slow-Motion
                - AI Body Effects (Cyan Aura, Golden Outline, Cyber Skeleton)
                - AI Video Effects (RGB Glitch, Camera Shake, 90s VHS, Light Leaks)
                - AI Smart Background Cutout & Virtual Studio Backdrop
                - Beat Sync & Drop Snap
                - Keyframe Motion & Dynamic Punch-in
                - Audio Mix, Noise Reduction & Voice Isolation
                - Trending LUTs & Color Grading
                - Sound Effects & Transitions
                
                USER PRIORITY:
                1. Explicit user instructions.
                2. Explicit things the user says NOT to change (FACE_LOCK, BODY_LOCK, CUTS_LOCK, SKIN_LOCK).
                3. Authentic human anatomy (no AI morphing or plastic skin).
                
                Clip: ${selectedClip.detectedSubject} (${selectedClip.category}, ${selectedClip.durationMs}ms)
                Locks: Face=${currentLocks.faceLock}, Body=${currentLocks.bodyLock}, Cuts=${currentLocks.cutsLock}
                
                Return JSON format:
                {
                   "title": "Title",
                   "creativeDirection": "Directorial rationale",
                   "visualMood": "Mood keywords",
                   "styleCategory": "Category",
                   "lutPreset": "DARK_GYM_CUTS | CINEMATIC_TEAL_ORANGE | CLEAN_COMMERCIAL | CYBER_STREET | RETRO_VHS_90S | TRAVEL_ORGANIC",
                   "bodyEffect": "GLOWING_AURA_CYAN | NEON_OUTLINE_GOLD | CYBER_SKELETON | GHOST_SHADOW_TRAIL | NONE",
                   "videoEffect": "RGB_SPLIT_GLITCH | CAMERA_SHAKE_IMPACT | RETRO_VHS_SCANLINES | CINEMATIC_LIGHT_LEAKS | NONE",
                   "cutoutMode": "ORIGINAL_BG | SMART_BG_REMOVED | VIRTUAL_STUDIO_DARK_GYM | VIRTUAL_CYBER_NEON | VIRTUAL_BOKEH_BLUR",
                   "captionStyle": "KARAOKE_GLOW | VIRAL_BOUNCE | NEON_CYAN | BOLD_YELLOW | TYPEWRITER_SUB | MINIMAL_CLEAN",
                   "exposure": 0.0,
                   "contrast": 18.0,
                   "highlights": -22.0,
                   "shadows": 6.0,
                   "temperature": 2.0,
                   "saturation": 5.0,
                   "sharpening": 25.0,
                   "vignette": 15.0,
                   "filmGrain": 10.0,
                   "hookStrategy": "Hook note",
                   "headerText": "PUNCHY TITLE",
                   "headerSubtitle": "SUBTITLE"
                }
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", "Instruction: $userPrompt")
                            })
                        })
                    })
                }
                put("contents", contentsArray)
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemPrompt)
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.4)
                    put("responseMimeType", "application/json")
                })
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.w("GeminiDirectorService", "Gemini HTTP error ${response.code}, falling back to local engine.")
                return@withContext LocalDirectorEngine.analyzeAndDirect(
                    userPrompt = userPrompt,
                    selectedClip = selectedClip,
                    currentLocks = currentLocks,
                    requestedIntensity = intensity
                )
            }

            val responseBodyString = response.body?.string().orEmpty()
            val parsedJson = JSONObject(responseBodyString)
            val candidates = parsedJson.optJSONArray("candidates")
            val contentObj = candidates?.optJSONObject(0)?.optJSONObject("content")
            val partsArr = contentObj?.optJSONArray("parts")
            val textJson = partsArr?.optJSONObject(0)?.optString("text").orEmpty()

            if (textJson.isNotBlank()) {
                val planObj = JSONObject(textJson)
                val base = LocalDirectorEngine.analyzeAndDirect(
                    userPrompt = userPrompt,
                    selectedClip = selectedClip,
                    currentLocks = currentLocks,
                    requestedIntensity = intensity
                )
                
                val lutStr = planObj.optString("lutPreset", base.colorGrading.lutPreset.name)
                val resolvedLut = try {
                    LutPreset.valueOf(lutStr)
                } catch (e: Exception) {
                    base.colorGrading.lutPreset
                }

                val bodyEffStr = planObj.optString("bodyEffect", base.effectsCutout.bodyEffect.name)
                val resolvedBodyEffect = try {
                    BodyEffectType.valueOf(bodyEffStr)
                } catch (e: Exception) {
                    base.effectsCutout.bodyEffect
                }

                val vidEffStr = planObj.optString("videoEffect", base.effectsCutout.videoEffect.name)
                val resolvedVideoEffect = try {
                    VideoEffectType.valueOf(vidEffStr)
                } catch (e: Exception) {
                    base.effectsCutout.videoEffect
                }

                val cutoutStr = planObj.optString("cutoutMode", base.effectsCutout.cutoutMode.name)
                val resolvedCutout = try {
                    BackgroundCutoutMode.valueOf(cutoutStr)
                } catch (e: Exception) {
                    base.effectsCutout.cutoutMode
                }

                val captionStyleStr = planObj.optString("captionStyle", CaptionStyle.KARAOKE_GLOW.name)
                val resolvedCaptionStyle = try {
                    CaptionStyle.valueOf(captionStyleStr)
                } catch (e: Exception) {
                    CaptionStyle.KARAOKE_GLOW
                }

                val updatedCaptions = base.autoCaptions.map { it.copy(style = resolvedCaptionStyle) }

                return@withContext base.copy(
                    title = planObj.optString("title", base.title),
                    creativeDirection = planObj.optString("creativeDirection", base.creativeDirection),
                    visualMood = planObj.optString("visualMood", base.visualMood),
                    styleCategory = planObj.optString("styleCategory", base.styleCategory),
                    hookStrategy = planObj.optString("hookStrategy", base.hookStrategy),
                    colorGrading = base.colorGrading.copy(
                        exposure = planObj.optDouble("exposure", base.colorGrading.exposure.toDouble()).toFloat(),
                        contrast = planObj.optDouble("contrast", base.colorGrading.contrast.toDouble()).toFloat(),
                        highlights = planObj.optDouble("highlights", base.colorGrading.highlights.toDouble()).toFloat(),
                        shadows = planObj.optDouble("shadows", base.colorGrading.shadows.toDouble()).toFloat(),
                        temperature = planObj.optDouble("temperature", base.colorGrading.temperature.toDouble()).toFloat(),
                        saturation = planObj.optDouble("saturation", base.colorGrading.saturation.toDouble()).toFloat(),
                        sharpening = planObj.optDouble("sharpening", base.colorGrading.sharpening.toDouble()).toFloat(),
                        vignette = planObj.optDouble("vignette", base.colorGrading.vignette.toDouble()).toFloat(),
                        filmGrain = planObj.optDouble("filmGrain", base.colorGrading.filmGrain.toDouble()).toFloat(),
                        lutPreset = resolvedLut
                    ),
                    effectsCutout = base.effectsCutout.copy(
                        bodyEffect = resolvedBodyEffect,
                        videoEffect = resolvedVideoEffect,
                        cutoutMode = resolvedCutout
                    ),
                    autoCaptions = updatedCaptions,
                    isAiGenerated = true
                )
            } else {
                return@withContext LocalDirectorEngine.analyzeAndDirect(
                    userPrompt = userPrompt,
                    selectedClip = selectedClip,
                    currentLocks = currentLocks,
                    requestedIntensity = intensity
                )
            }
        } catch (e: Exception) {
            Log.e("GeminiDirectorService", "Gemini API failure: ${e.message}", e)
            return@withContext LocalDirectorEngine.analyzeAndDirect(
                userPrompt = userPrompt,
                selectedClip = selectedClip,
                currentLocks = currentLocks,
                requestedIntensity = intensity
            )
        }
    }
}
