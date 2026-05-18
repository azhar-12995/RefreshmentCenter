package com.azhar.refreshmentcenter.ui.customer.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.ui.components.StatusChip
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.DateUtils

@Composable
fun MyOrdersScreen(
    onOpenOrder: (String) -> Unit,
    vm: MyOrdersViewModel = hiltViewModel()
) {
    val orders by vm.orders.collectAsState()
    val filter by vm.filter.collectAsState()
    val filters = Constants.ORDER_STATUSES

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("My Orders", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { f ->
                FilterChip(
                    selected = f == filter,
                    onClick = { vm.setFilter(f) },
                    label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = NavyCard,
                        labelColor = Color.White,
                        selectedContainerColor = OrangePrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (orders.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("No orders yet", color = Color.White.copy(alpha = 0.7f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(orders, key = { it.id }) { o ->
                    OrderCard(o) { onOpenOrder(o.id) }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(o: OrderModel, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("#${o.id.takeLast(6).uppercase()}", color = TextDark, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                StatusChip(o.orderStatus)
            }
            Text(DateUtils.format(o.createdAt), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text("${o.items.size} items • Rs. ${o.totalAmount.toInt()}", color = TextDark)
            Text("Payment: ${o.paymentMethod} (${o.paymentStatus})", color = TextMuted,
                style = MaterialTheme.typography.bodyMedium)
            o.adminResponse?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(6.dp))
                Text("Admin: $it", color = OrangeAccent, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Text("View details", color = OrangePrimary, style = MaterialTheme.typography.labelLarge)
                Icon(Icons.Default.ChevronRight, null, tint = OrangePrimary)
            }
        }
    }
}
