package com.northfield.hangcraft.data.repository

import com.northfield.hangcraft.data.local.HangCraftPreferences
import com.northfield.hangcraft.data.local.WallProjectDao
import com.northfield.hangcraft.data.local.WallProjectEntity
import com.northfield.hangcraft.domain.HangingSolver
import com.northfield.hangcraft.domain.SampleGalleryWalls
import com.northfield.hangcraft.domain.WallProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class WallRepository(
    private val dao: WallProjectDao,
    private val preferences: HangCraftPreferences,
) {
    val wallsFlow: Flow<List<WallProject>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (dao.count() == 0) {
                val starter = SampleGalleryWalls.defaultLivingRoomTriptych(System.currentTimeMillis())
                dao.upsert(WallProjectEntity.fromDomain(starter))
                preferences.setActiveWallId(starter.id)
            }
        }
    }

    suspend fun getAllWalls(): List<WallProject> =
        withContext(Dispatchers.IO) {
            dao.getAll().map { it.toDomain() }
        }

    suspend fun saveWall(project: WallProject) {
        withContext(Dispatchers.IO) {
            val normalized = HangingSolver.applyLayout(
                project.copy(updatedAtEpochMs = System.currentTimeMillis()),
            )
            dao.upsert(WallProjectEntity.fromDomain(normalized))
        }
    }

    suspend fun importWalls(projects: List<WallProject>) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val entities = projects.map { project ->
                val normalized = HangingSolver.applyLayout(project.copy(updatedAtEpochMs = now))
                WallProjectEntity.fromDomain(normalized)
            }
            dao.upsertAll(entities)
            entities.firstOrNull()?.let { preferences.setActiveWallId(it.id) }
        }
    }

    suspend fun deleteWall(id: String) {
        withContext(Dispatchers.IO) {
            dao.deleteById(id)
            val remaining = dao.getAll()
            if (remaining.isEmpty()) {
                val fallback = SampleGalleryWalls.defaultLivingRoomTriptych(System.currentTimeMillis())
                dao.upsert(WallProjectEntity.fromDomain(fallback))
                preferences.setActiveWallId(fallback.id)
            } else {
                val currentActive = preferences.snapshot().activeWallId
                if (currentActive == id) {
                    preferences.setActiveWallId(remaining.first().id)
                }
            }
        }
    }
}
