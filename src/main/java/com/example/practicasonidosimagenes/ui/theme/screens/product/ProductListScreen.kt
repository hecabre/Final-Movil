package com.example.practicasonidosimagenes.ui.theme.screens.product

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController) {
    var products by remember { mutableStateOf<List<RealProductImpl>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        // Usamos orderBy para ver los productos más nuevos arriba
        firestore.collection("products")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("FirestoreError", "Error al traer productos: ${error.message}")
                    isLoading = false
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    products = snapshot.documents.mapNotNull { doc ->
                        try {
                            // Convertimos el documento a nuestro objeto y le asignamos el ID manual
                            doc.toObject(RealProductImpl::class.java)?.copy(id = doc.id)
                        } catch (e: Exception) {
                            android.util.Log.e("MappingError", "Error mapeando producto ${doc.id}: ${e.message}")
                            null
                        }
                    }
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Productos", fontWeight = FontWeight.Bold) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("product_create") }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (products.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay productos disponibles")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(products) { product ->
                    ListItem(
                        headlineContent = {
                            Text(product.name ?: "Sin nombre", fontWeight = FontWeight.Bold)
                        },
                        supportingContent = {
                            Column {
                                Text("Precio: $${product.price ?: 0.0}")
                                if (!product.barcode.isNullOrBlank()) {
                                    Text("Código: ${product.barcode}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        },
                        leadingContent = {
                            AsyncImage(
                                model = product.imageUrl ?: "",
                                contentDescription = null,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Botón WhatsApp
                                IconButton(onClick = {
                                    val mensaje = "¡Hola! Me interesa este producto:\n\n" +
                                            "*Producto:* ${product.name}\n" +
                                            "*Precio:* $${product.price}\n" +
                                            "Foto: ${product.imageUrl}"
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(mensaje)}")
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "WhatsApp no instalado", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Default.Share, "WhatsApp", tint = Color(0xFF25D366))
                                }

                                IconButton(onClick = {
                                    navController.navigate("productEdit/${product.id}")
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}