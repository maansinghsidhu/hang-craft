package com.northfield.hangcraft.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.hangcraft.HangCraftApp
import com.northfield.hangcraft.data.ai.CuratorCritique
import com.northfield.hangcraft.data.billing.BillingUiState
import com.northfield.hangcraft.data.export.TemplateDocumentExporter
import com.northfield.hangcraft.data.local.StudioPreferences
import com.northfield.hangcraft.data.sync.CloudAccountState
import com.northfield.hangcraft.domain.CalibrationReference
import com.northfield.hangcraft.domain.ExportCodec
import com.northfield.hangcraft.domain.FrameSpec
import com.northfield.hangcraft.domain.HangingHardwareType
import com.northfield.hangcraft.domain.HangingSolver
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.domain.SampleGalleryWalls
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.domain.WallProject
import com.northfield.hangcraft.domain.WallSolution
import com.northfield.hangcraft.widget.HangCraftWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class StudioDockMode {
    WALL,
    FRAMES,
    HARDWARE,
    NAILS,
    EXPORT,
}

enum class StudioModal {
    NONE,
    WALL_LIBRARY,
    CALIBRATOR,
    AI_CURATOR,
    PRO_PAYWALL,
    SETTINGS_SYNC,
}

sealed interface StudioEffect {
    data class ShareText(val title: String, val text: String) : StudioEffect
    data class ShareFile(val file: File, val mimeType: String, val title: String) : StudioEffect
    data class Message(val text: String) : StudioEffect
}

private data class StudioLocalState(
    val dockMode: StudioDockMode = StudioDockMode.HARDWARE,
    val activeModal: StudioModal = StudioModal.NONE,
    val selectedFrameId: String? = null,
    val isLiveCameraBackdrop: Boolean = false,
    val selectedCalibrationRef: CalibrationReference = CalibrationReference.LIGHT_SWITCH_SINGLE,
    val isAnalyzingAi: Boolean = false,
    val latestCritique: CuratorCritique? = null,
    val isExporting: Boolean = false,
)

data class StudioUiState(
    val walls: List<WallProject> = emptyList(),
    val activeWall: WallProject = SampleGalleryWalls.defaultLivingRoomTriptych(),
    val solution: WallSolution = HangingSolver.solve(SampleGalleryWalls.defaultLivingRoomTriptych()),
    val selectedFrameId: String? = "frame-2",
    val preferences: StudioPreferences = StudioPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val dockMode: StudioDockMode = StudioDockMode.HARDWARE,
    val activeModal: StudioModal = StudioModal.NONE,
    val isLiveCameraBackdrop: Boolean = false,
    val selectedCalibrationRef: CalibrationReference = CalibrationReference.LIGHT_SWITCH_SINGLE,
    val isAnalyzingAi: Boolean = false,
    val latestCritique: CuratorCritique? = null,
    val isExporting: Boolean = false,
) {
    val isProUnlocked: Boolean
        get() = billing.hasActiveEntitlement || preferences.debugProPreview

    val selectedFrame: FrameSpec?
        get() = activeWall.frames.firstOrNull { it.id == selectedFrameId }
            ?: activeWall.frames.firstOrNull()
}

sealed interface StudioAction {
    data class SetDockMode(val mode: StudioDockMode) : StudioAction

    data class OpenModal(val modal: StudioModal) : StudioAction

    data object CloseModal : StudioAction

    data class SelectFrame(val frameId: String) : StudioAction

    data class SelectWall(val wallId: String) : StudioAction

    data class CreateWall(
        val name: String,
        val roomName: String,
        val layoutMode: WallLayoutMode,
    ) : StudioAction

    data class LoadPreset(val presetType: WallLayoutMode) : StudioAction

    data class DeleteWall(val wallId: String) : StudioAction

    data object AddFrame : StudioAction

    data object RemoveSelectedFrame : StudioAction

    data class AttachPhoto(val uri: Uri) : StudioAction

    data class ImportSharedImages(val uris: List<Uri>) : StudioAction

    data class SetLiveCamera(val enabled: Boolean) : StudioAction

