package com.example.practicasonidosimagenes.ui.theme.screens.brand

// Esta es la única clase que necesitas para Firebase
data class Brand(
    val documentId: String? = null, // ID único de Firestore (String)
    val name: String = "",
    val description: String = ""
)