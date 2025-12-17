package com.example.practicasonidosimagenes.ui.theme.screens.product

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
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
import java.util.UUID

// ---------- URI TEMPORAL PARA CÁMARA ----------
fun createTempPictureUri(context: Context): Uri {
    val file = File(
        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
        "temp_image_${UUID.randomUUID()}.jpg"
    )
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductRegisterScreen(navController: NavController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val firestore = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance().reference

    // ---------- FORM ----------
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var tempUri by remember { mutableStateOf<Uri?>(null) }

    var brands by remember { mutableStateOf<List<Brand>>(emptyList()) }
    var suppliers by remember { mutableStateOf<List<Supplier>>(emptyList()) }

    var selectedBrand by remember { mutableStateOf<Brand?>(null) }
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }

    var brandExpanded by remember { mutableStateOf(false) }
    var supplierExpanded by remember { mutableStateOf(false) }

    var showScanner by remember { mutableStateOf(false) }
    var showImageOptions by remember { mutableStateOf(false) }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val isFormValid =
        name.isNotBlank() &&
                price.isNotBlank() &&
                barcode.isNotBlank() &&
                selectedBrand != null &&
                selectedSupplier != null &&
                imageUri != null

    // ---------- CARGA FIRESTORE ----------
    LaunchedEffect(Unit) {
        try {
            brands = firestore.collection("brands").get().await()
                .toObjects(Brand::class.java)

            suppliers = firestore.collection("Supplier").get().await()
                .toObjects(Supplier::class.java)
        } catch (e: Exception) {
            errorMessage = "Error al cargar datos"
        }
    }

    // ---------- LAUNCHERS ----------
    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
            imageUri = it
        }

    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) imageUri = tempUri
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                val uri = createTempPictureUri(context)
                tempUri = uri
                cameraLauncher.launch(uri)
            } else {
                Toast.makeText(context, "Permiso de cámara requerido", Toast.LENGTH_SHORT).show()
            }
        }

    // ---------- UI ----------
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
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ---------- IMAGEN ----------
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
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
                        Icon(Icons.Default.AddAPhoto, null)
                        Text("Foto requerida")
                    }
                }
            }

            // ---------- DROPDOWNS ----------
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {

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
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(brandExpanded)
                        },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = brandExpanded,
                        onDismissRequest = { brandExpanded = false }
                    ) {
                        brands.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name) },
                                onClick = {
                                    selectedBrand = it
                                    brandExpanded = false
                                }
                            )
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
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(supplierExpanded)
                        },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = supplierExpanded,
                        onDismissRequest = { supplierExpanded = false }
                    ) {
                        suppliers.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name) },
                                onClick = {
                                    selectedSupplier = it
                                    supplierExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // ---------- CAMPOS ----------
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre *") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                OutlinedTextField(
                    value = price,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) price = it },
                    label = { Text("Precio *") },
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(0.4f)
                )

                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Código *") },
                    trailingIcon = {
                        IconButton(onClick = { showScanner = true }) {
                            Icon(Icons.Default.QrCodeScanner, null)
                        }
                    },
                    modifier = Modifier.weight(0.6f)
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            }

            // ---------- GUARDAR ----------
            Button(
                enabled = isFormValid && !isSaving,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                onClick = {
                    isSaving = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            val imageRef = storage.child("products/${UUID.randomUUID()}.jpg")
                            imageRef.putFile(imageUri!!).await()
                            val imageUrl = imageRef.downloadUrl.await().toString()

                            firestore.collection("products").add(
                                mapOf(
                                    "name" to name,
                                    "price" to price.toDouble(),
                                    "description" to description,
                                    "barcode" to barcode,
                                    "brandId" to selectedBrand!!.documentId,
                                    "supplierId" to selectedSupplier!!.documentId,
                                    "imageUrl" to imageUrl,
                                    "createdAt" to System.currentTimeMillis()
                                )
                            ).await()

                            launch(Dispatchers.Main) {
                                Toast.makeText(context, "Producto guardado", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isSaving = false
                                errorMessage = e.message ?: "Error"
                            }
                        }
                    }
                }
            ) {
                if (isSaving) CircularProgressIndicator(Modifier.size(24.dp))
                else Text("Guardar Producto")
            }
        }
    }

    // ---------- DIALOG IMAGEN ----------
    if (showImageOptions) {
        AlertDialog(
            onDismissRequest = { showImageOptions = false },
            title = { Text("Imagen del producto") },
            confirmButton = {
                TextButton(onClick = {
                    showImageOptions = false
                    val hasPermission =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {
                        val uri = createTempPictureUri(context)
                        tempUri = uri
                        cameraLauncher.launch(uri)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Text("Cámara")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageOptions = false
                    galleryLauncher.launch("image/*")
                }) {
                    Text("Galería")
                }
            }
        )
    }

    // ---------- ESCÁNER (NO TOCADO) ----------
    if (showScanner) {
        Dialog(
            onDismissRequest = { showScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                BarcodeScannerScreen(
                    onBarcodeDetected = { scanned ->
                        barcode = scanned
                        showScanner = false
                    }
                )
            }
        }
    }
}
