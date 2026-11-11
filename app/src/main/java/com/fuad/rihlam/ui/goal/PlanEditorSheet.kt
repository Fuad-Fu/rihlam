package com.fuad.rihlam.ui.goal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanEditorSheet(
    startDate: LocalDate?,
    endDate: LocalDate?,
    onStartChange: (LocalDate) -> Unit,
    onEndChange: (LocalDate) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val totalDays = if (startDate != null && endDate != null && endDate >= startDate) {
        (startDate.daysUntil(endDate) + 1).toInt()
    } else 0
    val totalWeeks = (totalDays + 6) / 7
    val canSave = startDate != null && endDate != null && endDate >= startDate

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 4.dp)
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
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "PLAN",
                style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "Set your dates",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(Modifier.height(RihlamSpacing.lg))

            DateRow(
                label = "START",
                value = startDate,
                onClick = { showStartPicker = true },
            )
            Spacer(Modifier.height(RihlamSpacing.sm))
            DateRow(
                label = "END",
                value = endDate,
                onClick = { showEndPicker = true },
            )

            Spacer(Modifier.height(RihlamSpacing.md))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = RihlamSpacing.sm, vertical = RihlamSpacing.xs),
            ) {
                Text(
                    text = if (canSave) "$totalDays days · $totalWeeks weeks"
                    else "End must be after start",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (canSave) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(RihlamSpacing.md))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (canSave) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
                    .then(if (canSave) Modifier.clickable(onClick = onSave) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Save plan",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.surface,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "The app will restart to apply the new plan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            )
        }
    }

    if (showStartPicker && startDate != null) {
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        ) {
            val state = rememberDatePickerState(
                initialSelectedDateMillis = startDate.toEpochMillis(),
            )
            DatePicker(state = state)
            LaunchedPickerEffect(state) { millis ->
                onStartChange(millis.toLocalDate())
            }
        }
    }

    if (showEndPicker && endDate != null) {
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("OK", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        ) {
            val state = rememberDatePickerState(
                initialSelectedDateMillis = endDate.toEpochMillis(),
            )
            DatePicker(state = state)
            LaunchedPickerEffect(state) { millis ->
                onEndChange(millis.toLocalDate())
            }
        }
    }
}

@Composable
private fun LaunchedPickerEffect(
    state: androidx.compose.material3.DatePickerState,
    onChange: (Long) -> Unit,
) {
    androidx.compose.runtime.LaunchedEffect(state.selectedDateMillis) {
        state.selectedDateMillis?.let(onChange)
    }
}

@Composable
private fun DateRow(
    label: String,
    value: LocalDate?,
    onClick: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.11.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(RihlamSpacing.xxs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onClick)
                .padding(horizontal = RihlamSpacing.sm),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = value?.toString() ?: "Select date",
                style = MaterialTheme.typography.bodyLarge,
                color = if (value != null) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
        }
    }
}

private fun LocalDate.toEpochMillis(): Long {
    val zone = TimeZone.UTC
    return this.atStartOfDayIn(zone).toEpochMilliseconds()
}

private fun Long.toLocalDate(): LocalDate {
    return Instant.fromEpochMilliseconds(this)
        .toLocalDateTime(TimeZone.UTC)
        .date
}
