package com.bitebuddy.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.BuddyColorKeys
import com.bitebuddy.app.domain.BuddyEngine
import com.bitebuddy.app.domain.BuddyMood
import com.bitebuddy.app.domain.BuddySnapshot
import com.bitebuddy.app.ui.components.BuddyAvatar
import com.bitebuddy.app.ui.components.MoodChip
import com.bitebuddy.app.ui.components.ScreenTitle
import com.bitebuddy.app.ui.components.StatTile
import com.bitebuddy.app.ui.components.WeekStrip
import com.bitebuddy.app.ui.components.headphoneColors
import com.bitebuddy.app.ui.previewState
import com.bitebuddy.app.ui.theme.BiteBuddyTheme
import com.bitebuddy.app.ui.theme.Coral
import com.bitebuddy.app.ui.theme.CoralSoft
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.Ink
import com.bitebuddy.app.ui.theme.Leaf
import com.bitebuddy.app.ui.theme.LeafDeep
import com.bitebuddy.app.ui.theme.Lime
import com.bitebuddy.app.ui.theme.LimeSoft
import com.bitebuddy.app.ui.theme.Line
import com.bitebuddy.app.ui.theme.Muted
import com.bitebuddy.app.ui.theme.MutedLight
import com.bitebuddy.app.ui.theme.Paper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun BuddyScreen(
    state: AppState,
    onSetBuddyColor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalDateTime.now()
        }
    }
    val snapshot = remember(state, now) { BuddyEngine.snapshot(state, now) }
    val today = now.toLocalDate()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(
                eyebrow = "Your companion",
                title = "Your Buddy",
                subtitle = "Mood follows the meals you log — nothing else."
            )
        }
        item { BuddyHero(state, snapshot) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    icon = Icons.Rounded.LocalFireDepartment,
                    value = "${snapshot.streak} ${if (snapshot.streak == 1) "day" else "days"}",
                    label = "STREAK",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    value = "${BuddyEngine.onTimeRate(state)}%",
                    label = "ON TIME",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    icon = Icons.Rounded.EmojiEvents,
                    value = "Lvl ${BuddyEngine.level(state.xp)}",
                    label = "LEVEL",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Rounded.Bolt,
                    value = "${state.xp} XP",
                    label = "TOTAL",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item { LevelCard(state) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Paper),
                border = BorderStroke(1.dp, Line),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Text("THIS WEEK", style = MaterialTheme.typography.labelSmall, color = MutedLight)
                    Text("Your meal rhythm", style = MaterialTheme.typography.titleLarge, color = Ink)
                    Spacer(Modifier.size(14.dp))
                    WeekStrip(state, today)
                }
            }
        }
        item { RulesCard() }
        item { HeadphoneCard(state, onSetBuddyColor) }
    }
}

@Composable
private fun BuddyHero(state: AppState, snapshot: BuddySnapshot) {
    val shape = RoundedCornerShape(28.dp)
    val gradient = when (snapshot.mood) {
        BuddyMood.SAD -> listOf(Paper, Color(0xFFF0F1EB), Color(0xFFD8E0D5))
        BuddyMood.WORRIED -> listOf(Paper, Color(0xFFFFF6DE), Color(0xFFF3E6B8))
        BuddyMood.EXCITED -> listOf(Paper, Color(0xFFFFF5DE), Color(0xFFE7F1A9))
        else -> listOf(Paper, Color(0xFFF4F8DC), Lime)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(gradient))
            .border(1.dp, Color(0xFFE3EBC8), shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MoodChip(snapshot.mood)
        BuddyAvatar(
            mood = snapshot.mood,
            modifier = Modifier.size(205.dp),
            headphoneColor = state.buddyColor
        )
        Text(
            text = snapshot.message,
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
        Spacer(Modifier.size(4.dp))
        Text(
            text = "${snapshot.completed} of ${snapshot.total} meals logged today",
            style = MaterialTheme.typography.labelMedium,
            color = Muted
        )
    }
}

@Composable
private fun LevelCard(state: AppState) {
    val level = BuddyEngine.level(state.xp)
    val progress = BuddyEngine.levelProgress(state.xp)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Paper),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Lime, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("LVL", style = MaterialTheme.typography.labelMedium, color = LeafDeep)
                }
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Level $level", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(
                        "${state.xp % 100} / 100 XP to level ${level + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }
            }
            Spacer(Modifier.size(11.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50)),
                color = Leaf,
                trackColor = LimeSoft
            )
        }
    }
}

@Composable
private fun RulesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Paper),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text("HOW BUDDY FEELS", style = MaterialTheme.typography.labelSmall, color = MutedLight)
            Text("Simple rules, no guilt", style = MaterialTheme.typography.titleLarge, color = Ink)
            Spacer(Modifier.size(8.dp))
            MoodRule(
                color = LimeSoft,
                emoji = "😊",
                title = "Happy",
                body = "You logged a meal. One is enough to turn the day around."
            )
            MoodRule(
                color = Color(0xFFFFF0D6),
                emoji = "😬",
                title = "Waiting",
                body = "A meal window is open. Buddy is saving you a seat."
            )
            MoodRule(
                color = CoralSoft,
                emoji = "🥺",
                title = "Sad",
                body = "A meal window passed. Still log it — late is better than skipped."
            )
        }
    }
}

@Composable
private fun MoodRule(color: Color, emoji: String, title: String, body: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.size(32.dp).background(color, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji)
        }
        Spacer(Modifier.width(9.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Ink)
            Text(body, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
private fun HeadphoneCard(state: AppState, onSetBuddyColor: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Paper),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Text("MAKE IT YOURS", style = MaterialTheme.typography.labelSmall, color = MutedLight)
            Text("Pick the headphones", style = MaterialTheme.typography.titleLarge, color = Ink)
            Spacer(Modifier.size(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BuddyColorKeys.forEach { key ->
                    val colors = remember(key) { headphoneColors(key) }
                    val selected = state.buddyColor == key
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(colors.band, colors.cup)))
                            .then(if (selected) Modifier.border(2.dp, Leaf, CircleShape) else Modifier)
                            .clickable { onSetBuddyColor(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .background(Paper, CircleShape)
                                    .border(2.dp, Leaf, CircleShape)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.size(9.dp))
            Text(
                "The buddy is the progress system: meals → mood → XP.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 390, heightDp = 844)
@Composable
private fun BuddyPreview() {
    BiteBuddyTheme {
        Surface(color = Cream) {
            BuddyScreen(state = previewState(), onSetBuddyColor = {})
        }
    }
}
