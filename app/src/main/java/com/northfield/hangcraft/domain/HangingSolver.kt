package com.northfield.hangcraft.domain

import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.tan

object UnitFormatter {
    const val CM_PER_INCH = 2.54
    private const val SIXTEENTHS = 16.0

    fun formatDimension(
        inches: Double,
        unit: MeasurementUnit,
        includeUnitSymbol: Boolean = true,
    ): String {
        return when (unit) {
            MeasurementUnit.INCHES -> {
                val formatted = String.format(Locale.US, "%.2f", inches)
                if (includeUnitSymbol) "$formatted\"" else formatted
            }
            MeasurementUnit.CENTIMETERS -> {
                val cm = inches * CM_PER_INCH
                val formatted = String.format(Locale.US, "%.1f", cm)
                if (includeUnitSymbol) "$formatted cm" else formatted
            }
        }
    }

    fun formatFractionInches(inches: Double): String {
        val sign = if (inches < 0) "-" else ""
        val absVal = abs(inches)
        val whole = absVal.toInt()
        val sixteenths = ((absVal - whole) * SIXTEENTHS).roundToInt()
        return when {
            sixteenths == 0 -> "$sign${whole}\""
            sixteenths == SIXTEENTHS.toInt() -> "$sign${whole + 1}\""
            else -> {
                val gcd = gcd(sixteenths, SIXTEENTHS.toInt())
                val num = sixteenths / gcd
                val den = SIXTEENTHS.toInt() / gcd
                if (whole == 0) "$sign$num/$den\"" else "$sign$whole $num/$den\""
            }
        }
    }

    private fun gcd(
        a: Int,
        b: Int,
    ): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = y
            y = x % y
            x = t
        }
        return max(1, x)
    }
}

object HangingSolver {
    const val MIN_FRAME_INCHES = 2.0
    const val MAX_FRAME_INCHES = 120.0
    const val MIN_WALL_INCHES = 24.0
    const val MAX_WALL_INCHES = 480.0
    const val MIN_HARDWARE_DROP = 0.25
    const val MAX_HARDWARE_DROP = 12.0

    fun sanitizeFrame(
        frame: FrameSpec,
        wallWidthInches: Double,
        wallHeightInches: Double,
    ): FrameSpec {
        val safeW = frame.widthInches.coerceIn(MIN_FRAME_INCHES, min(MAX_FRAME_INCHES, wallWidthInches))
        val safeH = frame.heightInches.coerceIn(MIN_FRAME_INCHES, min(MAX_FRAME_INCHES, wallHeightInches))
        val maxMat = max(0.0, min(safeW, safeH) / 2.0 - 0.5).coerceAtMost(8.0)
        val safeMat = frame.matWidthInches.coerceIn(0.0, maxMat)
        val safeDrop = frame.hardwareDropInches.coerceIn(MIN_HARDWARE_DROP, min(MAX_HARDWARE_DROP, safeH - 0.5))
        val maxInset = max(0.5, safeW / 2.0 - 0.5)
        val safeInset = frame.dRingInsetInches.coerceIn(0.5, maxInset)
        return frame.copy(
            widthInches = safeW,
            heightInches = safeH,
            matWidthInches = safeMat,
            hardwareDropInches = safeDrop,
            dRingInsetInches = safeInset,
            centerXInches = frame.centerXInches.coerceIn(safeW / 2.0, max(safeW / 2.0, wallWidthInches - safeW / 2.0)),
            centerYInches = frame.centerYInches.coerceIn(safeH / 2.0, max(safeH / 2.0, wallHeightInches - safeH / 2.0)),
        )
    }

    fun applyLayout(project: WallProject): WallProject {
        val wallW = project.wallWidthInches.coerceIn(MIN_WALL_INCHES, MAX_WALL_INCHES)
        val wallH = project.wallHeightInches.coerceIn(MIN_WALL_INCHES, MAX_WALL_INCHES)
        val eyeY = project.eyeLevelInches.coerceIn(24.0, wallH - 12.0)
        val gap = project.uniformGapInches.coerceIn(0.25, 24.0)
        val sanitizedFrames = project.frames.map { sanitizeFrame(it, wallW, wallH) }
        if (sanitizedFrames.isEmpty()) {
            return project.copy(wallWidthInches = wallW, wallHeightInches = wallH, eyeLevelInches = eyeY)
        }

        val arranged = when (project.layoutMode) {
            WallLayoutMode.EYE_LEVEL_ROW -> layoutEyeLevelRow(sanitizedFrames, wallW, wallH, eyeY, gap, project.gapLocked)
            WallLayoutMode.GRID_MATRIX -> layoutGridMatrix(sanitizedFrames, wallW, wallH, eyeY, gap)
            WallLayoutMode.STAIRCASE_RAKE -> layoutStaircaseRake(
                frames = sanitizedFrames,
                wallW = wallW,
                wallH = wallH,
                eyeY = eyeY,
                gap = gap,
                rakeAngleDegrees = project.rakeAngleDegrees.coerceIn(10.0, 55.0),
            )
            WallLayoutMode.SALON_CLUSTER -> sanitizedFrames
        }

        return project.copy(
            wallWidthInches = wallW,
            wallHeightInches = wallH,
            eyeLevelInches = eyeY,
            uniformGapInches = gap,
            frames = arranged,
        )
    }

