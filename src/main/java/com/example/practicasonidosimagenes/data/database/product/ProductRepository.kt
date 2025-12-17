package com.example.practicasonidosimagenes.data.database.product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.example.practicasonidosimagenes.ui.theme.screens.product.RealProduct
class ProductRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val collectionName = "Products"

    // Guardar producto en Firestore
    suspend fun addProduct(product: RealProduct) {
        try {
            firestore.collection(collectionName)
                .add(product)
                .await()
        } catch (e: Exception) {
            throw Exception("No se pudo guardar el producto: ${e.message}")
        }
    }

    // Obtener todos los productos
    suspend fun getAllProducts(): List<RealProduct> {
        val snapshot = firestore.collection(collectionName)
            .get()
            .await()

        return snapshot.documents.mapNotNull { it.toObject(RealProduct::class.java) }
    }
}
