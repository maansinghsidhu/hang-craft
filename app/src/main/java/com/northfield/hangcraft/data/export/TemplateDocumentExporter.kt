package com.northfield.hangcraft.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.hangcraft.domain.ExportCodec
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.domain.NailPoint
import com.northfield.hangcraft.domain.UnitFormatter
import com.northfield.hangcraft.domain.WallProject
import com.northfield.hangcraft.domain.WallSolution
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

object TemplateDocumentExporter {
    private const val EXPORT_SUBDIR = "exports"
    private const val LETTER_WIDTH_PT = 612
    private const val LETTER_HEIGHT_PT = 792
    private const val POINTS_PER_INCH = 72f

    private fun exportsDir(context: Context): File {
        return File(context.cacheDir, EXPORT_SUBDIR).apply { mkdirs() }
    }

    suspend fun exportAnnotatedWallPng(
        context: Context,
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ): File =
        withContext(Dispatchers.IO) {
            val width = 1600
            val height = 1040
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            canvas.drawColor(Color.parseColor("#FAF8F5"))

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1C1917")
                textSize = 36f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#57534E")
                textSize = 22f
                typeface = Typeface.MONOSPACE
            }
            canvas.drawText("HangCraft Blueprint — ${project.name}", 56f, 64f, headerPaint)
            canvas.drawText(
                "${project.roomName} · ${UnitFormatter.formatDimension(project.wallWidthInches, unit)} × " +
                    "${UnitFormatter.formatDimension(project.wallHeightInches, unit)} · " +
                    "Eye-Line ${UnitFormatter.formatDimension(project.eyeLevelInches, unit)}",
                56f,
                100f,
                subPaint,
            )

            val padL = 72f
            val padT = 132f
            val areaW = width - 144f
            val areaH = height - 220f
            val scale = min(areaW / project.wallWidthInches.toFloat(), areaH / project.wallHeightInches.toFloat())
            val wallDrawW = project.wallWidthInches.toFloat() * scale
            val wallDrawH = project.wallHeightInches.toFloat() * scale
            val originX = padL + (areaW - wallDrawW) / 2f
            val originY = padT + (areaH - wallDrawH) / 2f

            val wallRect = RectF(originX, originY, originX + wallDrawW, originY + wallDrawH)
            val wallFill = Paint().apply { color = Color.parseColor("#F3EFE9") }
            val wallStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#78716C")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawRect(wallRect, wallFill)
            canvas.drawRect(wallRect, wallStroke)

