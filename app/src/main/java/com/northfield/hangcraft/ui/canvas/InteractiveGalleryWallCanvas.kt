package com.northfield.hangcraft.ui.canvas

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.common.util.concurrent.ListenableFuture
import com.northfield.hangcraft.R
import com.northfield.hangcraft.domain.FrameHangingSolution
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.domain.UnitFormatter
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.domain.WallProject
import com.northfield.hangcraft.domain.WallSolution
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.tan

@Composable
fun InteractiveGalleryWallCanvas(
    project: WallProject,
    solution: WallSolution,
    selectedFrameId: String?,
    unit: MeasurementUnit,
    isLiveCameraBackdrop: Boolean,
    onSelectFrame: (String) -> Unit,
    onMoveFrame: (String, Double, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    var zoomScale by rememberSaveable { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var cameraErrorText by remember { mutableStateOf<String?>(null) }

    val loadedPhotos = remember { mutableStateMapOf<String, ImageBitmap?>() }
    val photoUris = project.frames.mapNotNull { it.photoUri }.distinct()
    LaunchedEffect(photoUris) {
        for (uriString in photoUris) {
            if (!loadedPhotos.containsKey(uriString)) {
                loadedPhotos[uriString] = loadThumbnailBitmap(context, uriString)
            }
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val wallBgColor = if (isLiveCameraBackdrop) {
        colorScheme.surfaceContainerLow.copy(alpha = 0.42f)
    } else {
        colorScheme.surfaceContainerLow
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .background(colorScheme.background)
            .testTag("gallery_wall_canvas"),
    ) {
        if (isLiveCameraBackdrop) {
            CameraWallBackdrop(
                onCameraUnavailable = { reason -> cameraErrorText = reason },
                modifier = Modifier.fillMaxSize(),
            )
        }

        val frameCount = solution.frameSolutions.size
        val wallWInches = project.wallWidthInches.toFloat().coerceAtLeast(12f)
        val wallHInches = project.wallHeightInches.toFloat().coerceAtLeast(12f)

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(zoomScale, panOffset) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.65f, 3.0f)
                        panOffset += pan
                    }
                }
                .pointerInput(solution.frameSolutions, zoomScale, panOffset) {
                    detectTapGestures { tapOffset ->
                        val layout = computeWallViewport(
                            canvasSize = Size(size.width.toFloat(), size.height.toFloat()),
                            wallWidthInches = wallWInches,
                            wallHeightInches = wallHInches,
                            zoomScale = zoomScale,
                            panOffset = panOffset,
                        )
                        val hit = solution.frameSolutions.lastOrNull { sol ->
                            val leftPx = layout.originX + sol.leftEdgeXInches.toFloat() * layout.pxPerInch
                            val rightPx = layout.originX + sol.rightEdgeXInches.toFloat() * layout.pxPerInch
                            val topPx = layout.originY + layout.wallPxH -
                                sol.topEdgeFromFloorInches.toFloat() * layout.pxPerInch
                            val bottomPx = layout.originY + layout.wallPxH -
                                sol.bottomEdgeFromFloorInches.toFloat() * layout.pxPerInch
                            tapOffset.x in leftPx..rightPx && tapOffset.y in topPx..bottomPx
                        }
                        if (hit != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectFrame(hit.frame.id)
                        }
                    }
                }
                .pointerInput(selectedFrameId, solution.frameSolutions, zoomScale, panOffset) {
                    var activeDragId: String? = null
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val layout = computeWallViewport(
                                canvasSize = Size(size.width.toFloat(), size.height.toFloat()),
                                wallWidthInches = wallWInches,
                                wallHeightInches = wallHInches,
                                zoomScale = zoomScale,
                                panOffset = panOffset,
                            )
                            val hit = solution.frameSolutions.lastOrNull { sol ->
                                val leftPx = layout.originX + sol.leftEdgeXInches.toFloat() * layout.pxPerInch
                                val rightPx = layout.originX + sol.rightEdgeXInches.toFloat() * layout.pxPerInch
                                val topPx = layout.originY + layout.wallPxH -
                                    sol.topEdgeFromFloorInches.toFloat() * layout.pxPerInch
                                val bottomPx = layout.originY + layout.wallPxH -
                                    sol.bottomEdgeFromFloorInches.toFloat() * layout.pxPerInch
                                startOffset.x in leftPx..rightPx && startOffset.y in topPx..bottomPx
                            }
                            activeDragId = hit?.frame?.id
                            if (activeDragId != null) {
                                onSelectFrame(activeDragId!!)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val layout = computeWallViewport(
                                canvasSize = Size(size.width.toFloat(), size.height.toFloat()),
                                wallWidthInches = wallWInches,
                                wallHeightInches = wallHInches,
                                zoomScale = zoomScale,
                                panOffset = panOffset,
                            )
                            val targetId = activeDragId
                            if (targetId != null && layout.pxPerInch > 0f) {
                                val dxIn = (dragAmount.x / layout.pxPerInch).toDouble()
                                val dyIn = (-dragAmount.y / layout.pxPerInch).toDouble()
                                onMoveFrame(targetId, dxIn, dyIn)
                            } else {
                                panOffset += dragAmount
                            }
                        },
                    )
                },
        ) {
            val layout = computeWallViewport(
                canvasSize = size,
                wallWidthInches = wallWInches,
                wallHeightInches = wallHInches,
                zoomScale = zoomScale,
                panOffset = panOffset,
            )

            drawWallGridAndBaseboard(
                project = project,
                layout = layout,
                wallBgColor = wallBgColor,
                gridColor = colorScheme.outlineVariant,
                borderColor = colorScheme.outline,
                baseboardColor = colorScheme.surfaceContainerHigh,
            )

            drawAnchorFurniture(
                project = project,
                layout = layout,
                furnitureColor = colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
                outlineColor = colorScheme.outline.copy(alpha = 0.65f),
            )

            drawCenterlineAndRake(
                project = project,
                layout = layout,
                unit = unit,
                sageColor = colorScheme.secondary,
                onSageColor = colorScheme.onSecondary,
                accentColor = colorScheme.primary,
                textMeasurer = textMeasurer,
            )

            for (sol in solution.frameSolutions) {
                drawFrameAndHardware(
                    sol = sol,
                    isSelected = sol.frame.id == selectedFrameId,
                    layout = layout,
                    unit = unit,
                    photo = sol.frame.photoUri?.let { loadedPhotos[it] },
                    selectedColor = colorScheme.primary,
                    warningColor = colorScheme.error,
                    labelBgColor = colorScheme.surface.copy(alpha = 0.92f),
                    labelTextColor = colorScheme.onSurface,
                    textMeasurer = textMeasurer,
                )
            }

            drawAdjacentGapCallouts(
                solution = solution,
                layout = layout,
                unit = unit,
                accentColor = colorScheme.secondary,
                pillBg = colorScheme.secondaryContainer,
                pillText = colorScheme.onSecondaryContainer,
                textMeasurer = textMeasurer,
            )
        }

        AnimatedVisibility(
            visible = cameraErrorText != null && isLiveCameraBackdrop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 16.dp, end = 16.dp),
        ) {
            Surface(
                color = colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = cameraErrorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        // Spatial zoom controls (top-right corner of canvas)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 12.dp),
        ) {
            Surface(
                color = colorScheme.surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(999.dp)),
            ) {
                Text(
                    text = "${(zoomScale * 100).roundToInt()}% · $frameCount",
                    style = HangCraftMonoMetricStyle,
                    color = colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            FilledTonalIconButton(
                onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(0.65f) },
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("zoom_out_button"),
            ) {
                Icon(Icons.Outlined.ZoomOut, contentDescription = stringResource(R.string.cd_zoom_out))
            }
            FilledTonalIconButton(
                onClick = {
                    zoomScale = 1f
                    panOffset = Offset.Zero
                },
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("zoom_reset_button"),
            ) {
                Icon(Icons.Outlined.CenterFocusStrong, contentDescription = stringResource(R.string.cd_zoom_reset))
            }
            FilledTonalIconButton(
                onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(3.0f) },
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("zoom_in_button"),
            ) {
                Icon(Icons.Outlined.ZoomIn, contentDescription = stringResource(R.string.cd_zoom_in))
            }
        }
    }
}

