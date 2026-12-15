package com.mediqueue.app.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import com.mediqueue.app.ui.components.MediFieldCard
import com.mediqueue.app.ui.components.MediInput
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.DepartmentIcon
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.components.softCardShadow
import com.mediqueue.app.ui.theme.MediColors

/** Department details, with the Delete option at the bottom (same idea as the doctor edit screen). */
@Composable
fun AdminDepartmentDetailScreen(
    department: AdminDepartment,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onSave: (name: String, icon: String) -> Unit = { _, _ -> }
) {
    var name by rememberSaveable(department.id) { mutableStateOf(department.name) }
    var icon by rememberSaveable(department.id) { mutableStateOf(department.icon.ifBlank { "general" }) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MediColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "‹ " + stringResource(R.string.back),
            color = MediColors.Text.copy(alpha = 0.85f),
            fontSize = 13.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBack)
                .padding(vertical = 6.dp, horizontal = 2.dp)
        )

        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DepartmentIcon(icon = department.icon, boxSize = 96.dp, corner = 30.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = department.name,
                color = MediColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.doctors_count, localizedNumber(department.doctorCount)),
                color = MediColors.Muted,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(24.dp))
        MediFieldCard(
            label = stringResource(R.string.edit_department),
            error = submitted && name.isBlank(),
            errorText = stringResource(R.string.err_required)
        ) {
            MediInput(
                value = name,
                onValueChange = { name = it.take(60) },
                hint = stringResource(R.string.admin_dept_name_hint),
                imeAction = ImeAction.Done
            )
            Text(stringResource(R.string.admin_icon), color = MediColors.Muted, fontSize = 11.sp)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                iconOptions.forEach { option ->
                    val selected = option == icon
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                2.dp,
                                if (selected) MediColors.Teal else Color.Transparent,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(2.dp)
                            .clickable { icon = option }
                    ) {
                        DepartmentIcon(icon = option, boxSize = 44.dp, corner = 12.dp)
                    }
                }
            }
            Button(
                onClick = {
                    submitted = true
                    if (name.isNotBlank()) onSave(name.trim(), icon)
                },
                enabled = !isSubmitting,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MediColors.Teal,
                    contentColor = MediColors.OnTeal
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(stringResource(R.string.save_changes), fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        val shape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .softCardShadow(shape)
                .clip(shape)
                .background(MediColors.Card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.delete_department_title),
                color = MediColors.Text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(
                    if (department.doctorCount > 0) R.string.delete_department_blocked
                    else R.string.delete_department_hint
                ),
                color = MediColors.Muted,
                fontSize = 12.5.sp,
                lineHeight = 19.sp
            )
        }

        Spacer(Modifier.height(24.dp))
        OutlinedButton(
            onClick = { confirmDelete = true },
            enabled = !isSubmitting,
            shape = CircleShape,
            border = BorderStroke(1.5.dp, MediColors.Danger),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MediColors.Danger),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = stringResource(R.string.delete_department),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_department_title)) },
            text = { Text(stringResource(R.string.delete_department_msg, department.name)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) {
                    Text(stringResource(R.string.delete_department), color = MediColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel_action))
                }
            },
            containerColor = MediColors.Card
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AdminDepartmentDetailPreview() {
    AdminDepartmentDetailScreen(
        department = AdminDepartment(1, "Cardiology", "heart", 4),
        isSubmitting = false,
        onBack = {},
        onDelete = {}
    )
}
