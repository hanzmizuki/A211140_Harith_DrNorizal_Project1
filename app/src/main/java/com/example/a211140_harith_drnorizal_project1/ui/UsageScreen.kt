package com.example.a211140_harith_drnorizal_project1.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.a211140_harith_drnorizal_project1.data.AquaFlowUiState
import com.example.a211140_harith_drnorizal_project1.data.DataSource
import com.example.a211140_harith_drnorizal_project1.ui.components.BottomNavSpace
import com.example.a211140_harith_drnorizal_project1.ui.components.UsageProgressBar
import com.example.a211140_harith_drnorizal_project1.ui.components.UsageStat
import com.example.a211140_harith_drnorizal_project1.ui.components.formatLitres
import com.example.a211140_harith_drnorizal_project1.ui.components.plainNumber
import com.example.a211140_harith_drnorizal_project1.ui.components.smoothResize
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// LAB 4: USAGE SCREEN (WaterUsageCard dari Lab 3)
// Beza dengan Lab 3: todayLitres/monthLitres/monthlyGoal dah pindah ke ViewModel.
// Yang tinggal dalam composable hanya input TextField & error (state UI sementara).
@Composable
fun UsageScreen(
    uiState: AquaFlowUiState,
    onAddUsage: (Float) -> Unit,
    onSetGoal: (Float) -> Unit,
    onShareClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // STATE UI (rememberSaveable: input tak hilang bila skrin diputar)
    var litresInput by rememberSaveable { mutableStateOf("") }
    var goalInput by rememberSaveable { mutableStateOf("") }
    var isEditingGoal by rememberSaveable { mutableStateOf(false) }
    var usageError by rememberSaveable { mutableStateOf(false) }
    var goalError by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme

    val calendar = remember { Calendar.getInstance() }
    val monthLabel = remember { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(calendar.time) }
    val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val daysLeft = daysInMonth - dayOfMonth + 1

    // DATA DARI VIEWMODEL
    val monthLitres = uiState.monthLitres
    val monthlyGoal = uiState.monthlyGoal

    // NILAI DIKIRA
    val remaining = monthlyGoal - monthLitres
    val isOverGoal = monthLitres > monthlyGoal
    // FIX: budget hari ni dikira dari usage SEBELUM hari ni,
    // kalau tak, usage hari ni tersebar ke semua hari yang tinggal (642 -> 571, bukan 142)
    val usedBeforeToday = monthLitres - uiState.todayLitres
    val dailyBudget = ((monthlyGoal - usedBeforeToday) / daysLeft).coerceAtLeast(0f)
    val leftToday = dailyBudget - uiState.todayLitres          // baki untuk hari ni
    val isOverToday = leftToday < 0f
    val plannedByToday = monthlyGoal * dayOfMonth / daysInMonth
    val isAheadOfPlan = !isOverGoal && monthLitres > plannedByToday

    // BAR HARIAN: berapa banyak budget hari ni dah guna (0..1)
    val dailyProgress = if (dailyBudget > 0f) (uiState.todayLitres / dailyBudget).coerceIn(0f, 1f) else 1f
    val dailyPercent = if (dailyBudget > 0f) (uiState.todayLitres / dailyBudget * 100).toInt() else 100

    // warna status ikut role tema (primary = ok, tertiary = amaran, error = lebih)
    val dailyBarColor = when {
        isOverToday -> colors.error                 // lebih budget hari ni
        dailyProgress >= 0.8f -> colors.tertiary    // dah guna 80% ke atas
        else -> colors.primary
    }
    val monthBarColor = when {
        isOverGoal -> colors.error
        isAheadOfPlan -> colors.tertiary
        else -> colors.primary
    }

    //progress bar & warna bergerak perlahan, bukan melompat
    val animatedDaily by animateFloatAsState(targetValue = dailyProgress, label = "daily progress")
    val animatedDailyColor by animateColorAsState(targetValue = dailyBarColor, label = "daily color")
    val animatedMonth by animateFloatAsState(targetValue = uiState.progress, label = "month progress")
    val animatedMonthColor by animateColorAsState(targetValue = monthBarColor, label = "month color")

    val message = when {
        monthLitres == 0f ->
            "No usage logged yet. Add today's usage to start tracking."
        isOverGoal ->
            "You're ${formatLitres(monthLitres - monthlyGoal)} L over your monthly goal. Try to cut down for the rest of the month."
        uiState.todayLitres > 0f && leftToday == 0f ->
            "You've used all of today's budget. Try not to use more water today."
        isOverToday ->
            "You've used ${formatLitres(-leftToday)} L more than today's budget of ${"%,d".format(dailyBudget.toInt())} L."
        isAheadOfPlan ->
            "Heads up: you're using water faster than planned. Try to keep under ${"%,d".format(dailyBudget.toInt())} L per day."
        else ->
            "On track! ${formatLitres(remaining)} L left for $monthLabel."
    }

    // Button -> hantar nilai ke ViewModel
    fun addUsage() {
        val value = litresInput.toFloatOrNull()
        if (value == null || value <= 0f) {
            usageError = true
        } else {
            onAddUsage(value)
            litresInput = ""
            usageError = false
            focusManager.clearFocus()
        }
    }

    fun saveGoal() {
        val value = goalInput.toFloatOrNull()
        if (value == null || value <= 0f) {
            goalError = true
        } else {
            onSetGoal(value)
            goalInput = ""
            goalError = false
            isEditingGoal = false
            focusManager.clearFocus()
        }
    }

    // UI
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, bottom = BottomNavSpace)
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .smoothResize()   // kad resize dengan lancar
                    .padding(20.dp)
            ) {
                // Tajuk
                Text(text = "Water Usage", color = colors.primary, style = MaterialTheme.typography.titleMedium)
                Text(text = monthLabel, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)

                Spacer(modifier = Modifier.height(12.dp))

                //Montly goals set
                if (!isEditingGoal) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Monthly goal", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${formatLitres(monthlyGoal)} L",
                                color = colors.onSurface,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        TextButton(onClick = {
                            goalInput = plainNumber(monthlyGoal)
                            isEditingGoal = true
                        }) {
                            Text(text = "Edit goal", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = goalInput,
                            onValueChange = {
                                goalInput = it
                                goalError = false
                            },
                            label = { Text("Monthly goal (L)") },
                            placeholder = { Text("e.g. 4500") },
                            singleLine = true,
                            isError = goalError,
                            shape = MaterialTheme.shapes.small,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { saveGoal() }),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { saveGoal() },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text(text = "Save", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (goalError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Please enter a goal above 0.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = {
                        isEditingGoal = false
                        goalError = false
                        focusManager.clearFocus()
                    }) {
                        Text(text = "Cancel", color = colors.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                // Input usage for everyday
                Text(text = "Log today's usage", color = colors.onSurface, style = MaterialTheme.typography.labelLarge)
                if (uiState.isRewardsMember) {
                    Text(
                        text = "+${DataSource.POINTS_LOG_USAGE} points every time you log",
                        color = colors.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    //textfield for input liters number
                    OutlinedTextField(
                        value = litresInput,
                        onValueChange = {
                            litresInput = it
                            usageError = false
                        },
                        label = { Text("Litres used") },
                        placeholder = { Text("e.g. 45") },
                        singleLine = true,
                        isError = usageError,
                        shape = MaterialTheme.shapes.small,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { addUsage() }),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = { addUsage() },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(text = "Add", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (usageError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Please enter a number above 0.", color = colors.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(12.dp))

                //Monitor bar dynamic ui for every usage
                // LAB 3: OutlinedCard (kad bergaris, tiada bayang) di dalam ElevatedCard
                OutlinedCard(
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.outlinedCardColors(containerColor = colors.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            UsageStat(
                                label = "Today",
                                value = "${formatLitres(uiState.todayLitres)} L",
                                modifier = Modifier.weight(1f)
                            )
                            UsageStat(
                                label = "This month",
                                value = "${formatLitres(monthLitres)} L",
                                modifier = Modifier.weight(1f)
                            )
                            UsageStat(
                                label = "Left today",
                                value = "${"%,d".format(leftToday.coerceAtLeast(0f).toInt())} L",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // BAR 1: HARI INI (todayLitres / dailyBudget)
                        Row {
                            Text(text = "Today", color = colors.onSurface, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${formatLitres(uiState.todayLitres)} / ${"%,d".format(dailyBudget.toInt())} L",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        UsageProgressBar(progress = animatedDaily, barColor = animatedDailyColor)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "$dailyPercent% of today's budget used", color = colors.onSurface, style = MaterialTheme.typography.labelMedium)

                        Spacer(modifier = Modifier.height(12.dp))

                        // BAR 2: BULAN INI (monthLitres / monthlyGoal)
                        Row {
                            Text(text = "This month", color = colors.onSurface, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${formatLitres(monthLitres)} / ${formatLitres(monthlyGoal)} L",
                                color = colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        UsageProgressBar(progress = animatedMonth, barColor = animatedMonthColor)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row {
                            Text(text = "${uiState.percentUsed}% of goal used", color = colors.onSurface, style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = "$daysLeft days left", color = colors.onSurface, style = MaterialTheme.typography.labelMedium)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = message, color = colors.onSurface, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // LAB 4 (Part A): kongsi ringkasan guna Intent, macam "Send Order" dalam Cupcake
                OutlinedButton(
                    onClick = {
                        onShareClick(
                            "My AquaFlow usage for $monthLabel: ${formatLitres(monthLitres)} L of " +
                                "${formatLitres(monthlyGoal)} L goal (${uiState.percentUsed}% used)."
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Share my usage", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UsageScreenPreview() {
    A211140_Harith_DrNorizal_Project1Theme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            UsageScreen(
                uiState = AquaFlowUiState(todayLitres = 120f, monthLitres = 1500f),
                onAddUsage = {},
                onSetGoal = {},
                onShareClick = {}
            )
        }
    }
}