private data class WallViewport(
    val originX: Float,
    val originY: Float,
    val wallPxW: Float,
    val wallPxH: Float,
    val pxPerInch: Float,
)

private fun computeWallViewport(
    canvasSize: Size,
    wallWidthInches: Float,
    wallHeightInches: Float,
    zoomScale: Float,
    panOffset: Offset,
): WallViewport {
    val pad = 36f
    val availW = (canvasSize.width - pad * 2f).coerceAtLeast(80f)
    val availH = (canvasSize.height - pad * 2f).coerceAtLeast(80f)
    val basePxPerIn = min(availW / wallWidthInches, availH / wallHeightInches)
    val pxPerIn = basePxPerIn * zoomScale
    val wallPxW = wallWidthInches * pxPerIn
    val wallPxH = wallHeightInches * pxPerIn
    val originX = (canvasSize.width - wallPxW) / 2f + panOffset.x
    val originY = (canvasSize.height - wallPxH) / 2f + panOffset.y
    return WallViewport(originX, originY, wallPxW, wallPxH, pxPerIn)
}

private fun DrawScope.drawWallGridAndBaseboard(
    project: WallProject,
    layout: WallViewport,
    wallBgColor: Color,
    gridColor: Color,
    borderColor: Color,
    baseboardColor: Color,
) {
    drawRect(
        color = wallBgColor,
        topLeft = Offset(layout.originX, layout.originY),
        size = Size(layout.wallPxW, layout.wallPxH),
    )

    val stepIn = 12f
    var xIn = stepIn
    while (xIn < project.wallWidthInches) {
        val xPx = layout.originX + xIn * layout.pxPerInch
        drawLine(
            color = gridColor.copy(alpha = 0.45f),
            start = Offset(xPx, layout.originY),
            end = Offset(xPx, layout.originY + layout.wallPxH),
            strokeWidth = 1.2f,
        )
        xIn += stepIn
    }

    var yIn = stepIn
    while (yIn < project.wallHeightInches) {
        val yPx = layout.originY + layout.wallPxH - yIn * layout.pxPerInch
        drawLine(
            color = gridColor.copy(alpha = 0.45f),
            start = Offset(layout.originX, yPx),
            end = Offset(layout.originX + layout.wallPxW, yPx),
            strokeWidth = 1.2f,
        )
        yIn += stepIn
    }

    val baseboardH = (project.baseboardHeightInches.toFloat() * layout.pxPerInch).coerceAtLeast(2f)
    drawRect(
        color = baseboardColor,
        topLeft = Offset(layout.originX, layout.originY + layout.wallPxH - baseboardH),
        size = Size(layout.wallPxW, baseboardH),
    )

    drawRect(
        color = borderColor,
        topLeft = Offset(layout.originX, layout.originY),
        size = Size(layout.wallPxW, layout.wallPxH),
        style = Stroke(width = 2.5f),
    )
}

