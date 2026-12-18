package com.mediqueue.app.ui.screens.patient

import com.mediqueue.app.ui.components.MediRefresh

import com.mediqueue.app.ui.components.IconKind
import com.mediqueue.app.ui.components.MediIcon
import com.mediqueue.app.ui.components.DoctorAvatar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.BadgeGreenBg
import com.mediqueue.app.ui.components.BadgeGreenText
import com.mediqueue.app.ui.components.MediInput
import com.mediqueue.app.ui.components.PatientBottomBar
import com.mediqueue.app.ui.components.PatientTab
import com.mediqueue.app.ui.components.initialsOf
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.theme.MediColors

private val AvatarBg: Color get() = MediColors.TealTint

data class DoctorItem(
    val id: Long,
    val name: String,
    val experienceYears: Int,
    val specialty: String,
    val fee: Int,
    val nextSlot: String?,        // jemon "Today · 10:30 AM", slot na thakle null
    val availableToday: Boolean,
    val rating: Double = 0.0,
    val ratingCount: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsListScreen(
    doctors: List<DoctorItem>,
    departments: List<Pair<Long, String>>,
    selectedDepartmentId: Long,
    onDepartmentSelected: (Long) -> Unit,
    onDoctorClick: (DoctorItem) -> Unit,
    onTabSelected: (PatientTab) -> Unit,
    searchHint: String = stringResource(R.string.search_doctors),
    selectedTab: PatientTab? = PatientTab.Doctors,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }

    val filtered = remember(query, doctors) {
        val q = query.trim()
        if (q.isEmpty()) doctors
        else doctors.filter {
            it.name.contains(q, ignoreCase = true) || it.specialty.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MediColors.Bg)
    ) {
        MediRefresh(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            topInset = true,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header") {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.tab_doctors),
                color = MediColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(14.dp))

            // Search bar
            val searchShape = RoundedCornerShape(26.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(searchShape)
                    .background(MediColors.Field)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediIcon(IconKind.Search, tint = MediColors.Muted, iconSize = 18.dp)
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    MediInput(
                        value = query,
                        onValueChange = { query = it },
                        hint = searchHint,
                        imeAction = ImeAction.Search
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeptChip(stringResource(R.string.filter_all), selectedDepartmentId == 0L) { onDepartmentSelected(0L) }
                departments.forEach { (id, name) ->
                    DeptChip(name, selectedDepartmentId == id) { onDepartmentSelected(id) }
                }
            }
        }

                    Spacer(Modifier.height(4.dp))
                }
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.no_doctors),
                            color = MediColors.Muted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)
                        )
                    }
                }
                items(filtered, key = { it.id }) { doctor ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        DoctorCard(doctor) { onDoctorClick(doctor) }
                    }
                }
            }
        }

        PatientBottomBar(selected = selectedTab, onSelect = onTabSelected)
    }
}

@Composable
private fun DeptChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) MediColors.Teal else MediColors.Field)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) MediColors.OnTeal else MediColors.Text,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun DoctorCard(doctor: DoctorItem, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = shape,
                ambientColor = Color(0x330A8A83),
                spotColor = Color(0x330A8A83)
            )
            .clip(shape)
            .background(MediColors.Card)
            .border(1.dp, MediColors.CardBorder, shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        // Photo + name, specialty, experience and fee chips
        Row(verticalAlignment = Alignment.CenterVertically) {
            DoctorAvatar(name = doctor.name, avatarSize = 84.dp, corner = 24.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doctor.name,
                    color = MediColors.Text,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = doctor.specialty,
                    color = MediColors.Muted,
                    fontSize = 12.5.sp
                )
                if (doctor.ratingCount > 0) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "★ " + "%.1f".format(doctor.rating) + " (" + doctor.ratingCount + ")",
                        color = MediColors.AmberText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MediColors.Pill)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.years_short, localizedNumber(doctor.experienceYears)),
                            color = MediColors.Teal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MediColors.Field)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.fee_compact, localizedNumber(doctor.fee)),
                            color = MediColors.Text,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Divider
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MediColors.Field)
        )
        Spacer(Modifier.height(12.dp))

        // Next slot + View
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val chipBg = if (doctor.availableToday) BadgeGreenBg else MediColors.Pill
            val chipFg = if (doctor.availableToday) BadgeGreenText else MediColors.Teal
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(50))
                    .background(chipBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediIcon(IconKind.Calendar, tint = chipFg, iconSize = 14.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = doctor.nextSlot ?: stringResource(R.string.no_slots),
                    color = chipFg,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MediColors.Teal)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.view_action) + " ›",
                    color = MediColors.OnTeal,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DoctorsListPreview() {
    DoctorsListScreen(
        departments = listOf(1L to "Cardiology", 2L to "Neurology"),
        selectedDepartmentId = 0L,
        onDepartmentSelected = {},
        doctors = listOf(
            DoctorItem(1, "Dr. Ayesha Rahman", 12, "Cardiologist", 1000, "Today · 10:30 AM", true),
            DoctorItem(2, "Dr. Samiul Haque", 8, "Cardiologist", 800, "Tomorrow · 9:00 AM", false),
            DoctorItem(3, "Dr. Tasnim Noor", 6, "Cardiologist", 700, "Wed · 11:00 AM", false)
        ),
        onDoctorClick = {},
        onTabSelected = {}
    )
}