    data class SelectCalibrationRef(val ref: CalibrationReference) : StudioAction

    data class ApplyCalibration(
        val reference: CalibrationReference,
        val measuredPixelWidth: Double,
        val customRefInches: Double? = null,
    ) : StudioAction

    data class RunAiCurator(val roomPhotoUri: Uri? = null) : StudioAction

    data object ApplyCritique : StudioAction

    data class SetUnit(val unit: MeasurementUnit) : StudioAction

    data class SetDynamicColor(val enabled: Boolean) : StudioAction

    data class SetProPreview(val enabled: Boolean) : StudioAction

    data class LaunchPurchase(val activity: Activity, val productId: String) : StudioAction

    data object RestorePurchases : StudioAction

    data class SignInGoogle(val activity: Activity) : StudioAction

    data object SignOut : StudioAction

    data object SyncPush : StudioAction

    data object SyncPull : StudioAction

    data object ShareText : StudioAction

    data object SharePng : StudioAction

    data object ExportCsv : StudioAction

    data object ExportProPdf : StudioAction

    data class ImportJsonBackup(val raw: String) : StudioAction
}

class StudioViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {
    private val container = (application as HangCraftApp).container
    private val wallRepo = container.wallRepository
    private val prefsRepo = container.preferences
    private val billingManager = container.billingManager
    private val cloudSync = container.cloudSyncRepository
    private val curatorAi = container.curatorAiRepository

    private val localState = MutableStateFlow(restoreLocalState(savedStateHandle))
    private val _effects = MutableSharedFlow<StudioEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<StudioEffect> = _effects.asSharedFlow()

