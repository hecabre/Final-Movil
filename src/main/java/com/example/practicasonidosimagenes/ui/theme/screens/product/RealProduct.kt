package com.example.practicasonidosimagenes.ui.theme.screens.product

interface RealProduct {
    val id: String
    val brandId: String?     // Agregamos ?
    val supplierId: String?  // Agregamos ?
    val name: String?
    val price: Double?
    val createdAt: String?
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
    override var createdAt: String? = null,
    override var description: String? = null,
    override var barcode: String? = null,
    override var imageUrl: String? = null
) : RealProduct {
    constructor() : this("")
}