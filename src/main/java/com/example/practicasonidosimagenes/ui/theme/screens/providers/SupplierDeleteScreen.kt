package com.example.practicasonidosimagenes.ui.theme.screens.providers

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SupplierDeleteScreen(navController: NavController, documentId: String) {
    val firestore = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    var isDeleting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            if (!isDeleting) navController.popBackStack()
        },
        icon = {
            // El error desaparece al tener las importaciones correctas de Icons.Filled
            Icon(
                imageVector = Icons.Default.DeleteForever,
                contentDescription = "Eliminar",
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(text = "¿Eliminar proveedor?")
        },
        text = {
            Text(text = "Esta acción es permanente y no se puede deshacer. Todos los datos asociados se perderán.")
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                enabled = !isDeleting,
                onClick = {
                    isDeleting = true
                    firestore.collection("Supplier").document(documentId).delete()
                        .addOnSuccessListener {
                            isDeleting = false
                            Toast.makeText(context, "Eliminado correctamente", Toast.LENGTH_SHORT).show()
                            // Regresa a la lista limpiando el stack
                            navController.navigate("supplier_list") {
                                popUpTo("supplier_list") { inclusive = true }
                            }
                        }
                        .addOnFailureListener { e ->
                            isDeleting = false
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Eliminar")
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                enabled = !isDeleting
            ) {
                Text("Cancelar")
            }
        }
    )
}