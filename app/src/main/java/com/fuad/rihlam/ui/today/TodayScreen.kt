package com.fuad.rihlam.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fuad.rihlam.data.local.RihlamDatabase
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.components.doodleBackground
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing

@Composable
fun TodayScreen(
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel
) {
    val dark = isSystemInDarkTheme()
    val bg = MaterialTheme.colorScheme.background

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val allActionsSettled = uiState.actions.isNotEmpty() && uiState.actions.all { it.state != null }
    val showReflection = uiState.isRestDay || allActionsSettled

    val showRestToggle = uiState.actions.isEmpty()
    var reflectionDialogVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(showReflection, uiState.reflection) {
        if (showReflection && uiState.reflection.isBlank() && !reflectionDialogVisible) {
            reflectionDialogVisible = true
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = modifier
            .background(bg)
            .doodleBackground(
                neutral = MaterialTheme.colorScheme.onBackground,
                accent = MaterialTheme.colorScheme.primary,
                fade = bg,
                neutralAlpha = if (dark) 0.13f else 0.11f,
                accentAlpha = if (dark) 0.24f else 0.30f,
            ),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = RihlamSpacing.lg)
        ) {
            Spacer(Modifier.height(RihlamSpacing.lg))

            Text(
                text = "What's your plan today",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(10.dp))
            Squiggle()

            Spacer(Modifier.height(RihlamSpacing.xl))

            when {
                uiState.isLoading -> Unit  // nothing rendered, avoid empty-state flash
                uiState.isRestDay -> RestDayMessage()
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TODAY'S ACTIONS",
                            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (uiState.actions.size > 1) {
                            Text(
                                text = if (uiState.actionsExpanded) "Hide" else "Show all",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = viewModel::onActionsExpandedToggle)
                                    .padding(horizontal = RihlamSpacing.xs, vertical = RihlamSpacing.xxs),
                            )
                        }
                    }

                    Spacer(Modifier.height(RihlamSpacing.sm))

                    ActionsBlock(
                        actions = if (uiState.actionsExpanded) uiState.actions else uiState.actions.take(1),
                        onStateChange = viewModel::onActionStateChange,
                        onDelete = viewModel::onActionDelete,
                    )

                    Spacer(Modifier.height(RihlamSpacing.xs))

                    AddActionSection(onAdd = viewModel::onActionAdd)
                }
            }

            if(showRestToggle){
                Spacer(Modifier.height(RihlamSpacing.md))
                RestToggle(isOn = uiState.isRestDay, onToggle = viewModel::onRestToggle)
            }

            if (showReflection) {

                Spacer(Modifier.height(RihlamSpacing.md))
                ReflectionPrompt(
                    currentReflection = uiState.reflection,
                    onClick = { reflectionDialogVisible = true }
                )
            }

            Spacer(Modifier.height(RihlamSpacing.xxl))
        }
    }

    if (reflectionDialogVisible) {
        ReflectionDialog(
            initialValue = uiState.reflection,
            onSave = { newValue ->
                viewModel.onReflectionChange(newValue)
                reflectionDialogVisible = false
            },
            onDismiss = { reflectionDialogVisible = false }
        )
    }
}

@Composable
private fun todayViewModel(): TodayViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel(
        factory = viewModelFactory {
            initializer {
                TodayViewModel(RihlamDatabase.get(context).dayDao())
            }
        },
    )
}
