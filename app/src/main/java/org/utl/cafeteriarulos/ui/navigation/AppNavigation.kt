package org.utl.cafeteriarulos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.utl.cafeteriarulos.database.DatabaseHelper
import org.utl.cafeteriarulos.models.Usuario
import org.utl.cafeteriarulos.ui.screens.AdminScreen
import org.utl.cafeteriarulos.ui.screens.EmpleadoScreen
import org.utl.cafeteriarulos.ui.screens.LoginScreen
import org.utl.cafeteriarulos.ui.screens.RegistroAdminScreen

@Composable
fun AppNavigation(dbHelper: DatabaseHelper) {
    val navController = rememberNavController()
    var usuarioActual by remember { mutableStateOf<Usuario?>(null) }

    val startDestination = if (dbHelper.existeAdministrador()) "login" else "registro_admin"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("registro_admin") {
            RegistroAdminScreen(
                dbHelper = dbHelper,
                onAdminRegistrado = { nuevoAdmin ->
                    usuarioActual = nuevoAdmin
                    navController.navigate("admin") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onIrALogin = {
                    navController.navigate("login")
                }
            )
        }

        composable("login") {
            LoginScreen(
                dbHelper = dbHelper,
                onLoginSuccess = { user ->
                    usuarioActual = user
                    val destino = if (user.rol == "ADMIN") "admin" else "empleado"
                    navController.navigate(destino) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onVolverRegistro = {
                    if (!navController.popBackStack()) {
                        navController.navigate("registro_admin")
                    }
                }
            )
        }

        composable("admin") {
            val admin = usuarioActual ?: Usuario(0, "Admin", "admin", "ADMIN")
            AdminScreen(
                dbHelper = dbHelper,
                nombreAdmin = admin.nombre,
                onIrAComandas = {
                    navController.navigate("empleado")
                },
                onCerrarSesion = {
                    usuarioActual = null
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCuentaEliminada = {
                    usuarioActual = null
                    navController.navigate("registro_admin") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("empleado") {
            val user = usuarioActual ?: Usuario(0, "Personal", "empleado", "EMPLEADO")
            EmpleadoScreen(
                dbHelper = dbHelper,
                usuario = user,
                onVolverAdmin = if (user.rol == "ADMIN") {
                    { navController.popBackStack() }
                } else {
                    null
                },
                onCerrarSesion = {
                    usuarioActual = null
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}