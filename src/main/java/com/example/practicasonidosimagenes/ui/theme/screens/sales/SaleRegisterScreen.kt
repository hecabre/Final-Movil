package com.example.practicasonidosimagenes.ui.theme.screens.sales

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.practicasonidosimagenes.ui.scanner.BarcodeScannerScreen
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ---------------- MODELOS ----------------

data class CartItem(
    val productId: String,
    val name: String,
    val unitPrice: Double,
    val imageUrl: String = "",
    var quantity: Int = 1
) {
    val subtotal: Double get() = unitPrice * quantity
}

data class SaleItem(
    val id: String = "",
    val saleId: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
    val discountApplied: Double = 0.0
)

data class Sale(
    val id: String = "",
    val userId: String,
    val saleDate: Long,
    val user: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val createdAt: Long,
    val customerName: String,
    val customerId: String? = null,
    val customerEmail: String,
    val changeGiven: Double,
    val items: List<SaleItem> = emptyList()
)

// ---------------- PANTALLA ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleRegisterScreen(
    userId: String = "USER_1",
    userName: String = "Cajero"
) {
    val firestore = FirebaseFirestore.getInstance()
    val functions = FirebaseFunctions.getInstance("us-central1")
    val scope = rememberCoroutineScope()

    var cart by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var showScanner by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var lastChange by remember { mutableStateOf(0.0) }
    var errorMessage by remember { mutableStateOf("") }

    var paymentMethod by remember { mutableStateOf("Efectivo") }
    var cashReceived by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var customerEmail by remember { mutableStateOf("") }

    val totalAmount = cart.sumOf { it.subtotal }
    val cash = cashReceived.toDoubleOrNull() ?: 0.0
    val changeGiven = (cash - totalAmount).coerceAtLeast(0.0)

    // ---------------- FUNCIONES (SIN CAMBIOS) ----------------

    fun onBarcodeDetected(barcode: String) {
        scope.launch {
            try {
                val snapshot = firestore.collection("products")
                    .whereEqualTo("barcode", barcode)
                    .get().await()

                if (snapshot.isEmpty) {
                    errorMessage = "Producto no encontrado"
                    return@launch
                }

                val doc = snapshot.documents.first()
                val productId = doc.id
                val name = doc.getString("name") ?: "Sin nombre"
                val price = doc.getDouble("price") ?: 0.0
                val img = doc.getString("imageUrl") ?: ""

                cart = cart.toMutableList().apply {
                    val index = indexOfFirst { it.productId == productId }
                    if (index >= 0) {
                        this[index] = this[index].copy(quantity = this[index].quantity + 1)
                    } else {
                        add(CartItem(productId, name, price, img))
                    }
                }
                errorMessage = ""
            } catch (e: Exception) {
                errorMessage = e.message ?: "Error al escanear"
            }
        }
    }

    fun removeCartItem(item: CartItem) {
        cart = cart.toMutableList().apply { remove(item) }
    }

    fun updateCartQuantity(item: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeCartItem(item)
        } else {
            cart = cart.toMutableList().apply {
                val index = indexOfFirst { it.productId == item.productId }
                if (index >= 0) this[index] = this[index].copy(quantity = newQuantity)
            }
        }
    }

    fun sendTicketEmail(email: String, sale: Sale, items: List<CartItem>) {
        val data = hashMapOf(
            "email" to email,
            "customerName" to sale.customerName,
            "totalAmount" to sale.totalAmount,
            "items" to items.map {
                hashMapOf(
                    "name" to it.name,
                    "quantity" to it.quantity,
                    "subtotal" to it.subtotal
                )
            }
        )
        scope.launch {
            try {
                functions.getHttpsCallable("sendTicketEmail").call(data).await()
            } catch (e: Exception) {
                errorMessage = "Error al enviar ticket: ${e.message}"
            }
        }
    }

    fun registerSale() {
        scope.launch {
            try {
                val sale = Sale(
                    id = "", userId = userId, user = userName,
                    customerName = customerName, customerEmail = customerEmail,
                    paymentMethod = paymentMethod, totalAmount = totalAmount,
                    changeGiven = changeGiven, saleDate = System.currentTimeMillis(),
                    createdAt = System.currentTimeMillis()
                )
                val saleRef = firestore.collection("Sale").add(sale).await()
                cart.forEach { cartItem ->
                    val item = SaleItem(
                        id = "", saleId = saleRef.id, productId = cartItem.productId,
                        productName = cartItem.name, quantity = cartItem.quantity,
                        unitPrice = cartItem.unitPrice, subtotal = cartItem.subtotal
                    )
                    firestore.collection("SaleItem").add(item).await()
                }
                if (customerEmail.isNotBlank()) {
                    sendTicketEmail(customerEmail, sale, cart)
                }
                lastChange = changeGiven
                showSuccessDialog = true
                cart = emptyList(); cashReceived = ""; customerName = ""; customerEmail = ""; errorMessage = ""
            } catch (e: Exception) {
                errorMessage = e.message ?: "Error al guardar venta"
            }
        }
    }

    // ---------------- UI ----------------

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Caja Registradora", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {

            Button(
                onClick = { showScanner = true },
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, null)
                Spacer(Modifier.width(8.dp))
                Text("Escanear Producto")
            }

            LazyColumn(Modifier.weight(1f)) {
                items(cart) { item ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(Modifier.padding(8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = item.imageUrl,
                                contentDescription = null,
                                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("$${item.unitPrice} x ${item.quantity}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { updateCartQuantity(item, item.quantity - 1) }) { Icon(Icons.Default.Remove, null) }
                            IconButton(onClick = { updateCartQuantity(item, item.quantity + 1) }) { Icon(Icons.Default.Add, null) }
                            Text("$${"%.2f".format(item.subtotal)}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Cliente") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), singleLine = true)
                        OutlinedTextField(value = paymentMethod, onValueChange = { paymentMethod = it }, label = { Text("Pago") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), singleLine = true)
                    }
                    OutlinedTextField(
                        value = customerEmail, onValueChange = { customerEmail = it },
                        label = { Text("Correo Electrónico (Para Ticket)") },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp),
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Default.Email, null, modifier = Modifier.size(18.dp)) }
                    )
                    OutlinedTextField(
                        value = cashReceived, onValueChange = { cashReceived = it },
                        label = { Text("Efectivo Recibido") }, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(8.dp),
                        singleLine = true, prefix = { Text("$ ") }
                    )
                    Divider(Modifier.padding(vertical = 4.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("TOTAL:", fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("$${"%.2f".format(totalAmount)}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (errorMessage.isNotEmpty()) Text(errorMessage, color = Color.Red, style = MaterialTheme.typography.bodySmall)

            Button(
                enabled = cart.isNotEmpty() && cash >= totalAmount,
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp),
                onClick = { registerSale() }
            ) {
                Text("COBRAR", fontWeight = FontWeight.Bold)
            }
        }

        if (showScanner) {
            Dialog(onDismissRequest = { showScanner = false }) {
                BarcodeScannerScreen(onBarcodeDetected = { showScanner = false; onBarcodeDetected(it) }, onError = { errorMessage = it; showScanner = false })
            }
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                icon = { Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp)) },
                title = { Text("Venta Exitosa") },
                text = {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("El ticket se ha enviado a: $customerEmail", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Cambio a entregar:")
                        Text("$${"%.2f".format(lastChange)}", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFF2E7D32))
                    }
                },
                confirmButton = { Button(onClick = { showSuccessDialog = false }, modifier = Modifier.fillMaxWidth()) { Text("Aceptar") } }
            )
        }
    }
}