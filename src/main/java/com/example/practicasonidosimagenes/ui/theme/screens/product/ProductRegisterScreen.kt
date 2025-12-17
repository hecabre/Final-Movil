package com.example.practicasonidosimagenes.ui.theme.screens.product

import android.Manifest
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.practicasonidosimagenes.ui.scanner.BarcodeScannerScreen
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.example.practicasonidosimagenes.ui.theme.screens.brand.Brand
import com.example.practicasonidosimagenes.ui.theme.screens.providers.Supplier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductRegisterScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance().reference

    // Estados de formulario
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // Datos de Firestore
    var brands by remember { mutableStateOf<List<Brand>>(emptyList()) }
    var suppliers by remember { mutableStateOf<List<Supplier>>(emptyList()) }
    var selectedBrand by remember { mutableStateOf<Brand?>(null) }
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }

    // Estados de UI
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showScanner by remember { mutableStateOf(false) }
    var showImageOptions by remember { mutableStateOf(false) }
    var brandExpanded by remember { mutableStateOf(false) }
    var supplierExpanded by remember { mutableStateOf(false) }

    // VALIDACIÓN: El botón se activa solo si estos campos no están vacíos
    val isFormValid = name.isNotBlank() &&
            price.isNotBlank() &&
            selectedBrand != null &&
            selectedSupplier != null &&
            imageUri != null &&
            barcode.isNotBlank()

    LaunchedEffect(Unit) {
        try {
            val brandsTask = firestore.collection("brands").get().await()
            val suppliersTask = firestore.collection("Supplier").get().await()
            brands = brandsTask.toObjects(Brand::class.java)
            suppliers = suppliersTask.toObjects(Supplier::class.java)
        } catch (e: Exception) {
            errorMessage = "Error al cargar datos base."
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
                title = { Text("Nuevo Producto", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECCIÓN DE IMAGEN
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = if (imageUri == null) 2.dp else 0.dp,
                        color = if (imageUri == null) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.Transparent,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable { showImageOptions = true },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Foto requerida", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // MARCA Y PROVEEDOR
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(
                    expanded = brandExpanded,
                    onExpandedChange = { brandExpanded = !brandExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedBrand?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Marca *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(brandExpanded) },
                        modifier = Modifier.menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = brandExpanded, onDismissRequest = { brandExpanded = false }) {
                        brands.forEach { brand ->
                            DropdownMenuItem(text = { Text(brand.name) }, onClick = { selectedBrand = brand; brandExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = supplierExpanded,
                    onExpandedChange = { supplierExpanded = !supplierExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedSupplier?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Proveedor *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(supplierExpanded) },
                        modifier = Modifier.menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = supplierExpanded, onDismissRequest = { supplierExpanded = false }) {
                        suppliers.forEach { supplier ->
                            DropdownMenuItem(text = { Text(supplier.name) }, onClick = { selectedSupplier = supplier; supplierExpanded = false })
                        }
                    }
                }
            }

            // DETALLES
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre del Producto *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.ShoppingBag, null) }
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) price = it },
                    label = { Text("Precio *") },
                    modifier = Modifier.weight(0.4f),
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Código *") },
                    modifier = Modifier.weight(0.6f),
                    trailingIcon = {
                        IconButton(onClick = { showScanner = true }) {
                            Icon(Icons.Default.QrCodeScanner, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp)
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(16.dp))

            // BOTÓN CON VALIDACIÓN
            Button(
                onClick = {
                    isSaving = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            var imageUrl: String? = null
                            imageUri?.let { uri ->
                                val ref = storage.child("products/${System.currentTimeMillis()}.jpg")
                                ref.putFile(uri).await()
                                imageUrl = ref.downloadUrl.await().toString()
                            }

                            firestore.collection("products").add(mapOf(
                                "brandId" to selectedBrand?.documentId,
                                "supplierId" to selectedSupplier?.documentId,
                                "name" to name,
                                "price" to (price.toDoubleOrNull() ?: 0.0),
                                "description" to description,
                                "barcode" to barcode,
                                "imageUrl" to imageUrl,
                                "createdAt" to System.currentTimeMillis()
                            )).await()

                            launch(Dispatchers.Main) {
                                Toast.makeText(context, "Producto Guardado", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isSaving = false
                                errorMessage = "Error: ${e.message}"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = isFormValid && !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (isFormValid) "Guardar Producto" else "Complete todos los campos (*)")
                }
            }
        }
    }

    // Diálogo de Imagen
    if (showImageOptions) {
        AlertDialog(
            onDismissRequest = { showImageOptions = false },
            title = { Text("Imagen del producto") },
            text = { Text("Selecciona una opción para añadir la foto.") },
            confirmButton = {
                TextButton(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA); showImageOptions = false }) { Text("Cámara") }
            },
            dismissButton = {
                TextButton(onClick = { galleryLauncher.launch("image/*"); showImageOptions = false }) { Text("Galería") }
            }
        )
    }

    // Escáner
    if (showScanner) {
        Dialog(onDismissRequest = { showScanner = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                BarcodeScannerScreen(
                    onBarcodeDetected = { barcode = it; showScanner = false },
                    onError = { errorMessage = it; showScanner = false }
                )
                IconButton(onClick = { showScanner = false }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }
            }
        }
    }
}