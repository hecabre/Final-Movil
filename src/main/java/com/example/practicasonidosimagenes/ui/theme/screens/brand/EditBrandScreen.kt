package com.example.practicasonidosimagenes.ui.theme.screens.brand
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandEditScreen(navController: NavController, documentId: String) {
    val firestore = FirebaseFirestore.getInstance()
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isProcessing by remember { mutableStateOf(false) }

    LaunchedEffect(documentId) {
        firestore.collection("brands").document(documentId).get()
            .addOnSuccessListener { doc ->
                name = doc.getString("name") ?: ""
                description = doc.getString("description") ?: ""
                isLoading = false
            }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Editar Marca") }) }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(Modifier.padding(padding).padding(24.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        isProcessing = true
                        firestore.collection("brands").document(documentId)
                            .update("name", name, "description", description)
                            .addOnSuccessListener { navController.popBackStack() }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !isProcessing
                ) {
                    Text("Guardar Cambios")
                }

                TextButton(
                    onClick = {
                        isProcessing = true
                        firestore.collection("brands").document(documentId).delete()
                            .addOnSuccessListener { navController.popBackStack() }
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar Marca")
                }
            }
        }
    }
}
