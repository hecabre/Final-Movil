package com.example.practicasonidosimagenes.ui.theme.screens.product

interface RealProduct {
    val id: String
    val brandId: String?
    val supplierId: String?
    val name: String?
    val price: Double?
    val createdAt: Long? // Cambiado de String? a Long?
    val description: String?
    val barcode: String?
    val imageUrl: String?
}

data class RealProductImpl(
    override var id: String = "",
    override var brandId: String? = null,
    override var supplierId: String? = null,
    override var name: String? = null,
    override var price: Double? = 0.0,
    override var createdAt: Long? = null, // Cambiado de String? a Long?
    override var description: String? = null,
    override var barcode: String? = null,
    override var imageUrl: String? = null
) : RealProduct {
    // Constructor vacío requerido por Firebase
    constructor() : this("")
}