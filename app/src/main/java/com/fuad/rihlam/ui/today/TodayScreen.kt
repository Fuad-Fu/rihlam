package com.fuad.rihlam.ui.today

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.RihlamTheme

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    var state by remember {
        mutableStateOf(
            TodayUiState(
                actions = listOf(
                    ActionUi("a1", "Read 10 pages", "7:00 AM"),
                    ActionUi("a2", "Pray on time", "9:00 AM"),
                    ActionUi("a3", "Walk 30 minutes", "5:00 PM"),
                ),
            ),
        )
    }

    var actionsExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = RihlamSpacing.lg),
        ) {
            Spacer(Modifier.height(RihlamSpacing.lg))

            Text(
                text = "What's your plan today",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(Modifier.height(RihlamSpacing.xl))

            if (state.isRestDay) {
                RestDayMessage()
            } else {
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
                    if (state.actions.size > 1) {
                        Text(
                            text = if (actionsExpanded) "Hide" else "Show all ${state.actions.size}",
                            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.06.em),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { actionsExpanded = !actionsExpanded }
                                .padding(horizontal = RihlamSpacing.xs, vertical = RihlamSpacing.xxs),
                        )
                    }
                }

                Spacer(Modifier.height(RihlamSpacing.sm))

                ActionsBlock(
                    actions = if (actionsExpanded) state.actions else state.actions.take(1),
                    onStateChange = { id, newState ->
                        state = state.copy(
                            actions = state.actions.map {
                                if (it.id == id) {
                                    it.copy(state = if (it.state == newState) null else newState)
                                } else {
                                    it
                                }
                            },
                        )
                    },
                    onDelete = { id ->
                        state = state.copy(actions = state.actions.filterNot { it.id == id })
                    },
                )


                    Spacer(Modifier.height(RihlamSpacing.xs))
                    AddActionSection(
                        onAdd = { text, time ->
                            state = state.copy(
                                actions = state.actions + ActionUi(
                                    id = "a_${System.currentTimeMillis()}",
                                    text = text,
                                    time = time,
                                ),
                            )
                            actionsExpanded = true
                        },
                    )
            }
            Spacer(Modifier.height(RihlamSpacing.lg))



            RestToggle(
                isOn = state.isRestDay,
                onToggle = { state = state.copy(isRestDay = !state.isRestDay) },
            )

            Spacer(Modifier.height(RihlamSpacing.md))

            ReflectionCard(
                value = state.reflection,
                onValueChange = { state = state.copy(reflection = it) },
            )

            Spacer(Modifier.height(RihlamSpacing.xxl))
        }
    }
}

@Composable
private fun ProgressHero(
    marked: Int,
    total: Int,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "SHOWING UP",
                style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$marked",
                    style = Mono.copy(fontSize = 17.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = " / $total",
                    style = Mono.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(RihlamSpacing.sm))
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Spacer(Modifier.height(RihlamSpacing.sm))
        Text(
            text = "$marked of $total actions",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Preview()
@Composable
fun ScreenPreview(){
    RihlamTheme(darkTheme = true) {
        TodayScreen()
    }
}
