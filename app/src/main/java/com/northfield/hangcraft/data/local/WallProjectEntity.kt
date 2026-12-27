package com.northfield.hangcraft.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.hangcraft.domain.FrameSpec
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.domain.WallProject
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "wall_projects")
data class WallProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val roomName: String,
    val wallWidthInches: Double,
    val wallHeightInches: Double,
    val eyeLevelInches: Double,
    val layoutMode: String,
    val uniformGapInches: Double,
    val gapLocked: Boolean,
    val rakeAngleDegrees: Double,
    val baseboardHeightInches: Double,
    val furnitureAnchorWidthInches: Double?,
    val furnitureHeightInches: Double,
    val backgroundPhotoUri: String?,
    val framesJson: String,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(json: Json = DEFAULT_JSON): WallProject {
        val parsedFrames = runCatching {
            json.decodeFromString<List<FrameSpec>>(framesJson)
        }.getOrDefault(emptyList())
        val mode = runCatching {
            WallLayoutMode.valueOf(layoutMode)
        }.getOrDefault(WallLayoutMode.EYE_LEVEL_ROW)
        return WallProject(
            id = id,
            name = name,
            roomName = roomName,
            wallWidthInches = wallWidthInches,
            wallHeightInches = wallHeightInches,
            eyeLevelInches = eyeLevelInches,
            layoutMode = mode,
            uniformGapInches = uniformGapInches,
            gapLocked = gapLocked,
            rakeAngleDegrees = rakeAngleDegrees,
            baseboardHeightInches = baseboardHeightInches,
            furnitureAnchorWidthInches = furnitureAnchorWidthInches,
            furnitureHeightInches = furnitureHeightInches,
            backgroundPhotoUri = backgroundPhotoUri,
            frames = parsedFrames,
            updatedAtEpochMs = updatedAtEpochMs,
        )
    }

    companion object {
        private val DEFAULT_JSON = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        fun fromDomain(
            project: WallProject,
            json: Json = DEFAULT_JSON,
        ): WallProjectEntity {
            return WallProjectEntity(
                id = project.id,
                name = project.name,
                roomName = project.roomName,
                wallWidthInches = project.wallWidthInches,
                wallHeightInches = project.wallHeightInches,
                eyeLevelInches = project.eyeLevelInches,
                layoutMode = project.layoutMode.name,
                uniformGapInches = project.uniformGapInches,
                gapLocked = project.gapLocked,
                rakeAngleDegrees = project.rakeAngleDegrees,
                baseboardHeightInches = project.baseboardHeightInches,
                furnitureAnchorWidthInches = project.furnitureAnchorWidthInches,
                furnitureHeightInches = project.furnitureHeightInches,
                backgroundPhotoUri = project.backgroundPhotoUri,
                framesJson = json.encodeToString(project.frames),
                updatedAtEpochMs = project.updatedAtEpochMs,
            )
        }
    }
}
