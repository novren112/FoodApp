package com.bitebuddy.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bitebuddy.app.data.AppState
import com.bitebuddy.app.data.AppViewModel
import com.bitebuddy.app.domain.BuddyMood
import com.bitebuddy.app.ui.components.BuddyAvatar
import com.bitebuddy.app.ui.previewState
import com.bitebuddy.app.ui.screens.BuddyScreen
import com.bitebuddy.app.ui.screens.PlanScreen
import com.bitebuddy.app.ui.screens.ProfileScreen
import com.bitebuddy.app.ui.screens.TodayScreen
import com.bitebuddy.app.ui.theme.BiteBuddyTheme
import com.bitebuddy.app.ui.theme.Cream
import com.bitebuddy.app.ui.theme.Leaf
import com.bitebuddy.app.ui.theme.LimeSoft
import com.bitebuddy.app.ui.theme.Line
import com.bitebuddy.app.ui.theme.MutedLight
import com.bitebuddy.app.ui.theme.Paper

private data class TabSpec(val label: String, val icon: ImageVector)

private val Tabs = listOf(
    TabSpec("Today", Icons.Rounded.Home),
    TabSpec("Plan", Icons.Rounded.CalendarMonth),
    TabSpec("Buddy", Icons.Rounded.Face),
    TabSpec("Me", Icons.Rounded.Person)
)

@Composable
fun BiteBuddyApp(viewModel: AppViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    if (state == null) {
        LoadingScreen()
        return
    }

    val appState = state ?: return
    BackHandler(enabled = selectedTab != 0) { selectedTab = 0 }

    BiteBuddyScaffold(
        state = appState,
        selectedTab = selectedTab,
        onSelectTab = { selectedTab = it },
        onCompleteMeal = viewModel::completeMeal,
        onUpdateMealTime = viewModel::updateMealTime,
        onSetBuddyColor = viewModel::setBuddyColor,
        onSetName = viewModel::setUserName,
        onResetToday = viewModel::resetToday,
        onResetAll = viewModel::resetAll
    )
}

@Composable
private fun BiteBuddyScaffold(
    state: AppState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onCompleteMeal: (String) -> Unit,
    onUpdateMealTime: (String, String) -> Unit,
    onSetBuddyColor: (String) -> Unit,
    onSetName: (String) -> Unit,
    onResetToday: () -> Unit,
    onResetAll: () -> Unit
) {
    Scaffold(
        containerColor = Cream,
        bottomBar = {
            Column {
                HorizontalDivider(color = Line, thickness = 1.dp)
                NavigationBar(
                    containerColor = Paper,
                    tonalElevation = 0.dp
                ) {
                    Tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { onSelectTab(index) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(tab.label, style = MaterialTheme.typography.labelMedium)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Leaf,
                                selectedTextColor = Leaf,
                                indicatorColor = LimeSoft,
                                unselectedIconColor = MutedLight,
                                unselectedTextColor = MutedLight
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Cream)
        ) {
            when (selectedTab) {
                0 -> TodayScreen(
                    state = state,
                    onCompleteMeal = onCompleteMeal
                )
                1 -> PlanScreen(
                    state = state,
                    onUpdateMealTime = onUpdateMealTime
                )
                2 -> BuddyScreen(
                    state = state,
                    onSetBuddyColor = onSetBuddyColor
                )
                else -> ProfileScreen(
                    state = state,
                    onSetName = onSetName,
                    onOpenPlan = { onSelectTab(1) },
                    onOpenBuddy = { onSelectTab(2) },
                    onResetToday = onResetToday,
                    onResetAll = onResetAll
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BuddyAvatar(
                mood = BuddyMood.CONTENT,
                modifier = Modifier.size(150.dp)
            )
            Spacer(Modifier.size(12.dp))
            CircularProgressIndicator(
                color = Leaf,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF8EF, widthDp = 390, heightDp = 844)
@Composable
private fun AppShellPreview() {
    BiteBuddyTheme {
        BiteBuddyScaffold(
            state = previewState(),
            selectedTab = 0,
            onSelectTab = {},
            onCompleteMeal = {},
            onUpdateMealTime = { _, _ -> },
            onSetBuddyColor = {},
            onSetName = {},
            onResetToday = {},
            onResetAll = {}
        )
    }
}
