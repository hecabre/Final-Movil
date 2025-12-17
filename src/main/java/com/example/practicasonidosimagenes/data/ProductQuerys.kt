package com.example.practicasonidosimagenes.data

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.mindrot.jbcrypt.BCrypt

class UserRepository(private val dao: UserDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collectionName = "User"

    suspend fun findUser(username: String): User? {
        val localUser = dao.findUser(username)
        if (localUser != null) return localUser

        val snapshot = firestore.collection(collectionName)
            .whereEqualTo("username", username)
            .get()
            .await()

        if (!snapshot.isEmpty) {
            val user = snapshot.documents[0].toObject(User::class.java)
            // Guardar localmente
            if (user != null) dao.insertUser(user)
            return user
        }

        return null
    }

    // Registrar usuario nuevo
    suspend fun registerUser(username: String, password: String, displayName: String? = null, email: String? = null) {
        val existing = findUser(username)
        if (existing != null) throw Exception("El usuario ya existe")

        // Hashear contraseña
        val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12))

        val user = User(
            id = 0,
            username = username,
            passwordHash = hashedPassword,
            role = "user",
            createdAt = Timestamp.now(),
            displayName = displayName,
            email = email
        )

        // Guardar localmente
        dao.insertUser(user)

        // Guardar en Firestore
        firestore.collection(collectionName)
            .add(user)
            .await()
    }

    // Login de usuario
    suspend fun loginUser(username: String, password: String): Boolean {
        val user = findUser(username) ?: return false
        return BCrypt.checkpw(password, user.passwordHash)
    }
}
