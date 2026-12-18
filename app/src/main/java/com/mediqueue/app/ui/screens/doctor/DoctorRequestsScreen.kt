package com.mediqueue.app.ui.screens.doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.IconKind
import com.mediqueue.app.ui.components.MediIcon
import com.mediqueue.app.ui.components.MediRefreshSimple
import com.mediqueue.app.ui.components.PatientAvatar
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.components.softCardShadow
import com.mediqueue.app.ui.screens.patient.dayLabel
import com.mediqueue.app.ui.theme.MediColors
import java.time.LocalDate

data class RequestItem(
    val id: Long,
    val patientName: String,
    val patientGender: String?,
    val patientPhotoUrl: String?,
    val date: LocalDate,
    val timeRange: String,      // "10:00 AM – 10:30 AM"
    val reason: String,
    val department: String,
    val expired: Boolean        // slot time already over: reject only
)

/**
 * Doctor's inbox of PENDING appointment requests (today onward), grouped by day.
 * onConfirm / onReject get a `done` callback: call it when the request finishes,
 * so the buttons of that card are disabled while it is being processed.
 */
@Composable
fun DoctorRequestsScreen(
    items: List<RequestItem>,
    onBack: () -> Unit,
    onConfirm: (RequestItem, done: () -> Unit) -> Unit,
    onReject: (RequestItem, done: () -> Unit) -> Unit,
    onRefresh: () -> Unit = {}
) {
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }
    val todayWord = stringResource(R.string.today)
    val tomorrowWord = stringResource(R.string.tomorrow)
    var busy by remember { mutableStateOf(setOf<Long>()) }

    fun run(item: RequestItem, action: (RequestItem, () -> Unit) -> Unit) {
        if (item.id in busy) return
        busy = busy + item.id
        action(item) { busy = busy - item.id }
    }

    Scaffold(containerColor = MediColors.Bg) { pad ->
        MediRefreshSimple(onRefresh = onRefresh, modifier = Modifier.padding(pad).fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // ---------- Top bar ----------
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MediColors.Card)
                            .border(1.dp, MediColors.Border, CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        MediIcon(IconKind.ChevronLeft, tint = MediColors.Text, iconSize = 20.dp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.requests_title),
                            color = MediColors.Text,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            stringResource(R.string.requests_subtitle),
                            color = MediColors.Muted,
                            fontSize = 12.sp
                        )
                    }
                    if (items.isNotEmpty()) {
                        Text(
                            text = localizedNumber(items.size),
                            color = MediColors.AmberText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MediColors.AmberBg)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                if (items.isEmpty()) {
                    EmptyRequests()
                }

                items.groupBy { it.date }.entries.forEachIndexed { gi, (date, group) ->
                    if (gi > 0) Spacer(Modifier.height(10.dp))
                    Text(
                        text = dayLabel(date, today, todayWord, tomorrowWord, locale, "EEE, MMM d"),
                        color = MediColors.Muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    group.forEachIndexed { i, item ->
                        if (i > 0) Spacer(Modifier.height(12.dp))
                        RequestCard(
                            item = item,
                            busy = item.id in busy,
                            onConfirm = { run(item, onConfirm) },
                            onReject = { run(item, onReject) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun RequestCard(
    item: RequestItem,
    busy: Boolean,
    onConfirm: () -> Unit,
    onReject: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .softCardShadow(shape)
            .clip(shape)
            .background(MediColors.Card)
            .border(1.dp, MediColors.Border, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PatientAvatar(
                name = item.patientName,
                gender = item.patientGender,
                photoUrl = item.patientPhotoUrl,
                avatarSize = 46.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.patientName,
                    color = MediColors.Text,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MediIcon(IconKind.Clock, tint = MediColors.Muted, iconSize = 13.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(item.timeRange, color = MediColors.Muted, fontSize = 12.sp, maxLines = 1)
                }
            }
            if (item.expired) {
                Text(
                    stringResource(R.string.request_time_passed),
                    color = MediColors.RedText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MediColors.RedBg)
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = item.reason + " · " + item.department,
            color = MediColors.Muted,
            fontSize = 12.5.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ReqButton(
                text = stringResource(R.string.reject_action),
                fg = MediColors.RedText,
                bg = Color.Transparent,
                borderColor = MediColors.RedText.copy(alpha = 0.4f),
                enabled = !busy,
                modifier = Modifier.weight(1f),
                onClick = onReject
            )
            ReqButton(
                text = stringResource(R.string.confirm_action),
                fg = Color.White,
                bg = MediColors.Teal,
                borderColor = MediColors.Teal,
                enabled = !busy && !item.expired,
                modifier = Modifier.weight(1f),
                onClick = onConfirm
            )
        }
    }
}

@Composable
private fun ReqButton(
    text: String,
    fg: Color,
    bg: Color,
    borderColor: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = fg,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyRequests() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MediColors.Pill),
            contentAlignment = Alignment.Center
        ) {
            MediIcon(IconKind.Check, tint = MediColors.Teal, iconSize = 30.dp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.requests_empty),
            color = MediColors.Muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}
