package com.azhar.refreshmentcenter.ui.customer.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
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
import com.azhar.refreshmentcenter.ui.components.AppOutlinedButton
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.AppTextField
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Base64Utils

@Composable
fun ProfileScreen(
    onSignOut: () -> Unit,
    onOpenFeedback: () -> Unit = {},
    startInEditMode: Boolean = false,
    onPickOnMap: () -> Unit = {},
    pickedAddress: kotlinx.coroutines.flow.StateFlow<String?>? = null,
    vm: ProfileViewModel = hiltViewModel()
) {
    val user by vm.user.collectAsState()
    val u = user
    val context = LocalContext.current
    var editing by remember(startInEditMode) { mutableStateOf(startInEditMode) }
    var name by remember(u) { mutableStateOf(u?.name.orEmpty()) }
    var phone by remember(u) { mutableStateOf(u?.phone.orEmpty()) }
    var address by remember(u) { mutableStateOf(u?.address.orEmpty()) }
    var image by remember(u) { mutableStateOf(u?.imageBase64) }

    // Receive an address picked from the map screen.
    val mapPicked by (pickedAddress ?: kotlinx.coroutines.flow.MutableStateFlow(null))
        .collectAsState(initial = null)
    LaunchedEffect(mapPicked) {
        mapPicked?.let {
            address = it
            editing = true
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) image = Base64Utils.uriToBase64(context, uri)
    }

    Column(
        Modifier.fillMaxSize().background(NavyDeep).verticalScroll(rememberScrollState())
    ) {
        // Header strip
        Box(Modifier.fillMaxWidth().background(NavyPrimary).padding(20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(110.dp).clip(CircleShape)
                        .background(NavyCard)
                        .border(2.dp, OrangePrimary, CircleShape)
                        .clickable(enabled = editing) { picker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (image != null) {
                        Base64Image(image, Modifier.fillMaxSize().clip(CircleShape))
                    } else {
                        Icon(Icons.Default.Person, null, tint = OrangeSoft, modifier = Modifier.size(60.dp))
                    }
                    if (editing) {
                        Box(
                            Modifier.align(Alignment.BottomEnd)
                                .size(34.dp).clip(CircleShape).background(OrangePrimary)
                                .clickable { picker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(u?.name.orEmpty().ifBlank { "Welcome" },
                    color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(u?.email.orEmpty(), color = Color.White.copy(alpha = 0.7f))
            }
        }

        if (u == null) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrangePrimary)
            }
            return
        }

        Column(Modifier.padding(16.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Personal info", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    if (editing) {
                        AppTextField(name, { name = it }, "Full name")
                        Spacer(Modifier.height(10.dp))
                        AppTextField(phone, { phone = it }, "Phone")
                        Spacer(Modifier.height(10.dp))
                        AppTextField(address, { address = it }, "Delivery Address",
                            minLines = 2, singleLine = false)
                        Spacer(Modifier.height(8.dp))
                        AppOutlinedButton(
                            text = "Pick on Map",
                            onClick = onPickOnMap,
                            leadingIcon = Icons.Default.LocationOn
                        )
                        Spacer(Modifier.height(14.dp))
                        AppPrimaryButton("Save", onClick = {
                            vm.save(u.copy(name = name, phone = phone, address = address, imageBase64 = image))
                            editing = false
                        })
                    } else {
                        ReadRow("Name", u.name.ifBlank { "Not set" })
                        ReadRow("Phone", u.phone.ifBlank { "Not set" })
                        ReadRow("Email", u.email)
                        ReadRow("Address", u.address.ifBlank { "Not set" }, multiline = true)
                        Spacer(Modifier.height(8.dp))
                        AppOutlinedButton(
                            text = if (u.address.isBlank()) "Add Address from Map" else "Change Address from Map",
                            onClick = { editing = true; onPickOnMap() },
                            leadingIcon = Icons.Default.LocationOn
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("Last order: ${u.lastOrderId ?: "None yet"}",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            if (!editing) {
                AppPrimaryButton(
                    text = "Edit Profile",
                    onClick = { editing = true }
                )
                Spacer(Modifier.height(10.dp))
                AppOutlinedButton(text = "My Feedback", onClick = onOpenFeedback)
                Spacer(Modifier.height(10.dp))
            }
            AppOutlinedButton(text = "Sign out", onClick = { vm.signOut(); onSignOut() })
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ReadRow(label: String, value: String, multiline: Boolean = false) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, maxLines = if (multiline) 6 else 1)
    }
}
