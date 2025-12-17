package com.example.practicasonidosimagenes.data

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import org.mindrot.jbcrypt.BCrypt

class UserRepository(private val dao: UserDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collectionName = "User"

    suspend fun findUser(username: String): User? {
        return try {
            // 1. Intentar localmente
            val localUser = dao.findUser(username)
            if (localUser != null) {
                Log.d("UserRepository", "Usuario encontrado en Room")
                return localUser
            }

            // 2. Si no está, buscar en Firebase (Forzando servidor para usuarios nuevos)
            Log.d("UserRepository", "Buscando en Firebase...")
            val snapshot = firestore.collection(collectionName)
                .whereEqualTo("username", username)
                .get()
                .await()

            if (!snapshot.isEmpty) {
                val user = snapshot.documents[0].toObject(User::class.java)
                if (user != null) {
                    dao.insertUser(user) // Guardar en local para futuros logins
                    return user
                }
            }
            null
        } catch (e: Exception) {
            Log.e("UserRepository", "Error buscando usuario: ${e.message}")
            null
        }
    }

    suspend fun registerUser(username: String, password: String, displayName: String? = null, email: String? = null) {
        // Limpiar espacios en blanco
        val cleanUsername = username.trim()

        val existing = findUser(cleanUsername)
        if (existing != null) throw Exception("El usuario ya existe")

        val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12))

        // Objeto para Room
        val userLocal = User(
            id = 0,
            username = cleanUsername,
            passwordHash = hashedPassword,
            role = "user",
            createdAt = Timestamp.now(),
            displayName = displayName,
            email = email
        )

        // Objeto para Firebase (Mapa limpio)
        val userFirebase = hashMapOf(
            "username" to cleanUsername,
            "passwordHash" to hashedPassword,
            "role" to "user",
            "createdAt" to Timestamp.now(),
            "displayName" to displayName,
            "email" to email
        )

        try {
            // Guardar en Firestore primero
            firestore.collection(collectionName)
                .add(userFirebase)
                .await()

            // Si Firestore tiene éxito, guardamos en Room
            dao.insertUser(userLocal)
            Log.d("UserRepository", "Registro exitoso en ambas DBs")
        } catch (e: Exception) {
            Log.e("UserRepository", "Fallo al registrar: ${e.message}")
            throw e
        }
    }

    suspend fun loginUser(username: String, password: String): Boolean {
        return try {
            val cleanUsername = username.trim()
            Log.d("UserRepository", "Intentando login para: $cleanUsername")

            val user = findUser(cleanUsername)

            if (user != null) {
                val match = BCrypt.checkpw(password, user.passwordHash)
                Log.d("UserRepository", "Resultado contraseña: $match")
                match
            } else {
                Log.e("UserRepository", "Login fallido: Usuario no encontrado")
                false
            }
        } catch (e: Exception) {
            Log.e("UserRepository", "Error en login: ${e.message}")
            false
        }
    }
}