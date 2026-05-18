package com.azhar.refreshmentcenter.ui.customer.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun MyFeedbackScreen(
    onBack: () -> Unit,
    vm: MyFeedbackViewModel = hiltViewModel()
) {
    val list by vm.list.collectAsState()
    Column(Modifier.fillMaxSize().background(NavyDeep)) {
        Row(
            Modifier.fillMaxWidth().background(NavyPrimary).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text("My Feedback", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("You haven't sent any feedback yet.\nLeave a review from your delivered orders.",
                    color = Color.White.copy(alpha = 0.7f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(list, key = { it.id }) { f -> FeedbackCard(f) }
            }
        }
    }
}

@Composable
private fun FeedbackCard(f: FeedbackModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Order #${f.orderId.takeLast(6).uppercase()}",
                    color = TextDark, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                repeat(f.rating) {
                    Icon(Icons.Default.Star, null, tint = OrangePrimary, modifier = Modifier.size(16.dp))
                }
            }
            Text(DateUtils.short(f.createdAt), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            if (f.comment.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(f.comment, color = TextDark)
            }
            val response = f.adminResponse
            if (!response.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = OrangeSoft.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text("Reply from Al Madina", color = OrangeAccent, fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium)
                        Text(response, color = TextDark)
                        if (f.respondedAt > 0L) {
                            Text(DateUtils.short(f.respondedAt), color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(6.dp))
                Text("Awaiting reply…", color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

