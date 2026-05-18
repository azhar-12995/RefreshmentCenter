package com.azhar.refreshmentcenter.ui.admin.customers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.DateUtils

@Composable
fun AdminCustomersScreen(vm: AdminCustomersViewModel = hiltViewModel()) {
    val list by vm.data.collectAsState()
    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("Customers (${list.size})", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("No customers yet", color = Color.White.copy(alpha = 0.7f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(list, key = { it.user.uid }) { c ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(c.user.name.ifBlank { "Unnamed" }, color = TextDark, fontWeight = FontWeight.SemiBold)
                            if (c.user.phone.isNotBlank()) Text(c.user.phone, color = TextMuted)
                            if (c.user.email.isNotBlank()) Text(c.user.email, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                            if (c.user.address.isNotBlank()) Text(c.user.address, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(6.dp))
                            Text("Total orders: ${c.orders.size}", color = OrangeAccent, fontWeight = FontWeight.SemiBold)
                            c.orders.firstOrNull()?.let {
                                Text(
                                    "Last order: ${DateUtils.short(it.createdAt)} • Rs. ${it.totalAmount.toInt()}",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
