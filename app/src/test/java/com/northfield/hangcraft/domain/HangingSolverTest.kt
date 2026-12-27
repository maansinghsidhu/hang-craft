package com.northfield.hangcraft.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HangingSolverTest {
    @Test
    fun `eye level row centers frames horizontally with exact uniform gap and 57 inch center`() {
        val project = SampleGalleryWalls.defaultLivingRoomTriptych()
        val solution = HangingSolver.solve(project)

        assertEquals(3, solution.frameSolutions.size)
        // Frame widths: 16 + 20 + 16 = 52 in, gaps: 2 * 2.5 = 5 in -> total span 57 in on 120 in wall -> left = 31.5 in
        val first = solution.frameSolutions[0]
        val second = solution.frameSolutions[1]
        val third = solution.frameSolutions[2]

        assertEquals(31.5, first.leftEdgeXInches, 0.01)
        assertEquals(47.5, first.rightEdgeXInches, 0.01)
        assertEquals(50.0, second.leftEdgeXInches, 0.01)
        assertEquals(70.0, second.rightEdgeXInches, 0.01)
        assertEquals(72.5, third.leftEdgeXInches, 0.01)

        // All centered at 57.0"
        assertEquals(67.0, first.topEdgeFromFloorInches, 0.01)
        assertEquals(69.0, second.topEdgeFromFloorInches, 0.01)
        assertEquals(67.0, third.topEdgeFromFloorInches, 0.01)

        // Sawtooth vs Dual D-Ring vs Wire Sag nail offsets
        assertEquals(1, first.nailPoints.size)
        assertEquals(66.0, first.nailPoints[0].yFromFloorInches, 0.01)

        assertEquals(2, second.nailPoints.size)
        assertEquals(51.75, second.nailPoints[0].xFromLeftWallInches, 0.01)
        assertEquals(68.25, second.nailPoints[1].xFromLeftWallInches, 0.01)
        assertEquals(66.25, second.nailPoints[0].yFromFloorInches, 0.01)

        assertEquals(1, third.nailPoints.size)
        assertEquals(64.75, third.nailPoints[0].yFromFloorInches, 0.01)

        assertTrue(solution.adjacentGaps.all { kotlin.math.abs(it.gapInches - 2.5) < 0.01 })
        assertFalse(solution.frameSolutions.any { it.hasOverlap })
        assertFalse(solution.frameSolutions.any { it.isOutOfBounds })
    }

    @Test
    fun `staircase rake advances vertical frame centers monotonically along slope`() {
        val project = SampleGalleryWalls.staircaseRakePreset()
        val solution = HangingSolver.solve(project)

        assertEquals(4, solution.frameSolutions.size)
        val ys = solution.frameSolutions.map { it.frame.centerYInches }
        assertTrue(ys[0] < ys[1] && ys[1] < ys[2] && ys[2] < ys[3])
    }

    @Test
    fun `unit formatter converts inches to centimeters accurately`() {
        assertEquals("57.00\"", UnitFormatter.formatDimension(57.0, MeasurementUnit.INCHES))
        assertEquals("144.8 cm", UnitFormatter.formatDimension(57.0, MeasurementUnit.CENTIMETERS))
        assertEquals("2 1/2\"", UnitFormatter.formatFractionInches(2.5))
    }
}
