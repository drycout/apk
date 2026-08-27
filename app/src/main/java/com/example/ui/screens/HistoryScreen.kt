package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.data.model.OrderEntity
import com.example.ui.components.formatRupiah
import com.example.ui.theme.*
import com.example.viewmodel.PosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: PosViewModel
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val orders by viewModel.allOrders.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var orderToDelete by remember { mutableStateOf<OrderEntity?>(null) }
    var isImportHistoryOpen by remember { mutableStateOf(false) }
    var isExportHistoryOpen by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var exportJsonText by remember { mutableStateOf("") }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val filteredOrders = remember(orders, searchQuery) {
        if (searchQuery.isBlank()) orders
        else orders.filter {
            it.orderNumber.contains(searchQuery, ignoreCase = true) ||
                    it.customerName.contains(searchQuery, ignoreCase = true) ||
                    it.pickupDate.contains(searchQuery, ignoreCase = true) ||
                    it.paymentStatus.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = ChocoBrown.copy(alpha = 0.12f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (selectedTab == 0) Icons.Default.ShoppingCart else Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = ChocoBrown,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Keranjang",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChocoBrown
                )
                Text(
                    text = "Daftar belanjaan & kelola riwayat nota pesanan",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Two Tabs: Keranjang & Riwayat Nota
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clip(RoundedCornerShape(14.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Keranjang Belanja",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        if (cartItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = ChocoBrown,
                                shape = CircleShape,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${cartItems.sumOf { it.quantity }}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("tab_cart")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Riwayat Nota",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        if (orders.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${orders.size}",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("tab_history")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            // TAB 0: KERANJANG
            if (cartItems.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Surface(
                            color = ChocoBrown.copy(alpha = 0.08f),
                            shape = CircleShape,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.RemoveShoppingCart,
                                    contentDescription = null,
                                    tint = ChocoBrown,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Keranjang Anda Masih Kosong",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChocoBrown
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Silakan jelajahi menu Katalog dan klik tombol keranjang untuk menambahkan jajanan pilihan Anda.",
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                val nonParcelCount = remember(cartItems) { viewModel.getNonParcelQuantity() }
                val parcelCount = remember(cartItems) { viewModel.getParcelQuantity() }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Daftar Item (${cartItems.size} Jenis Produk)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChocoBrown
                        )
                        TextButton(
                            onClick = { viewModel.clearCart() },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Kosongkan", color = Color(0xFFC62828), fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(cartItems, key = { it.productId }) { item ->
                            CartItemRow(
                                item = item,
                                onAdd = { viewModel.updateCartItemQuantity(item.productId, 1) },
                                onMinus = { viewModel.updateCartItemQuantity(item.productId, -1) },
                                onRemove = { viewModel.removeFromCart(item.productId) },
                                onImageClick = {
                                    viewModel.openFullImageView(item.img, item.productName, formatRupiah(item.price))
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Summary & Checkout Button Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Total Item Kue:", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$nonParcelCount item kue + $parcelCount item parcel", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Subtotal Produk:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatRupiah(subtotal), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ChocoBrown)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "*Biaya box akan dipilih pada langkah berikutnya (+Rp 18.000 / item kue jika pilih tipe artificial).",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { viewModel.openCheckout() },
                                colors = ButtonDefaults.buttonColors(containerColor = ChocoBrown),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_cart_checkout")
                            ) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pilih Box & Jadwal Pengambilan",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // TAB 1: RIWAYAT NOTA
            // Search bar & Import / Export Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nota, pemesan...", fontSize = 12.5.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChocoBrown, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_search_history")
                )

                // Import Data Button
                IconButton(
                    onClick = {
                        importJsonText = ""
                        isImportHistoryOpen = true
                    },
                    modifier = Modifier.testTag("btn_import_history")
                ) {
                    Surface(
                        color = ChocoBrown.copy(alpha = 0.12f),
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Impor Riwayat", tint = ChocoBrown, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Export Data Button
                IconButton(
                    onClick = {
                        exportJsonText = viewModel.exportCatalogToJson()
                        isExportHistoryOpen = true
                    },
                    modifier = Modifier.testTag("btn_export_history")
                ) {
                    Surface(
                        color = GoldWarm.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.FileUpload, contentDescription = "Ekspor Riwayat", tint = GoldWarm, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredOrders.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Receipt,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isBlank()) "Belum ada riwayat pesanan" else "Pesanan tidak ditemukan",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderHistoryCard(
                            order = order,
                            onViewReceipt = { viewModel.showReceipt(order) },
                            onEditOrder = { viewModel.openEditOrder(order) },
                            onDeleteOrder = { orderToDelete = order },
                            onLoadToCart = {
                                viewModel.loadOrderToCart(order)
                                selectedTab = 0
                            }
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    orderToDelete?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToDelete = null },
            title = { Text("Hapus Nota Pesanan?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Apakah Anda yakin ingin menghapus nota ${order.orderNumber} atas nama ${order.customerName}? Tindakan ini tidak dapat dibatalkan.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteOrder(order)
                        orderToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { orderToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Export History Dialog
    if (isExportHistoryOpen) {
        AlertDialog(
            onDismissRequest = { isExportHistoryOpen = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, tint = GoldWarm)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor Riwayat Nota (JSON)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text(
                        "Data riwayat nota (${orders.size} nota) siap diekspor. Anda dapat menyalin data JSON atau membagikannya:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exportJsonText,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(exportJsonText))
                        viewModel.showMessage("Data JSON berhasil disalin ke papan klip")
                        isExportHistoryOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChocoBrown)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin JSON")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { isExportHistoryOpen = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    // Import History Dialog
    if (isImportHistoryOpen) {
        AlertDialog(
            onDismissRequest = { isImportHistoryOpen = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = ChocoBrown)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Impor Data Riwayat Nota (JSON)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text(
                        "Tempelkan kode JSON data cadangan yang berisi riwayat pesanan/nota:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        placeholder = { Text("Tempel JSON di sini...", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            val clip = clipboardManager.getText()
                            if (clip != null && clip.text.isNotBlank()) {
                                importJsonText = clip.text
                            } else {
                                viewModel.showMessage("Papan klip kosong")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(36.dp)
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tempel dari Clipboard", fontSize = 11.5.sp)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (importJsonText.isNotBlank()) {
                                viewModel.importCatalogFromJson(importJsonText, replaceAll = false)
                                isImportHistoryOpen = false
                            } else {
                                viewModel.showMessage("Data JSON tidak boleh kosong")
                            }
                        }
                    ) {
                        Text("Gabungkan", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            if (importJsonText.isNotBlank()) {
                                viewModel.importCatalogFromJson(importJsonText, replaceAll = true)
                                isImportHistoryOpen = false
                            } else {
                                viewModel.showMessage("Data JSON tidak boleh kosong")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChocoBrown)
                    ) {
                        Text("Pulihkan Semua", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { isImportHistoryOpen = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onAdd: () -> Unit,
    onMinus: () -> Unit,
    onRemove: () -> Unit,
    onImageClick: () -> Unit
) {
    val isParcel = item.productName.contains("parcel", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onImageClick() }
            ) {
                AsyncImage(
                    model = item.img,
                    contentDescription = item.productName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(2.dp)
                        .size(18.dp)
                ) {
                    Icon(
                        Icons.Default.ZoomIn,
                        contentDescription = "Zoom",
                        tint = Color.White,
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.productName,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isParcel) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = GoldWarm.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "Parcel",
                                color = GoldWarm,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${formatRupiah(item.price)} x ${item.quantity} = ${formatRupiah(item.subtotal)}",
                    fontSize = 12.sp,
                    color = GoldWarm,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Quantity buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                IconButton(
                    onClick = onMinus,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurang", modifier = Modifier.size(14.dp))
                }
                Text(
                    text = "${item.quantity}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(14.dp))
                }
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(32.dp).padding(start = 4.dp)
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun OrderHistoryCard(
    order: OrderEntity,
    onViewReceipt: () -> Unit,
    onEditOrder: () -> Unit,
    onDeleteOrder: () -> Unit,
    onLoadToCart: () -> Unit
) {
    val items = remember(order) { order.getCartItems() }
    val totalQty = remember(items) { items.sumOf { it.quantity } }

    val statusColor = when (order.paymentStatus) {
        "LUNAS" -> Color(0xFF2E7D32)
        "DP" -> Color(0xFFE65100)
        else -> Color(0xFFC62828)
    }

    val statusBg = when (order.paymentStatus) {
        "LUNAS" -> Color(0xFFE8F5E9)
        "DP" -> Color(0xFFFFF3E0)
        else -> Color(0xFFFFEBEE)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Order Number & Payment Status Badge
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = order.orderNumber,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChocoBrown
                )
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "STATUS: ${order.paymentStatus}",
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Pelanggan: ${order.customerName}",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Pickup Date & 24h Time Banner
            Surface(
                color = Color(0xFFFBF3EB),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = GoldWarm,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ambil: ${order.pickupDate} • ${order.pickupTime} WIB",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldWarm
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Box: ${order.packagingType} (${order.packagingVariant}) • $totalQty pcs item",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (order.notes.isNotBlank()) {
                Text(
                    text = "Catatan: ${order.notes}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Bottom row: Total & Payment Info + Action Buttons
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Total: ${formatRupiah(order.total)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ChocoBrown
                    )
                    Text(
                        text = when (order.paymentStatus) {
                            "LUNAS" -> "Dibayar: ${formatRupiah(order.amountPaid)}"
                            "DP" -> "DP: ${formatRupiah(order.amountPaid)} (Sisa: ${formatRupiah(order.changeOrRemaining)})"
                            else -> "Belum Dibayar (Rp 0)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = statusColor
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Delete Button
                    IconButton(
                        onClick = onDeleteOrder,
                        modifier = Modifier.size(32.dp).testTag("btn_delete_order_${order.id}")
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Hapus Nota",
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Edit / Pelunasan Order Button
                    if (order.paymentStatus != "LUNAS") {
                        Button(
                            onClick = onEditOrder,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (order.paymentStatus == "DP") Color(0xFFE65100) else Color(0xFFC62828)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp).testTag("btn_edit_order_${order.id}")
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Pelunasan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onEditOrder,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp).testTag("btn_edit_order_${order.id}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Edit", fontSize = 11.5.sp)
                        }
                    }

                    // View Receipt Button
                    Button(
                        onClick = onViewReceipt,
                        colors = ButtonDefaults.buttonColors(containerColor = ChocoBrown),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp).testTag("btn_view_receipt_${order.id}")
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Nota", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
