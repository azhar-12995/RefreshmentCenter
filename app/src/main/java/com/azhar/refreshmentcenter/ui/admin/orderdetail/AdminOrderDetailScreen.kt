package com.azhar.refreshmentcenter.ui.admin.orderdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.components.StatusChip
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.DateUtils

@Composable
fun AdminOrderDetailScreen(
    onBack: () -> Unit,
    vm: AdminOrderDetailViewModel = hiltViewModel()
) {
    val order by vm.order.collectAsState()
    val o = order
    if (o == null) {
        Box(Modifier.fillMaxSize().background(NavyDeep), Alignment.Center) {
            CircularProgressIndicator(color = OrangePrimary)
        }
        return
    }
    var showCancel by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    val canAct = o.orderStatus == Constants.STATUS_PENDING

    Column(Modifier.fillMaxSize().background(NavyDeep).verticalScroll(rememberScrollState())) {
        // Header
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

            SectionCard("Customer") {
                InfoRow("Name", o.customerName)
                InfoRow("Phone", o.customerPhone)
                InfoRow("Address", o.deliveryAddress, multiline = true)
            }
            Spacer(Modifier.height(12.dp))

            SectionCard("Items") {
                o.items.forEach { item ->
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
                        Text("Rs. ${item.total.toInt()}", color = Color.White)
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 6.dp))
                MoneyRow("Subtotal", o.subtotal)
                MoneyRow("Delivery", o.deliveryCharges)
                MoneyRow("Total", o.totalAmount, highlight = true)
            }
            Spacer(Modifier.height(12.dp))

            SectionCard("Payment") {
                InfoRow("Method", o.paymentMethod)
                InfoRow("Status", o.paymentStatus)
                if (!o.paymentScreenshotBase64.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Screenshot", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Base64Image(
                        o.paymentScreenshotBase64,
                        Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(10.dp))
                    )
                    if (o.paymentStatus != Constants.PAY_STATUS_PAID) {
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { vm.markPaid() }) {
                            Text("Mark Payment Verified", color = OrangePrimary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            if (canAct) {
                Text("Decide on this order", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                AppPrimaryButton("Confirm Order", onClick = { vm.approve() })
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showCancel = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Cancel Order", color = ErrorRed) }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Decision recorded", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
                        Text("Status: ${o.orderStatus}", color = Color.White)
                        o.adminResponse?.takeIf { it.isNotBlank() }?.let {
                            Text(it, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showCancel) {
        AlertDialog(
            onDismissRequest = { showCancel = false },
            confirmButton = {
                TextButton(onClick = { vm.cancel(reason); showCancel = false }) {
                    Text("Cancel Order", color = ErrorRed)
                }
            },
            dismissButton = { TextButton(onClick = { showCancel = false }) { Text("Keep") } },
            title = { Text("Cancel this order?") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (sent to customer)") }
                )
            }
        )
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
