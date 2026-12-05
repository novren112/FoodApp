package com.bitebuddy.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.domain.BuddyEngine
import com.bitebuddy.app.domain.BuddyMood
import com.bitebuddy.app.ui.components.BuddyAvatar
import com.bitebuddy.app.ui.components.ScreenTitle
import com.bitebuddy.app.ui.previewState
import com.bitebuddy.app.ui.theme.BiteBuddyTheme
import com.bitebuddy.app.ui.theme.Coral
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.Ink
import com.bitebuddy.app.ui.theme.Leaf
import com.bitebuddy.app.ui.theme.LimeSoft
import com.bitebuddy.app.ui.theme.Line
import com.bitebuddy.app.ui.theme.LineSoft
import com.bitebuddy.app.ui.theme.Muted
import com.bitebuddy.app.ui.theme.MutedLight
import com.bitebuddy.app.ui.theme.Paper

@Composable
fun ProfileScreen(
    state: AppState,
    onSetName: (String) -> Unit,
    onOpenPlan: () -> Unit,
    onOpenBuddy: () -> Unit,
    onResetToday: () -> Unit,
    onResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showResetToday by remember { mutableStateOf(false) }
    var showResetAll by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(
                eyebrow = "Your space",
                title = "Me",
                subtitle = "A small, local-first app."
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF2F7DE)
                ),
                border = BorderStroke(1.dp, Color(0xFFE4E9CB)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BuddyAvatar(
                        mood = BuddyMood.HAPPY,
                        modifier = Modifier.size(58.dp),
                        headphoneColor = state.buddyColor
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.userName.trim().ifEmpty { "Set your name" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Level ${BuddyEngine.level(state.xp)} · ${state.xp} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                    }
                    OutlinedButton(
                        onClick = { showNameDialog = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Line),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = Leaf, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Name", style = MaterialTheme.typography.labelMedium, color = Leaf)
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Paper),
                border = BorderStroke(1.dp, Line),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Meal times",
                        subtitle = "Set when breakfast, lunch and dinner happen",
                        onClick = onOpenPlan
                    )
                    SettingsRow(
                        icon = Icons.Rounded.Face,
                        title = "Buddy",
                        subtitle = "Mood, week and headphone colour",
                        onClick = onOpenBuddy
                    )
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Paper),
                border = BorderStroke(1.dp, Line),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = Leaf, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Local by design", style = MaterialTheme.typography.titleMedium, color = Ink)
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(
                        "Meals, XP and streaks are stored in this app on this phone. There is no account, no backend and no internet permission.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                    Spacer(Modifier.size(12.dp))
                    OutlinedButton(
                        onClick = { showResetToday = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Line),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Reset today", style = MaterialTheme.typography.labelLarge, color = Ink)
                    }
                    Spacer(Modifier.size(4.dp))
                    TextButton(
                        onClick = { showResetAll = true },
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Coral, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Reset all data", style = MaterialTheme.typography.labelLarge, color = Coral)
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E8)),
                border = BorderStroke(1.dp, Color(0xFFF0E3C5)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Text("ABOUT", style = MaterialTheme.typography.labelSmall, color = MutedLight)
                    Text("BiteBuddy 0.1", style = MaterialTheme.typography.titleLarge, color = Ink)
                    Spacer(Modifier.size(4.dp))
                    Text(
                        "A student meal companion. The buddy reacts to your meal schedule and check-ins — nothing else.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "No backend. No internet permission. No data leaves the device.",
                        style = MaterialTheme.typography.labelMedium,
                        color = Leaf
                    )
                }
            }
        }
    }

    if (showNameDialog) {
        var draft by remember { mutableStateOf(state.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("What should Buddy call you?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(24) },
                    singleLine = true,
                    label = { Text("Your name") },
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetName(draft)
                        showNameDialog = false
                    }
                ) {
                    Text("Save", color = Leaf, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel", color = Muted) }
            },
            containerColor = Paper
        )
    }

    if (showResetToday) {
        AlertDialog(
            onDismissRequest = { showResetToday = false },
            title = { Text("Reset today's meals?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "This removes today's check-ins and the XP they earned. Your other days stay.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetToday()
                        showResetToday = false
                    }
                ) {
                    Text("Reset today", color = Coral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetToday = false }) { Text("Cancel", color = Muted) }
            },
            containerColor = Paper
        )
    }

    if (showResetAll) {
        AlertDialog(
            onDismissRequest = { showResetAll = false },
            title = { Text("Reset everything?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "This clears your name, meal times, XP and every day of history. It cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAll()
                        showResetAll = false
                    }
                ) {
                    Text("Reset all", color = Coral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAll = false }) { Text("Cancel", color = Muted) }
            },
            containerColor = Paper
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).background(LimeSoft, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Leaf, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MutedLight, modifier = Modifier.size(18.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 390, heightDp = 844)
@Composable
private fun ProfilePreview() {
    BiteBuddyTheme {
        Surface(color = Cream) {
            ProfileScreen(
                state = previewState().copy(xp = 130),
                onSetName = {},
                onOpenPlan = {},
                onOpenBuddy = {},
                onResetToday = {},
                onResetAll = {}
            )
        }
    }
}
