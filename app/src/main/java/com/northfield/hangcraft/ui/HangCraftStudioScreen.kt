package com.northfield.hangcraft.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.hangcraft.R
import com.northfield.hangcraft.data.export.TemplateDocumentExporter
import com.northfield.hangcraft.domain.CalibrationReference
import com.northfield.hangcraft.domain.ExportCodec
import com.northfield.hangcraft.domain.HangingHardwareType
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.domain.UnitFormatter
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.ui.canvas.InteractiveGalleryWallCanvas
import com.northfield.hangcraft.ui.components.StudioToolDock
import com.northfield.hangcraft.ui.modals.AiCuratorSheet
import com.northfield.hangcraft.ui.modals.CameraCalibratorSheet
import com.northfield.hangcraft.ui.modals.ProPaywallSheet
import com.northfield.hangcraft.ui.modals.SettingsAndSyncSheet
import com.northfield.hangcraft.ui.modals.WallLibrarySheet
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HangCraftStudioScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val artPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.attachPhotoToSelectedFrame(uri)
        }
    }

    val roomPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.runAiCurator(uri)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val payload = viewModel.exportJsonBackup()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray())
                    }
                }
                snackbarHostState.showSnackbar("Saved HangCraft JSON backup.")
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val buffer = ByteArray(ExportCodec.MAX_IMPORT_BYTES + 1)
                        val read = input.read(buffer)
                        if (read <= 0) "" else String(buffer, 0, read)
                    }.orEmpty()
                }
                viewModel.importJsonBackup(text)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is StudioEffect.Message -> snackbarHostState.showSnackbar(effect.text)
                is StudioEffect.ShareText -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    context.startActivity(Intent.createChooser(intent, effect.title))
                }
                is StudioEffect.ShareFile -> {
                    val chooser = TemplateDocumentExporter.buildShareFileIntent(
                        context = context,
                        file = effect.file,
                        mimeType = effect.mimeType,
                        chooserTitle = effect.title,
                    )
                    context.startActivity(chooser)
                }
            }
        }
    }

    HangCraftStudioContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onOpenModal = viewModel::openModal,
        onCloseModal = viewModel::closeModal,
        onSelectDockMode = viewModel::setDockMode,
        onSelectFrame = viewModel::selectFrame,
        onMoveFrame = viewModel::moveFrameOnCanvas,
        onSelectWall = viewModel::selectWall,
        onCreateWall = viewModel::createNewWall,
        onLoadPreset = viewModel::loadPresetTemplate,
        onDeleteWall = viewModel::deleteWall,
        onAddFrame = { viewModel.addFrame() },
        onRemoveSelectedFrame = viewModel::removeSelectedFrame,
        onPickArtPhoto = {
            artPhotoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onUpdateWallDimensions = viewModel::updateWallDimensions,
        onUpdateSelectedFrame = { w, h, mat, hw, drop, inset ->
            viewModel.updateSelectedFrame(
                widthInches = w,
                heightInches = h,
                matWidthInches = mat,
                hardwareType = hw,
                hardwareDropInches = drop,
                dRingInsetInches = inset,
            )
        },
        onSelectCalibrationRef = viewModel::selectCalibrationReference,
        onToggleLiveCamera = viewModel::setLiveCameraBackdrop,
        onApplyCalibration = viewModel::applyWallCalibration,
        onPickRoomPhotoForAi = {
            roomPhotoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        },
        onRunCuratorWithoutPhoto = { viewModel.runAiCurator(null) },
        onApplyCritique = viewModel::applyLatestCritique,
        onPurchase = viewModel::launchPurchase,
        onRestorePurchases = viewModel::restorePurchases,
        onToggleProPreview = viewModel::setDebugProPreview,
        onSetUnit = viewModel::setMeasurementUnit,
        onSetDynamicColor = viewModel::setDynamicColorEnabled,
        onSignInGoogle = viewModel::signInWithGoogle,
        onSignOut = viewModel::signOut,
        onSyncPush = viewModel::syncWallsToCloud,
        onSyncPull = viewModel::restoreWallsFromCloud,
        onExportJson = { exportJsonLauncher.launch("hangcraft-backup.json") },
        onImportJson = { importJsonLauncher.launch(arrayOf("application/json")) },
        onShareText = viewModel::sharePlainTextChecklist,
        onSharePng = viewModel::shareAnnotatedPng,
        onExportCsv = viewModel::exportCsvNails,
        onExportProPdf = viewModel::exportProPdfTemplate,
        modifier = modifier,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HangCraftStudioContent(
    state: StudioUiState,
    snackbarHostState: SnackbarHostState,
    onOpenModal: (StudioModal) -> Unit,
    onCloseModal: () -> Unit,
    onSelectDockMode: (StudioDockMode) -> Unit,
    onSelectFrame: (String) -> Unit,
    onMoveFrame: (String, Double, Double) -> Unit,
    onSelectWall: (String) -> Unit,
    onCreateWall: (String, String, WallLayoutMode) -> Unit,
    onLoadPreset: (WallLayoutMode) -> Unit,
    onDeleteWall: (String) -> Unit,
    onAddFrame: () -> Unit,
    onRemoveSelectedFrame: () -> Unit,
    onPickArtPhoto: () -> Unit,
    onUpdateWallDimensions: (Double?, Double?, Double?, Double?, Boolean?, WallLayoutMode?, Double?, Double?) -> Unit,
    onUpdateSelectedFrame: (Double?, Double?, Double?, HangingHardwareType?, Double?, Double?) -> Unit,
    onSelectCalibrationRef: (CalibrationReference) -> Unit,
    onToggleLiveCamera: (Boolean) -> Unit,
    onApplyCalibration: (CalibrationReference, Double, Double?) -> Unit,
    onPickRoomPhotoForAi: () -> Unit,
    onRunCuratorWithoutPhoto: () -> Unit,
    onApplyCritique: () -> Unit,
    onPurchase: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSetUnit: (MeasurementUnit) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncPush: () -> Unit,
    onSyncPull: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onShareText: () -> Unit,
    onSharePng: () -> Unit,
    onExportCsv: () -> Unit,
    onExportProPdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true }
            .testTag("hangcraft_studio_root"),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                CuratorialStudioTopBar(
                    state = state,
                    onOpenWallLibrary = { onOpenModal(StudioModal.WALL_LIBRARY) },
                    onOpenAiCurator = { onOpenModal(StudioModal.AI_CURATOR) },
                    onOpenSettings = { onOpenModal(StudioModal.SETTINGS_SYNC) },
                    modifier = Modifier.statusBarsPadding(),
                )

                InteractiveGalleryWallCanvas(
                    project = state.activeWall,
                    solution = state.solution,
                    selectedFrameId = state.selectedFrameId,
                    unit = state.preferences.unit,
                    isLiveCameraBackdrop = state.isLiveCameraBackdrop,
                    onSelectFrame = onSelectFrame,
                    onMoveFrame = onMoveFrame,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )

                StudioToolDock(
                    state = state,
                    onSelectDockMode = onSelectDockMode,
                    onSelectFrame = onSelectFrame,
                    onAddFrame = onAddFrame,
                    onRemoveSelectedFrame = onRemoveSelectedFrame,
                    onPickArtPhoto = onPickArtPhoto,
                    onUpdateWallDimensions = onUpdateWallDimensions,
                    onUpdateSelectedFrame = onUpdateSelectedFrame,
                    onOpenCalibrator = { onOpenModal(StudioModal.CALIBRATOR) },
                    onShareText = onShareText,
                    onSharePng = onSharePng,
                    onExportCsv = onExportCsv,
                    onExportProPdf = onExportProPdf,
                    modifier = Modifier.navigationBarsPadding(),
                )
            }
        }
    }

    when (state.activeModal) {
        StudioModal.NONE -> Unit
        StudioModal.WALL_LIBRARY -> WallLibrarySheet(
            state = state,
            onDismiss = onCloseModal,
            onSelectWall = onSelectWall,
            onCreateWall = onCreateWall,
            onLoadPreset = onLoadPreset,
            onDeleteWall = onDeleteWall,
        )
        StudioModal.CALIBRATOR -> CameraCalibratorSheet(
            state = state,
            onDismiss = onCloseModal,
            onSelectReference = onSelectCalibrationRef,
            onToggleLiveCamera = onToggleLiveCamera,
            onApplyCalibration = onApplyCalibration,
        )
        StudioModal.AI_CURATOR -> AiCuratorSheet(
            state = state,
            onDismiss = onCloseModal,
            onPickRoomPhotoForAi = onPickRoomPhotoForAi,
            onRunCuratorWithoutPhoto = onRunCuratorWithoutPhoto,
            onApplyCritique = onApplyCritique,
            onOpenPaywall = { onOpenModal(StudioModal.PRO_PAYWALL) },
        )
        StudioModal.PRO_PAYWALL -> ProPaywallSheet(
            state = state,
            onDismiss = onCloseModal,
            onPurchase = onPurchase,
            onRestorePurchases = onRestorePurchases,
            onToggleProPreview = onToggleProPreview,
        )
        StudioModal.SETTINGS_SYNC -> SettingsAndSyncSheet(
            state = state,
            onDismiss = onCloseModal,
            onSetUnit = onSetUnit,
            onSetDynamicColor = onSetDynamicColor,
            onSetProPreview = onToggleProPreview,
            onOpenPaywall = { onOpenModal(StudioModal.PRO_PAYWALL) },
            onSignInGoogle = onSignInGoogle,
            onSignOut = onSignOut,
            onSyncPush = onSyncPush,
            onSyncPull = onSyncPull,
            onExportJson = onExportJson,
            onImportJson = onImportJson,
        )
    }
}

@Composable
private fun CuratorialStudioTopBar(
    state: StudioUiState,
    onOpenWallLibrary: () -> Unit,
    onOpenAiCurator: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .sizeIn(minHeight = 48.dp)
                    .clickable(onClick = onOpenWallLibrary)
                    .testTag("wall_selector_pill"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(
                        Icons.Outlined.Layers,
                        contentDescription = stringResource(R.string.cd_open_wall_library),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = state.activeWall.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val eyeTxt = UnitFormatter.formatDimension(
                            state.activeWall.eyeLevelInches,
                            state.preferences.unit,
                        )
                        val gapTxt = UnitFormatter.formatDimension(
                            state.activeWall.uniformGapInches,
                            state.preferences.unit,
                        )
                        Text(
                            text = "EYE $eyeTxt · GAP $gapTxt",
                            style = HangCraftMonoMetricStyle,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            FilledTonalButton(
                onClick = onOpenAiCurator,
                modifier = Modifier
                    .sizeIn(minHeight = 48.dp)
                    .testTag("ai_curator_button"),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_curator))
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("settings_button"),
            ) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                )
            }
        }
    }
}
