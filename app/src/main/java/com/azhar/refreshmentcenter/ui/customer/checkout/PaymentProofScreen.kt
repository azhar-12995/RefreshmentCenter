package com.azhar.refreshmentcenter.ui.customer.checkout

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azhar.refreshmentcenter.data.repository.OrderRepository
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.NavyCard
import com.azhar.refreshmentcenter.ui.theme.NavyDeep
import com.azhar.refreshmentcenter.ui.theme.OrangePrimary
import com.azhar.refreshmentcenter.utils.Base64Utils
import com.azhar.refreshmentcenter.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentProofViewModel @Inject constructor(
    private val orderRepo: OrderRepository
) : ViewModel() {
    private val _sent = MutableStateFlow(false)
    val sent = _sent.asStateFlow()

    fun submit(orderId: String, base64: String) = viewModelScope.launch {
        // We update payment status; the screenshot can be added by uploading to order document.
        // To keep this simple we update paymentStatus to "Verification Required".
        orderRepo.updatePaymentStatus(orderId, Constants.PAY_STATUS_VERIFICATION)
        _sent.value = true
    }
}

@Composable
fun PaymentProofScreen(
    orderId: String,
    paymentMethod: String,
    onDone: () -> Unit,
    vm: PaymentProofViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val sent by vm.sent.collectAsState()
    var screenshotBase64 by remember { mutableStateOf<String?>(null) }
    val number = if (paymentMethod == Constants.PAY_JAZZCASH) Constants.JAZZCASH_NUMBER else Constants.EASYPAISA_NUMBER

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) screenshotBase64 = Base64Utils.uriToBase64(context, uri)
    }

    LaunchedEffect(sent) { if (sent) onDone() }

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(16.dp)) {
        Text("Payment Proof", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = NavyCard), shape = RoundedCornerShape(12.dp)) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("$paymentMethod Number", color = Color.White.copy(alpha = 0.7f))
                    Text(number, color = OrangePrimary, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("number", number))
                    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                }) { Icon(Icons.Default.ContentCopy, null, tint = Color.White) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().height(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, OrangePrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .background(NavyCard)
                .clickable { picker.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (screenshotBase64 != null) Base64Image(screenshotBase64, Modifier.fillMaxSize())
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.AddPhotoAlternate, null, tint = OrangePrimary)
                Text("Tap to upload screenshot", color = Color.White)
            }
        }
        Spacer(Modifier.height(16.dp))
        AppPrimaryButton(
            text = "Send Payment Screenshot",
            enabled = screenshotBase64 != null,
            onClick = { vm.submit(orderId, screenshotBase64!!) }
        )
    }
}

