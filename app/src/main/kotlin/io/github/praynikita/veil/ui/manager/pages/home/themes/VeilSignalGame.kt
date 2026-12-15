package io.github.praynikita.veil.ui.manager.pages.home.themes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.praynikita.veil.common.ui.theme.LocalVeilSkin
import kotlinx.coroutines.delay

private const val GRID_SIZE = 4
private const val ROUND_DURATION_MS = 30_000L
private const val TICK_MS = 100L

@Composable
fun VeilSignalGame(
    title: String,
    hint: String,
    scoreLabel: (Int) -> String,
    bestLabel: (Int) -> String,
    timeLabel: (Long) -> String,
    gameOverText: (Int) -> String,
    retryText: String,
    closeText: String,
    onClose: () -> Unit
) {
    val skin = LocalVeilSkin.current
    var activeTile by remember { mutableIntStateOf((0 until GRID_SIZE * GRID_SIZE).random()) }
    var wrongTile by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember { mutableLongStateOf(ROUND_DURATION_MS) }
    var roundId by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }

    LaunchedEffect(roundId, playing) {
        if (!playing) return@LaunchedEffect
        var elapsed = 0L
        while (elapsed < ROUND_DURATION_MS) {
            delay(TICK_MS)
            elapsed += TICK_MS
            timeLeftMs = ROUND_DURATION_MS - elapsed
        }
        best = maxOf(best, score)
        playing = false
    }

    LaunchedEffect(roundId, playing) {
        if (!playing) return@LaunchedEffect
        while (playing) {
            val interval = (650L - score * 18L).coerceAtLeast(320L)
            delay(interval)
            if (playing) {
                wrongTile = -1
                activeTile = nextTile(activeTile)
            }
        }
    }

    fun restart() {
        score = 0
        activeTile = (0 until GRID_SIZE * GRID_SIZE).random()
        wrongTile = -1
        timeLeftMs = ROUND_DURATION_MS
        roundId += 1
        playing = true
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(skin.backgroundGradient),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .size(40.dp)
                    .background(skin.cardOverlayColor, RoundedCornerShape(20.dp))
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "\u2715", fontSize = 18.sp, color = skin.textPrimary)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = skin.textPrimary
                )
                Text(
                    text = hint,
                    fontSize = 13.sp,
                    color = skin.textSecondary,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = scoreLabel(score), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = skin.glowPrimary)
                    Text(text = bestLabel(best), fontSize = 13.sp, color = skin.textSecondary)
                    Text(
                        text = timeLabel((timeLeftMs / 1000L) + 1L),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = skin.textPrimary
                    )
                }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0 until GRID_SIZE) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (col in 0 until GRID_SIZE) {
                                val index = row * GRID_SIZE + col
                                val tileColor = when {
                                    index == activeTile && playing -> skin.glowPrimary
                                    index == wrongTile -> Color(0xFFB33A3A)
                                    else -> skin.cardOverlayColor
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .background(tileColor, RoundedCornerShape(14.dp))
                                        .clickable(enabled = playing) {
                                            if (index == activeTile) {
                                                score += 1
                                                wrongTile = -1
                                                activeTile = nextTile(activeTile)
                                            } else {
                                                wrongTile = index
                                                score = (score - 1).coerceAtLeast(0)
                                            }
                                        }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (!playing) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = skin.cardOverlayColor,
                        border = BorderStroke(1.dp, skin.textPrimary.copy(alpha = 0.12f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = gameOverText(score),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = skin.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { restart() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = skin.glowPrimary,
                                        contentColor = skin.primaryButtonText
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(text = retryText)
                                }
                                Button(
                                    onClick = onClose,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = skin.textPrimary.copy(alpha = 0.08f),
                                        contentColor = skin.textPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(text = closeText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun nextTile(current: Int): Int {
    val total = GRID_SIZE * GRID_SIZE
    var candidate = (0 until total).random()
    while (candidate == current) candidate = (0 until total).random()
    return candidate
}
