package com.example.practicasonidosimagenes.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val role: String = "user",
    val createdAt: Timestamp = Timestamp.now(),
    val displayName: String? = null,
    val email: String? = null
)