    private fun layoutEyeLevelRow(
        frames: List<FrameSpec>,
        wallW: Double,
        wallH: Double,
        eyeY: Double,
        gap: Double,
        gapLocked: Boolean,
    ): List<FrameSpec> {
        if (!gapLocked) {
            return frames.map { f ->
                f.copy(centerYInches = eyeY.coerceIn(f.heightInches / 2.0, wallH - f.heightInches / 2.0))
            }
        }
        val totalSpan = frames.sumOf { it.widthInches } + (frames.size - 1) * gap
        var cursorLeft = (wallW - totalSpan) / 2.0
        return frames.map { frame ->
            val cx = cursorLeft + frame.widthInches / 2.0
            cursorLeft += frame.widthInches + gap
            frame.copy(
                centerXInches = cx.coerceIn(frame.widthInches / 2.0, max(frame.widthInches / 2.0, wallW - frame.widthInches / 2.0)),
                centerYInches = eyeY.coerceIn(frame.heightInches / 2.0, max(frame.heightInches / 2.0, wallH - frame.heightInches / 2.0)),
            )
        }
    }

    private fun layoutGridMatrix(
        frames: List<FrameSpec>,
        wallW: Double,
        wallH: Double,
        eyeY: Double,
        gap: Double,
    ): List<FrameSpec> {
        val cols = when {
            frames.size <= 2 -> frames.size
            frames.size <= 4 -> 2
            else -> 3
        }
        val rows = (frames.size + cols - 1) / cols
        val chunked = frames.chunked(cols)
        val rowHeights = chunked.map { row -> row.maxOf { it.heightInches } }
        val totalH = rowHeights.sum() + (rows - 1) * gap
        var cursorTop = eyeY + totalH / 2.0

        val result = mutableListOf<FrameSpec>()
        chunked.forEachIndexed { rowIdx, row ->
            val rowH = rowHeights[rowIdx]
            val rowSpanW = row.sumOf { it.widthInches } + (row.size - 1) * gap
            var cursorLeft = (wallW - rowSpanW) / 2.0
            val rowCenterY = cursorTop - rowH / 2.0
            for (frame in row) {
                val cx = cursorLeft + frame.widthInches / 2.0
                cursorLeft += frame.widthInches + gap
                result += frame.copy(
                    centerXInches = cx.coerceIn(frame.widthInches / 2.0, max(frame.widthInches / 2.0, wallW - frame.widthInches / 2.0)),
                    centerYInches = rowCenterY.coerceIn(frame.heightInches / 2.0, max(frame.heightInches / 2.0, wallH - frame.heightInches / 2.0)),
                )
            }
            cursorTop -= (rowH + gap)
        }
        return result
    }

    private fun layoutStaircaseRake(
        frames: List<FrameSpec>,
        wallW: Double,
        wallH: Double,
        eyeY: Double,
        gap: Double,
        rakeAngleDegrees: Double,
    ): List<FrameSpec> {
        val totalW = frames.sumOf { it.widthInches } + (frames.size - 1) * gap
        var cursorLeft = (wallW - totalW) / 2.0
        val slope = tan(Math.toRadians(rakeAngleDegrees))
        val midX = wallW / 2.0
        return frames.map { frame ->
            val cx = cursorLeft + frame.widthInches / 2.0
            cursorLeft += frame.widthInches + gap
            val cy = eyeY + (cx - midX) * slope
            frame.copy(
                centerXInches = cx.coerceIn(frame.widthInches / 2.0, max(frame.widthInches / 2.0, wallW - frame.widthInches / 2.0)),
                centerYInches = cy.coerceIn(frame.heightInches / 2.0, max(frame.heightInches / 2.0, wallH - frame.heightInches / 2.0)),
            )
        }
    }

