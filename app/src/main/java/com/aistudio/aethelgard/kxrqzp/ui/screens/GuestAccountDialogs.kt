package com.aistudio.aethelgard.kxrqzp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.aethelgard.kxrqzp.R
import com.aistudio.aethelgard.kxrqzp.data.local.GuestMigrationHelper
import com.aistudio.aethelgard.kxrqzp.data.local.SaveComparisonEntry
import com.aistudio.aethelgard.kxrqzp.ui.theme.ArcaneCyan
import com.aistudio.aethelgard.kxrqzp.ui.theme.BrightGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.BurnishedGold
import com.aistudio.aethelgard.kxrqzp.ui.theme.CrimsonBoss
import com.aistudio.aethelgard.kxrqzp.ui.theme.EmeraldReady
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicButton
import com.aistudio.aethelgard.kxrqzp.ui.theme.GothicIcons
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianCard
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianElevated
import com.aistudio.aethelgard.kxrqzp.ui.theme.ObsidianVoid
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextPrimary
import com.aistudio.aethelgard.kxrqzp.ui.theme.TextSecondary

@Composable
fun GuestLinkPromptDialog(
    reasonText: String,
    isLoading: Boolean,
    onConfirmLink: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = GothicIcons.CrownHall,
                    contentDescription = null,
                    tint = BrightGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(stringResource(R.string.guest_link_title), color = BrightGold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = reasonText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, ArcaneCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.guest_benefit_cloud),
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldReady
                        )
                        Text(
                            text = stringResource(R.string.guest_benefit_hall),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArcaneCyan
                        )
                        Text(
                            text = stringResource(R.string.guest_benefit_pvp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrightGold
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.guest_migration_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            GothicButton(
                onClick = onConfirmLink,
                enabled = !isLoading,
                containerColor = BurnishedGold,
                contentColor = ObsidianVoid,
                modifier = Modifier.testTag("confirm_link_google_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = ObsidianVoid,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.guest_link_now), style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier.testTag("dismiss_link_google_button")
            ) {
                Text(stringResource(R.string.guest_later), color = TextSecondary)
            }
        }
    )
}

@Composable
fun CloudConflictChoiceDialog(
    localEntry: SaveComparisonEntry,
    cloudEntry: SaveComparisonEntry,
    isApplying: Boolean,
    onKeepLocal: () -> Unit,
    onKeepCloud: () -> Unit,
    onCancelStayGuest: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(stringResource(R.string.conflict_title), color = BrightGold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.conflict_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                SaveComparisonCard(
                    title = stringResource(R.string.conflict_local_card_title),
                    icon = Icons.Filled.PhoneAndroid,
                    accent = ArcaneCyan,
                    entry = localEntry
                )

                SaveComparisonCard(
                    title = stringResource(R.string.conflict_cloud_card_title),
                    icon = Icons.Filled.CloudDone,
                    accent = BurnishedGold,
                    entry = cloudEntry
                )

                if (isApplying) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = BrightGold,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.conflict_migrating), color = TextSecondary)
                    }
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GothicButton(
                    onClick = onKeepLocal,
                    enabled = !isApplying,
                    containerColor = ArcaneCyan,
                    contentColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("conflict_keep_local_button")
                ) {
                    Text(stringResource(R.string.conflict_keep_local), style = MaterialTheme.typography.labelLarge)
                }
                GothicButton(
                    onClick = onKeepCloud,
                    enabled = !isApplying,
                    containerColor = BurnishedGold,
                    contentColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("conflict_keep_cloud_button")
                ) {
                    Text(stringResource(R.string.conflict_keep_cloud), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onCancelStayGuest,
                    enabled = !isApplying,
                    border = BorderStroke(1.dp, CrimsonBoss.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("conflict_cancel_guest_button")
                ) {
                    Text(stringResource(R.string.conflict_cancel_guest), color = CrimsonBoss)
                }
            }
        }
    )
}

@Composable
private fun SaveComparisonCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    entry: SaveComparisonEntry
) {
    val activeLocale = LocalConfiguration.current.locales[0]
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.4.dp, accent.copy(alpha = 0.75f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            Text(
                text = stringResource(R.string.conflict_hero_row, entry.heroName),
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.conflict_stage_row, entry.stage, entry.maxStage, entry.prestigeCount),
                style = MaterialTheme.typography.bodyMedium,
                color = BrightGold
            )
            Text(
                text = stringResource(
                    R.string.conflict_date_row,
                    GuestMigrationHelper.formatTimestamp(entry.updatedAtEpochMs, activeLocale)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
