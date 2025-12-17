package com.example.practicasonidosimagenes.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Admin Dashboard", fontWeight = FontWeight.ExtraBold)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Bienvenida
            Column {
                Text(
                    text = "Gestión de Inventario",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Selecciona una categoría para gestionar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Secciones Estilizadas
            ModernSectionCard(
                title = "Productos",
                icon = Icons.Default.Inventory2,
                color = MaterialTheme.colorScheme.primaryContainer,
                actions = listOf(
                    "Registrar" to { navController.navigate("product_create") },
                    "Ver Todo" to { navController.navigate("product_list") }
                )
            )

            ModernSectionCard(
                title = "Proveedores",
                icon = Icons.Default.LocalShipping,
                color = MaterialTheme.colorScheme.secondaryContainer,
                actions = listOf(
                    "Nuevo Proveedor" to { navController.navigate("supplier_create") },
                    "Directorio" to { navController.navigate("supplier_list") }
                )
            )

            ModernSectionCard(
                title = "Ventas",
                icon = Icons.Default.MonetizationOn,
                color = Color(0xFFE8F5E9), // Verde suave
                actions = listOf(
                    "Nueva Venta" to { navController.navigate("sale_create") },
                    "Historial" to { navController.navigate("sale_list") }
                )
            )

            ModernSectionCard(
                title = "Marcas",
                icon = Icons.Default.Sell,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                actions = listOf(
                    "Registrar Marca" to { navController.navigate("brand_register") },
                    "Ver Marcas" to { navController.navigate("brand_list") }
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ModernSectionCard(
    title: String,
    icon: ImageVector,
    color: Color,
    actions: List<Pair<String, () -> Unit>>
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Icono circular estilizado
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botones de Acción en fila
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actions.forEach { (label, onClick) ->
                    FilledTonalButton(
                        onClick = onClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}