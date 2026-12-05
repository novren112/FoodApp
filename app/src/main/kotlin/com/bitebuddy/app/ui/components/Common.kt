package com.bitebuddy.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.Meal
import com.bitebuddy.app.domain.BuddyEngine
import com.bitebuddy.app.domain.BuddyMood
import com.bitebuddy.app.domain.MealStatus
import com.bitebuddy.app.ui.theme.Coral
import com.bitebuddy.app.ui.theme.CoralSoft
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.GreenBright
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
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ScreenTitle(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MutedLight
        )
        Spacer(Modifier.size(3.dp))
        Text(text = title, style = MaterialTheme.typography.headlineLarge, color = Ink)
        if (subtitle != null) {
            Spacer(Modifier.size(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
fun LevelPill(xp: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFFFFF4C9),
        contentColor = Color(0xFF7C5C13),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color(0xFFF0DDA0))
    ) {
        Text(
            text = "Lvl ${BuddyEngine.level(xp)}",
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun StatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Paper,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp)) {
            Icon(icon, contentDescription = null, tint = GreenBright, modifier = Modifier.size(17.dp))
            Spacer(Modifier.size(5.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = Ink, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedLight, maxLines = 1)
        }
    }
}

data class StatusStyle(val label: String, val background: Color, val foreground: Color)

fun statusStyle(status: MealStatus): StatusStyle = when (status) {
    MealStatus.ON_TIME -> StatusStyle("On time", LimeSoft, LeafDeep)
    MealStatus.LATE -> StatusStyle("Late", Color(0xFFFFF0D6), Color(0xFF8A5A12))
    MealStatus.MISSED -> StatusStyle("Missed", CoralSoft, Coral)
    MealStatus.DUE -> StatusStyle("Now", Lime, LeafDeep)
    MealStatus.UPCOMING -> StatusStyle("Upcoming", Cream, Muted)
}

@Composable
fun StatusChip(status: MealStatus, modifier: Modifier = Modifier) {
    val style = statusStyle(status)
    Surface(
        modifier = modifier,
        color = style.background,
        contentColor = style.foreground,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = style.label.uppercase(),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp)
        )
    }
}

@Composable
fun MealRow(
    meal: Meal,
    status: MealStatus,
    onLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val done = status == MealStatus.ON_TIME || status == MealStatus.LATE
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(45.dp)
                .background(LimeSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = meal.emoji, fontSize = 21.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = meal.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                StatusChip(status)
            }
            Text(
                text = "${meal.time}  ·  ${statusHint(status)}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (done) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Meal logged",
                tint = GreenBright,
                modifier = Modifier.size(28.dp)
            )
        } else {
            TextButton(
                onClick = onLog,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (status == MealStatus.MISSED) "Log late" else "Ate it",
                    style = MaterialTheme.typography.labelLarge,
                    color = Leaf,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun statusHint(status: MealStatus): String = when (status) {
    MealStatus.ON_TIME -> "on time"
    MealStatus.LATE -> "late"
    MealStatus.MISSED -> "tap to log late"
    MealStatus.DUE -> "window open"
    MealStatus.UPCOMING -> "coming up"
}

@Composable
fun WeekStrip(state: AppState, today: LocalDate, modifier: Modifier = Modifier) {
    val days = BuddyEngine.week(state, today)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { day ->
            val complete = day.isComplete
            val partial = day.completed > 0 && !complete
            val fill = when {
                complete -> Leaf
                partial -> Lime
                else -> Paper
            }
            val textColor = when {
                complete -> Paper
                partial -> LeafDeep
                else -> MutedLight
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(fill)
                        .then(
                            if (!complete && !partial) Modifier.border(1.dp, Line, CircleShape)
                            else Modifier
                        )
                        .then(
                            if (day.date == today) Modifier.border(2.dp, Leaf, CircleShape)
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor
                    )
                }
                Spacer(Modifier.size(4.dp))
                Text(
                    text = day.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                    color = MutedLight
                )
            }
        }
    }
}

@Composable
fun MoodChip(mood: BuddyMood, modifier: Modifier = Modifier) {
    val colors = when (mood) {
        BuddyMood.EXCITED -> LimeSoft to LeafDeep
        BuddyMood.HAPPY -> LimeSoft to LeafDeep
        BuddyMood.CONTENT -> Cream to Muted
        BuddyMood.WORRIED -> Color(0xFFFFF0D6) to Color(0xFF8A5A12)
        BuddyMood.SAD -> CoralSoft to Coral
    }
    Surface(
        modifier = modifier,
        color = colors.first,
        contentColor = colors.second,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(colors.second, CircleShape)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = mood.label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp)
            )
        }
    }
}
