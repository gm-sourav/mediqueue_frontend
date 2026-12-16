package com.mediqueue.app.ui.screens.auth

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediqueue.app.R
import com.mediqueue.app.ThemeHelper
import com.mediqueue.app.ui.components.softCardShadow
import com.mediqueue.app.ui.theme.MediColors

/** Choose Light / Dark / System. The choice is applied instantly and remembered. */
@Composable
fun ThemeScreen() {
    val context = LocalContext.current
    val current = ThemeHelper.mode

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
            text = stringResource(R.string.theme_title),
            color = MediColors.Text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.theme_subtitle),
            color = MediColors.Muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(18.dp))

        ThemeOptionCard(
            title = stringResource(R.string.theme_system),
            description = stringResource(R.string.theme_system_desc),
            selected = current == "system",
            onClick = { ThemeHelper.set(context, "system") }
        )
        Spacer(Modifier.height(10.dp))
        ThemeOptionCard(
            title = stringResource(R.string.theme_light),
            description = stringResource(R.string.theme_light_desc),
            selected = current == "light",
            onClick = { ThemeHelper.set(context, "light") }
        )
        Spacer(Modifier.height(10.dp))
        ThemeOptionCard(
            title = stringResource(R.string.theme_dark),
            description = stringResource(R.string.theme_dark_desc),
            selected = current == "dark",
            onClick = { ThemeHelper.set(context, "dark") }
        )
    }
}

@Composable
private fun ThemeOptionCard(title: String, description: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softCardShadow(shape)
            .clip(shape)
            .background(MediColors.Card)
            .border(1.dp, if (selected) MediColors.Teal else MediColors.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = MediColors.Text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(text = description, color = MediColors.Muted, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(1.5.dp, if (selected) MediColors.Teal else MediColors.Muted, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(modifier = Modifier.size(10.dp).background(MediColors.Teal, CircleShape))
            }
        }
    }
}
