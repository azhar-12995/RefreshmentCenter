package com.azhar.refreshmentcenter.ui.customer.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.CartItemModel
import com.azhar.refreshmentcenter.ui.components.AppOutlinedButton
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.components.StatusChip
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.DateUtils

@Composable
fun CustomerOrderDetailScreen(
    onBack: () -> Unit,
    onLeaveFeedback: (String) -> Unit,
    vm: CustomerOrderDetailViewModel = hiltViewModel()
) {
    val order by vm.order.collectAsState()
    val o = order
    if (o == null) {
        Box(Modifier.fillMaxSize().background(NavyDeep), Alignment.Center) {
            CircularProgressIndicator(color = OrangePrimary)
        }
        return
    }

    Column(Modifier.fillMaxSize().background(NavyDeep).verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().background(NavyPrimary).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Order #${o.id.takeLast(6).uppercase()}", color = Color.White,
                    style = MaterialTheme.typography.titleLarge)
                Text(DateUtils.format(o.createdAt), color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium)
            }
            StatusChip(o.orderStatus)
        }

        Column(Modifier.padding(16.dp)) {
            // Admin response (if any)
            o.adminResponse?.takeIf { it.isNotBlank() }?.let { resp ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = OrangeSoft.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Message from Al Madina", color = OrangeAccent,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium)
                        Text(resp, color = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Items with pictures
            SectionCard("Items (${o.items.size})") {
                o.items.forEach { item -> ItemRow(item) }
            }
            Spacer(Modifier.height(12.dp))

            // Bill summary
            SectionCard("Bill summary") {
                MoneyRow("Subtotal", o.subtotal)
                MoneyRow("Delivery", o.deliveryCharges)
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = 6.dp))
                MoneyRow("Total", o.totalAmount, highlight = true)
            }
            Spacer(Modifier.height(12.dp))

            // Delivery
            SectionCard("Delivery") {
                InfoRow("Name", o.customerName)
                InfoRow("Phone", o.customerPhone)
                InfoRow("Address", o.deliveryAddress, multiline = true)
            }
            Spacer(Modifier.height(12.dp))

            // Payment
            SectionCard("Payment") {
                InfoRow("Method", o.paymentMethod)
                InfoRow("Status", o.paymentStatus)
                if (!o.paymentScreenshotBase64.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Base64Image(
                        o.paymentScreenshotBase64,
                        Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp))
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            // Action: feedback
            when (o.orderStatus) {
                Constants.STATUS_APPROVED ->
                    AppPrimaryButton("Leave Feedback", onClick = { onLeaveFeedback(o.id) })
                Constants.STATUS_PENDING ->
                    AppOutlinedButton("Waiting for admin approval…", onClick = {})
                Constants.STATUS_CANCELLED ->
                    AppOutlinedButton("Order cancelled", onClick = {})
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ItemRow(item: CartItemModel) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Base64Image(
            item.imageBase64,
            Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("Qty ${item.quantity} • Rs. ${item.price.toInt()} each",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium)
        }
        Text("Rs. ${item.total.toInt()}", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = OrangePrimary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, multiline: Boolean = false) {
    Column(Modifier.padding(vertical = 2.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodyMedium)
        Text(value.ifBlank { "-" }, color = Color.White, maxLines = if (multiline) 5 else 1)
    }
}

@Composable
private fun MoneyRow(label: String, amount: Double, highlight: Boolean = false) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text(label, color = if (highlight) OrangePrimary else Color.White,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
        Spacer(Modifier.weight(1f))
        Text("Rs. ${amount.toInt()}", color = if (highlight) OrangePrimary else Color.White,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
    }
}

