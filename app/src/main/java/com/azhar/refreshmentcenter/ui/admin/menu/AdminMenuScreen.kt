package com.azhar.refreshmentcenter.ui.admin.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.MenuItemModel
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Constants

@Composable
fun AdminMenuScreen(
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    vm: AdminMenuViewModel = hiltViewModel()
) {
    val items by vm.items.collectAsState()
    val cat by vm.category.collectAsState()
    val q by vm.search.collectAsState()

    Scaffold(
        containerColor = NavyDeep,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = OrangePrimary) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    ) { inner ->
        Column(Modifier.padding(inner).padding(16.dp)) {
            Text("Manage Menu", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = q, onValueChange = vm::setSearch,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search items", color = Color.White.copy(alpha = 0.6f)) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = OrangePrimary) },
                shape = RoundedCornerShape(12.dp), singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangePrimary, unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = NavyCard, unfocusedContainerColor = NavyCard,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    cursorColor = OrangePrimary
                ))
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Constants.CATEGORIES) { c ->
                    FilterChip(selected = c == cat, onClick = { vm.setCategory(c) }, label = { Text(c) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = NavyCard, labelColor = Color.White,
                            selectedContainerColor = OrangePrimary, selectedLabelColor = Color.White
                        ))
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.id }) { item ->
                    AdminItemCard(item, onEdit = { onEdit(item.id) },
                        onDelete = { vm.delete(item) },
                        onToggle = { vm.toggleAvailable(item) })
                }
            }
        }
    }
}

@Composable
private fun AdminItemCard(item: MenuItemModel, onEdit: () -> Unit, onDelete: () -> Unit, onToggle: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Base64Image(item.imageBase64, Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, color = TextDark, fontWeight = FontWeight.SemiBold)
                Text("${item.category} • Rs. ${item.price.toInt()}", color = TextMuted)
                Text(if (item.isAvailable) "Available" else "Disabled",
                    color = if (item.isAvailable) SuccessGreen else ErrorRed)
            }
            Switch(checked = item.isAvailable, onCheckedChange = { onToggle() })
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = OrangeAccent) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = ErrorRed) }
        }
    }
}

