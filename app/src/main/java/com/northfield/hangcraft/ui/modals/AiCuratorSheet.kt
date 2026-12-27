package com.northfield.hangcraft.ui.modals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.hangcraft.R
import com.northfield.hangcraft.domain.UnitFormatter
import com.northfield.hangcraft.ui.StudioUiState
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiCuratorSheet(
    state: StudioUiState,
    onDismiss: () -> Unit,
    onPickRoomPhotoForAi: () -> Unit,
    onRunCuratorWithoutPhoto: () -> Unit,
    onApplyCritique: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("ai_curator_sheet"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.title_ai_curator),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            Text(
                text = "Gemini 2.5 Flash evaluates room wall tone, daylight direction, and sofa scale " +
                    "to suggest museum mat widths and spacing.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!state.isProUnlocked) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "HangCraft Pro Feature",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "Unlock Gemini 2.5 Flash Wall Critique, 1:1 Drilling PDFs, and Cloud Sync.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onOpenPaywall,
                            modifier = Modifier
                                .sizeIn(minHeight = 48.dp)
                                .testTag("ai_unlock_pro_button"),
                        ) {
                            Text("Explore HangCraft Pro")
                        }
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = onPickRoomPhotoForAi,
                        enabled = !state.isAnalyzingAi,
                        modifier = Modifier
                            .weight(1f)
                            .sizeIn(minHeight = 48.dp)
                            .testTag("ai_pick_room_photo_button"),
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Analyze Room Photo")
                    }
                    Button(
                        onClick = onRunCuratorWithoutPhoto,
                        enabled = !state.isAnalyzingAi,
                        modifier = Modifier
                            .weight(1f)
                            .sizeIn(minHeight = 48.dp)
                            .testTag("ai_analyze_layout_button"),
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Critique Wall")
                    }
                }
            }

            if (state.isAnalyzingAi) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    CircularProgressIndicator()
                    Text("Consulting Gemini 2.5 Flash Curator...")
                }
            }

            state.latestCritique?.let { critique ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_critique_card"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = critique.sourceLabel,
                            style = HangCraftMonoMetricStyle,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(text = critique.wallToneAssessment, style = MaterialTheme.typography.bodyMedium)
                        Text(text = critique.lightingDirection, style = MaterialTheme.typography.bodySmall)
                        val matTxt = UnitFormatter.formatDimension(
                            critique.recommendedMatWidthInches,
                            state.preferences.unit,
                        )
                        val gapTxt = UnitFormatter.formatDimension(
                            critique.recommendedGapInches,
                            state.preferences.unit,
                        )
                        Text(
                            text = "Suggested Mat: $matTxt · Gap: $gapTxt · " +
                                "Mode: ${critique.recommendedLayoutMode.name}",
                            style = HangCraftMonoMetricStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = critique.curatorialAdvice, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onApplyCritique,
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 48.dp)
                                .testTag("apply_ai_critique_button"),
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Apply Proportions to Canvas")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
