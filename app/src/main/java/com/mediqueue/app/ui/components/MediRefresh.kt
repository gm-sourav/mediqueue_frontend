package com.mediqueue.app.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mediqueue.app.ui.theme.MediColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * One standard pull-to-refresh for every main screen.
 * The indicator always drops in from the TOP edge of this box, in the app's teal.
 *
 * Put it around the WHOLE scrollable page (so the pull starts at the very top).
 * topInset = true  -> use when the box itself starts under the status bar (full-screen pages, no Scaffold padding)
 * topInset = false -> use inside Scaffold { pad -> } where `pad` already skips the status bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    topInset: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val state = rememberPullToRefreshState()
    val inset = if (topInset) WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    else 0.dp
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = inset),
                containerColor = MediColors.Card,
                color = MediColors.Teal
            )
        },
        content = content
    )
}

/** Same look, but it runs its own short spinner (for screens whose refresh has no "loading" flag). */
@Composable
fun MediRefreshSimple(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    topInset: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    var refreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    MediRefresh(
        isRefreshing = refreshing,
        onRefresh = {
            refreshing = true
            onRefresh()
            scope.launch {
                delay(900)
                refreshing = false
            }
        },
        modifier = modifier,
        topInset = topInset,
        content = content
    )
}
