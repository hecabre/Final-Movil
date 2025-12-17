package com.example.practicasonidosimagenes.ui.theme.screens.sales

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleListScreen(
    navController: NavController,
    onSelectItem: (SaleItem) -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    var sales by remember { mutableStateOf<List<Sale>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    fun fetchSales() {
        scope.launch {
            try {
                // Se recomienda usar nombres de colección en minúsculas (ej. "sales")
                val snapshot = firestore.collection("Sale").get().await()
                val tempSales = snapshot.documents.map { doc ->
                    val saleId = doc.id
                    val itemsSnapshot = firestore.collection("SaleItem")
                        .whereEqualTo("saleId", saleId)
                        .get().await()

                    val items = itemsSnapshot.documents.map { itemDoc ->
                        SaleItem(
                            id = itemDoc.id,
                            saleId = itemDoc.getString("saleId") ?: "",
                            productId = itemDoc.getString("productId") ?: "",
                            productName = itemDoc.getString("productName") ?: "Producto Desconocido",
                            quantity = (itemDoc.getLong("quantity") ?: 0L).toInt(),
                            unitPrice = itemDoc.getDouble("unitPrice") ?: 0.0,
                            subtotal = itemDoc.getDouble("subtotal") ?: 0.0,
                            discountApplied = itemDoc.getDouble("discountApplied") ?: 0.0
                        )
                    }

                    Sale(
                        id = saleId,
                        userId = doc.getString("userId") ?: "",
                        saleDate = doc.getLong("saleDate") ?: 0L,
                        user = doc.getString("user") ?: "",
                        totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                        paymentMethod = doc.getString("paymentMethod") ?: "Efectivo",
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        customerName = doc.getString("customerName") ?: "Consumidor Final",
                        customerId = doc.getString("customerId"),
                        customerEmail = doc.getString("customerEmail") ?: "",
                        changeGiven = doc.getDouble("changeGiven") ?: 0.0,
                        items = items
                    )
                }
                sales = tempSales.sortedByDescending { it.saleDate }
                loading = false
            } catch (e: Exception) {
                errorMessage = e.message ?: "Error al cargar ventas"
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { fetchSales() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Historial de Ventas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage.isNotEmpty()) {
                ErrorView(errorMessage) { fetchSales() }
            } else if (sales.isEmpty()) {
                EmptyView()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sales, key = { it.id }) { sale ->
                        SaleExpandableCard(sale, onSelectItem)
                    }
                }
            }
        }
    }
}

@Composable
fun SaleExpandableCard(sale: Sale, onSelectItem: (SaleItem) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f)
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ReceiptLong, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(sale.customerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                    Text(sdf.format(Date(sale.saleDate)), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Text(
                    "$${"%.2f".format(sale.totalAmount)}",
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    Icons.Default.ExpandMore,
                    null,
                    modifier = Modifier.rotate(rotation).padding(start = 8.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Divider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
                    Text("Productos:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                    sale.items.forEach { item ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelectItem(item) },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text("$${"%.2f".format(item.subtotal)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Método:", style = MaterialTheme.typography.bodySmall)
                            Text(sale.paymentMethod, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.ErrorOutline, null, Modifier.size(48.dp), Color.Red)
        Text(message, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}

@Composable
fun EmptyView() {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(Icons.Default.Inbox, null, Modifier.size(64.dp), Color.LightGray)
        Text("No hay ventas registradas", color = Color.Gray)
    }
}