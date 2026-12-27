package com.northfield.hangcraft.data

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.northfield.hangcraft.data.ai.CuratorAiRepository
import com.northfield.hangcraft.data.billing.BillingUiState
import com.northfield.hangcraft.data.billing.HangCraftProducts
import com.northfield.hangcraft.data.sync.CloudSyncRepository
import com.northfield.hangcraft.domain.SampleGalleryWalls
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {
    @Test
    fun `default billing offers expose all 3 required play billing product ids`() {
        val offers = BillingUiState.defaultOffers()
        val ids = offers.map { it.productId }.toSet()

        assertTrue(HangCraftProducts.PRO_MONTHLY in ids)
        assertTrue(HangCraftProducts.PRO_YEARLY in ids)
        assertTrue(HangCraftProducts.PRO_LIFETIME in ids)
        assertTrue(offers.first { it.productId == HangCraftProducts.PRO_YEARLY }.isBestValue)
    }

    @Test
    fun `curator ai repository falls back deterministically offline when google services is absent`() =
        runTest {
            val app = ApplicationProvider.getApplicationContext<Application>()
            val repo = CuratorAiRepository(app)
            val wall = SampleGalleryWalls.defaultLivingRoomTriptych()

            val bmp = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.rgb(240, 236, 228))
            }
            val critique = repo.analyzeWallForCuration(wall, bmp)
            bmp.recycle()

            assertEquals("Offline Curatorial Preview", critique.sourceLabel)
            assertTrue(critique.recommendedGapInches in 1.25..6.0)
            assertTrue(critique.recommendedMatWidthInches in 0.5..5.0)
        }

    @Test
    fun `cloud sync degrades safely when firebase config is absent`() =
        runTest {
            val app = ApplicationProvider.getApplicationContext<Application>()
            val sync = CloudSyncRepository(app)
            sync.refreshSession()

            assertFalse(sync.accountState.value.isSignedIn)
            val pushResult = sync.pushWallsToCloud(listOf(SampleGalleryWalls.defaultLivingRoomTriptych()))
            assertTrue(pushResult.isFailure)
        }
}
