package com.mediqueue.app.ui.screens.patient

import com.mediqueue.app.ui.components.MediRefreshSimple
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.components.softCardShadow
import com.mediqueue.app.ui.theme.MediColors
import kotlinx.coroutines.delay

private val ProgressCardBg: Color get() = MediColors.TealTint
private val ProgressTrack: Color get() = MediColors.Track

data class LiveQueueInfo(
    val department: String,
    val doctorName: String,
    val timeText: String,      // "10:30 AM"
    val myToken: Int,
    val nowServing: Int,
    val waiting: Int,
    val progress: Float,       // 0f..1f
    val minutesRemaining: Int,
    val slotMinutes: Int = 10,                         // planned minutes per patient
    val scheduledStart: java.time.LocalTime? = null    // my booked time
)

@Composable
fun LiveQueueScreen(
    info: LiveQueueInfo,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    refreshIntervalMs: Long = 10_000L
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val resources = LocalContext.current.resources

    // Auto refresh
    val latestRefresh by rememberUpdatedState(onRefresh)
    LaunchedEffect(Unit) {
        while (true) {
            delay(refreshIntervalMs)
            latestRefresh()
        }
    }

    // ---- Smart wait time: learn today's real pace from how fast the "now serving" token moves ----
    var lastToken by remember { mutableIntStateOf(info.nowServing) }
    var lastChangeMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var firstChangeSeen by remember { mutableStateOf(false) }
    var paceMinutes by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(info.nowServing) {
        if (info.nowServing != lastToken) {
            val now = System.currentTimeMillis()
            if (info.nowServing > lastToken && firstChangeSeen) {
                val steps = (info.nowServing - lastToken).coerceAtLeast(1)
                val mins = (now - lastChangeMs) / 60000f / steps
                if (mins >= 0.3f) paceMinutes = paceMinutes?.let { it * 0.5f + mins * 0.5f } ?: mins
            }
            firstChangeSeen = true
            lastToken = info.nowServing
            lastChangeMs = now
        }
    }
    val perPatient = paceMinutes?.let { 0.4f * info.slotMinutes + 0.6f * it.coerceIn(1f, 60f) }
        ?: info.slotMinutes.toFloat()
    val smartMinutes = Math.round(info.waiting * perPatient)
    val eta = java.time.LocalTime.now().plusMinutes(smartMinutes.toLong())
    val lateBy = info.scheduledStart?.let { java.time.Duration.between(it, eta).toMinutes().toInt() } ?: 0

    // "Updated X sec ago" counter, resets when new data arrives
    var secondsAgo by remember(info) { mutableIntStateOf(0) }
    LaunchedEffect(info) {
        while (true) {
            delay(1000)
            secondsAgo++
        }
    }

    Scaffold(containerColor = MediColors.Bg) { pad ->
        MediRefreshSimple(onRefresh = onRefresh, modifier = Modifier.padding(pad).fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "‹ " + stringResource(R.string.back_label),
                    color = MediColors.Text,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable(onClick = onBack)
                        .padding(vertical = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MediColors.Pill)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        stringResource(R.string.live_badge),
                        color = MediColors.Teal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = (info.department + " · " + stringResource(R.string.today)).uppercase(locale),
                color = MediColors.Muted,
                fontSize = 11.sp,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.your_queue),
                color = MediColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = info.doctorName + " · " + info.timeText,
                color = MediColors.Muted,
                fontSize = 12.sp
            )

            // Token card
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MediColors.Teal)
                    .padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.your_token),
                    color = MediColors.OnTeal,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "#" + localizedNumber(info.myToken),
                    color = MediColors.OnTeal,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    stringResource(R.string.keep_handy),
                    color = MediColors.OnTeal,
                    fontSize = 12.sp
                )
            }

            // Stats
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = stringResource(R.string.now_serving),
                    value = "#" + localizedNumber(info.nowServing),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = stringResource(R.string.waiting_label),
                    value = resources.getQuantityString(
                        R.plurals.people_count,
                        info.waiting,
                        localizedNumber(info.waiting)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // Progress
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ProgressCardBg)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.queue_progress),
                        color = MediColors.Text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (secondsAgo < 5) stringResource(R.string.updated_just_now)
                        else stringResource(R.string.updated_seconds_ago, localizedNumber(secondsAgo)),
                        color = MediColors.Muted,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(ProgressTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(info.progress.coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MediColors.Teal)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    stringResource(R.string.queue_minutes_remaining, localizedNumber(smartMinutes)),
                    color = MediColors.Muted,
                    fontSize = 12.sp
                )
                if (info.waiting == 0) {
                    Spacer(Modifier.height(10.dp))
                    StatusPill(stringResource(R.string.queue_next_up), MediColors.GreenBg, MediColors.GreenText)
                } else {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.queue_eta, formatTime(eta, locale)),
                        color = MediColors.Text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(10.dp))
                    when {
                        lateBy > 10 -> StatusPill(
                            stringResource(R.string.queue_status_late, localizedNumber(lateBy)),
                            MediColors.AmberBg, MediColors.AmberText
                        )
                        lateBy < -5 -> StatusPill(
                            stringResource(R.string.queue_status_early),
                            MediColors.GreenBg, MediColors.GreenText
                        )
                        else -> StatusPill(
                            stringResource(R.string.queue_status_ontime),
                            MediColors.GreenBg, MediColors.GreenText
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(if (paceMinutes != null) R.string.queue_pace_live else R.string.queue_pace_slot),
                    color = MediColors.Muted,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.refreshes_auto),
                color = MediColors.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        }
    }
}

@Composable
private fun StatusPill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = fg, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .softCardShadow(shape)
            .clip(shape)
            .background(MediColors.Card)
            .border(1.dp, MediColors.Border, shape)
            .padding(14.dp)
    ) {
        Text(label, color = MediColors.Muted, fontSize = 11.sp, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(10.dp))
        Text(value, color = MediColors.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LiveQueuePreview() {
    LiveQueueScreen(
        info = LiveQueueInfo("Cardiology", "Dr. Ayesha Rahman", "10:30 AM", 28, 21, 7, 0.68f, 25),
        onBack = {},
        onRefresh = {}
    )
}