package com.azhar.refreshmentcenter.ui.customer.checkout

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.OrderModel
import com.azhar.refreshmentcenter.ui.cart.CartHolder
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Base64Utils
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.ResultState

@Composable
fun CheckoutScreen(
    cartHolder: CartHolder,
    onOrderPlaced: (OrderModel) -> Unit,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    vm: CheckoutViewModel = hiltViewModel()
) {
    val items by cartHolder.items.collectAsState()
    val state by vm.state.collectAsState()
    val user by vm.user.collectAsState()
    val context = LocalContext.current

    var method by remember { mutableStateOf(Constants.PAY_COD) }
    var screenshotBase64 by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) screenshotBase64 = Base64Utils.uriToBase64(context, uri)
    }

    LaunchedEffect(state) {
        (state as? ResultState.Success<OrderModel>)?.let {
            cartHolder.clear()
            onOrderPlaced(it.data); vm.reset()
        }
    }

    val subtotal = items.sumOf { it.total }
    val total = subtotal + Constants.DELIVERY_CHARGES
    val u = user

    Column(Modifier.fillMaxSize().background(NavyDeep).verticalScroll(rememberScrollState())) {
        // Header bar
        Row(
            Modifier.fillMaxWidth().background(NavyPrimary).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text("Checkout", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }

        Column(Modifier.padding(16.dp)) {
            // Delivery info card — pulled from profile, not editable here.
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Deliver to", color = OrangePrimary, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f))
                        TextButton(onClick = onEditProfile) { Text("Edit", color = OrangePrimary) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(u?.name.orEmpty().ifBlank { "—" }, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(u?.phone.orEmpty().ifBlank { "Add phone in profile" },
                        color = Color.White.copy(alpha = 0.85f))
                    Text(u?.address.orEmpty().ifBlank { "Add address in profile" },
                        color = Color.White.copy(alpha = 0.85f))
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Payment Method", color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            listOf(Constants.PAY_COD, Constants.PAY_EASYPAISA, Constants.PAY_JAZZCASH).forEach { m ->
                PaymentMethodCard(
                    method = m,
                    selected = m == method,
                    onSelect = { method = m; if (m == Constants.PAY_COD) screenshotBase64 = null }
                )
            }

            if (method != Constants.PAY_COD) {
                Spacer(Modifier.height(12.dp))
                val number = if (method == Constants.PAY_EASYPAISA) Constants.EASYPAISA_NUMBER else Constants.JAZZCASH_NUMBER
                Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Pay to: $number", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
                        Text("Amount: Rs. ${total.toInt()}", color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text("Send the amount and upload your payment screenshot below.",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth().height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, OrangePrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .background(NavyCard)
                        .clickable { picker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (screenshotBase64 != null) {
                        Base64Image(screenshotBase64, Modifier.fillMaxSize())
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, tint = OrangePrimary)
                            Text("Tap to upload payment screenshot", color = Color.White)
                        }
                    }
                }
                if (Base64Utils.isTooLarge(screenshotBase64)) {
                    Text("Image is large; consider a smaller screenshot.", color = WarningAmber)
                }
            }

            Spacer(Modifier.height(20.dp))
            Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Row { Text("Subtotal", color = Color.White); Spacer(Modifier.weight(1f)); Text("Rs. ${subtotal.toInt()}", color = Color.White) }
                    Row { Text("Delivery", color = Color.White); Spacer(Modifier.weight(1f)); Text("Rs. ${Constants.DELIVERY_CHARGES.toInt()}", color = Color.White) }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    Row {
                        Text("Total", color = OrangePrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("Rs. ${total.toInt()}", color = OrangePrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            AppPrimaryButton(
                text = "Place Order",
                loading = state is ResultState.Loading,
                onClick = {
                    vm.placeOrder(
                        items,
                        u?.name.orEmpty(),
                        u?.phone.orEmpty(),
                        u?.address.orEmpty(),
                        method,
                        screenshotBase64
                    )
                }
            )
            (state as? ResultState.Error)?.let {
                Text(it.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PaymentMethodCard(method: String, selected: Boolean, onSelect: () -> Unit) {
    val color = if (selected) OrangePrimary else Color.White.copy(alpha = 0.2f)
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onSelect() },
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, color),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onSelect,
                colors = RadioButtonDefaults.colors(selectedColor = OrangePrimary, unselectedColor = Color.White))
            Spacer(Modifier.width(8.dp))
            Text(method, color = Color.White)
        }
    }
}
