package com.bitebuddy.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.domain.BuddyEngine
import com.bitebuddy.app.domain.BuddySnapshot
import com.bitebuddy.app.ui.components.BuddyAvatar
import com.bitebuddy.app.ui.components.LevelPill
import com.bitebuddy.app.ui.components.MealRow
import com.bitebuddy.app.ui.components.MoodChip
import com.bitebuddy.app.ui.components.StatTile
import com.bitebuddy.app.ui.previewState
import com.bitebuddy.app.ui.theme.BiteBuddyTheme
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.Ink
import com.bitebuddy.app.ui.theme.InkSoft
import com.bitebuddy.app.ui.theme.Leaf
import com.bitebuddy.app.ui.theme.LeafDeep
import com.bitebuddy.app.ui.theme.Lime
import com.bitebuddy.app.ui.theme.LimeSoft
import com.bitebuddy.app.ui.theme.Lilac
import com.bitebuddy.app.ui.theme.Line
import com.bitebuddy.app.ui.theme.LineSoft
import com.bitebuddy.app.ui.theme.Muted
import com.bitebuddy.app.ui.theme.MutedLight
import com.bitebuddy.app.ui.theme.Paper
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun TodayScreen(
    state: AppState,
    onCompleteMeal: (String) -> Unit,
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { TodayHeader(state, now) }
        item { BuddyHero(state, snapshot) }
        item { StatsRow(state, snapshot) }
        item { TodayMealsCard(state, snapshot, now, onCompleteMeal) }
        item { NextUpCard(snapshot, now) }
        item { PrivacyNote() }
    }
}

@Composable
private fun TodayHeader(state: AppState, now: LocalDateTime) {
    val date = remember(now.toLocalDate()) {
        now.toLocalDate().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    }
    val greeting = when (now.hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
    val name = state.userName.trim()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = date.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall,
            color = MutedLight
        )
        Spacer(Modifier.size(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (name.isEmpty()) greeting else "$greeting, $name",
                style = MaterialTheme.typography.headlineLarge,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            LevelPill(state.xp)
        }
    }
}

@Composable
private fun BuddyHero(state: AppState, snapshot: BuddySnapshot) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(238.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Paper, Color(0xFFF4F8DC), Lime)
                )
            )
            .border(1.dp, Color(0xFFE3EBC8), shape)
    ) {
        BuddyAvatar(
            mood = snapshot.mood,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(176.dp)
                .offset(x = 10.dp, y = 10.dp),
            headphoneColor = state.buddyColor
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(16.dp)
                .width(212.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = Paper,
                shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = snapshot.message,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSoft
                )
            }
            MoodChip(snapshot.mood)
        }
    }
}

@Composable
private fun StatsRow(state: AppState, snapshot: BuddySnapshot) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile(
            icon = Icons.Rounded.LocalFireDepartment,
            value = "${snapshot.streak} ${if (snapshot.streak == 1) "day" else "days"}",
            label = "STREAK",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            icon = Icons.Rounded.Bolt,
            value = "${state.xp} XP",
            label = "TOTAL",
            modifier = Modifier.weight(1f)
        )
        StatTile(
            icon = Icons.Rounded.EmojiEvents,
            value = "Lvl ${BuddyEngine.level(state.xp)}",
            label = "LEVEL",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TodayMealsCard(
    state: AppState,
    snapshot: BuddySnapshot,
    now: LocalDateTime,
    onCompleteMeal: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Paper),
        border = BorderStroke(1.dp, Line),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("TODAY", style = MaterialTheme.typography.labelSmall, color = MutedLight)
                    Text("Your meals", style = MaterialTheme.typography.titleLarge, color = Ink)
                }
                Text(
                    text = "${snapshot.completed} of ${snapshot.total}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Muted
                )
            }
            Spacer(Modifier.size(4.dp))
            state.meals.forEachIndexed { index, meal ->
                if (index > 0) HorizontalDivider(color = LineSoft, thickness = 1.dp)
                MealRow(
                    meal = meal,
                    status = BuddyEngine.statusFor(state, meal, now),
                    onLog = { onCompleteMeal(meal.id) }
                )
            }
        }
    }
}

@Composable
private fun NextUpCard(snapshot: BuddySnapshot, now: LocalDateTime) {
    val allDone = snapshot.total > 0 && snapshot.completed == snapshot.total
    val focus = snapshot.dueMeal ?: snapshot.nextMeal
    if (allDone) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = LimeSoft,
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Leaf, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Every meal logged", style = MaterialTheme.typography.titleMedium, color = LeafDeep)
                    Text("Buddy is proud. Same time tomorrow?", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
        return
    }
    if (focus == null) return

    val isDue = snapshot.dueMeal != null
    val minutes = BuddyEngine.minutesUntil(now, focus)
    val hint = when {
        isDue -> "The window is open — log it when you eat."
        minutes == null -> "Scheduled for ${focus.time}."
        minutes <= 0 -> "It's time."
        minutes < 60 -> "In $minutes min."
        else -> "In ${minutes / 60}h ${minutes % 60}m."
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isDue) LimeSoft else Lilac.copy(alpha = 0.55f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Paper.copy(alpha = 0.8f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = Leaf, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isDue) "NOW" else "NEXT UP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedLight
                )
                Text(
                    text = "${focus.label} at ${focus.time}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
                Text(hint, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
}

@Composable
private fun PrivacyNote() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Rounded.Lock,
            contentDescription = null,
            tint = MutedLight,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Stored on this phone only. No account, no cloud, no internet permission.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 390, heightDp = 844)
@Composable
private fun TodayPreview() {
    BiteBuddyTheme {
        Surface(color = Cream) {
            TodayScreen(state = previewState(), onCompleteMeal = {})
        }
    }
}
