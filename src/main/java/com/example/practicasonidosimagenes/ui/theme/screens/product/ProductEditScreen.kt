package com.example.practicasonidosimagenes.ui.theme.screens.product

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.FileProvider
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.practicasonidosimagenes.ui.scanner.BarcodeScannerScreen
import com.example.practicasonidosimagenes.ui.theme.screens.brand.Brand
import com.example.practicasonidosimagenes.ui.theme.screens.providers.Supplier
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditScreen(navController: NavController, productId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance().reference

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var currentImageUrl by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showScanner by remember { mutableStateOf(false) }
    var showImageOptions by remember { mutableStateOf(false) }

    var brands by remember { mutableStateOf<List<Brand>>(emptyList()) }
    var suppliers by remember { mutableStateOf<List<Supplier>>(emptyList()) }
    var selectedBrand by remember { mutableStateOf<Brand?>(null) }
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }
    var brandExpanded by remember { mutableStateOf(false) }
    var supplierExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(productId) {
        try {
            brands = firestore.collection("brands").get().await().toObjects(Brand::class.java)
            suppliers = firestore.collection("Supplier").get().await().toObjects(Supplier::class.java)

            val doc = firestore.collection("products").document(productId).get().await()
            if (doc.exists()) {
                name = doc.getString("name") ?: ""
                price = doc.get("price")?.toString() ?: "0.0"
                description = doc.getString("description") ?: ""
                barcode = doc.getString("barcode") ?: ""
                currentImageUrl = doc.getString("imageUrl")

                // CORRECCIÓN: Leer brandId y supplierId como String directamente
                val bId = doc.getString("brandId") ?: ""
                val sId = doc.getString("supplierId") ?: ""

                selectedBrand = brands.find { it.documentId == bId }
                selectedSupplier = suppliers.find { it.documentId == sId }
            }
            isLoading = false
        } catch (e: Exception) {
            errorMessage = "Error al cargar: ${e.message}"
            isLoading = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) {
        it?.let { imageUri = saveBitmapToCache(context, it) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) cameraLauncher.launch(null)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Editar Producto") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Imagen
                Box(
                    modifier = Modifier.size(150.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(16.dp)).background(Color.LightGray).clickable { showImageOptions = true },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(model = imageUri ?: currentImageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }

                // Selección de Marca y Proveedor
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(expanded = brandExpanded, onExpandedChange = { brandExpanded = !brandExpanded }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = selectedBrand?.name ?: "", onValueChange = {}, readOnly = true, label = { Text("Marca") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(brandExpanded) }, modifier = Modifier.menuAnchor())
                        ExposedDropdownMenu(expanded = brandExpanded, onDismissRequest = { brandExpanded = false }) {
                            brands.forEach { brand -> DropdownMenuItem(text = { Text(brand.name) }, onClick = { selectedBrand = brand; brandExpanded = false }) }
                        }
                    }
                    ExposedDropdownMenuBox(expanded = supplierExpanded, onExpandedChange = { supplierExpanded = !supplierExpanded }, modifier = Modifier.weight(1f)) {
                        OutlinedTextField(value = selectedSupplier?.name ?: "", onValueChange = {}, readOnly = true, label = { Text("Proveedor") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(supplierExpanded) }, modifier = Modifier.menuAnchor())
                        ExposedDropdownMenu(expanded = supplierExpanded, onDismissRequest = { supplierExpanded = false }) {
                            suppliers.forEach { supplier -> DropdownMenuItem(text = { Text(supplier.name) }, onClick = { selectedSupplier = supplier; supplierExpanded = false }) }
                        }
                    }
                }

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Precio") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = barcode, onValueChange = { barcode = it }, label = { Text("Código") }, modifier = Modifier.weight(1f), trailingIcon = { IconButton(onClick = { showScanner = true }) { Icon(Icons.Default.QrCodeScanner, null) } })
                }

                Button(
                    onClick = {
                        isSaving = true
                        scope.launch(Dispatchers.IO) {
                            try {
                                var finalUrl = currentImageUrl
                                imageUri?.let { uri ->
                                    val ref = storage.child("products/${System.currentTimeMillis()}.jpg")
                                    ref.putFile(uri).await()
                                    finalUrl = ref.downloadUrl.await().toString()
                                }

                                firestore.collection("products").document(productId).update(mapOf(
                                    "brandId" to (selectedBrand?.documentId ?: ""),
                                    "supplierId" to (selectedSupplier?.documentId ?: ""),
                                    "name" to name,
                                    "price" to (price.toDoubleOrNull() ?: 0.0),
                                    "description" to description,
                                    "barcode" to barcode,
                                    "imageUrl" to finalUrl
                                )).await()

                                launch(Dispatchers.Main) {
                                    Toast.makeText(context, "Actualizado", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                }
                            } catch (e: Exception) {
                                launch(Dispatchers.Main) { isSaving = false; errorMessage = e.message ?: "Error" }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !isSaving
                ) {
                    if (isSaving) CircularProgressIndicator(color = Color.White) else Text("Guardar Cambios")
                }
            }
        }
    }

    if (showImageOptions) {
        AlertDialog(onDismissRequest = { showImageOptions = false }, title = { Text("Imagen") }, text = { Text("Selecciona origen") },
            confirmButton = { TextButton(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA); showImageOptions = false }) { Text("Cámara") } },
            dismissButton = { TextButton(onClick = { galleryLauncher.launch("image/*"); showImageOptions = false }) { Text("Galería") } })
    }

    if (showScanner) {
        Dialog(onDismissRequest = { showScanner = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                BarcodeScannerScreen(onBarcodeDetected = { barcode = it; showScanner = false }, onError = { showScanner = false })
            }
        }
    }
}
// ESTA FUNCIÓN VA AL FINAL DEL ARCHIVO, FUERA DEL @Composable
fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri {
    val file = File(context.cacheDir, "edit_${System.currentTimeMillis()}.jpg")
    file.outputStream().use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
    }
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
}