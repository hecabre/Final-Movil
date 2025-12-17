package com.example.practicasonidosimagenes.ui.theme.screens.providers
import androidx.compose.ui.graphics.Color
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Asumiendo que esta es la ruta para navegar a la eliminación
const val SUPPLIER_DELETE_ROUTE_BASE = "supplier_delete"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierEditScreen(navController: NavController, documentId: String) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // Carga real de Firebase
    LaunchedEffect(documentId) {
        firestore.collection("Supplier").document(documentId).get()
            .addOnSuccessListener { doc ->
                doc.toObject(Supplier::class.java)?.let {
                    name = it.name
                    contact = it.contactPerson
                    phone = it.phoneNumber
                    email = it.email
                    address = it.address
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Detalles") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Empresa") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contacto") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        isSaving = true
                        val data = mapOf(
                            "name" to name,
                            "contactPerson" to contact,
                            "phoneNumber" to phone,
                            "email" to email,
                            "address" to address
                        )
                        firestore.collection("Supplier").document(documentId).update(data)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Actualizado", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSaving && name.isNotBlank()
                ) {
                    if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Actualizar Proveedor")
                }

                TextButton(
                    onClick = { navController.navigate("$SUPPLIER_DELETE_ROUTE_BASE/$documentId") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar Registro")
                }
            }
        }
    }
}