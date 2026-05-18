package com.azhar.refreshmentcenter.ui.admin.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.ui.components.StatusChip
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.DateUtils

@Composable
fun AdminDashboardScreen(
    onOpenOrders: () -> Unit,
    onAddItem: () -> Unit,
    onManageMenu: () -> Unit,
    onViewCustomers: () -> Unit,
    onOpenOrder: (String) -> Unit,
    vm: AdminDashboardViewModel = hiltViewModel()
) {
    val k by vm.kpi.collectAsState()
    // Scrollable so the whole dashboard is reachable on any screen size — and
    // so the tab always renders even on shorter devices.
    Column(
        Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Dashboard", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                Text("Al Madina Admin", color = OrangePrimary)
            }
            BadgedBox(badge = { if (k.pendingOrders > 0) Badge { Text(k.pendingOrders.toString()) } }) {
                Icon(Icons.Default.Notifications, null, tint = Color.White)
            }
        }
        Spacer(Modifier.height(16.dp))

        Kpi("Pending Orders", k.pendingOrders.toString(),
            subtitle = "Tap to review", highlight = true,
            onClick = onOpenOrders)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Kpi("Approved", k.approvedOrders.toString(), Modifier.weight(1f))
            Kpi("Cancelled", k.cancelledOrders.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Kpi("Total Orders", k.totalOrders.toString(), Modifier.weight(1f))
            Kpi("Today Sales", "Rs.${k.todaySales.toInt()}", Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Text("Quick actions", color = Color.White, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction("View Orders", Icons.Default.Receipt, onOpenOrders, Modifier.weight(1f))
            QuickAction("Add Item", Icons.Default.Add, onAddItem, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickAction("Manage Menu", Icons.Default.RestaurantMenu, onManageMenu, Modifier.weight(1f))
            QuickAction("Customers", Icons.Default.People, onViewCustomers, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("Latest orders", color = Color.White, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        if (k.latest.isEmpty()) {
            Text("No recent orders.", color = Color.White.copy(alpha = 0.7f))
        } else {
            // Plain Column (not LazyColumn) because we're inside a verticalScroll.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                k.latest.forEach { o -> MiniOrderCard(o) { onOpenOrder(o.id) } }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Kpi(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val bg = if (highlight) OrangePrimary else NavyCard
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        colors = CardDefaults.cardColors(containerColor = bg),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Color.White.copy(alpha = 0.85f))
            Text(value, color = Color.White, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium)
            subtitle?.let { Text(it, color = Color.White.copy(alpha = 0.85f)) }
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = OrangePrimary)
            Spacer(Modifier.height(6.dp))
            Text(label, color = Color.White)
        }
    }
}

@Composable
private fun MiniOrderCard(o: OrderModel, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("#${o.id.takeLast(6).uppercase()}", color = TextDark, fontWeight = FontWeight.SemiBold)
                Text(o.customerName, color = TextMuted)
                Text(DateUtils.short(o.createdAt), color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Rs. ${o.totalAmount.toInt()}", color = OrangeAccent, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                StatusChip(o.orderStatus)
            }
        }
    }
}
