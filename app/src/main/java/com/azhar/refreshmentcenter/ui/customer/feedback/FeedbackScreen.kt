package com.azhar.refreshmentcenter.ui.customer.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.AppTextField
import com.azhar.refreshmentcenter.ui.theme.NavyDeep
import com.azhar.refreshmentcenter.ui.theme.OrangePrimary
import com.azhar.refreshmentcenter.utils.ResultState

@Composable
fun FeedbackScreen(
    orderId: String,
    onDone: () -> Unit,
    vm: FeedbackViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    var rating by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }

    LaunchedEffect(state) { if (state is ResultState.Success<*>) onDone() }

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("Rate your order", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Row {
            (1..5).forEach { i ->
                val filled = i <= rating
                Icon(
                    imageVector = if (filled) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = null,
                    tint = OrangePrimary,
                    modifier = Modifier.size(40.dp).clickable { rating = i }
                )
                Spacer(Modifier.width(6.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        AppTextField(comment, { comment = it }, "Comments", minLines = 4, singleLine = false)
        Spacer(Modifier.height(16.dp))
        AppPrimaryButton("Submit Feedback", loading = state is ResultState.Loading,
            onClick = { vm.submit(orderId, rating, comment) })
        (state as? ResultState.Error)?.let { Text(it.message, color = MaterialTheme.colorScheme.error) }
    }
}

