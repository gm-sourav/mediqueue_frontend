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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.IconKind
import com.mediqueue.app.ui.components.MediIcon
import com.mediqueue.app.ui.components.MediRefreshSimple
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.theme.MediColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle

private const val DAYS_BACK = 6L
private const val DAYS_AHEAD = 7L

/**
 * Appointment history: confirmed, completed, cancelled and rejected appointments of the chosen day.
 * Pending requests are not listed here, they live in the Requests screen.
 */
@Composable
fun DoctorHistoryScreen(
    appointments: List<DoctorAppointment>,
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    onBack: () -> Unit,
    onComplete: (DoctorAppointment) -> Unit,
    onAppointmentClick: (DoctorAppointment) -> Unit,
    onRefresh: () -> Unit = {}
) {
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }
    val days = remember { List((DAYS_BACK + DAYS_AHEAD + 1).toInt()) { today.minusDays(DAYS_BACK).plusDays(it.toLong()) } }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (days.indexOf(selectedDate).takeIf { it >= 0 } ?: DAYS_BACK.toInt()).let { maxOf(it - 2, 0) }
    )
    val history = appointments.filter { it.status != "PENDING" }

    fun fmt(pattern: String) =
        DateTimeFormatter.ofPattern(pattern, locale).withDecimalStyle(DecimalStyle.of(locale))

    Scaffold(containerColor = MediColors.Bg) { pad ->
        MediRefreshSimple(onRefresh = onRefresh, modifier = Modifier.padding(pad).fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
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
                    Text(
                        stringResource(R.string.appointment_history),
                        color = MediColors.Text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = localizedNumber(history.size),
                        color = MediColors.Teal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MediColors.Pill)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))
                LazyRow(
                    state = listState,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(days) { d ->
                        ScheduleDayChip(
                            weekday = d.format(fmt("EEE")),
                            dayNumber = d.format(fmt("d")),
                            selected = d == selectedDate
                        ) { onDateChange(d) }
                    }
                }

                Spacer(Modifier.height(18.dp))
                if (history.isEmpty()) {
                    EmptyDay()
                }
                history.forEachIndexed { index, a ->
                    if (index > 0) Spacer(Modifier.height(12.dp))
                    DoctorAppointmentCard(
                        item = a,
                        onComplete = { onComplete(a) },
                        onPrescription = { onAppointmentClick(a) }
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
