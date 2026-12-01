package org.utl.cafeteriarulos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.utl.cafeteriarulos.database.DatabaseHelper
import org.utl.cafeteriarulos.network.RetrofitClient
import org.utl.cafeteriarulos.ui.navigation.AppNavigation
import org.utl.cafeteriarulos.ui.theme.CafeteriaRulosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CafeteriaRulosTheme {
                val dbHelper = remember { DatabaseHelper(applicationContext) }

                LaunchedEffect(Unit) {
                    if (!dbHelper.tieneProductos()) {
                        withContext(Dispatchers.IO) {
                            try {
                                val respCafe = RetrofitClient.api.getCoffees()
                                respCafe.drinks?.let {
                                    dbHelper.insertarBebidasDesdeApi(it, precioBase = 55.0)
                                }

                                val respChocolate = RetrofitClient.api.getChocolates()
                                respChocolate.drinks?.let {
                                    dbHelper.insertarBebidasDesdeApi(it, precioBase = 62.0)
                                }

                                val respPostres = RetrofitClient.api.getDesserts()
                                respPostres.meals?.let {
                                    dbHelper.insertarAlimentosDesdeApi(it, precioBase = 68.0)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            } finally {
                                dbHelper.cargarRespaldoSampleApi()
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(dbHelper = dbHelper)
                }
            }
        }
    }
}