package com.northfield.hangcraft.domain

import kotlinx.serialization.Serializable

@Serializable
enum class MeasurementUnit(val suffix: String) {
    INCHES("in"),
    CENTIMETERS("cm"),
}

@Serializable
enum class HangingHardwareType {
    SAWTOOTH,
    WIRE_TAUT,
    DUAL_D_RING,
}

@Serializable
enum class WallLayoutMode {
    EYE_LEVEL_ROW,
    GRID_MATRIX,
    STAIRCASE_RAKE,
    SALON_CLUSTER,
}

@Serializable
enum class CalibrationReference(
    val widthInches: Double,
    val heightInches: Double,
) {
    LIGHT_SWITCH_SINGLE(widthInches = 2.75, heightInches = 4.50),
    US_LETTER_SHEET(widthInches = 8.50, heightInches = 11.00),
    A4_SHEET(widthInches = 8.27, heightInches = 11.69),
    CUSTOM_OBJECT(widthInches = 12.00, heightInches = 12.00),
}

@Serializable
data class FrameSpec(
    val id: String,
    val title: String,
    val widthInches: Double,
    val heightInches: Double,
    val matWidthInches: Double = 1.5,
    val centerXInches: Double = 36.0,
    val centerYInches: Double = 57.0,
    val hardwareType: HangingHardwareType = HangingHardwareType.SAWTOOTH,
    val hardwareDropInches: Double = 1.25,
    val dRingInsetInches: Double = 1.5,
    val photoUri: String? = null,
    val frameColorHex: Long = 0xFF3E2F26,
    val artTintHex: Long = 0xFFD9C7B2,
)

@Serializable
data class WallProject(
    val id: String,
    val name: String,
    val roomName: String,
    val wallWidthInches: Double = 120.0,
    val wallHeightInches: Double = 96.0,
    val eyeLevelInches: Double = 57.0,
    val layoutMode: WallLayoutMode = WallLayoutMode.EYE_LEVEL_ROW,
    val uniformGapInches: Double = 2.5,
    val gapLocked: Boolean = true,
    val rakeAngleDegrees: Double = 32.0,
    val baseboardHeightInches: Double = 4.5,
    val furnitureAnchorWidthInches: Double? = 84.0,
    val furnitureHeightInches: Double = 32.0,
    val backgroundPhotoUri: String? = null,
    val frames: List<FrameSpec> = emptyList(),
    val updatedAtEpochMs: Long = 0L,
)

data class NailPoint(
    val label: String,
    val xFromLeftWallInches: Double,
    val yFromFloorInches: Double,
    val yDropFromFrameTopInches: Double,
    val clearanceAboveBaseboardInches: Double,
)

data class FrameHangingSolution(
    val frame: FrameSpec,
    val leftEdgeXInches: Double,
    val rightEdgeXInches: Double,
    val topEdgeFromFloorInches: Double,
    val bottomEdgeFromFloorInches: Double,
    val nailPoints: List<NailPoint>,
    val isOutOfBounds: Boolean,
    val hasOverlap: Boolean,
)

data class AdjacentGap(
    val leftFrameTitle: String,
    val rightFrameTitle: String,
    val gapInches: Double,
)

data class WallSolution(
    val projectId: String,
    val frameSolutions: List<FrameHangingSolution>,
    val adjacentGaps: List<AdjacentGap>,
    val compositionSpanWidthInches: Double,
    val compositionSpanHeightInches: Double,
    val furnitureProportionNote: String?,
)
