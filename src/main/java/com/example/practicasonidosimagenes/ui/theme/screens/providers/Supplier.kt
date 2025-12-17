package com.example.practicasonidosimagenes.ui.theme.screens.providers

import com.google.firebase.firestore.DocumentId

data class Supplier(
    @DocumentId
    val documentId: String? = null,
    val name: String = "",
    val contactPerson: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