            val eyeY = originY + wallDrawH - (project.eyeLevelInches.toFloat() * scale)
            val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4D7C0F")
                strokeWidth = 3f
                pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
            }
            canvas.drawLine(originX, eyeY, originX + wallDrawW, eyeY, eyePaint)

            drawAnnotatedWallFrames(
                canvas = canvas,
                solution = solution,
                unit = unit,
                originX = originX,
                originY = originY,
                wallDrawH = wallDrawH,
                scale = scale,
            )

            val outFile = File(exportsDir(context), "hangcraft-blueprint-${project.id}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bitmap.recycle()
            outFile
        }

    private fun drawAnnotatedWallFrames(
        canvas: Canvas,
        solution: WallSolution,
        unit: MeasurementUnit,
        originX: Float,
        originY: Float,
        wallDrawH: Float,
        scale: Float,
    ) {
        val frameFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E7DFD3") }
        val frameBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2B241E")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val nailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B45309") }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 18f
            typeface = Typeface.MONOSPACE
        }

        for (sol in solution.frameSolutions) {
            val left = originX + sol.leftEdgeXInches.toFloat() * scale
            val right = originX + sol.rightEdgeXInches.toFloat() * scale
            val top = originY + wallDrawH - sol.topEdgeFromFloorInches.toFloat() * scale
            val bottom = originY + wallDrawH - sol.bottomEdgeFromFloorInches.toFloat() * scale
            val rect = RectF(left, top, right, bottom)
            canvas.drawRect(rect, frameFill)
            canvas.drawRect(rect, frameBorder)

            sol.nailPoints.forEach { nail ->
                val nx = originX + nail.xFromLeftWallInches.toFloat() * scale
                val ny = originY + wallDrawH - nail.yFromFloorInches.toFloat() * scale
                canvas.drawCircle(nx, ny, 9f, nailPaint)
                val xTxt = UnitFormatter.formatDimension(nail.xFromLeftWallInches, unit)
                val yTxt = UnitFormatter.formatDimension(nail.yFromFloorInches, unit)
                canvas.drawText("X:$xTxt Y:$yTxt", left, bottom + 24f, labelPaint)
            }
        }
    }

    suspend fun exportCsvFile(
        context: Context,
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ): File =
        withContext(Dispatchers.IO) {
            val csv = ExportCodec.exportNailCsv(project, solution, unit)
            val outFile = File(exportsDir(context), "hangcraft-nails-${project.id}.csv")
            outFile.writeText(csv)
            outFile
        }

    suspend fun exportProTiledDrillingPdf(
        context: Context,
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ): File =
        withContext(Dispatchers.IO) {
            val doc = PdfDocument()
            drawSpecSheetPage(doc, project, solution, unit)
            drawTrueScaleDrillTiles(doc, project, solution, unit)

            val outFile = File(exportsDir(context), "hangcraft-1to1-template-${project.id}.pdf")
            FileOutputStream(outFile).use { fos ->
                doc.writeTo(fos)
            }
            doc.close()
            outFile
        }

    private fun drawSpecSheetPage(
        doc: PdfDocument,
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(LETTER_WIDTH_PT, LETTER_HEIGHT_PT, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas
        c.drawColor(Color.parseColor("#FAF8F5"))

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#292524")
            textSize = 11f
            typeface = Typeface.MONOSPACE
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45309")
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        c.drawText("HangCraft Client Curatorial Spec Sheet", 42f, 52f, titlePaint)
        c.drawText(
            "Project: ${project.name} (${project.roomName}) | Wall: " +
                "${UnitFormatter.formatDimension(project.wallWidthInches, unit)} × " +
                "${UnitFormatter.formatDimension(project.wallHeightInches, unit)}",
            42f,
            76f,
            bodyPaint,
        )
        c.drawText(
            "Museum Centerline: ${UnitFormatter.formatDimension(project.eyeLevelInches, unit)} | " +
                "Uniform Gap: ${UnitFormatter.formatDimension(project.uniformGapInches, unit)}",
            42f,
            94f,
            accentPaint,
        )

        var y = 132f
        solution.frameSolutions.forEachIndexed { idx, sol ->
            val f = sol.frame
            c.drawText(
                "${idx + 1}. ${f.title} — ${UnitFormatter.formatDimension(f.widthInches, unit)} × " +
                    "${UnitFormatter.formatDimension(f.heightInches, unit)} | " +
                    "Mat ${UnitFormatter.formatDimension(f.matWidthInches, unit)}",
                42f,
                y,
                bodyPaint,
            )
            y += 16f
            for (nail in sol.nailPoints) {
                val xTxt = UnitFormatter.formatDimension(nail.xFromLeftWallInches, unit)
                val yTxt = UnitFormatter.formatDimension(nail.yFromFloorInches, unit)
                c.drawText(
                    "   • ${nail.label}: X=$xTxt from left | Y=$yTxt from floor",
                    42f,
                    y,
                    accentPaint,
                )
                y += 15f
            }
            y += 8f
            if (y > LETTER_HEIGHT_PT - 60f) return@forEachIndexed
        }
        doc.finishPage(page)
    }

    private fun drawTrueScaleDrillTiles(
        doc: PdfDocument,
        project: WallProject,
        solution: WallSolution,
        unit: MeasurementUnit,
    ) {
        val allNails = solution.frameSolutions.flatMap { sol ->
            sol.nailPoints.map { nail -> sol.frame.title to nail }
        }
        if (allNails.isEmpty()) return

        val marginInches = 0.5
        val printableWInches = (LETTER_WIDTH_PT / POINTS_PER_INCH) - 1.0f
        val printableHInches = (LETTER_HEIGHT_PT / POINTS_PER_INCH) - 1.2f

        val minX = max(0.0, allNails.minOf { it.second.xFromLeftWallInches } - 2.0)
        val maxX = min(project.wallWidthInches, allNails.maxOf { it.second.xFromLeftWallInches } + 2.0)
        val minY = max(0.0, allNails.minOf { it.second.yFromFloorInches } - 2.0)
        val maxY = min(project.wallHeightInches, allNails.maxOf { it.second.yFromFloorInches } + 2.0)

        val cols = ceil(max(1.0, maxX - minX) / printableWInches).toInt().coerceIn(1, 6)
        val rows = ceil(max(1.0, maxY - minY) / printableHInches).toInt().coerceIn(1, 4)

        val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B45309")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1917")
            textSize = 10f
            typeface = Typeface.MONOSPACE
        }

        var pageNumber = 2
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val tileLeftIn = minX + col * printableWInches
                val tileRightIn = tileLeftIn + printableWInches
                val tileTopIn = maxY - row * printableHInches
                val tileBottomIn = tileTopIn - printableHInches

                val hasAnyNail = allNails.any { (_, n) ->
                    n.xFromLeftWallInches in tileLeftIn..tileRightIn &&
                        n.yFromFloorInches in tileBottomIn..tileTopIn
                }
                if (!hasAnyNail && !(row == 0 && col == 0)) continue

                val pageInfo = PdfDocument.PageInfo.Builder(
                    LETTER_WIDTH_PT,
                    LETTER_HEIGHT_PT,
                    pageNumber++,
                ).create()
                val page = doc.startPage(pageInfo)
                drawDrillTilePage(
                    canvas = page.canvas,
                    row = row,
                    col = col,
                    tileLeftIn = tileLeftIn,
                    tileRightIn = tileRightIn,
                    tileTopIn = tileTopIn,
                    tileBottomIn = tileBottomIn,
                    marginInches = marginInches,
                    allNails = allNails,
                    unit = unit,
                    targetPaint = targetPaint,
                    textPaint = textPaint,
                )
                doc.finishPage(page)
            }
        }
    }

    private fun drawDrillTilePage(
        canvas: Canvas,
        row: Int,
        col: Int,
        tileLeftIn: Double,
        tileRightIn: Double,
        tileTopIn: Double,
        tileBottomIn: Double,
        marginInches: Double,
        allNails: List<Pair<String, NailPoint>>,
        unit: MeasurementUnit,
        targetPaint: Paint,
        textPaint: Paint,
    ) {
        canvas.drawColor(Color.WHITE)
        canvas.drawText(
            "1:1 True-Scale Drill Tile [Row ${row + 1}, Col ${col + 1}] — Verify 1\" Scale Bar = 72pt",
            36f,
            28f,
            textPaint,
        )
        canvas.drawLine(36f, 40f, 36f + POINTS_PER_INCH, 40f, targetPaint)

        for ((frameTitle, nail) in allNails) {
            if (nail.xFromLeftWallInches in tileLeftIn..tileRightIn &&
                nail.yFromFloorInches in tileBottomIn..tileTopIn
            ) {
                val px = ((nail.xFromLeftWallInches - tileLeftIn) + marginInches).toFloat() * POINTS_PER_INCH
                val py = ((tileTopIn - nail.yFromFloorInches) + 0.8).toFloat() * POINTS_PER_INCH
                canvas.drawCircle(px, py, 12f, targetPaint)
                canvas.drawLine(px - 18f, py, px + 18f, py, targetPaint)
                canvas.drawLine(px, py - 18f, px, py + 18f, targetPaint)
                val xTxt = UnitFormatter.formatDimension(nail.xFromLeftWallInches, unit)
                val yTxt = UnitFormatter.formatDimension(nail.yFromFloorInches, unit)
                canvas.drawText("$frameTitle ($xTxt, $yTxt)", px + 14f, py - 6f, textPaint)
            }
        }
    }

    fun buildShareFileIntent(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String,
    ): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle)
    }
}
