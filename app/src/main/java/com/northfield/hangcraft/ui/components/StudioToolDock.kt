package com.northfield.hangcraft.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hangcraft.R
import com.northfield.hangcraft.domain.FrameSpec
import com.northfield.hangcraft.domain.HangingHardwareType
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.domain.UnitFormatter
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.domain.WallProject
import com.northfield.hangcraft.ui.StudioDockMode
import com.northfield.hangcraft.ui.StudioUiState
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioToolDock(
    state: StudioUiState,
    onSelectDockMode: (StudioDockMode) -> Unit,
    onSelectFrame: (String) -> Unit,
    onAddFrame: () -> Unit,
    onRemoveSelectedFrame: () -> Unit,
    onPickArtPhoto: () -> Unit,
    onUpdateWallDimensions: (
        widthInches: Double?,
        heightInches: Double?,
        eyeLevelInches: Double?,
        uniformGapInches: Double?,
        gapLocked: Boolean?,
        layoutMode: WallLayoutMode?,
        rakeAngleDegrees: Double?,
        furnitureWidthInches: Double?,
    ) -> Unit,
    onUpdateSelectedFrame: (
        widthInches: Double?,
        heightInches: Double?,
        matWidthInches: Double?,
        hardwareType: HangingHardwareType?,
        hardwareDropInches: Double?,
        dRingInsetInches: Double?,
    ) -> Unit,
    onOpenCalibrator: () -> Unit,
    onShareText: () -> Unit,
    onSharePng: () -> Unit,
    onExportCsv: () -> Unit,
    onExportProPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            // Mode selector strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                DockModeChip(
                    label = stringResource(R.string.dock_wall),
                    selected = state.dockMode == StudioDockMode.WALL,
                    tag = "dock_tab_wall",
                    onClick = { onSelectDockMode(StudioDockMode.WALL) },
                )
                DockModeChip(
                    label = stringResource(R.string.dock_frames),
                    selected = state.dockMode == StudioDockMode.FRAMES,
                    tag = "dock_tab_frames",
                    onClick = { onSelectDockMode(StudioDockMode.FRAMES) },
                )
                DockModeChip(
                    label = stringResource(R.string.dock_hardware),
                    selected = state.dockMode == StudioDockMode.HARDWARE,
                    tag = "dock_tab_hardware",
                    onClick = { onSelectDockMode(StudioDockMode.HARDWARE) },
                )
                DockModeChip(
                    label = stringResource(R.string.dock_nails),
                    selected = state.dockMode == StudioDockMode.NAILS,
                    tag = "dock_tab_nails",
                    onClick = { onSelectDockMode(StudioDockMode.NAILS) },
                )
                DockModeChip(
                    label = stringResource(R.string.dock_export),
                    selected = state.dockMode == StudioDockMode.EXPORT,
                    tag = "dock_tab_export",
                    onClick = { onSelectDockMode(StudioDockMode.EXPORT) },
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            AnimatedContent(
                targetState = state.dockMode,
                label = "dock_mode_content",
            ) { mode ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    when (mode) {
                        StudioDockMode.WALL -> WallInspectorPanel(
                            wall = state.activeWall,
                            unit = state.preferences.unit,
                            isProUnlocked = state.isProUnlocked,
                            onUpdate = onUpdateWallDimensions,
                            onOpenCalibrator = onOpenCalibrator,
                        )
                        StudioDockMode.FRAMES -> FramesInspectorPanel(
                            wall = state.activeWall,
                            selectedFrame = state.selectedFrame,
                            unit = state.preferences.unit,
                            onSelectFrame = onSelectFrame,
                            onAddFrame = onAddFrame,
                            onRemoveSelectedFrame = onRemoveSelectedFrame,
                            onPickArtPhoto = onPickArtPhoto,
                            onUpdateFrame = onUpdateSelectedFrame,
                        )
                        StudioDockMode.HARDWARE -> HardwareInspectorPanel(
                            wall = state.activeWall,
                            selectedFrame = state.selectedFrame,
                            unit = state.preferences.unit,
                            onSelectFrame = onSelectFrame,
                            onUpdateFrame = onUpdateSelectedFrame,
                            onUpdateWall = onUpdateWallDimensions,
                        )
                        StudioDockMode.NAILS -> NailCoordinatesPanel(
                            state = state,
                            onShareText = onShareText,
                        )
                        StudioDockMode.EXPORT -> ExportPanel(
                            isProUnlocked = state.isProUnlocked,
                            isExporting = state.isExporting,
                            onShareText = onShareText,
                            onSharePng = onSharePng,
                            onExportCsv = onExportCsv,
                            onExportProPdf = onExportProPdf,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockModeChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = Modifier
            .sizeIn(minHeight = 40.dp)
            .testTag(tag),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallInspectorPanel(
    wall: WallProject,
    unit: MeasurementUnit,
    isProUnlocked: Boolean,
    onUpdate: (Double?, Double?, Double?, Double?, Boolean?, WallLayoutMode?, Double?, Double?) -> Unit,
    onOpenCalibrator: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Wall ${UnitFormatter.formatDimension(wall.wallWidthInches, unit)} × " +
                    UnitFormatter.formatDimension(wall.wallHeightInches, unit),
                style = HangCraftMonoMetricStyle,
            )
            OutlinedButton(
                onClick = onOpenCalibrator,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("calibrate_wall_button"),
            ) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_calibrate))
            }
        }

        Text(
            text = "Museum Eye-Line: ${UnitFormatter.formatDimension(wall.eyeLevelInches, unit)}",
            style = MaterialTheme.typography.bodySmall,
        )
        Slider(
            value = wall.eyeLevelInches.toFloat(),
            onValueChange = { value ->
                val snapped = (value * 2f).roundToInt() / 2.0
                onUpdate(null, null, snapped, null, null, null, null, null)
            },
            valueRange = 48f..72f,
            modifier = Modifier.testTag("eye_level_slider"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Wall Width: ${UnitFormatter.formatDimension(wall.wallWidthInches, unit)}",
                style = MaterialTheme.typography.bodySmall,
            )
            TextButton(
                onClick = { onUpdate(null, null, 57.0, null, null, null, null, null) },
                modifier = Modifier.testTag("reset_57_eye_line"),
            ) {
                Text("Reset 57\"")
            }
        }
        Slider(
            value = wall.wallWidthInches.toFloat(),
            onValueChange = { value ->
                val snapped = value.roundToInt().toDouble()
                onUpdate(snapped, null, null, null, null, null, null, null)
            },
            valueRange = 48f..240f,
            modifier = Modifier.testTag("wall_width_slider"),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            WallLayoutMode.entries.forEach { mode ->
                val label = when (mode) {
                    WallLayoutMode.EYE_LEVEL_ROW -> "57\" Row"
                    WallLayoutMode.GRID_MATRIX -> "Grid"
                    WallLayoutMode.STAIRCASE_RAKE -> if (isProUnlocked) "Staircase" else "Staircase (Pro)"
                    WallLayoutMode.SALON_CLUSTER -> if (isProUnlocked) "Salon" else "Salon (Pro)"
                }
                FilterChip(
                    selected = wall.layoutMode == mode,
                    onClick = { onUpdate(null, null, null, null, null, mode, null, null) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("layout_mode_${mode.name.lowercase()}"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FramesInspectorPanel(
    wall: WallProject,
    selectedFrame: FrameSpec?,
    unit: MeasurementUnit,
    onSelectFrame: (String) -> Unit,
    onAddFrame: () -> Unit,
    onRemoveSelectedFrame: () -> Unit,
    onPickArtPhoto: () -> Unit,
    onUpdateFrame: (Double?, Double?, Double?, HangingHardwareType?, Double?, Double?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            wall.frames.forEachIndexed { idx, frame ->
                FilterChip(
                    selected = frame.id == selectedFrame?.id,
                    onClick = { onSelectFrame(frame.id) },
                    label = { Text("#${idx + 1} ${frame.title}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("select_frame_$idx"),
                )
            }
            OutlinedButton(
                onClick = onAddFrame,
                modifier = Modifier
                    .sizeIn(minHeight = 40.dp)
                    .testTag("add_frame_button"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_add_frame))
            }
        }

        if (selectedFrame != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onPickArtPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("pick_art_photo_button"),
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (selectedFrame.photoUri != null) {
                            stringResource(R.string.action_replace_art_photo)
                        } else {
                            stringResource(R.string.action_pick_art_photo)
                        },
                    )
                }
                IconButton(
                    onClick = onRemoveSelectedFrame,
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("remove_frame_button"),
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_remove_frame))
                }
            }

            Text(
                text = "Frame Width: ${UnitFormatter.formatDimension(selectedFrame.widthInches, unit)} · " +
                    "Height: ${UnitFormatter.formatDimension(selectedFrame.heightInches, unit)}",
                style = HangCraftMonoMetricStyle,
            )
            Slider(
                value = selectedFrame.widthInches.toFloat(),
                onValueChange = { valW ->
                    onUpdateFrame(valW.roundToInt().toDouble(), null, null, null, null, null)
                },
                valueRange = 6f..48f,
                modifier = Modifier.testTag("frame_width_slider"),
            )
            Text(
                text = "Mat Border: ${UnitFormatter.formatDimension(selectedFrame.matWidthInches, unit)}",
                style = MaterialTheme.typography.bodySmall,
            )
            Slider(
                value = selectedFrame.matWidthInches.toFloat(),
                onValueChange = { valMat ->
                    val snapped = (valMat * 4f).roundToInt() / 4.0
                    onUpdateFrame(null, null, snapped, null, null, null)
                },
                valueRange = 0f..5f,
                modifier = Modifier.testTag("frame_mat_slider"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HardwareInspectorPanel(
    wall: WallProject,
    selectedFrame: FrameSpec?,
    unit: MeasurementUnit,
    onSelectFrame: (String) -> Unit,
    onUpdateFrame: (Double?, Double?, Double?, HangingHardwareType?, Double?, Double?) -> Unit,
    onUpdateWall: (Double?, Double?, Double?, Double?, Boolean?, WallLayoutMode?, Double?, Double?) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Uniform Gap Lock Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Uniform Inter-Frame Gap: ${UnitFormatter.formatDimension(wall.uniformGapInches, unit)}",
                style = HangCraftMonoMetricStyle,
            )
            FilterChip(
                selected = wall.gapLocked,
                onClick = { onUpdateWall(null, null, null, null, !wall.gapLocked, null, null, null) },
                leadingIcon = {
                    Icon(
                        if (wall.gapLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                        contentDescription = null,
                    )
                },
                label = { Text(if (wall.gapLocked) "Gap Locked" else "Free") },
                modifier = Modifier.testTag("gap_lock_chip"),
            )
        }
        Slider(
            value = wall.uniformGapInches.toFloat(),
            onValueChange = { raw ->
                val snapped = (raw * 4f).roundToInt() / 4.0
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onUpdateWall(null, null, null, snapped, true, null, null, null)
            },
            valueRange = 0.5f..10f,
            modifier = Modifier.testTag("uniform_gap_slider"),
        )

        HorizontalDivider()

        if (selectedFrame != null) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                wall.frames.forEachIndexed { idx, f ->
                    FilterChip(
                        selected = f.id == selectedFrame.id,
                        onClick = { onSelectFrame(f.id) },
                        label = { Text("#${idx + 1}") },
                    )
                }
                HangingHardwareType.entries.forEach { hw ->
                    val label = when (hw) {
                        HangingHardwareType.SAWTOOTH -> "Sawtooth"
                        HangingHardwareType.WIRE_TAUT -> "Wire Sag"
                        HangingHardwareType.DUAL_D_RING -> "Dual D-Ring"
                    }
                    FilterChip(
                        selected = selectedFrame.hardwareType == hw,
                        onClick = { onUpdateFrame(null, null, null, hw, null, null) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("hardware_type_${hw.name.lowercase()}"),
                    )
                }
            }

            Text(
                text = "Hardware Drop From Top Edge: " +
                    UnitFormatter.formatDimension(selectedFrame.hardwareDropInches, unit),
                style = HangCraftMonoMetricStyle,
            )
            Slider(
                value = selectedFrame.hardwareDropInches.toFloat(),
                onValueChange = { raw ->
                    val snapped = (raw * 4f).roundToInt() / 4.0
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onUpdateFrame(null, null, null, null, snapped, null)
                },
                valueRange = 0.25f..8.0f,
                modifier = Modifier.testTag("hardware_drop_slider"),
            )

            if (selectedFrame.hardwareType == HangingHardwareType.DUAL_D_RING) {
                Text(
                    text = "D-Ring Side Inset: ${UnitFormatter.formatDimension(selectedFrame.dRingInsetInches, unit)}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Slider(
                    value = selectedFrame.dRingInsetInches.toFloat(),
                    onValueChange = { raw ->
                        val snapped = (raw * 4f).roundToInt() / 4.0
                        onUpdateFrame(null, null, null, null, null, snapped)
                    },
                    valueRange = 0.5f..6.0f,
                    modifier = Modifier.testTag("dring_inset_slider"),
                )
            }
        }
    }
}

@Composable
private fun NailCoordinatesPanel(
    state: StudioUiState,
    onShareText: () -> Unit,
) {
    val unit = state.preferences.unit
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("nail_coordinates_panel"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Exact Nail-Hook Schedule",
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(
                onClick = onShareText,
                modifier = Modifier.testTag("quick_share_checklist_button"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_share_text))
            }
        }

        state.solution.furnitureProportionNote?.let { note ->
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        state.solution.frameSolutions.forEachIndexed { idx, sol ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "#${idx + 1} ${sol.frame.title} (${sol.frame.hardwareType.name.replace('_', ' ')})",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    sol.nailPoints.forEach { nail ->
                        val xTxt = UnitFormatter.formatDimension(nail.xFromLeftWallInches, unit)
                        val yTxt = UnitFormatter.formatDimension(nail.yFromFloorInches, unit)
                        Text(
                            text = "${nail.label}: X = $xTxt · Y = $yTxt",
                            style = HangCraftMonoMetricStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportPanel(
    isProUnlocked: Boolean,
    isExporting: Boolean,
    onShareText: () -> Unit,
    onSharePng: () -> Unit,
    onExportCsv: () -> Unit,
    onExportProPdf: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("export_panel"),
    ) {
        Text(
            text = if (isExporting) "Preparing studio blueprint..." else "Share & Print Wall Templates",
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = onShareText,
                enabled = !isExporting,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("export_text_button"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_share_text))
            }
            OutlinedButton(
                onClick = onSharePng,
                enabled = !isExporting,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("export_png_button"),
            ) {
                Icon(Icons.Outlined.Straighten, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_share_png))
            }
            OutlinedButton(
                onClick = onExportCsv,
                enabled = !isExporting,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("export_csv_button"),
            ) {
                Icon(Icons.Outlined.TableChart, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_export_csv))
            }
            Button(
                onClick = onExportProPdf,
                enabled = !isExporting,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("export_pro_pdf_button"),
            ) {
                Icon(
                    if (isProUnlocked) Icons.Outlined.PictureAsPdf else Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (isProUnlocked) {
                        stringResource(R.string.action_export_pdf)
                    } else {
                        stringResource(R.string.action_export_pdf_pro)
                    },
                )
            }
        }
    }
}
