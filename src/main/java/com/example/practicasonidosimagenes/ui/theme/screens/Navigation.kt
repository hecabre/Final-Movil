package com.example.practicasonidosimagenes.ui.theme.screens

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.practicasonidosimagenes.ui.theme.UserViewModel
import com.example.practicasonidosimagenes.ui.login.LoginScreen
import com.example.practicasonidosimagenes.ui.theme.screens.brand.*
import com.example.practicasonidosimagenes.ui.theme.screens.product.*
import com.example.practicasonidosimagenes.ui.theme.screens.providers.*
import com.example.practicasonidosimagenes.ui.theme.screens.sales.*

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: UserViewModel
) {
    NavHost(
        navController = navController,
        startDestination = "register"
    ) {
        /* ... Autenticación y Home se mantienen igual ... */
        composable("register") { RegisterScreen(navController, viewModel) }
        composable("login") { LoginScreen(navController, viewModel) }
        composable("home") { HomeScreen(navController) }

        /* =======================
           PRODUCTOS (Pendiente de refactorizar igual que Marcas)
        ======================== */
        composable("product_list") { ProductListScreen(navController) }
        composable("product_create") { ProductRegisterScreen(navController) }
        composable(
            route = "productEdit/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("productId") ?: ""
            ProductEditScreen(navController = navController, productId = id)
        }
        /* =======================
           PROVEEDORES (Ya corregido)
        ======================== */
        composable("supplier_list") {
            SupplierListScreen(navController) { navController.navigate("supplier_create") }
        }
        composable("supplier_create") { SupplierRegisterScreen(navController) }
        composable(
            route = "supplier_edit/{supplierId}",
            arguments = listOf(navArgument("supplierId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("supplierId") ?: ""
            SupplierEditScreen(navController, id)
        }

        /* =======================
           MARCAS (CORREGIDO PARA FIREBASE)
        ======================== */
        // 1. Listado de marcas
        composable("brand_list") {
            BrandListScreen(navController = navController)
        }

        // 2. Registro de marca
        composable("brand_register") {
            BrandRegisterScreen(navController = navController)
        }

        // 3. Edición de marca (Recibe ID por parámetro)
        composable(
            route = "brand_edit/{brandId}",
            arguments = listOf(navArgument("brandId") { type = NavType.StringType })
        ) { backStackEntry ->
            val brandId = backStackEntry.arguments?.getString("brandId") ?: ""
            BrandEditScreen(
                navController = navController,
                documentId = brandId
            )
        }

        /* =======================
           VENTAS
        ======================== */
        composable("sale_list") { SaleListScreen(navController) { } }
        composable("sale_create") {
            SaleRegisterScreen(userId = "USER_1", userName = "Cajero")
        }
        composable(
                route = "supplier_delete/{supplierId}",
        arguments = listOf(navArgument("supplierId") { type = NavType.StringType })
        ) { backStackEntry ->
        val id = backStackEntry.arguments?.getString("supplierId") ?: ""
        SupplierDeleteScreen(navController, id)
    }
    }
}