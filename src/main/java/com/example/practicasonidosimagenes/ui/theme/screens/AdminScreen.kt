package com.example.practicasonidosimagenes.ui.theme.screens

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun AdminScreen() {
    var username by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("user") }

    AdminPanelLayout(
        username = username,
        onUsernameChange = { username = it },
        role = role,
        onRoleChange = { role = it },
        onUpdateRoleClick = {
            println("Actualizar $username a rol $role")
        },
        onViewUsersClick = {
            println("Ver lista de usuarios")
        }
    )
}