private fun DrawScope.drawAnchorFurniture(
    project: WallProject,
    layout: WallViewport,
    furnitureColor: Color,
    outlineColor: Color,
) {
    val furnW = project.furnitureAnchorWidthInches?.toFloat() ?: return
    if (furnW <= 0f) return
    val furnPxW = furnW * layout.pxPerInch
    val furnPxH = project.furnitureHeightInches.toFloat() * layout.pxPerInch
    val left = layout.originX + (layout.wallPxW - furnPxW) / 2f
    val top = layout.originY + layout.wallPxH - furnPxH
    drawRect(
        color = furnitureColor,
        topLeft = Offset(left, top),
        size = Size(furnPxW, furnPxH),
    )
    drawRect(
        color = outlineColor,
        topLeft = Offset(left, top),
        size = Size(furnPxW, furnPxH),
        style = Stroke(width = 2f),
    )
}

private fun DrawScope.drawCenterlineAndRake(
    project: WallProject,
    layout: WallViewport,
    unit: MeasurementUnit,
    sageColor: Color,
    onSageColor: Color,
    accentColor: Color,
    textMeasurer: TextMeasurer,
) {
    val eyeY = layout.originY + layout.wallPxH - project.eyeLevelInches.toFloat() * layout.pxPerInch
    drawLine(
        color = sageColor,
        start = Offset(layout.originX, eyeY),
        end = Offset(layout.originX + layout.wallPxW, eyeY),
        strokeWidth = 3f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f),
    )

    val badgeText = "EYE ${UnitFormatter.formatDimension(project.eyeLevelInches, unit)}"
    val measured = textMeasurer.measure(
        text = badgeText,
        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold),
    )
    val badgePadX = 8f
    val badgePadY = 4f
    drawRect(
        color = sageColor,
        topLeft = Offset(layout.originX + 8f, eyeY - measured.size.height - badgePadY * 2f - 4f),
        size = Size(measured.size.width + badgePadX * 2f, measured.size.height + badgePadY * 2f),
    )
    drawText(
        textLayoutResult = measured,
        color = onSageColor,
        topLeft = Offset(layout.originX + 8f + badgePadX, eyeY - measured.size.height - badgePadY - 4f),
    )

    if (project.layoutMode == WallLayoutMode.STAIRCASE_RAKE) {
        val slope = tan(Math.toRadians(project.rakeAngleDegrees)).toFloat()
        val halfWallIn = project.wallWidthInches.toFloat() / 2f
        val leftYIn = project.eyeLevelInches.toFloat() - halfWallIn * slope
        val rightYIn = project.eyeLevelInches.toFloat() + halfWallIn * slope
        drawLine(
            color = accentColor.copy(alpha = 0.7f),
            start = Offset(layout.originX, layout.originY + layout.wallPxH - leftYIn * layout.pxPerInch),
            end = Offset(
                layout.originX + layout.wallPxW,
                layout.originY + layout.wallPxH - rightYIn * layout.pxPerInch,
            ),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
        )
    }
}

