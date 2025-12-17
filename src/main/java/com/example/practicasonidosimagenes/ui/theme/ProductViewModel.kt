package com.example.practicasonidosimagenes.ui.theme

import android.app.Application
import androidx.lifecycle.*
import com.example.practicasonidosimagenes.data.*
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt

class UserViewModel(app: Application) : AndroidViewModel(app) {

    private val repository: UserRepository

    private val _loggedUser = MutableLiveData<User?>(null)
    val loggedUser: LiveData<User?> = _loggedUser

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    init {
        val dao = UserDatabase.getDatabase(app).userDao()
        repository = UserRepository(dao)
    }

    fun login(username: String, password: String, onResult: (Boolean, Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val user = repository.findUser(username)

                if (user == null) {
                    onResult(false, true) // Nuevo usuario
                    return@launch
                }

                val passwordValid = BCrypt.checkpw(password, user.passwordHash)

                if (passwordValid) {
                    _loggedUser.value = user
                    onResult(true, false) // Login exitoso
                } else {
                    onResult(false, false) // Contraseña incorrecta
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Error al hacer login: ${e.message}"
            }
        }
    }

    fun register(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.registerUser(username, password)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Error al registrar: ${e.message}"
            }
        }
    }

    class Factory(private val app: Application) :
        ViewModelProvider.AndroidViewModelFactory(app) {

        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return UserViewModel(app) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
