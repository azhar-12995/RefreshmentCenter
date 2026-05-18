package com.azhar.refreshmentcenter.ui.admin.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.FeedbackModel
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.DateUtils

@Composable
fun AdminFeedbackScreen(vm: AdminFeedbackViewModel = hiltViewModel()) {
    val list by vm.feedback.collectAsState()
    var respondTo by remember { mutableStateOf<FeedbackModel?>(null) }

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("Customer Feedback (${list.size})", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("No feedback received yet.", color = Color.White.copy(alpha = 0.7f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.id }) { f ->
                    FeedbackRow(f, onReply = { respondTo = f })
                }
            }
        }
    }

    val target = respondTo
    if (target != null) {
        var draft by remember(target.id) { mutableStateOf(target.adminResponse.orEmpty()) }
        AlertDialog(
            onDismissRequest = { respondTo = null },
            confirmButton = {
                TextButton(onClick = {
                    vm.respond(target.id, draft); respondTo = null
                }) { Text("Send", color = OrangePrimary) }
            },
            dismissButton = { TextButton(onClick = { respondTo = null }) { Text("Cancel") } },
            title = { Text("Reply to ${target.userName.ifBlank { "customer" }}") },
            text = {
                Column {
                    Text("Order #${target.orderId.takeLast(6).uppercase()} • ${target.rating}★",
                        color = TextMuted)
                    if (target.comment.isNotBlank()) Text("\"${target.comment}\"", color = TextMuted)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        label = { Text("Your reply") },
                        minLines = 2
                    )
                }
            }
        )
    }
}

@Composable
private fun FeedbackRow(f: FeedbackModel, onReply: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(f.userName.ifBlank { "Customer" }, color = TextDark, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f))
                repeat(f.rating) {
                    Icon(Icons.Default.Star, null, tint = OrangePrimary, modifier = Modifier.size(16.dp))
                }
            }
            Text("Order #${f.orderId.takeLast(6).uppercase()} • ${DateUtils.short(f.createdAt)}",
                color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            if (f.comment.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(f.comment, color = TextDark)
            }
            val response = f.adminResponse
            if (!response.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = OrangeSoft.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text("Your reply", color = OrangeAccent, fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium)
                        Text(response, color = TextDark)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onReply) {
                    Icon(Icons.Default.Reply, null, tint = OrangePrimary)
                    Spacer(Modifier.width(6.dp))
                    Text(if (response.isNullOrBlank()) "Reply" else "Edit reply", color = OrangePrimary)
                }
            }
        }
    }
}