private fun DrawScope.drawFrameAndHardware(
    sol: FrameHangingSolution,
    isSelected: Boolean,
    layout: WallViewport,
    unit: MeasurementUnit,
    photo: ImageBitmap?,
    selectedColor: Color,
    warningColor: Color,
    labelBgColor: Color,
    labelTextColor: Color,
    textMeasurer: TextMeasurer,
) {
    val f = sol.frame
    val left = layout.originX + sol.leftEdgeXInches.toFloat() * layout.pxPerInch
    val right = layout.originX + sol.rightEdgeXInches.toFloat() * layout.pxPerInch
    val top = layout.originY + layout.wallPxH - sol.topEdgeFromFloorInches.toFloat() * layout.pxPerInch
    val bottom = layout.originY + layout.wallPxH - sol.bottomEdgeFromFloorInches.toFloat() * layout.pxPerInch
    val frameW = (right - left).coerceAtLeast(8f)
    val frameH = (bottom - top).coerceAtLeast(8f)

    if (isSelected || sol.hasOverlap || sol.isOutOfBounds) {
        val ringColor = if (sol.hasOverlap || sol.isOutOfBounds) warningColor else selectedColor
        drawRect(
            color = ringColor.copy(alpha = 0.16f),
            topLeft = Offset(left - 6f, top - 6f),
            size = Size(frameW + 12f, frameH + 12f),
        )
        drawRect(
            color = ringColor,
            topLeft = Offset(left - 6f, top - 6f),
            size = Size(frameW + 12f, frameH + 12f),
            style = Stroke(width = if (isSelected) 4f else 2.5f),
        )
    }

    // Outer frame molding
    drawRect(
        color = Color(f.frameColorHex),
        topLeft = Offset(left, top),
        size = Size(frameW, frameH),
    )

    // Mat board inside molding
    val moldingPx = (0.75f * layout.pxPerInch).coerceIn(3f, min(frameW, frameH) * 0.15f)
    val matLeft = left + moldingPx
    val matTop = top + moldingPx
    val matW = (frameW - moldingPx * 2f).coerceAtLeast(4f)
    val matH = (frameH - moldingPx * 2f).coerceAtLeast(4f)
    drawRect(
        color = Color(0xFFF8F5EF),
        topLeft = Offset(matLeft, matTop),
        size = Size(matW, matH),
    )

    // Art opening inside mat
    val matPx = (f.matWidthInches.toFloat() * layout.pxPerInch).coerceIn(0f, min(matW, matH) * 0.4f)
    val artLeft = matLeft + matPx
    val artTop = matTop + matPx
    val artW = (matW - matPx * 2f).coerceAtLeast(2f)
    val artH = (matH - matPx * 2f).coerceAtLeast(2f)

    if (photo != null) {
        drawImage(
            image = photo,
            dstOffset = IntOffset(artLeft.roundToInt(), artTop.roundToInt()),
            dstSize = IntSize(artW.roundToInt().coerceAtLeast(1), artH.roundToInt().coerceAtLeast(1)),
        )
    } else {
        drawRect(
            color = Color(f.artTintHex),
            topLeft = Offset(artLeft, artTop),
            size = Size(artW, artH),
        )
    }

    // Hardware drop & nail crosshairs
    drawFrameNails(sol = sol, topPx = top, layout = layout, selectedColor = selectedColor)

    // Frame label badge below frame when selected
    if (isSelected) {
        drawFrameLabelBadge(
            sol = sol,
            leftPx = left,
            bottomPx = bottom,
            layout = layout,
            unit = unit,
            labelBgColor = labelBgColor,
            labelTextColor = labelTextColor,
            textMeasurer = textMeasurer,
        )
    }
}