    val uiState: StateFlow<StudioUiState> = combine(
        wallRepo.wallsFlow,
        prefsRepo.preferencesFlow,
        billingManager.state,
        cloudSync.accountState,
        localState,
    ) { walls, prefs, billing, cloud, local ->
        val active = walls.firstOrNull { it.id == prefs.activeWallId }
            ?: walls.firstOrNull()
            ?: SampleGalleryWalls.defaultLivingRoomTriptych()
        val solved = HangingSolver.solve(active)
        val validSelection = local.selectedFrameId?.takeIf { id -> active.frames.any { it.id == id } }
            ?: active.frames.firstOrNull()?.id
        StudioUiState(
            walls = walls,
            activeWall = active,
            solution = solved,
            selectedFrameId = validSelection,
            preferences = prefs,
            billing = billing,
            cloudAccount = cloud,
            dockMode = local.dockMode,
            activeModal = local.activeModal,
            isLiveCameraBackdrop = local.isLiveCameraBackdrop,
            selectedCalibrationRef = local.selectedCalibrationRef,
            isAnalyzingAi = local.isAnalyzingAi,
            latestCritique = local.latestCritique,
            isExporting = local.isExporting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudioUiState(),
    )

    init {
        viewModelScope.launch {
            wallRepo.ensureSeeded()
        }
        viewModelScope.launch {
            localState.collect { local ->
                savedStateHandle[KEY_DOCK_MODE] = local.dockMode.name
                savedStateHandle[KEY_ACTIVE_MODAL] = local.activeModal.name
                savedStateHandle[KEY_SELECTED_FRAME_ID] = local.selectedFrameId
                savedStateHandle[KEY_CALIB_REF] = local.selectedCalibrationRef.name
            }
        }
        billingManager.startConnection()
        cloudSync.refreshSession()
    }

    fun onResume() {
        billingManager.onResumeReconcile()
        cloudSync.refreshSession()
    }

    fun dispatch(action: StudioAction) {
        when (action) {
            is StudioAction.SetDockMode -> localState.update { it.copy(dockMode = action.mode) }
            is StudioAction.OpenModal -> localState.update { it.copy(activeModal = action.modal) }
            StudioAction.CloseModal -> localState.update { it.copy(activeModal = StudioModal.NONE) }
            is StudioAction.SelectFrame -> localState.update { it.copy(selectedFrameId = action.frameId) }
            is StudioAction.SelectWall -> selectWall(action.wallId)
            is StudioAction.CreateWall -> createNewWall(action.name, action.roomName, action.layoutMode)
            is StudioAction.LoadPreset -> loadPresetTemplate(action.presetType)
            is StudioAction.DeleteWall -> deleteWall(action.wallId)
            StudioAction.AddFrame -> addFrame()
            StudioAction.RemoveSelectedFrame -> removeSelectedFrame()
            else -> dispatchSecondaryAction(action)
        }
    }

    private fun dispatchSecondaryAction(action: StudioAction) {
        when (action) {
            is StudioAction.AttachPhoto -> attachPhotoToSelectedFrame(action.uri)
            is StudioAction.ImportSharedImages -> importSharedImages(action.uris)
            is StudioAction.SetLiveCamera -> localState.update { it.copy(isLiveCameraBackdrop = action.enabled) }
            is StudioAction.SelectCalibrationRef -> localState.update { it.copy(selectedCalibrationRef = action.ref) }
            is StudioAction.ApplyCalibration ->
                applyWallCalibration(action.reference, action.measuredPixelWidth, action.customRefInches)
            is StudioAction.RunAiCurator -> runAiCurator(action.roomPhotoUri)
            StudioAction.ApplyCritique -> applyLatestCritique()
            is StudioAction.SetUnit -> setMeasurementUnit(action.unit)
            is StudioAction.SetDynamicColor -> setDynamicColorEnabled(action.enabled)
            is StudioAction.SetProPreview -> setDebugProPreview(action.enabled)
            else -> dispatchAccountOrExportAction(action)
        }
    }

    private fun dispatchAccountOrExportAction(action: StudioAction) {
        when (action) {
            is StudioAction.LaunchPurchase -> billingManager.launchPurchase(action.activity, action.productId)
            StudioAction.RestorePurchases -> billingManager.restorePurchases()
            is StudioAction.SignInGoogle -> signInWithGoogle(action.activity)
            StudioAction.SignOut -> cloudSync.signOut()
            StudioAction.SyncPush -> syncWallsToCloud()
            StudioAction.SyncPull -> restoreWallsFromCloud()
            StudioAction.ShareText -> sharePlainTextChecklist()
            StudioAction.SharePng -> shareAnnotatedPng()
            StudioAction.ExportCsv -> exportCsvNails()
            StudioAction.ExportProPdf -> exportProPdfTemplate()
            is StudioAction.ImportJsonBackup -> importJsonBackup(action.raw)
            else -> Unit
        }
    }

    private fun selectWall(wallId: String) {
        viewModelScope.launch {
            prefsRepo.setActiveWallId(wallId)
            localState.update { it.copy(activeModal = StudioModal.NONE, selectedFrameId = null) }
            HangCraftWidget.refreshAll(getApplication())
        }
    }

    private fun createNewWall(
        name: String,
        roomName: String,
        layoutMode: WallLayoutMode,
    ) {
        val current = uiState.value
        val requiresPro = (layoutMode == WallLayoutMode.STAIRCASE_RAKE || layoutMode == WallLayoutMode.SALON_CLUSTER) ||
            current.walls.size >= 2
        if (requiresPro && !current.isProUnlocked) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            _effects.tryEmit(
                StudioEffect.Message("Multi-wall library & Salon/Staircase templates require HangCraft Pro."),
            )
            return
        }

        val wallId = "wall-${UUID.randomUUID().toString().take(8)}"
        val template = when (layoutMode) {
            WallLayoutMode.STAIRCASE_RAKE -> SampleGalleryWalls.staircaseRakePreset().copy(
                id = wallId,
                name = name.ifBlank { "Stairwell Ascent" },
                roomName = roomName.ifBlank { "Staircase" },
            )
            WallLayoutMode.SALON_CLUSTER -> SampleGalleryWalls.salonClusterPreset().copy(
                id = wallId,
                name = name.ifBlank { "Salon Cluster" },
                roomName = roomName.ifBlank { "Living Room" },
            )
            else -> SampleGalleryWalls.defaultLivingRoomTriptych().copy(
                id = wallId,
                name = name.ifBlank { "New Gallery Wall" },
                roomName = roomName.ifBlank { "Gallery" },
                layoutMode = layoutMode,
            )
        }
        viewModelScope.launch {
            wallRepo.saveWall(template)
            prefsRepo.setActiveWallId(wallId)
            localState.update {
                it.copy(activeModal = StudioModal.NONE, selectedFrameId = template.frames.firstOrNull()?.id)
            }
            HangCraftWidget.refreshAll(getApplication())
        }
    }

