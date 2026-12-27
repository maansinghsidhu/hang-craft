package com.northfield.hangcraft.ui.modals

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.hangcraft.R
import com.northfield.hangcraft.domain.CalibrationReference
import com.northfield.hangcraft.domain.HangingSolver
import com.northfield.hangcraft.ui.StudioUiState
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle
import kotlin.math.roundToInt

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalComposeUiApi::class,
)
@Composable
fun CameraCalibratorSheet(
    state: StudioUiState,
    onDismiss: () -> Unit,
    onSelectReference: (CalibrationReference) -> Unit,
    onToggleLiveCamera: (Boolean) -> Unit,
    onApplyCalibration: (CalibrationReference, Double, Double?) -> Unit,
) {
    val context = LocalContext.current
    var measuredPx by rememberSaveable { mutableFloatStateOf(165f) }
    var customInches by rememberSaveable { mutableFloatStateOf(12f) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onToggleLiveCamera(granted)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("camera_calibrator_sheet"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.title_camera_calibrator),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.calib_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.calib_live_camera_label),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Switch(
                    checked = state.isLiveCameraBackdrop,
                    onCheckedChange = { enable ->
                        if (enable) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onToggleLiveCamera(true)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        } else {
                            onToggleLiveCamera(false)
                        }
                    },
                    modifier = Modifier.testTag("live_camera_switch"),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CalibrationReference.entries.forEach { ref ->
                    val label = when (ref) {
                        CalibrationReference.LIGHT_SWITCH_SINGLE -> stringResource(R.string.calib_ref_light_switch)
                        CalibrationReference.US_LETTER_SHEET -> stringResource(R.string.calib_ref_us_letter)
                        CalibrationReference.A4_SHEET -> stringResource(R.string.calib_ref_a4)
                        CalibrationReference.CUSTOM_OBJECT -> stringResource(R.string.calib_ref_custom)
                    }
                    FilterChip(
                        selected = state.selectedCalibrationRef == ref,
                        onClick = { onSelectReference(ref) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("calib_ref_${ref.name.lowercase()}"),
                    )
                }
            }

            if (state.selectedCalibrationRef == CalibrationReference.CUSTOM_OBJECT) {
                Text(
                    text = stringResource(R.string.calib_custom_width_format, customInches.roundToInt()),
                    style = HangCraftMonoMetricStyle,
                )
                Slider(
                    value = customInches,
                    onValueChange = { customInches = it },
                    valueRange = 2f..48f,
                )
            }

            val refWidthInches = if (state.selectedCalibrationRef == CalibrationReference.CUSTOM_OBJECT) {
                customInches.toDouble()
            } else {
                state.selectedCalibrationRef.widthInches
            }
            val ppi = HangingSolver.computePixelsPerInch(measuredPx.toDouble(), refWidthInches)

            // Reference visual caliper bar
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width((measuredPx / 2f).coerceIn(32f, 240f).dp)
                        .height(42.dp)
                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp)),
                ) {
                    Text(
                        text = "${"%.2f".format(refWidthInches)}\" · ${"%.1f".format(ppi)} px/in",
                        style = HangCraftMonoMetricStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Text(
                text = stringResource(R.string.calib_measured_span_format, measuredPx.roundToInt()),
                style = HangCraftMonoMetricStyle,
            )
            Slider(
                value = measuredPx,
                onValueChange = { measuredPx = it },
                valueRange = 60f..480f,
                modifier = Modifier.testTag("calibration_span_slider"),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp),
                ) {
                    Text(stringResource(R.string.action_close))
                }
                Button(
                    onClick = {
                        onApplyCalibration(
                            state.selectedCalibrationRef,
                            measuredPx.toDouble(),
                            customInches.toDouble(),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("apply_calibration_button"),
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_apply_calibration))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
