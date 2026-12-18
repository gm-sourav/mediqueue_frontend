package com.mediqueue.app.ui.screens.patient

import com.mediqueue.app.ui.components.MediRefresh
import androidx.compose.foundation.layout.fillMaxSize

import com.mediqueue.app.ui.components.IconKind
import androidx.compose.foundation.layout.width
import com.mediqueue.app.ui.components.DoctorAvatar
import com.mediqueue.app.ui.components.MediIcon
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.PatientBottomBar
import com.mediqueue.app.ui.components.PatientTab
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.components.softCardShadow
import com.mediqueue.app.ui.theme.MediColors

private val RxIconBg: Color get() = MediColors.TealTint
private val RxNewBg: Color get() = MediColors.GreenBg
private val RxNewText: Color get() = MediColors.GreenText

data class MedicineItem(
    val name: String,     // "Medicine A"
    val dose: String,     // "1 tablet"
    val timing: String    // "After food"
)

data class PrescriptionItem(
    val id: Long,
    val dateText: String,     // "Nov 02"
    val department: String,   // "Cardiology"
    val doctorName: String,
    val summary: String,
    val isNew: Boolean,
    val medicines: List<MedicineItem>,
    val note: String?
)

@Composable
fun PrescriptionsScreen(
    prescriptions: List<PrescriptionItem>,
    onPrescriptionClick: (PrescriptionItem) -> Unit,
    onTabSelected: (PatientTab) -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val resources = LocalContext.current.resources

    Scaffold(
        containerColor = MediColors.Bg,
        bottomBar = { PatientBottomBar(selected = PatientTab.Home, onSelect = onTabSelected) }
    ) { pad ->
        MediRefresh(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = Modifier.padding(pad).fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.prescriptions_title),
                    color = MediColors.Text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RxIconBg),
                    contentAlignment = Alignment.Center
                ) {
                    MediIcon(IconKind.Pill, tint = MediColors.Teal, iconSize = 21.dp)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.prescriptions_subtitle),
                color = MediColors.Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))
            if (prescriptions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MediColors.TealTint),
                        contentAlignment = Alignment.Center
                    ) {
                        MediIcon(IconKind.Heart, tint = MediColors.Teal, iconSize = 34.dp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        stringResource(R.string.no_prescriptions),
                        color = MediColors.Text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.no_prescriptions_hint),
                        color = MediColors.Muted,
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            prescriptions.forEach { p ->
                val medText = resources.getQuantityString(
                    R.plurals.medicines_count, p.medicines.size, localizedNumber(p.medicines.size)
                )
                val countText = if (p.note != null) {
                    medText + " · " + resources.getQuantityString(R.plurals.notes_count, 1, localizedNumber(1))
                } else medText

                val shape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .softCardShadow(shape)
                        .clip(shape)
                        .background(MediColors.Card)
                        .border(1.dp, MediColors.CardBorder, shape)
                        .clickable { onPrescriptionClick(p) }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DoctorAvatar(name = p.doctorName, avatarSize = 52.dp, corner = 18.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                p.doctorName,
                                color = MediColors.Text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = (p.dateText + " · " + p.department).uppercase(locale),
                                color = MediColors.Muted,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                        if (p.isNew) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(RxNewBg)
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    stringResource(R.string.new_badge),
                                    color = RxNewText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        p.summary,
                        color = MediColors.Text,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MediColors.Field)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(RxIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            MediIcon(IconKind.Pill, tint = MediColors.Teal, iconSize = 16.dp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            countText,
                            color = MediColors.Muted,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MediColors.Teal)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.open_action) + " ›",
                                color = MediColors.OnTeal,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            Spacer(Modifier.height(8.dp))
        }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PrescriptionsPreview() {
    PrescriptionsScreen(
        prescriptions = listOf(
            PrescriptionItem(
                1, "Nov 02", "Cardiology", "Dr. Ayesha Rahman", "Follow-up and medication plan", true,
                listOf(MedicineItem("Medicine A", "1 tablet", "After food"), MedicineItem("Medicine B", "1 tablet", "Night")),
                "Take as directed by your doctor. Contact the clinic if you have questions."
            ),
            PrescriptionItem(
                2, "Oct 11", "General Medicine", "Dr. Farhan Kabir", "Prescription and visit notes", false,
                listOf(MedicineItem("Medicine C", "1 capsule", "Before food")), null
            )
        ),
        onPrescriptionClick = {},
        onTabSelected = {}
    )
}