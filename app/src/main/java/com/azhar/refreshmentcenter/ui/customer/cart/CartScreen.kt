package com.azhar.refreshmentcenter.ui.customer.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.azhar.refreshmentcenter.ui.cart.CartHolder
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Constants

@Composable
fun CartScreen(cartHolder: CartHolder, onCheckout: () -> Unit) {
    val items by cartHolder.items.collectAsState()
    val subtotal = items.sumOf { it.total }
    val delivery = if (items.isEmpty()) 0.0 else Constants.DELIVERY_CHARGES
    val total = subtotal + delivery

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("Your Cart", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("Cart is empty", color = Color.White.copy(alpha = 0.7f))
            }
            return
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.menuItemId }) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Base64Image(item.imageBase64, Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, color = TextDark, fontWeight = FontWeight.SemiBold)
                            Text("Rs. ${item.price.toInt()}", color = OrangeAccent)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(28.dp).clip(CircleShape).background(NavyCard)
                                .clickable { cartHolder.decrease(item.menuItemId) }, Alignment.Center) {
                                Text("-", color = Color.White)
                            }
                            Text(" ${item.quantity} ", color = TextDark, fontWeight = FontWeight.Bold)
                            Box(Modifier.size(28.dp).clip(CircleShape).background(OrangePrimary)
                                .clickable { cartHolder.increase(item.menuItemId) }, Alignment.Center) {
                                Text("+", color = Color.White)
                            }
                            IconButton(onClick = { cartHolder.remove(item.menuItemId) }) {
                                Icon(Icons.Default.Delete, null, tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp)) {
                Row { Text("Subtotal", color = Color.White); Spacer(Modifier.weight(1f)); Text("Rs. ${subtotal.toInt()}", color = Color.White) }
                Row { Text("Delivery", color = Color.White); Spacer(Modifier.weight(1f)); Text("Rs. ${delivery.toInt()}", color = Color.White) }
                Spacer(Modifier.height(6.dp))
                Row {
                    Text("Total", color = OrangePrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("Rs. ${total.toInt()}", color = OrangePrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        AppPrimaryButton(text = "Proceed to Checkout", onClick = onCheckout)
    }
}
