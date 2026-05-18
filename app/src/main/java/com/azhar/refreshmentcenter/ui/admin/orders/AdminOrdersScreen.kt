package com.azhar.refreshmentcenter.ui.admin.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
fun AdminOrdersScreen(
    onOpen: (String) -> Unit,
    vm: AdminOrdersViewModel = hiltViewModel()
) {
    val orders by vm.orders.collectAsState()
    val filter by vm.filter.collectAsState()
    val q by vm.search.collectAsState()
    val filters = Constants.ORDER_STATUSES

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("Orders", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = q, onValueChange = vm::setSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by ID, name, phone", color = Color.White.copy(alpha = 0.6f)) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = OrangePrimary) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OrangePrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = NavyCard,
                unfocusedContainerColor = NavyCard,
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                cursorColor = OrangePrimary
            ))
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { f ->
                FilterChip(selected = f == filter, onClick = { vm.setFilter(f) }, label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = NavyCard, labelColor = Color.White,
                        selectedContainerColor = OrangePrimary, selectedLabelColor = Color.White
                    ))
            }
        }
        Spacer(Modifier.height(10.dp))
        if (orders.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("No orders found", color = Color.White.copy(alpha = 0.7f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(orders, key = { it.id }) { o -> AdminOrderCard(o) { onOpen(o.id) } }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(o: OrderModel, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Text("#${o.id.takeLast(6).uppercase()}", color = TextDark, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                StatusChip(o.orderStatus)
            }
            Text(o.customerName, color = TextDark)
            Text(o.customerPhone, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Row {
                Text("${o.paymentMethod} • Rs. ${o.totalAmount.toInt()}", color = OrangeAccent, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(DateUtils.short(o.createdAt), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
