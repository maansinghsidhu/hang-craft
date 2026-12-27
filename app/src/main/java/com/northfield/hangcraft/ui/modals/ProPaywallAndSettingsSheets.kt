package com.northfield.hangcraft.ui.modals

import android.app.Activity
import androidx.activity.compose.LocalActivity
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.northfield.hangcraft.domain.MeasurementUnit
import com.northfield.hangcraft.ui.StudioUiState
import com.northfield.hangcraft.ui.theme.HangCraftMonoMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    state: StudioUiState,
    onDismiss: () -> Unit,
    onPurchase: (Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
) {
    val activity = LocalActivity.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("pro_paywall_sheet"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.title_hangcraft_pro),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.billing.isPendingPurchase) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.paywall_pending),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            state.billing.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            state.billing.offers.forEach { offer ->
                Card(
                    onClick = {
                        if (activity != null) {
                            onPurchase(activity, offer.productId)
                        }
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (offer.isBestValue) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("billing_offer_${offer.productId}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(text = offer.title, style = MaterialTheme.typography.titleMedium)
                                if (offer.isBestValue) {
                                    Badge { Text(stringResource(R.string.paywall_best_value)) }
                                }
                            }
                            Text(text = offer.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = offer.priceLabel,
                            style = HangCraftMonoMetricStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 48.dp)
                    .testTag("restore_purchases_button"),
            ) {
                Icon(Icons.Outlined.Restore, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_restore_purchases))
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.paywall_pro_preview_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        stringResource(R.string.paywall_pro_preview_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.preferences.debugProPreview,
                    onCheckedChange = onToggleProPreview,
                    modifier = Modifier.testTag("paywall_pro_preview_switch"),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAndSyncSheet(
    state: StudioUiState,
    onDismiss: () -> Unit,
    onSetUnit: (MeasurementUnit) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncPush: () -> Unit,
    onSyncPull: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    val activity = LocalActivity.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("settings_sync_sheet"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.title_studio_settings),
                style = MaterialTheme.typography.headlineSmall,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_units_title), style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FilterChip(
                        selected = state.preferences.unit == MeasurementUnit.INCHES,
                        onClick = { onSetUnit(MeasurementUnit.INCHES) },
                        label = { Text(stringResource(R.string.settings_units_inches)) },
                        modifier = Modifier.testTag("unit_inches_chip"),
                    )
                    FilterChip(
                        selected = state.preferences.unit == MeasurementUnit.CENTIMETERS,
                        onClick = { onSetUnit(MeasurementUnit.CENTIMETERS) },
                        label = { Text(stringResource(R.string.settings_units_cm)) },
                        modifier = Modifier.testTag("unit_cm_chip"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_dynamic_color_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        stringResource(R.string.settings_dynamic_color_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = state.preferences.dynamicColorEnabled,
                    onCheckedChange = onSetDynamicColor,
                    modifier = Modifier.testTag("dynamic_color_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_pro_preview_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        stringResource(
                            if (state.isProUnlocked) R.string.settings_pro_active else R.string.settings_free_active,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = state.preferences.debugProPreview,
                    onCheckedChange = onSetProPreview,
                    modifier = Modifier.testTag("settings_pro_preview_switch"),
                )
            }

            TextButton(
                onClick = onOpenPaywall,
                modifier = Modifier.testTag("settings_open_paywall_button"),
            ) {
                Text(stringResource(R.string.settings_manage_pro))
            }

            HorizontalDivider()
            Text(stringResource(R.string.settings_cloud_sync_title), style = MaterialTheme.typography.titleSmall)
            state.cloudAccount.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (state.cloudAccount.isSignedIn) {
                Text(
                    text = stringResource(
                        R.string.settings_signed_in_format,
                        state.cloudAccount.email ?: state.cloudAccount.uid.orEmpty(),
                    ),
                    style = HangCraftMonoMetricStyle,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onSyncPush,
                        enabled = !state.cloudAccount.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .sizeIn(minHeight = 48.dp)
                            .testTag("cloud_push_button"),
                    ) {
                        Icon(Icons.Outlined.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_cloud_backup))
                    }
                    OutlinedButton(
                        onClick = onSyncPull,
                        enabled = !state.cloudAccount.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .sizeIn(minHeight = 48.dp)
                            .testTag("cloud_pull_button"),
                    ) {
                        Icon(Icons.Outlined.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_cloud_restore))
                    }
                }
                TextButton(onClick = onSignOut) {
                    Text(stringResource(R.string.settings_sign_out))
                }
            } else {
                OutlinedButton(
                    onClick = {
                        if (activity != null) {
                            onSignInGoogle(activity)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 48.dp)
                        .testTag("google_sign_in_button"),
                ) {
                    Text(stringResource(R.string.settings_sign_in_google))
                }
            }

            HorizontalDivider()
            Text(stringResource(R.string.settings_local_json_title), style = MaterialTheme.typography.titleSmall)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("export_json_backup_button"),
                ) {
                    Text(stringResource(R.string.settings_export_json))
                }
                OutlinedButton(
                    onClick = onImportJson,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                        .testTag("import_json_backup_button"),
                ) {
                    Text(stringResource(R.string.settings_import_json))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
