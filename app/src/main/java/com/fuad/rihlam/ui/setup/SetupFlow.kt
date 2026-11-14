package com.fuad.rihlam.ui.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.data.local.entity.GoalEntity
import com.fuad.rihlam.ui.theme.InstrumentSerif
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

@Composable
fun SetupBackdrop(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Rihlam",
            style = MaterialTheme.typography.displayLarge,
            fontFamily = InstrumentSerif,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f),
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DurationSetupSheet(
    onSave: (start: LocalDate, end: LocalDate) -> Unit,
    onSkip: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var start by remember { mutableStateOf<LocalDate?>(null) }
    var end by remember { mutableStateOf<LocalDate?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val valid = start != null && end != null && end!! >= start!!

    val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())
    val todayMillis = today.toEpochMillis()

    val totalDays = if (valid) (start!!.daysUntil(end!!) + 1).toInt() else 0
    val totalWeeks = (totalDays + 6) / 7

    ModalBottomSheet(
        onDismissRequest = onSkip,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RihlamSpacing.lg)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "BEFORE WE BEGIN",
                style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "How long is your journey?",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "A beginning, an end, and everything between.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(RihlamSpacing.xl))

            DateField(label = "START", value = start) { showStartPicker = true }
            Spacer(Modifier.height(RihlamSpacing.sm))
            DateField(label = "END", value = end) { showEndPicker = true }

            if (valid) {
                Spacer(Modifier.height(RihlamSpacing.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = "$totalDays",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(RihlamSpacing.xxs))
                    Text(
                        text = "days",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Spacer(Modifier.width(RihlamSpacing.md))
                    Text(
                        text = "or",
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.alignByBaseline(),
                    )
                    Spacer(Modifier.width(RihlamSpacing.md))
                    Text(
                        text = "$totalWeeks",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(RihlamSpacing.xxs))
                    Text(
                        text = "weeks",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }

            Spacer(Modifier.height(RihlamSpacing.xl))

            PrimaryButton(
                text = "Continue",
                enabled = valid,
                onClick = { if (valid) onSave(start!!, end!!) },
            )

            Spacer(Modifier.height(RihlamSpacing.xs))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSkip),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Skip for now",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showStartPicker) {
        val minStart = todayMillis
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = start?.toEpochMillis() ?: todayMillis,
            selectableDates = remember(minStart) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                        utcTimeMillis >= minStart
                    override fun isSelectableYear(year: Int): Boolean =
                        year >= today.year
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { start = it.toLocalDate() }
                    showStartPicker = false
                }) { Text("OK", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        ) { DatePicker(state = pickerState) }
    }

    if (showEndPicker) {
        val minEnd = start?.toEpochMillis() ?: todayMillis
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = end?.toEpochMillis() ?: start?.toEpochMillis() ?: todayMillis,
            selectableDates = remember(minEnd) {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                        utcTimeMillis >= minEnd
                    override fun isSelectableYear(year: Int): Boolean =
                        year >= today.year
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { end = it.toLocalDate() }
                    showEndPicker = false
                }) { Text("OK", color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        ) { DatePicker(state = pickerState) }
    }
}

private data class GoalDraft(
    val name: String = "",
    val description: String = "",
    val tier: String = "primary",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsSetupSheet(
    onSave: (goals: List<GoalEntity>) -> Unit,
    onSkip: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var goals by remember { mutableStateOf(listOf(GoalDraft())) }

    val valid = goals.any { it.name.isNotBlank() }

    ModalBottomSheet(
        onDismissRequest = onSkip,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RihlamSpacing.lg)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "BEFORE WE BEGIN",
                style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "What are you becoming?",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "A small set of things you'll return to, week after week.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(RihlamSpacing.lg))

            goals.forEachIndexed { index, goal ->
                GoalDraftCard(
                    goal = goal,
                    canDelete = goals.size > 1,
                    onNameChange = { value ->
                        goals = goals.mapIndexed { i, g ->
                            if (i == index) g.copy(name = value) else g
                        }
                    },
                    onDescriptionChange = { value ->
                        goals = goals.mapIndexed { i, g ->
                            if (i == index) g.copy(description = value) else g
                        }
                    },
                    onTierChange = { value ->
                        goals = goals.mapIndexed { i, g ->
                            if (i == index) g.copy(tier = value) else g
                        }
                    },
                    onDelete = {
                        goals = goals.filterIndexed { i, _ -> i != index }
                    },
                )
                Spacer(Modifier.height(RihlamSpacing.sm))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { goals = goals + GoalDraft() },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+  Add goal",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(RihlamSpacing.xl))

            PrimaryButton(
                text = "Begin",
                enabled = valid,
                onClick = {
                    if (!valid) return@PrimaryButton
                    val cleaned = goals
                        .filter { it.name.isNotBlank() }
                        .mapIndexed { i, g ->
                            GoalEntity(
                                id = "g_${System.currentTimeMillis()}_$i",
                                name = g.name.trim(),
                                description = g.description.trim(),
                                tier = g.tier,
                                sortOrder = i,
                            )
                        }
                    onSave(cleaned)
                },
            )

            Spacer(Modifier.height(RihlamSpacing.xs))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSkip),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Skip for now",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GoalDraftCard(
    goal: GoalDraft,
    canDelete: Boolean,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTierChange: (String) -> Unit,
    onDelete: () -> Unit,
) {
    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(RihlamSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "GOAL",
                    style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.11.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (canDelete) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onDelete)
                            .padding(horizontal = RihlamSpacing.xs, vertical = 2.dp),
                    ) {
                        Text(
                            text = "Remove",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
            Spacer(Modifier.height(RihlamSpacing.xs))
            SetupField(goal.name, onNameChange, "E.g. Read 10 pages")
            Spacer(Modifier.height(RihlamSpacing.xs))
            SetupField(goal.description, onDescriptionChange, "Optional context")
            Spacer(Modifier.height(RihlamSpacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(RihlamSpacing.xs)) {
                SetupTier("Primary", "primary", goal.tier, onTierChange, Modifier.weight(1f))
                SetupTier("Secondary", "secondary", goal.tier, onTierChange, Modifier.weight(1f))
                SetupTier("Optional", "optional", goal.tier, onTierChange, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SetupField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onBackground,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = RihlamSpacing.sm, vertical = RihlamSpacing.xs),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    )
                }
                inner()
            }
        },
    )
}

@Composable
private fun SetupTier(
    label: String,
    value: String,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSelected = selected == value
    val bg = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .clickable { onSelect(value) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
        )
    }
}

@Composable
private fun DateField(label: String, value: LocalDate?, onClick: () -> Unit) {
    Column {
        Text(
            text = label,
            style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.11.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(RihlamSpacing.xxs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onClick)
                .padding(horizontal = RihlamSpacing.sm),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = value?.let { formatDate(it) } ?: "Select date",
                style = MaterialTheme.typography.titleMedium,
                color = if (value != null) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
private fun PrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            )
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.surface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun formatDate(date: LocalDate): String {
    val months = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )
    return "${months[date.month.ordinal]} ${date.dayOfMonth}, ${date.year}"
}

private fun LocalDate.toEpochMillis(): Long =
    atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

private fun Long.toLocalDate(): LocalDate =
    kotlin.time.Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
