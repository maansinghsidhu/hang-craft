package com.northfield.hangcraft.ui.modals

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.hangcraft.R
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.ui.StudioUiState
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalComposeUiApi::class,
)
@Composable
fun WallLibrarySheet(
    state: StudioUiState,
    onDismiss: () -> Unit,
    onSelectWall: (String) -> Unit,
    onCreateWall: (String, String, WallLayoutMode) -> Unit,
    onLoadPreset: (WallLayoutMode) -> Unit,
    onDeleteWall: (String) -> Unit,
) {
    var newName by rememberSaveable { mutableStateOf("") }
    var newRoom by rememberSaveable { mutableStateOf("Living Room") }
    var selectedMode by rememberSaveable { mutableStateOf(WallLayoutMode.EYE_LEVEL_ROW) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("wall_library_sheet"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.title_wall_library),
                style = MaterialTheme.typography.headlineSmall,
            )

            state.walls.forEach { wall ->
                val isActive = wall.id == state.activeWall.id
                Card(
                    onClick = { onSelectWall(wall.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wall_item_${wall.id}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = wall.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${wall.roomName} · ${wall.frames.size} frames · ${wall.layoutMode.name}",
                                style = HangCraftMonoMetricStyle,
                            )
                        }
                        if (isActive) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                        }
                        if (state.walls.size > 1) {
                            IconButton(
                                onClick = { onDeleteWall(wall.id) },
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete wall")
                            }
                        }
                    }
                }
            }

            HorizontalDivider()
            Text(
                text = "Load Curatorial Template onto Current Wall",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onLoadPreset(WallLayoutMode.EYE_LEVEL_ROW) },
                    modifier = Modifier
                        .sizeIn(minHeight = 48.dp)
                        .testTag("preset_triptych_button"),
                ) {
                    Text("57\" Sofa Triptych")
                }
                OutlinedButton(
                    onClick = { onLoadPreset(WallLayoutMode.SALON_CLUSTER) },
                    modifier = Modifier
                        .sizeIn(minHeight = 48.dp)
                        .testTag("preset_salon_button"),
                ) {
                    Text(if (state.isProUnlocked) "Salon Cluster" else "Salon Cluster (Pro)")
                }
                OutlinedButton(
                    onClick = { onLoadPreset(WallLayoutMode.STAIRCASE_RAKE) },
                    modifier = Modifier
                        .sizeIn(minHeight = 48.dp)
                        .testTag("preset_staircase_button"),
                ) {
                    Text(if (state.isProUnlocked) "Staircase Rake" else "Staircase Rake (Pro)")
                }
            }

            HorizontalDivider()
            Text(
                text = stringResource(R.string.title_create_wall),
                style = MaterialTheme.typography.titleSmall,
            )
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Wall Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_wall_name_input"),
            )
            OutlinedTextField(
                value = newRoom,
                onValueChange = { newRoom = it },
                label = { Text("Room") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WallLayoutMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(mode.name.replace('_', ' ')) },
                    )
                }
            }
            Button(
                onClick = { onCreateWall(newName, newRoom, selectedMode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 48.dp)
                    .testTag("create_wall_submit_button"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_create_wall))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
