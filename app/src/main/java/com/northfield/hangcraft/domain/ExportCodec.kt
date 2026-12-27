package com.northfield.hangcraft.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class HangCraftBackupBundle(
    val version: Int = 1,
    val exportedAtEpochMs: Long,
    val projects: List<WallProject>,
)

object ExportCodec {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_PROJECTS = 100
    const val MAX_FRAMES_PER_PROJECT = 40

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val cleaned = raw.replace("\u0000", "")
        val trimmedStart = cleaned.trimStart()
        val isFormula = trimmedStart.startsWith("=") ||
            trimmedStart.startsWith("+") ||
            trimmedStart.startsWith("-") ||
            trimmedStart.startsWith("@") ||
            cleaned.startsWith("\t") ||
            cleaned.startsWith("\r")
        val neutralized = if (isFormula) "'$cleaned" else cleaned
        val needsQuotes = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r') ||
            isFormula
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportNailCsv(
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Project,Room,Frame,Hardware,Nail Label,X From Left Wall,Y From Floor,Drop From Frame Top,Mat Width",
        )
        for (frameSol in solution.frameSolutions) {
            for (nail in frameSol.nailPoints) {
                val cells = listOf(
                    sanitizeCsvCell(project.name),
                    sanitizeCsvCell(project.roomName),
                    sanitizeCsvCell(frameSol.frame.title),
                    sanitizeCsvCell(frameSol.frame.hardwareType.name),
                    sanitizeCsvCell(nail.label),
                    sanitizeCsvCell(UnitFormatter.formatDimension(nail.xFromLeftWallInches, unit)),
                    sanitizeCsvCell(UnitFormatter.formatDimension(nail.yFromFloorInches, unit)),
                    sanitizeCsvCell(UnitFormatter.formatDimension(nail.yDropFromFrameTopInches, unit)),
                    sanitizeCsvCell(UnitFormatter.formatDimension(frameSol.frame.matWidthInches, unit)),
                )
                sb.appendLine(cells.joinToString(","))
            }
        }
        return sb.toString()
    }

    fun exportPlainTextChecklist(
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("HangCraft — ${project.name} (${project.roomName})")
        sb.appendLine(
            "Wall: ${UnitFormatter.formatDimension(project.wallWidthInches, unit)} × " +
                "${UnitFormatter.formatDimension(project.wallHeightInches, unit)} | " +
                "Eye-Line: ${UnitFormatter.formatDimension(project.eyeLevelInches, unit)}",
        )
        sb.appendLine("Uniform Gap: ${UnitFormatter.formatDimension(project.uniformGapInches, unit)}")
        sb.appendLine("--------------------------------------------------")
        solution.frameSolutions.forEachIndexed { index, frameSol ->
            val f = frameSol.frame
            sb.appendLine(
                "${index + 1}. ${f.title} (${UnitFormatter.formatDimension(f.widthInches, unit)} × " +
                    "${UnitFormatter.formatDimension(f.heightInches, unit)}, " +
                    "Mat ${UnitFormatter.formatDimension(f.matWidthInches, unit)})",
            )
            for (nail in frameSol.nailPoints) {
                val xTxt = UnitFormatter.formatDimension(nail.xFromLeftWallInches, unit)
                val yTxt = UnitFormatter.formatDimension(nail.yFromFloorInches, unit)
                sb.appendLine("   • ${nail.label}: X = $xTxt from left, Y = $yTxt from floor")
            }
        }
        solution.furnitureProportionNote?.let {
            sb.appendLine("--------------------------------------------------")
            sb.appendLine(it)
        }
        return sb.toString()
    }

    fun encodeBackupJson(
        projects: List<WallProject>,
        nowEpochMs: Long,
    ): String {
        val bundle = HangCraftBackupBundle(
            exportedAtEpochMs = nowEpochMs,
            projects = projects.take(MAX_IMPORT_PROJECTS),
        )
        return json.encodeToString(bundle)
    }

    fun decodeBackupJson(raw: String): Result<List<WallProject>> {
        if (raw.encodeToByteArray().size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup file exceeds 2 MB import limit."))
        }
        return runCatching {
            val bundle = json.decodeFromString<HangCraftBackupBundle>(raw)
            if (bundle.projects.size > MAX_IMPORT_PROJECTS) {
                throw IllegalArgumentException("Backup exceeds $MAX_IMPORT_PROJECTS walls limit.")
            }
            bundle.projects.map { project ->
                val boundedFrames = project.frames.take(MAX_FRAMES_PER_PROJECT)
                HangingSolver.applyLayout(project.copy(frames = boundedFrames))
            }
        }
    }
}
