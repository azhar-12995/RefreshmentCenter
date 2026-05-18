package com.azhar.refreshmentcenter.ui.admin.menu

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.MenuItemModel
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.AppTextField
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Base64Utils
import com.azhar.refreshmentcenter.utils.Constants
import com.azhar.refreshmentcenter.utils.ResultState

@Composable
fun AddEditMenuItemScreen(
    onSaved: () -> Unit,
    vm: AddEditMenuViewModel = hiltViewModel()
) {
    val existing by vm.item.collectAsState()
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var category by remember(existing) { mutableStateOf(existing?.category ?: "Shakes") }
    var price by remember(existing) { mutableStateOf(existing?.price?.toString().orEmpty()) }
    var winterSpecial by remember(existing) { mutableStateOf(existing?.isWinterSpecial == true) }
    var available by remember(existing) { mutableStateOf(existing?.isAvailable != false) }
    var image by remember(existing) { mutableStateOf(existing?.imageBase64) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) image = Base64Utils.uriToBase64(context, uri)
    }

    LaunchedEffect(state) { if (state is ResultState.Success<*>) onSaved() }

    Column(
        Modifier.fillMaxSize().background(NavyDeep).padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text(if (existing?.id?.isNotBlank() == true) "Edit Item" else "Add Item",
            color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth().height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, OrangePrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .background(NavyCard)
                .clickable { picker.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (image != null) Base64Image(image, Modifier.fillMaxSize())
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.AddPhotoAlternate, null, tint = OrangePrimary)
                Text("Tap to pick image", color = Color.White)
            }
        }
        if (Base64Utils.isTooLarge(image)) {
            Text("Image is too large to store in Firestore.", color = WarningAmber)
        }
        Spacer(Modifier.height(12.dp))
        AppTextField(name, { name = it }, "Item name")
        Spacer(Modifier.height(8.dp))
        AppTextField(description, { description = it }, "Description", minLines = 2, singleLine = false)
        Spacer(Modifier.height(8.dp))
        AppTextField(price, { price = it }, "Price (PKR)", keyboardType = KeyboardType.Number)
        Spacer(Modifier.height(12.dp))
        // Category picker
        Text("Category", color = Color.White)
        Spacer(Modifier.height(6.dp))
        Row {
            Constants.CATEGORIES.filter { it != "All" }.forEach { c ->
                AssistChip(onClick = { category = c }, label = { Text(c) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (category == c) OrangePrimary else NavyCard,
                        labelColor = Color.White
                    ),
                    modifier = Modifier.padding(end = 6.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = winterSpecial, onCheckedChange = { winterSpecial = it })
            Spacer(Modifier.width(8.dp))
            Text("Winter Special", color = Color.White)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = available, onCheckedChange = { available = it })
            Spacer(Modifier.width(8.dp))
            Text("Available", color = Color.White)
        }
        Spacer(Modifier.height(16.dp))
        AppPrimaryButton(
            text = "Save",
            loading = state is ResultState.Loading,
            onClick = {
                vm.save(
                    (existing ?: MenuItemModel()).copy(
                        name = name.trim(),
                        description = description.trim(),
                        category = category,
                        price = price.toDoubleOrNull() ?: 0.0,
                        imageBase64 = image,
                        isWinterSpecial = winterSpecial,
                        isAvailable = available
                    )
                )
            }
        )
        (state as? ResultState.Error)?.let {
            Text(it.message, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))
    }
}