    fun solve(project: WallProject): WallSolution {
        val wallW = project.wallWidthInches
        val wallH = project.wallHeightInches
        val baseboard = project.baseboardHeightInches.coerceIn(0.0, 18.0)

        val preliminary = project.frames.map { frame ->
            val left = frame.centerXInches - frame.widthInches / 2.0
            val right = frame.centerXInches + frame.widthInches / 2.0
            val top = frame.centerYInches + frame.heightInches / 2.0
            val bottom = frame.centerYInches - frame.heightInches / 2.0
            val drop = frame.hardwareDropInches.coerceIn(MIN_HARDWARE_DROP, frame.heightInches - 0.5)
            val nailY = top - drop
            val clearance = nailY - baseboard

            val nails = when (frame.hardwareType) {
                HangingHardwareType.SAWTOOTH -> listOf(
                    NailPoint(
                        label = "Center Sawtooth",
                        xFromLeftWallInches = frame.centerXInches,
                        yFromFloorInches = nailY,
                        yDropFromFrameTopInches = drop,
                        clearanceAboveBaseboardInches = clearance,
                    ),
                )
                HangingHardwareType.WIRE_TAUT -> listOf(
                    NailPoint(
                        label = "Center Wire Peak",
                        xFromLeftWallInches = frame.centerXInches,
                        yFromFloorInches = nailY,
                        yDropFromFrameTopInches = drop,
                        clearanceAboveBaseboardInches = clearance,
                    ),
                )
                HangingHardwareType.DUAL_D_RING -> {
                    val inset = frame.dRingInsetInches.coerceIn(0.5, max(0.5, frame.widthInches / 2.0 - 0.5))
                    listOf(
                        NailPoint(
                            label = "Left D-Ring",
                            xFromLeftWallInches = left + inset,
                            yFromFloorInches = nailY,
                            yDropFromFrameTopInches = drop,
                            clearanceAboveBaseboardInches = clearance,
                        ),
                        NailPoint(
                            label = "Right D-Ring",
                            xFromLeftWallInches = right - inset,
                            yFromFloorInches = nailY,
                            yDropFromFrameTopInches = drop,
                            clearanceAboveBaseboardInches = clearance,
                        ),
                    )
                }
            }

            val outOfBounds = left < -0.01 || right > wallW + 0.01 || bottom < baseboard - 0.01 || top > wallH + 0.01
            FrameHangingSolution(
                frame = frame,
                leftEdgeXInches = left,
                rightEdgeXInches = right,
                topEdgeFromFloorInches = top,
                bottomEdgeFromFloorInches = bottom,
                nailPoints = nails,
                isOutOfBounds = outOfBounds,
                hasOverlap = false,
            )
        }

        val withOverlaps = preliminary.mapIndexed { idx, sol ->
            val overlapsAny = preliminary.indices.any { otherIdx ->
                idx != otherIdx && boxesOverlap(sol, preliminary[otherIdx])
            }
            sol.copy(hasOverlap = overlapsAny)
        }

        val sortedByX = withOverlaps.sortedBy { it.leftEdgeXInches }
        val adjacentGaps = if (sortedByX.size >= 2) {
            sortedByX.zipWithNext { a, b ->
                AdjacentGap(
                    leftFrameTitle = a.frame.title,
                    rightFrameTitle = b.frame.title,
                    gapInches = b.leftEdgeXInches - a.rightEdgeXInches,
                )
            }
        } else {
            emptyList()
        }

        val spanW = if (withOverlaps.isEmpty()) {
            0.0
        } else {
            withOverlaps.maxOf { it.rightEdgeXInches } - withOverlaps.minOf { it.leftEdgeXInches }
        }
        val spanH = if (withOverlaps.isEmpty()) {
            0.0
        } else {
            withOverlaps.maxOf { it.topEdgeFromFloorInches } - withOverlaps.minOf { it.bottomEdgeFromFloorInches }
        }

        val furnitureNote = project.furnitureAnchorWidthInches?.takeIf { it > 0.0 }?.let { furnW ->
            val targetMin = furnW * 0.58
            val targetMax = furnW * 0.75
            when {
                spanW <= 0.0 -> null
                spanW < targetMin -> "Gallery span is narrow vs. ${UnitFormatter.formatFractionInches(furnW)} sofa (aim ~${UnitFormatter.formatFractionInches(furnW * 0.67)})."
                spanW > targetMax -> "Gallery span exceeds 75% of ${UnitFormatter.formatFractionInches(furnW)} anchor furniture."
                else -> "Balanced curatorial proportion (~${((spanW / furnW) * 100).roundToInt()}% of sofa width)."
            }
        }

        return WallSolution(
            projectId = project.id,
            frameSolutions = withOverlaps,
            adjacentGaps = adjacentGaps,
            compositionSpanWidthInches = spanW,
            compositionSpanHeightInches = spanH,
            furnitureProportionNote = furnitureNote,
        )
    }

    fun computePixelsPerInch(
        measuredPixelSpan: Double,
        referenceWidthInches: Double,
    ): Double {
        if (measuredPixelSpan <= 1.0 || referenceWidthInches <= 0.1) return 12.0
        return (measuredPixelSpan / referenceWidthInches).coerceIn(2.0, 400.0)
    }

    private fun boxesOverlap(
        a: FrameHangingSolution,
        b: FrameHangingSolution,
    ): Boolean {
        val eps = 0.05
        val xOverlap = a.leftEdgeXInches < b.rightEdgeXInches - eps && a.rightEdgeXInches > b.leftEdgeXInches + eps
        val yOverlap = a.bottomEdgeFromFloorInches < b.topEdgeFromFloorInches - eps && a.topEdgeFromFloorInches > b.bottomEdgeFromFloorInches + eps
        return xOverlap && yOverlap
    }
}