private fun DrawScope.drawFrameNails(
    sol: FrameHangingSolution,
    topPx: Float,
    layout: WallViewport,
    selectedColor: Color,
) {
    sol.nailPoints.forEach { nail ->
        val nx = layout.originX + nail.xFromLeftWallInches.toFloat() * layout.pxPerInch
        val ny = layout.originY + layout.wallPxH - nail.yFromFloorInches.toFloat() * layout.pxPerInch
        drawLine(
            color = selectedColor.copy(alpha = 0.75f),
            start = Offset(nx, topPx),
            end = Offset(nx, ny),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f),
        )
        drawCircle(color = selectedColor, radius = 6.5f, center = Offset(nx, ny))
        drawCircle(color = Color.White, radius = 2.5f, center = Offset(nx, ny))
    }
}

private fun DrawScope.drawFrameLabelBadge(
    sol: FrameHangingSolution,
    leftPx: Float,
    bottomPx: Float,
    layout: WallViewport,
    unit: MeasurementUnit,
    labelBgColor: Color,
    labelTextColor: Color,
    textMeasurer: TextMeasurer,
) {
    val f = sol.frame
    val nail = sol.nailPoints.firstOrNull()
    val tag = if (nail != null) {
        "${f.title} · Y ${UnitFormatter.formatDimension(nail.yFromFloorInches, unit)}"
    } else {
        f.title
    }
    val measured = textMeasurer.measure(
        text = tag,
        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
    )
    val bx = leftPx.coerceAtLeast(layout.originX)
    val by = bottomPx + 6f
    drawRect(
        color = labelBgColor,
        topLeft = Offset(bx, by),
        size = Size(measured.size.width + 12f, measured.size.height + 6f),
    )
    drawText(
        textLayoutResult = measured,
        color = labelTextColor,
        topLeft = Offset(bx + 6f, by + 3f),
    )
}

private fun DrawScope.drawAdjacentGapCallouts(
    solution: WallSolution,
    layout: WallViewport,
    unit: MeasurementUnit,
    accentColor: Color,
    pillBg: Color,
    pillText: Color,
    textMeasurer: TextMeasurer,
) {
    val sorted = solution.frameSolutions.sortedBy { it.leftEdgeXInches }
    if (sorted.size < 2) return
    sorted.zipWithNext { a, b ->
        val gapIn = b.leftEdgeXInches - a.rightEdgeXInches
        val x1 = layout.originX + a.rightEdgeXInches.toFloat() * layout.pxPerInch
        val x2 = layout.originX + b.leftEdgeXInches.toFloat() * layout.pxPerInch
        val yMid = layout.originY + layout.wallPxH -
            ((a.frame.centerYInches + b.frame.centerYInches) / 2.0).toFloat() * layout.pxPerInch
        if (x2 - x1 > 10f) {
            drawLine(
                color = accentColor,
                start = Offset(x1, yMid),
                end = Offset(x2, yMid),
                strokeWidth = 2.5f,
            )
            val txt = UnitFormatter.formatDimension(gapIn, unit)
            val measured = textMeasurer.measure(
                text = txt,
                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            )
            val cx = (x1 + x2) / 2f
            val pillW = measured.size.width + 10f
            val pillH = measured.size.height + 4f
            drawRect(
                color = pillBg,
                topLeft = Offset(cx - pillW / 2f, yMid - pillH - 4f),
                size = Size(pillW, pillH),
            )
            drawText(
                textLayoutResult = measured,
                color = pillText,
                topLeft = Offset(cx - measured.size.width / 2f, yMid - pillH - 2f),
            )
        }
    }
}

@Composable
private fun CameraWallBackdrop(
    onCameraUnavailable: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hasPermission = remember(context) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
    }

    if (!hasPermission) {
        LaunchedEffect(Unit) {
            onCameraUnavailable("Camera permission needed for live lens overlay — showing architectural studio wall.")
        }
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer))
        return
    }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val providerFuture: ListenableFuture<ProcessCameraProvider> =
            ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var boundProvider: ProcessCameraProvider? = null
        providerFuture.addListener(
            {
                runCatching {
                    val provider = providerFuture.get()
                    boundProvider = provider
                    if (!provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                        onCameraUnavailable("No rear camera detected — using architectural studio wall.")
                        return@runCatching
                    }
                    val preview = Preview.Builder().build().apply {
                        setSurfaceProvider(previewView.surfaceProvider)
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                    )
                }.onFailure {
                    onCameraUnavailable("Camera lens unavailable on this device — using studio wall.")
                }
            },
            executor,
        )
        onDispose {
            runCatching { boundProvider?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier,
    )
}

private suspend fun loadThumbnailBitmap(
    context: Context,
    uriString: String,
): ImageBitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val uri = Uri.parse(uriString)
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
            }
        }.getOrNull()
    }
