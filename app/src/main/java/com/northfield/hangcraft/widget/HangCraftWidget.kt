package com.northfield.hangcraft.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.hangcraft.HangCraftApp
import com.northfield.hangcraft.MainActivity
import com.northfield.hangcraft.domain.HangingSolver
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.domain.SampleGalleryWalls
import com.northfield.hangcraft.domain.UnitFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WidgetSnapshot(
    val wallName: String,
    val frameCount: Int,
    val eyeLevelText: String,
    val primaryNailText: String,
)

class HangCraftWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                HangCraftWidgetContent(snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot =
        withContext(Dispatchers.IO) {
            runCatching {
                val app = context.applicationContext as HangCraftApp
                val prefs = app.container.preferences.snapshot()
                val walls = app.container.wallRepository.getAllWalls()
                val active = walls.firstOrNull { it.id == prefs.activeWallId }
                    ?: walls.firstOrNull()
                    ?: SampleGalleryWalls.defaultLivingRoomTriptych()
                val solution = HangingSolver.solve(active)
                val firstNail = solution.frameSolutions.firstOrNull()?.nailPoints?.firstOrNull()
                val nailSummary = if (firstNail != null) {
                    "Nail #1: X ${UnitFormatter.formatDimension(firstNail.xFromLeftWallInches, prefs.unit)} · " +
                        "Y ${UnitFormatter.formatDimension(firstNail.yFromFloorInches, prefs.unit)}"
                } else {
                    "Tap to add frames"
                }
                WidgetSnapshot(
                    wallName = active.name,
                    frameCount = active.frames.size,
                    eyeLevelText = UnitFormatter.formatDimension(active.eyeLevelInches, prefs.unit),
                    primaryNailText = nailSummary,
                )
            }.getOrElse {
                WidgetSnapshot(
                    wallName = "Living Room Sofa Triptych",
                    frameCount = 3,
                    eyeLevelText = UnitFormatter.formatDimension(57.0, MeasurementUnit.INCHES),
                    primaryNailText = "Nail #1: X 37.50\" · Y 66.00\"",
                )
            }
        }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(HangCraftWidget::class.java)
                val widget = HangCraftWidget()
                ids.forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

@Composable
private fun HangCraftWidgetContent(snapshot: WidgetSnapshot) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "HANGCRAFT",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "${snapshot.frameCount} frames · ${snapshot.eyeLevelText}",
                style = TextStyle(
                    color = GlanceTheme.colors.secondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = snapshot.wallName,
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = snapshot.primaryNailText,
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 12.sp,
            ),
            maxLines = 1,
        )
    }
}

class HangCraftWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HangCraftWidget()
}
