package com.northfield.hangcraft

import android.content.Context
import androidx.room.Room
import com.northfield.hangcraft.data.ai.CuratorAiRepository
import com.northfield.hangcraft.data.billing.PlayBillingManager
import com.northfield.hangcraft.data.local.HangCraftDatabase
import com.northfield.hangcraft.data.local.HangCraftPreferences
import com.northfield.hangcraft.data.repository.WallRepository
import com.northfield.hangcraft.data.sync.CloudSyncRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: HangCraftDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            HangCraftDatabase::class.java,
            "hangcraft.db",
        ).build()
    }

    val preferences: HangCraftPreferences by lazy {
        HangCraftPreferences(appContext)
    }

    val wallRepository: WallRepository by lazy {
        WallRepository(database.wallProjectDao(), preferences)
    }

    val billingManager: PlayBillingManager by lazy {
        PlayBillingManager(appContext)
    }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(appContext)
    }

    val curatorAiRepository: CuratorAiRepository by lazy {
        CuratorAiRepository(appContext)
    }
}
