package com.example.practicasonidosimagenes.ui.theme.screens.providers

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupplierRegisterScreen(navController: NavController) {
    // Estados de los campos
    var name by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    // Lógica de validación: El botón solo se activa si TODOS los campos tienen texto
    val isFormValid = name.isNotBlank() &&
            contactPerson.isNotBlank() &&
            phoneNumber.isNotBlank() &&
            email.isNotBlank() &&
            address.isNotBlank()

    // Estados de UI
    var isLoading by remember { mutableStateOf(false) }

    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nuevo Proveedor", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = "Todos los campos son obligatorios para habilitar el registro.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isFormValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nombre de la Empresa",
                icon = Icons.Default.Business
            )

            CustomTextField(
                value = contactPerson,
                onValueChange = { contactPerson = it },
                label = "Persona de contacto",
                icon = Icons.Default.Person
            )

            CustomTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = "Teléfono",
                icon = Icons.Default.Phone,
                keyboardType = KeyboardType.Phone
            )

            CustomTextField(
                value = email,
                onValueChange = { email = it },
                label = "Correo electrónico",
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            CustomTextField(
                value = address,
                onValueChange = { address = it },
                label = "Dirección física",
                icon = Icons.Default.LocationOn
            )

            Spacer(Modifier.height(40.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                // EL BOTÓN SE ACTIVA SOLO SI EL FORMULARIO ES VÁLIDO Y NO ESTÁ CARGANDO
                enabled = isFormValid && !isLoading,
                onClick = {
                    isLoading = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            val snapshot = firestore.collection("Supplier").get().await()
                            val newId = snapshot.size() + 1

                            val supplierData = hashMapOf(
                                "id" to newId,
                                "name" to name,
                                "contactPerson" to contactPerson,
                                "phoneNumber" to phoneNumber,
                                "email" to email,
                                "address" to address,
                                "createdAt" to System.currentTimeMillis()
                            )

                            firestore.collection("Supplier").add(supplierData).await()

                            launch(Dispatchers.Main) {
                                Toast.makeText(context, "Proveedor guardado con éxito", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isLoading = false
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        if (isFormValid) "Registrar Proveedor" else "Complete todos los campos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}