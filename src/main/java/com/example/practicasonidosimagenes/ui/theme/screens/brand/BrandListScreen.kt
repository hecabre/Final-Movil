package com.example.practicasonidosimagenes.ui.theme.screens.brand

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn // Faltaba
import androidx.compose.foundation.lazy.items // Faltaba
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons // Faltaba
import androidx.compose.material.icons.filled.Add // Faltaba
import androidx.compose.material.icons.filled.Edit // Faltaba
import androidx.compose.material3.*
import androidx.compose.runtime.* // Faltaba para remember y LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color // Faltaba
import androidx.compose.ui.text.font.FontWeight // Faltaba
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

// Asegúrate de que tu data class Brand tenga documentId y coincida con Firestore
// data class Brand(val documentId: String? = null, val name: String = "", val description: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandListScreen(navController: NavController) {
    val firestore = FirebaseFirestore.getInstance()

    // CORRECCIÓN: Uso correcto de remember con mutableStateOf
    var brands by remember { mutableStateOf<List<Brand>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Escucha en tiempo real de Firebase
    LaunchedEffect(Unit) {
        firestore.collection("brands").orderBy("name")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }

                brands = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Brand::class.java)?.copy(documentId = doc.id)
                } ?: emptyList()
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Marcas", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("brand_register") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else if (brands.isEmpty()) {
                // Mejora UX: Mensaje cuando no hay datos
                Text(
                    "No hay marcas registradas",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp) // Espaciado limpio entre cards
                ) {
                    items(brands) { brand ->
                        BrandItem(brand) {
                            navController.navigate("brand_edit/${brand.documentId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrandItem(brand: Brand, onEditClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        onClick = onEditClick // La card entera es cliqueable para mejor UX
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    brand.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (brand.description.isNotEmpty()) {
                    Text(
                        brand.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Editar",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}