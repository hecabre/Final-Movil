
package com.example.practicasonidosimagenes.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String = "",         // Valor por defecto añadido
    val passwordHash: String = "",     // Valor por defecto añadido
    val role: String = "user",
    val createdAt: Timestamp = Timestamp.now(),
    val displayName: String? = null,
    val email: String? = null
) {
    // Firebase necesita esto internamente cuando usa toObject()
    constructor() : this(0, "", "", "user", Timestamp.now(), null, null)
}