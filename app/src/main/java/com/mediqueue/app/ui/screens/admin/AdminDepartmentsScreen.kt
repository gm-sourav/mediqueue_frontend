package com.mediqueue.app.ui.screens.admin

import com.mediqueue.app.ui.components.DepartmentIcon
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ui.components.AdminBottomBar
import com.mediqueue.app.ui.components.AdminTab
import com.mediqueue.app.ui.components.MediFieldCard
import com.mediqueue.app.ui.components.MediInput
import com.mediqueue.app.ui.components.localizedNumber
import com.mediqueue.app.ui.screens.patient.departmentGlyph
import com.mediqueue.app.ui.components.softCardShadow
import com.mediqueue.app.ui.theme.MediColors

data class AdminDepartment(
    val id: Long,
    val name: String,
    val icon: String,        // "heart", "brain", ...
    val doctorCount: Int
)

private val iconOptions = listOf("general", "heart", "brain", "tooth", "eye", "child", "bone")

@Composable
fun AdminDepartmentsScreen(
    departments: List<AdminDepartment>,
    isSubmitting: Boolean,
    clearSignal: Int,
    onAdd: (name: String, icon: String) -> Unit,
    onTabSelected: (AdminTab) -> Unit,
    onDelete: (AdminDepartment) -> Unit = {}
) {
    var pendingDelete by remember { mutableStateOf<AdminDepartment?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var icon by rememberSaveable { mutableStateOf("general") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    // Add hoye gele name field khali
    LaunchedEffect(clearSignal) {
        if (clearSignal > 0) {
            name = ""
            submitted = false
        }
    }

    Scaffold(
        containerColor = MediColors.Bg,
        bottomBar = { AdminBottomBar(selected = AdminTab.Departments, onSelect = onTabSelected) }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                stringResource(R.string.admin_departments_title),
                color = MediColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))
            MediFieldCard(
                label = stringResource(R.string.add_department),
                error = submitted && name.isBlank(),
                errorText = stringResource(R.string.err_required)
            ) {
                MediInput(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    hint = stringResource(R.string.admin_dept_name_hint),
                    imeAction = ImeAction.Done
                )
                Text(
                    stringResource(R.string.admin_icon),
                    color = MediColors.Muted,
                    fontSize = 11.sp
                )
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
                                    if (selected) MediColors.Teal else androidx.compose.ui.graphics.Color.Transparent,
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
                        if (name.isNotBlank()) onAdd(name.trim(), icon)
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
                    Text(stringResource(R.string.admin_add_button), fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(20.dp))
            if (departments.isEmpty()) {
                Text(
                    stringResource(R.string.admin_no_departments),
                    color = MediColors.Muted,
                    fontSize = 13.sp
                )
            }
            departments.forEach { d ->
                DepartmentRow(d, onDeleteClick = { pendingDelete = d })
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    pendingDelete?.let { d ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_department_title)) },
            text = { Text(stringResource(R.string.delete_department_msg, d.name)) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    pendingDelete = null
                    onDelete(d)
                }) {
                    Text(stringResource(R.string.delete_department), color = MediColors.Danger)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel_action))
                }
            },
            containerColor = MediColors.Card
        )
    }
}

@Composable
private fun DepartmentRow(d: AdminDepartment, onDeleteClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softCardShadow(shape)
            .clip(shape)
            .background(MediColors.Card)
            .border(1.dp, MediColors.Border, shape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DepartmentIcon(icon = d.icon, boxSize = 46.dp, corner = 14.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                d.name,
                color = MediColors.Text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                stringResource(R.string.doctors_count, localizedNumber(d.doctorCount)),
                color = MediColors.Muted,
                fontSize = 12.sp
            )
        }
        Text(
            text = stringResource(R.string.delete_department),
            color = MediColors.Danger,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onDeleteClick)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AdminDepartmentsPreview() {
    AdminDepartmentsScreen(
        departments = listOf(
            AdminDepartment(1, "Cardiology", "heart", 1),
            AdminDepartment(2, "Neurology", "brain", 1),
            AdminDepartment(3, "Dental", "tooth", 1)
        ),
        isSubmitting = false,
        clearSignal = 0,
        onAdd = { _, _ -> },
        onTabSelected = {}
    )
}