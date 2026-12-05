package com.bitebuddy.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.DefaultMeals
import com.bitebuddy.app.data.Meal
import com.bitebuddy.app.domain.BuddyEngine
import com.bitebuddy.app.domain.MealStatus
import com.bitebuddy.app.ui.components.ScreenTitle
import com.bitebuddy.app.ui.components.WeekStrip
import com.bitebuddy.app.ui.previewState
import com.bitebuddy.app.ui.theme.BiteBuddyTheme
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.GreenBright
import com.bitebuddy.app.ui.theme.Ink
import com.bitebuddy.app.ui.theme.Leaf
import com.bitebuddy.app.ui.theme.LimeSoft
import com.bitebuddy.app.ui.theme.Line
import com.bitebuddy.app.ui.theme.LineSoft
import com.bitebuddy.app.ui.theme.Muted
import com.bitebuddy.app.ui.theme.MutedLight
import com.bitebuddy.app.ui.theme.Paper
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale

@Composable
fun PlanScreen(
    state: AppState,
    onUpdateMealTime: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    var editingMeal by remember { mutableStateOf<Meal?>(null) }
    val completeDays = remember(state, today) {
        BuddyEngine.week(state, today).count { it.isComplete }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(
                eyebrow = "Your schedule",
                title = "Meal times",
                subtitle = "Buddy works around these three moments."
            )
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LAST 7 DAYS", style = MaterialTheme.typography.labelSmall, color = MutedLight)
                            Text("Your rhythm", style = MaterialTheme.typography.titleLarge, color = Ink)
                        }
                        Text(
                            text = "$completeDays / 7 complete",
                            style = MaterialTheme.typography.labelLarge,
                            color = Muted
                        )
                    }
                    Spacer(Modifier.size(14.dp))
                    WeekStrip(state, today)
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
                Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp)) {
                    Text("TODAY'S TIMES", style = MaterialTheme.typography.labelSmall, color = MutedLight)
                    Text("When do you eat?", style = MaterialTheme.typography.titleLarge, color = Ink)
                    Spacer(Modifier.size(6.dp))
                    state.meals.forEachIndexed { index, meal ->
                        if (index > 0) HorizontalDivider(color = LineSoft)
                        MealTimeRow(
                            meal = meal,
                            status = BuddyEngine.statusFor(state, meal, LocalDateTime.now()),
                            onEdit = { editingMeal = meal }
                        )
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E4)),
                border = BorderStroke(1.dp, Color(0xFFF0E3BD)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFFB98922), modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("How Buddy decides", style = MaterialTheme.typography.titleMedium, color = Ink)
                    }
                    Spacer(Modifier.size(10.dp))
                    RuleRow(
                        icon = Icons.Rounded.CheckCircle,
                        tint = GreenBright,
                        title = "On time",
                        body = "Within 30 minutes after the planned time. +10 XP."
                    )
                    RuleRow(
                        icon = Icons.Rounded.AccessTime,
                        tint = Color(0xFFB98922),
                        title = "Late",
                        body = "You can still log it. +5 XP, and Buddy stays gentle."
                    )
                    RuleRow(
                        icon = Icons.Rounded.ErrorOutline,
                        tint = Color(0xFFDD7059),
                        title = "Missed",
                        body = "After the window closes Buddy gets sad, but nothing is taken away."
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MutedLight, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Three meals keep the loop simple. Custom meals and recipes are the next step.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }
        }
    }

    editingMeal?.let { meal ->
        MealTimeDialog(
            meal = meal,
            onDismiss = { editingMeal = null },
            onConfirm = { time ->
                onUpdateMealTime(meal.id, time)
                editingMeal = null
            }
        )
    }
}

@Composable
private fun MealTimeRow(meal: Meal, status: MealStatus, onEdit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).background(LimeSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(meal.emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(meal.label, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                text = when (status) {
                    MealStatus.ON_TIME -> "Logged on time today"
                    MealStatus.LATE -> "Logged late today"
                    MealStatus.MISSED -> "Missed today"
                    MealStatus.DUE -> "Window is open now"
                    MealStatus.UPCOMING -> "Coming up today"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }
        OutlinedButton(
            onClick = onEdit,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Line),
            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 5.dp)
        ) {
            Text(
                text = meal.time,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Leaf
            )
        }
    }
}

@Composable
private fun RuleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Ink)
            Text(body, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealTimeDialog(
    meal: Meal,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initial = remember(meal.time) {
        runCatching { LocalTime.parse(meal.time) }.getOrDefault(LocalTime.of(12, 0))
    }
    val pickerState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${meal.label} time", style = MaterialTheme.typography.headlineMedium) },
        text = {
            TimePicker(state = pickerState)
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(String.format(Locale.US, "%02d:%02d", pickerState.hour, pickerState.minute))
                }
            ) {
                Text("Save", color = Leaf, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) }
        },
        containerColor = Paper
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 390, heightDp = 844)
@Composable
private fun PlanPreview() {
    BiteBuddyTheme {
        Surface(color = Cream) {
            PlanScreen(state = previewState(), onUpdateMealTime = { _, _ -> })
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 390, heightDp = 844)
@Composable
private fun MealTimeDialogPreview() {
    BiteBuddyTheme {
        MealTimeDialog(
            meal = DefaultMeals.first(),
            onDismiss = {},
            onConfirm = {}
        )
    }
}
