package com.example.practicasonidosimagenes.ui.theme.screens.providers

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

enum class SupplierScreenState { LIST, EDIT, DELETE }

@Composable
fun SupplierManagementScreen(navController: NavController, navigateToRegister: () -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var suppliers by remember { mutableStateOf<List<Supplier>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }
    var screenState by remember { mutableStateOf(SupplierScreenState.LIST) }
    var errorMessage by remember { mutableStateOf("") }

    val fetchSuppliers: () -> Unit = {
        isLoading = true
        errorMessage = ""
        scope.launch(Dispatchers.IO) {
            try {
                val snapshot = firestore.collection("Supplier").orderBy("name").get().await()
                suppliers = snapshot.toObjects(Supplier::class.java)
                isLoading = false
            } catch (e: Exception) {
                Log.e("Firebase", "Error fetching suppliers", e)
                isLoading = false
                errorMessage = "Error al cargar proveedores: ${e.message}"
            }
        }
    }

    val onEditSupplier: (Supplier) -> Unit = { updatedSupplier ->
        isLoading = true
        scope.launch(Dispatchers.IO) {
            try {
                val docId = updatedSupplier.documentId
                if (docId != null) {
                    firestore.collection("Supplier").document(docId).set(updatedSupplier).await()
                    launch(Dispatchers.Main) {
                        Toast.makeText(context, "Proveedor actualizado", Toast.LENGTH_SHORT).show()
                        fetchSuppliers()
                        screenState = SupplierScreenState.LIST
                        selectedSupplier = null
                    }
                } else {
                    launch(Dispatchers.Main) { Toast.makeText(context, "ID inválido", Toast.LENGTH_SHORT).show() }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { errorMessage = "Error al actualizar: ${e.message}" }
            } finally {
                isLoading = false
            }
        }
    }

    val onDeleteSupplier: (Supplier) -> Unit = { supplierToDelete ->
        isLoading = true
        scope.launch(Dispatchers.IO) {
            try {
                val docId = supplierToDelete.documentId
                if (docId != null) {
                    firestore.collection("Supplier").document(docId).delete().await()
                    launch(Dispatchers.Main) {
                        Toast.makeText(context, "Proveedor eliminado", Toast.LENGTH_SHORT).show()
                        fetchSuppliers()
                        screenState = SupplierScreenState.LIST
                        selectedSupplier = null
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) { errorMessage = "Error al eliminar: ${e.message}" }
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { fetchSuppliers() }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else {
        when (screenState) {
            SupplierScreenState.LIST -> SupplierListView(
                suppliers = suppliers,
                onSelect = { supplier ->
                    selectedSupplier = supplier
                    screenState = SupplierScreenState.EDIT
                },
                onNavigateToRegister = navigateToRegister,
                errorMessage = errorMessage
            )
            SupplierScreenState.EDIT -> selectedSupplier?.let { supplier ->
                SupplierEditView(
                    supplier = supplier,
                    onEdit = onEditSupplier,
                    onDeleteConfirmed = { screenState = SupplierScreenState.DELETE },
                    onBack = { screenState = SupplierScreenState.LIST }
                )
            }
            SupplierScreenState.DELETE -> selectedSupplier?.let { supplier ->
                SupplierDeleteView(
                    supplier = supplier,
                    onDelete = onDeleteSupplier,
                    onCancel = { screenState = SupplierScreenState.EDIT }
                )
            }
        }
    }
}

@Composable
private fun SupplierListView(
    suppliers: List<Supplier>,
    onSelect: (Supplier) -> Unit,
    onNavigateToRegister: () -> Unit,
    errorMessage: String
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToRegister, shape = CircleShape) {
                Icon(Icons.Default.Add, contentDescription = "Registrar")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                "Gestión de Proveedores",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 16.dp)
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
            }

            if (suppliers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay proveedores registrados.", fontSize = 16.sp, color = Color.Gray)
                }
            } else {
                LazyColumn {
                    items(suppliers, key = { it.documentId ?: it.name }) { supplier ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onSelect(supplier) },
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(supplier.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("Contacto: ${supplier.contactPerson}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                                }
                                Icon(Icons.Default.ArrowBack, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SupplierEditView(
    supplier: Supplier,
    onEdit: (Supplier) -> Unit,
    onDeleteConfirmed: (Supplier) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(supplier.name) }
    var contactPerson by remember { mutableStateOf(supplier.contactPerson) }
    var phoneNumber by remember { mutableStateOf(supplier.phoneNumber) }
    var email by remember { mutableStateOf(supplier.email) }
    var address by remember { mutableStateOf(supplier.address) }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Proveedor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Card(
                modifier = Modifier.fillMaxWidth(0.9f).align(Alignment.Center),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ID: ${supplier.documentId?.take(6)}...", fontWeight = FontWeight.Medium, color = Color.Gray)
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, label = { Text("Persona de Contacto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("Teléfono") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            onEdit(supplier.copy(
                                name = name,
                                contactPerson = contactPerson,
                                phoneNumber = phoneNumber,
                                email = email,
                                address = address
                            ))
                        },
                        modifier = Modifier.fillMaxWidth().height(55.dp)
                    ) {
                        Text("Guardar Cambios", fontSize = 16.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { onDeleteConfirmed(supplier) },
                        modifier = Modifier.fillMaxWidth().height(55.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar Proveedor", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplierDeleteView(
    supplier: Supplier,
    onDelete: (Supplier) -> Unit,
    onCancel: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier.fillMaxWidth(0.9f),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Confirmar Eliminación", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(16.dp))

                    Text(
                        "¿Seguro que quieres eliminar permanentemente al proveedor ${supplier.name}?",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Cancelar") }

                        Spacer(Modifier.width(16.dp))

                        Button(
                            onClick = { onDelete(supplier) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}
