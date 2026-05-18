package com.azhar.refreshmentcenter.ui.customer.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.MenuItemModel
import com.azhar.refreshmentcenter.ui.cart.CartHolder
import com.azhar.refreshmentcenter.ui.components.Base64Image
import com.azhar.refreshmentcenter.ui.theme.*
import com.azhar.refreshmentcenter.utils.Constants

@Composable
fun HomeScreen(
    userName: String,
    cartHolder: CartHolder,
    vm: HomeViewModel = hiltViewModel()
) {
    val items by vm.items.collectAsState()
    val cat by vm.category.collectAsState()
    val q by vm.search.collectAsState()
    var selected by remember { mutableStateOf<MenuItemModel?>(null) }

    Column(Modifier.fillMaxSize().background(NavyDeep).padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("Assalamu Alaikum 👋", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
        Text(userName.ifBlank { "Welcome back" }, color = Color.White,
            style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = q,
            onValueChange = vm::setSearch,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search shakes, chaat...", color = Color.White.copy(alpha = 0.6f)) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = OrangePrimary) },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OrangePrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = NavyCard,
                unfocusedContainerColor = NavyCard,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = OrangePrimary
            )
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Constants.CATEGORIES) { c ->
                FilterChip(
                    selected = c == cat,
                    onClick = { vm.setCategory(c) },
                    label = { Text(c) },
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
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("No items found", color = Color.White.copy(alpha = 0.7f))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    MenuItemCard(item, onClick = { selected = item }, onAdd = { cartHolder.add(item) })
                }
            }
        }
    }

    selected?.let { it ->
        ProductDetailSheet(item = it, onDismiss = { selected = null }, onAdd = { qty ->
            cartHolder.add(it, qty); selected = null
        })
    }
}

@Composable
private fun MenuItemCard(item: MenuItemModel, onClick: () -> Unit, onAdd: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Base64Image(
                base64 = item.imageBase64,
                modifier = Modifier.fillMaxWidth().height(110.dp)
            )
            Column(Modifier.padding(10.dp)) {
                Text(item.name, color = TextDark, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(item.description, color = TextMuted, fontSize = 12.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rs. ${item.price.toInt()}", color = OrangeAccent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape)
                            .background(OrangePrimary).clickable { onAdd() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Add, null, tint = Color.White) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductDetailSheet(item: MenuItemModel, onDismiss: () -> Unit, onAdd: (Int) -> Unit) {
    var qty by remember { mutableStateOf(1) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = NavyPrimary) {
        Column(Modifier.padding(20.dp)) {
            Base64Image(item.imageBase64, Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.height(12.dp))
            Text(item.name, color = Color.White, style = MaterialTheme.typography.titleLarge)
            Text(item.description, color = Color.White.copy(alpha = 0.7f))
            Spacer(Modifier.height(12.dp))
            Text("Rs. ${item.price.toInt()}", color = OrangePrimary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (qty > 1) qty-- }) { Text("-", color = Color.White, fontSize = 24.sp) }
                Text("$qty", color = Color.White, modifier = Modifier.padding(horizontal = 16.dp))
                IconButton(onClick = { qty++ }) { Text("+", color = Color.White, fontSize = 24.sp) }
                Spacer(Modifier.weight(1f))
                Button(onClick = { onAdd(qty) }, colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)) {
                    Text("Add to Cart")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}