    private fun loadPresetTemplate(presetType: WallLayoutMode) {
        val current = uiState.value
        if ((presetType == WallLayoutMode.STAIRCASE_RAKE || presetType == WallLayoutMode.SALON_CLUSTER) &&
            !current.isProUnlocked
        ) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            return
        }
        val preset = when (presetType) {
            WallLayoutMode.STAIRCASE_RAKE -> SampleGalleryWalls.staircaseRakePreset()
            WallLayoutMode.SALON_CLUSTER -> SampleGalleryWalls.salonClusterPreset()
            else -> SampleGalleryWalls.defaultLivingRoomTriptych()
        }.copy(id = current.activeWall.id)
        saveActiveWall(preset)
        localState.update { it.copy(activeModal = StudioModal.NONE) }
    }

    private fun deleteWall(wallId: String) {
        viewModelScope.launch {
            wallRepo.deleteWall(wallId)
            HangCraftWidget.refreshAll(getApplication())
        }
    }

    fun updateWallDimensions(
        widthInches: Double? = null,
        heightInches: Double? = null,
        eyeLevelInches: Double? = null,
        uniformGapInches: Double? = null,
        gapLocked: Boolean? = null,
        layoutMode: WallLayoutMode? = null,
        rakeAngleDegrees: Double? = null,
        furnitureWidthInches: Double? = null,
    ) {
        val current = uiState.value
        if ((layoutMode == WallLayoutMode.STAIRCASE_RAKE || layoutMode == WallLayoutMode.SALON_CLUSTER) &&
            !current.isProUnlocked
        ) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            return
        }
        val wall = current.activeWall.copy(
            wallWidthInches = widthInches ?: current.activeWall.wallWidthInches,
            wallHeightInches = heightInches ?: current.activeWall.wallHeightInches,
            eyeLevelInches = eyeLevelInches ?: current.activeWall.eyeLevelInches,
            uniformGapInches = uniformGapInches ?: current.activeWall.uniformGapInches,
            gapLocked = gapLocked ?: current.activeWall.gapLocked,
            layoutMode = layoutMode ?: current.activeWall.layoutMode,
            rakeAngleDegrees = rakeAngleDegrees ?: current.activeWall.rakeAngleDegrees,
            furnitureAnchorWidthInches = furnitureWidthInches ?: current.activeWall.furnitureAnchorWidthInches,
        )
        saveActiveWall(wall)
    }

    private fun addFrame(
        title: String = "Art Piece ${uiState.value.activeWall.frames.size + 1}",
        widthInches: Double = 16.0,
        heightInches: Double = 20.0,
        photoUri: String? = null,
    ) {
        val current = uiState.value
        if (current.activeWall.frames.size >= ExportCodec.MAX_FRAMES_PER_PROJECT) {
            _effects.tryEmit(
                StudioEffect.Message("Maximum ${ExportCodec.MAX_FRAMES_PER_PROJECT} frames per wall reached."),
            )
            return
        }
        val newFrame = FrameSpec(
            id = "frame-${UUID.randomUUID().toString().take(8)}",
            title = title,
            widthInches = widthInches,
            heightInches = heightInches,
            matWidthInches = 2.0,
            centerXInches = current.activeWall.wallWidthInches / 2.0,
            centerYInches = current.activeWall.eyeLevelInches,
            hardwareType = HangingHardwareType.SAWTOOTH,
            hardwareDropInches = 1.0,
            photoUri = photoUri,
        )
        val updated = current.activeWall.copy(frames = current.activeWall.frames + newFrame)
        saveActiveWall(updated)
        localState.update { it.copy(selectedFrameId = newFrame.id) }
    }

    private fun removeSelectedFrame() {
        val current = uiState.value
        val targetId = current.selectedFrameId ?: return
        if (current.activeWall.frames.size <= 1) {
            _effects.tryEmit(StudioEffect.Message("Keep at least one frame on the wall."))
            return
        }
        val remaining = current.activeWall.frames.filterNot { it.id == targetId }
        saveActiveWall(current.activeWall.copy(frames = remaining))
        localState.update { it.copy(selectedFrameId = remaining.firstOrNull()?.id) }
    }

    fun updateSelectedFrame(
        title: String? = null,
        widthInches: Double? = null,
        heightInches: Double? = null,
        matWidthInches: Double? = null,
        hardwareType: HangingHardwareType? = null,
        hardwareDropInches: Double? = null,
        dRingInsetInches: Double? = null,
        photoUri: String? = null,
    ) {
        val current = uiState.value
        val target = current.selectedFrame ?: return
        val updatedFrames = current.activeWall.frames.map { frame ->
            if (frame.id != target.id) {
                frame
            } else {
                frame.copy(
                    title = title ?: frame.title,
                    widthInches = widthInches ?: frame.widthInches,
                    heightInches = heightInches ?: frame.heightInches,
                    matWidthInches = matWidthInches ?: frame.matWidthInches,
                    hardwareType = hardwareType ?: frame.hardwareType,
                    hardwareDropInches = hardwareDropInches ?: frame.hardwareDropInches,
                    dRingInsetInches = dRingInsetInches ?: frame.dRingInsetInches,
                    photoUri = photoUri ?: frame.photoUri,
                )
            }
        }
        saveActiveWall(current.activeWall.copy(frames = updatedFrames))
    }

    fun moveFrameOnCanvas(
        frameId: String,
        deltaXInches: Double,
        deltaYInches: Double,
    ) {
        val current = uiState.value
        val updatedFrames = current.activeWall.frames.map { frame ->
            if (frame.id != frameId) {
                frame
            } else {
                frame.copy(
                    centerXInches = frame.centerXInches + deltaXInches,
                    centerYInches = frame.centerYInches + deltaYInches,
                )
            }
        }
        val updatedWall = current.activeWall.copy(
            gapLocked = false,
            layoutMode = if (current.activeWall.layoutMode == WallLayoutMode.EYE_LEVEL_ROW && !current.isProUnlocked) {
                WallLayoutMode.EYE_LEVEL_ROW
            } else {
                WallLayoutMode.SALON_CLUSTER
            },
            frames = updatedFrames,
        )
        saveActiveWall(updatedWall)
    }

    private fun attachPhotoToSelectedFrame(uri: Uri) {
        updateSelectedFrame(photoUri = uri.toString())
        _effects.tryEmit(StudioEffect.Message("Artwork photo framed on wall."))
    }

    private fun importSharedImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val current = uiState.value
        val existingCount = current.activeWall.frames.size
        val newFrames = uris.take(6).mapIndexed { index, uri ->
            FrameSpec(
                id = "shared-${UUID.randomUUID().toString().take(8)}",
                title = "Shared Art ${existingCount + index + 1}",
                widthInches = 16.0,
                heightInches = 20.0,
                matWidthInches = 2.0,
                centerXInches = current.activeWall.wallWidthInches / 2.0,
                centerYInches = current.activeWall.eyeLevelInches,
                hardwareType = HangingHardwareType.SAWTOOTH,
                hardwareDropInches = 1.0,
                photoUri = uri.toString(),
            )
        }
        val combined = (current.activeWall.frames + newFrames).take(ExportCodec.MAX_FRAMES_PER_PROJECT)
        saveActiveWall(current.activeWall.copy(frames = combined))
        localState.update { it.copy(selectedFrameId = newFrames.firstOrNull()?.id, dockMode = StudioDockMode.FRAMES) }
        _effects.tryEmit(StudioEffect.Message("Framed ${newFrames.size} shared image(s) on your wall."))
    }

    fun setLiveCameraBackdrop(enabled: Boolean) {
        localState.update { it.copy(isLiveCameraBackdrop = enabled) }
    }

    fun selectCalibrationReference(ref: CalibrationReference) {
        localState.update { it.copy(selectedCalibrationRef = ref) }
    }

    private fun applyWallCalibration(
        reference: CalibrationReference,
        measuredPixelWidth: Double,
        customRefInches: Double? = null,
    ) {
        val refInches = if (reference == CalibrationReference.CUSTOM_OBJECT) {
            (customRefInches ?: reference.widthInches).coerceIn(1.0, 120.0)
        } else {
            reference.widthInches
        }
        val ppi = HangingSolver.computePixelsPerInch(measuredPixelWidth, refInches)
        viewModelScope.launch {
            prefsRepo.setCalibratedPixelsPerInch(ppi)
            localState.update { it.copy(activeModal = StudioModal.NONE) }
            _effects.tryEmit(StudioEffect.Message("Calibrated wall scale: ${"%.1f".format(ppi)} px/in."))
        }
    }

    private fun runAiCurator(roomPhotoUri: Uri? = null) {
        val current = uiState.value
        if (!current.isProUnlocked) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isAnalyzingAi = true) }
            val bitmap = roomPhotoUri?.let { decodeScaledBitmap(it) }
            val critique = curatorAi.analyzeWallForCuration(current.activeWall, bitmap)
            bitmap?.recycle()
            localState.update {
                it.copy(
                    isAnalyzingAi = false,
                    latestCritique = critique,
                )
            }
        }
    }

    private fun applyLatestCritique() {
        val current = uiState.value
        val critique = current.latestCritique ?: return
        val updatedFrames = current.activeWall.frames.map { frame ->
            frame.copy(matWidthInches = critique.recommendedMatWidthInches)
        }
        val updatedWall = current.activeWall.copy(
            uniformGapInches = critique.recommendedGapInches,
            gapLocked = true,
            layoutMode = critique.recommendedLayoutMode,
            frames = updatedFrames,
        )
        saveActiveWall(updatedWall)
        localState.update { it.copy(activeModal = StudioModal.NONE) }
        _effects.tryEmit(StudioEffect.Message("Applied Gemini Curatorial proportions to wall."))
    }

    private fun setMeasurementUnit(unit: MeasurementUnit) {
        viewModelScope.launch {
            prefsRepo.setMeasurementUnit(unit)
            HangCraftWidget.refreshAll(getApplication())
        }
    }

    private fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDynamicColorEnabled(enabled)
        }
    }

    private fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDebugProPreview(enabled)
        }
    }

    private fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSync.signInWithGoogle(activity)
        }
    }

    private fun syncWallsToCloud() {
        val current = uiState.value
        if (!current.isProUnlocked) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            return
        }
        viewModelScope.launch {
            val result = cloudSync.pushWallsToCloud(current.walls)
            if (result.isSuccess) {
                prefsRepo.setLastCloudSyncEpochMs(System.currentTimeMillis())
            }
            _effects.tryEmit(
                StudioEffect.Message(result.exceptionOrNull()?.localizedMessage ?: "Synced walls to cloud."),
            )
        }
    }

    private fun restoreWallsFromCloud() {
        val current = uiState.value
        if (!current.isProUnlocked) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            return
        }
        viewModelScope.launch {
            val result = cloudSync.pullWallsFromCloud()
            result.getOrNull()?.let { restored ->
                if (restored.isNotEmpty()) {
                    wallRepo.importWalls(restored)
                }
            }
            _effects.tryEmit(
                StudioEffect.Message(result.exceptionOrNull()?.localizedMessage ?: "Cloud walls restored."),
            )
        }
    }

    private fun sharePlainTextChecklist() {
        val current = uiState.value
        val text = ExportCodec.exportPlainTextChecklist(current.activeWall, current.solution, current.preferences.unit)
        _effects.tryEmit(StudioEffect.ShareText("Share Hanging Checklist", text))
    }

    private fun shareAnnotatedPng() {
        val current = uiState.value
        viewModelScope.launch {
            localState.update { it.copy(isExporting = true) }
            val file = TemplateDocumentExporter.exportAnnotatedWallPng(
                getApplication(),
                current.activeWall,
                current.solution,
                current.preferences.unit,
            )
            localState.update { it.copy(isExporting = false) }
            _effects.tryEmit(StudioEffect.ShareFile(file, "image/png", "Share Annotated Wall Blueprint"))
        }
    }

    private fun exportCsvNails() {
        val current = uiState.value
        viewModelScope.launch {
            localState.update { it.copy(isExporting = true) }
            val file = TemplateDocumentExporter.exportCsvFile(
                getApplication(),
                current.activeWall,
                current.solution,
                current.preferences.unit,
            )
            localState.update { it.copy(isExporting = false) }
            _effects.tryEmit(StudioEffect.ShareFile(file, "text/csv", "Export Nail Coordinates CSV"))
        }
    }

    private fun exportProPdfTemplate() {
        val current = uiState.value
        if (!current.isProUnlocked) {
            localState.update { it.copy(activeModal = StudioModal.PRO_PAYWALL) }
            return
        }
        viewModelScope.launch {
            localState.update { it.copy(isExporting = true) }
            val file = TemplateDocumentExporter.exportProTiledDrillingPdf(
                getApplication(),
                current.activeWall,
                current.solution,
                current.preferences.unit,
            )
            localState.update { it.copy(isExporting = false) }
            _effects.tryEmit(StudioEffect.ShareFile(file, "application/pdf", "Share 1:1 Drilling PDF Template"))
        }
    }

    fun exportJsonBackup(): String {
        return ExportCodec.encodeBackupJson(uiState.value.walls, System.currentTimeMillis())
    }

    private fun importJsonBackup(raw: String) {
        viewModelScope.launch {
            val result = ExportCodec.decodeBackupJson(raw)
            val imported = result.getOrNull()
            if (imported != null) {
                wallRepo.importWalls(imported)
                HangCraftWidget.refreshAll(getApplication())
                _effects.tryEmit(StudioEffect.Message("Imported ${imported.size} wall project(s)."))
            } else {
                _effects.tryEmit(
                    StudioEffect.Message(result.exceptionOrNull()?.localizedMessage ?: "Invalid backup JSON."),
                )
            }
        }
    }

    private fun saveActiveWall(wall: WallProject) {
        viewModelScope.launch {
            wallRepo.saveWall(wall)
            HangCraftWidget.refreshAll(getApplication())
        }
    }

    private suspend fun decodeScaledBitmap(uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = getApplication<Application>().contentResolver
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            }.getOrNull()
        }

    override fun onCleared() {
        billingManager.destroy()
        super.onCleared()
    }

    companion object {
        private const val KEY_DOCK_MODE = "dock_mode"
        private const val KEY_ACTIVE_MODAL = "active_modal"
        private const val KEY_SELECTED_FRAME_ID = "selected_frame_id"
        private const val KEY_CALIB_REF = "calib_ref"

        private fun restoreLocalState(savedStateHandle: SavedStateHandle): StudioLocalState {
            val dockMode = savedStateHandle.get<String>(KEY_DOCK_MODE)
                ?.let { runCatching { StudioDockMode.valueOf(it) }.getOrNull() }
                ?: StudioDockMode.HARDWARE
            val activeModal = savedStateHandle.get<String>(KEY_ACTIVE_MODAL)
                ?.let { runCatching { StudioModal.valueOf(it) }.getOrNull() }
                ?: StudioModal.NONE
            val selectedFrameId = savedStateHandle.get<String>(KEY_SELECTED_FRAME_ID)
            val calibRef = savedStateHandle.get<String>(KEY_CALIB_REF)
                ?.let { runCatching { CalibrationReference.valueOf(it) }.getOrNull() }
                ?: CalibrationReference.LIGHT_SWITCH_SINGLE
            return StudioLocalState(
                dockMode = dockMode,
                activeModal = activeModal,
                selectedFrameId = selectedFrameId,
                selectedCalibrationRef = calibRef,
            )
        }
    }
}
