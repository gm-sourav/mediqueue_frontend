package com.mediqueue.app.ui.screens.patient

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.theme.MediColors

/** One patient review shown on the doctor detail screen. */
data class ReviewItem(
    val rating: Int,
    val comment: String,
    val name: String,
    val date: String
)

/** "★★★★☆" style star text (read-only). */
@Composable
fun StarsText(rating: Int, fontSize: Int = 14) {
    Text(
        text = "★".repeat(rating.coerceIn(0, 5)) + "☆".repeat(5 - rating.coerceIn(0, 5)),
        color = MediColors.AmberText,
        fontSize = fontSize.sp
    )
}

@Composable
fun RateDialog(
    doctorName: String,
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var stars by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MediColors.Card,
        title = {
            Text(
                stringResource(R.string.rate_your_visit),
                color = MediColors.Text,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(doctorName, color = MediColors.Muted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 1..5) {
                        Text(
                            text = if (i <= stars) "★" else "☆",
                            color = MediColors.AmberText,
                            fontSize = 34.sp,
                            modifier = Modifier.clickable { stars = i }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { if (it.length <= 200) comment = it },
                    placeholder = { Text(stringResource(R.string.review_hint), fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            TextButton(enabled = stars > 0, onClick = { onSubmit(stars, comment) }) {
                Text(stringResource(R.string.review_submit))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.review_cancel)) }
        }
    )
}

/** Doctor detail: rating summary + recent reviews. */
@Composable
fun ReviewsBlock(doctor: DoctorDetail) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(R.string.patient_reviews),
                color = MediColors.Text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (doctor.ratingCount > 0) {
                Text(
                    "★ " + "%.1f".format(doctor.rating) + " (" + doctor.ratingCount + ")",
                    color = MediColors.AmberText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (doctor.reviews.isEmpty()) {
            Text(
                stringResource(if (doctor.reviewsLoading) R.string.reviews_loading else R.string.no_reviews_yet),
                color = MediColors.Muted,
                fontSize = 13.sp
            )
        } else {
            doctor.reviews.take(5).forEachIndexed { idx, r ->
                if (idx > 0) Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            r.name.ifBlank { "Patient" },
                            color = MediColors.Text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        StarsText(r.rating, 13)
                    }
                    Text(r.date, color = MediColors.Muted, fontSize = 11.sp)
                }
                if (r.comment.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        r.comment,
                        color = MediColors.Text.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}
