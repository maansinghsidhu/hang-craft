package com.northfield.hangcraft.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportCodecTest {
    @Test
    fun `csv formula injection cells are neutralized with leading quote`() {
        assertEquals("\"'=SUM(A1:A2)\"", ExportCodec.sanitizeCsvCell("=SUM(A1:A2)"))
        assertEquals("\"'+1234\"", ExportCodec.sanitizeCsvCell("+1234"))
        assertEquals("\"'-cmd\"", ExportCodec.sanitizeCsvCell("-cmd"))
        assertEquals("\"'@HYPERLINK\"", ExportCodec.sanitizeCsvCell("@HYPERLINK"))
        assertEquals("Living Room", ExportCodec.sanitizeCsvCell("Living Room"))
    }

    @Test
    fun `csv export outputs escaped header and rows for all nails`() {
        val project = SampleGalleryWalls.defaultLivingRoomTriptych().copy(name = "=DangerWall")
        val solution = HangingSolver.solve(project)
        val csv = ExportCodec.exportNailCsv(project, solution, MeasurementUnit.INCHES)

        assertTrue(csv.contains("\"'=DangerWall\""))
        assertTrue(csv.contains("Left D-Ring"))
        assertTrue(csv.contains("Right D-Ring"))
    }

    @Test
    fun `backup json roundtrip enforces size and count bounds`() {
        val project = SampleGalleryWalls.defaultLivingRoomTriptych()
        val encoded = ExportCodec.encodeBackupJson(listOf(project), 1_760_000_000_000L)
        val decoded = ExportCodec.decodeBackupJson(encoded).getOrThrow()

        assertEquals(1, decoded.size)
        assertEquals(project.name, decoded[0].name)

        val oversized = "x".repeat(ExportCodec.MAX_IMPORT_BYTES + 64)
        assertTrue(ExportCodec.decodeBackupJson(oversized).isFailure)
        assertFalse(ExportCodec.decodeBackupJson("{not valid json").isSuccess)
    }
}
