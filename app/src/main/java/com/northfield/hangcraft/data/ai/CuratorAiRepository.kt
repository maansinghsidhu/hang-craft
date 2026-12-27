package com.northfield.hangcraft.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.hangcraft.data.sync.FirebaseAvailability
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.domain.WallProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

@Serializable
data class CuratorCritique(
    val sourceLabel: String,
    val wallToneAssessment: String,
    val lightingDirection: String,
    val recommendedMatWidthInches: Double,
    val recommendedGapInches: Double,
    val recommendedLayoutMode: WallLayoutMode,
    val curatorialAdvice: String,
)

class CuratorAiRepository(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun analyzeWallForCuration(
        project: WallProject,
        roomBitmap: Bitmap?,
    ): CuratorCritique =
        withContext(Dispatchers.IO) {
            if (FirebaseAvailability.isConfigured(context)) {
                val liveResult = runCatching {
                    val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                        .generativeModel("gemini-2.5-flash")
                    val promptText = buildCuratorPrompt(project)
                    val response = model.generateContent(
                        content {
                            if (roomBitmap != null) {
                                image(roomBitmap)
                            }
                            text(promptText)
                        },
                    )
                    parseGeminiResponse(response.text.orEmpty())
                }.getOrNull()

                if (liveResult != null) {
                    return@withContext liveResult
                }
            }

            buildDeterministicPreviewCritique(project, roomBitmap)
        }

    private fun buildCuratorPrompt(project: WallProject): String {
        val sofaDesc = project.furnitureAnchorWidthInches?.let {
            "${it.roundToInt()}-inch sofa/console"
        } ?: "open floor wall"
        val frameList = project.frames.joinToString {
            "${it.title} (${it.widthInches}x${it.heightInches} in)"
        }
        return """
            You are a museum curator and interior wall-hanging specialist.
            Analyze the room wall photo (if provided) and current layout spec:
            - Wall: ${project.wallWidthInches} in wide × ${project.wallHeightInches} in tall
            - Anchor furniture: $sofaDesc
            - Frames (${project.frames.size}): $frameList
            Return strictly valid JSON matching:
            {
              "sourceLabel": "Gemini 2.5 Flash Live Curator",
              "wallToneAssessment": "short 1-sentence wall color/texture note",
              "lightingDirection": "short daylight/glare note",
              "recommendedMatWidthInches": 2.25,
              "recommendedGapInches": 2.5,
              "recommendedLayoutMode": "EYE_LEVEL_ROW",
              "curatorialAdvice": "2 concise sentences on spacing, mat proportion, and 57-inch eye line"
            }
            Allowed recommendedLayoutMode values: EYE_LEVEL_ROW, GRID_MATRIX, STAIRCASE_RAKE, SALON_CLUSTER.
        """.trimIndent()
    }

    private fun parseGeminiResponse(rawText: String): CuratorCritique? {
        val jsonStart = rawText.indexOf('{')
        val jsonEnd = rawText.lastIndexOf('}')
        if (jsonStart < 0 || jsonEnd <= jsonStart) return null
        val slice = rawText.substring(jsonStart, jsonEnd + 1)
        return runCatching {
            val parsed = json.decodeFromString<CuratorCritique>(slice)
            parsed.copy(
                sourceLabel = "Gemini 2.5 Flash Live Curator",
                recommendedMatWidthInches = parsed.recommendedMatWidthInches.coerceIn(0.5, 5.0),
                recommendedGapInches = parsed.recommendedGapInches.coerceIn(1.25, 6.0),
            )
        }.getOrNull()
    }

    internal fun buildDeterministicPreviewCritique(
        project: WallProject,
        roomBitmap: Bitmap?,
    ): CuratorCritique {
        val luma = roomBitmap?.let { sampleCenterLuminance(it) }
        val wallTone = when {
            luma == null -> "Warm gallery chalk assumed (${project.roomName}); verify natural daylight reflection."
            luma > 0.72 ->
                "Bright daylight wall detected (luma ${(luma * 100).roundToInt()}%) — " +
                    "crisp dark walnut or charcoal frames add strong contrast."
            luma > 0.42 ->
                "Balanced mid-tone wall detected (luma ${(luma * 100).roundToInt()}%) — " +
                    "archival cream mats anchor artwork cleanly."
            else ->
                "Deep moody wall tone detected (luma ${(luma * 100).roundToInt()}%) — " +
                    "generous warm-white mats brighten framed edges."
        }
        val lighting = if (roomBitmap != null) {
            "Sampled image exposure suggests side-wash ambient daylight; keep 57\" eye-level center below direct glare."
        } else {
            "Offline studio heuristic: hang 6\"–8\" above furniture back and avoid direct afternoon window reflection."
        }

        val recommendedMode = when {
            project.layoutMode == WallLayoutMode.STAIRCASE_RAKE -> WallLayoutMode.STAIRCASE_RAKE
            project.frames.size >= 4 && project.frames.distinctBy { it.heightInches.roundToInt() }.size == 1 ->
                WallLayoutMode.GRID_MATRIX
            project.frames.size >= 4 -> WallLayoutMode.SALON_CLUSTER
            else -> WallLayoutMode.EYE_LEVEL_ROW
        }
        val targetSpan = (project.furnitureAnchorWidthInches ?: (project.wallWidthInches * 0.65)) * 0.67
        val sumWidths = project.frames.sumOf { it.widthInches }
        val idealGap = if (project.frames.size > 1) {
            ((targetSpan - sumWidths) / (project.frames.size - 1)).coerceIn(1.75, 4.0)
        } else {
            2.5
        }
        val idealMat = if (project.frames.any { it.widthInches >= 20.0 }) 2.5 else 2.0

        val gapTxt = "%.2f".format(idealGap)
        val matTxt = "%.2f".format(idealMat)
        val advice = "Set uniform gap to $gapTxt\" and $matTxt\" gallery mats " +
            "to frame roughly two-thirds of your anchor zone along the 57\" museum centerline."

        return CuratorCritique(
            sourceLabel = "Offline Curatorial Preview",
            wallToneAssessment = wallTone,
            lightingDirection = lighting,
            recommendedMatWidthInches = idealMat,
            recommendedGapInches = (idealGap * 4.0).roundToInt() / 4.0,
            recommendedLayoutMode = recommendedMode,
            curatorialAdvice = advice,
        )
    }

    private fun sampleCenterLuminance(bitmap: Bitmap): Double {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        var sum = 0.0
        var count = 0
        val stepX = (w / 6).coerceAtLeast(1)
        val stepY = (h / 6).coerceAtLeast(1)
        var y = stepY
        while (y < h) {
            var x = stepX
            while (x < w) {
                val px = bitmap.getPixel(x, y)
                val r = ((px shr 16) and 0xFF) / 255.0
                val g = ((px shr 8) and 0xFF) / 255.0
                val b = (px and 0xFF) / 255.0
                sum += 0.2126 * r + 0.7152 * g + 0.0722 * b
                count++
                x += stepX
            }
            y += stepY
        }
        return if (count == 0) 0.5 else sum / count
    }
}
