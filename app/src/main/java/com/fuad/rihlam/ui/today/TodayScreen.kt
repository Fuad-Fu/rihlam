package com.fuad.rihlam.ui.today

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing

@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RihlamSpacing.lg),
    ) {
        Spacer(Modifier.height(RihlamSpacing.xxl))

        // Eyebrow
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RihlamSpacing.xs),
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
            )
            Text(
                text = "DAY 1 OF 90",
                style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        // Date heading
        Spacer(Modifier.height(RihlamSpacing.sm))
        Text(
            text = "Sunday, 25 October",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        // Progress hero
        Spacer(Modifier.height(RihlamSpacing.xl))
        ProgressHero(showingUp = 0, total = 7)

        Spacer(Modifier.height(RihlamSpacing.xxl))

        // after the ProgressHero call and its trailing Spacer, before the final Spacer:

        Spacer(Modifier.height(RihlamSpacing.xxl))

        Text(
            text = "TODAY'S ACTIONS",
            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(RihlamSpacing.sm))

        ActionsBlock(
            actions = listOf(
                ActionPreview("Read 10 pages", "7:00 AM"),
                ActionPreview("Pray on time", "9:00 AM"),
                ActionPreview("Walk 30 minutes", "5:00 PM"),
            ),
        )

        Spacer(Modifier.height(RihlamSpacing.md))
        RestToggle()

        Spacer(Modifier.height(RihlamSpacing.xl))

        ReflectionCard()
    }
}

@Composable
private fun ProgressHero(showingUp: Int, total: Int, modifier: Modifier = Modifier) {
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
                    text = "$showingUp",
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
                    .fillMaxWidth(if (total == 0) 0f else showingUp / total.toFloat())
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }

        Spacer(Modifier.height(RihlamSpacing.sm))

        Text(
            text = "$showingUp of $total active days",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun showScreen(){
    TodayScreen()
}
