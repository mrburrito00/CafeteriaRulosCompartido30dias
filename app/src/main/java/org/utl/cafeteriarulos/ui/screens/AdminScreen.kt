package org.utl.cafeteriarulos.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.utl.cafeteriarulos.database.DatabaseHelper
import org.utl.cafeteriarulos.database.SolicitudCancelacion
import org.utl.cafeteriarulos.models.Comanda
import org.utl.cafeteriarulos.models.Producto
import org.utl.cafeteriarulos.models.Usuario
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    dbHelper: DatabaseHelper,
    nombreAdmin: String,
    onIrAComandas: () -> Unit,
    onCerrarSesion: () -> Unit,
    onCuentaEliminada: () -> Unit = {}
) {
    val context = LocalContext.current
    var pestanaActual by rememberSaveable { mutableIntStateOf(0) }

    var listaProductos by remember { mutableStateOf(dbHelper.obtenerProductos(soloActivos = false)) }
    var listaUsuarios by remember { mutableStateOf(dbHelper.obtenerUsuarios()) }
    var listaVentasTurno by remember { mutableStateOf(dbHelper.obtenerVentasCobradas()) }
    var listaVentasCerradas by remember { mutableStateOf(dbHelper.obtenerVentasCerradas()) }
    var listaCancelaciones by remember { mutableStateOf(dbHelper.obtenerCancelacionesPendientes()) }
    var ticketsSinCobrar by remember { mutableIntStateOf(dbHelper.contarComandasAbiertas()) }
    var turnoAbierto by remember { mutableStateOf(dbHelper.estaTurnoAbierto()) }
    var fondoInicial by remember { mutableDoubleStateOf(dbHelper.obtenerFondoInicialTurno()) }

    var idProductoEnEdicion by rememberSaveable { mutableStateOf<Int?>(null) }
    var mostrarDialogoNuevoProducto by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoNuevoEmpleado by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoEliminarCuenta by rememberSaveable { mutableStateOf(false) }

    val productoEnEdicion = remember(idProductoEnEdicion, listaProductos) {
        listaProductos.find { it.id == idProductoEnEdicion }
    }

    fun recargarTodo() {
        listaProductos = dbHelper.obtenerProductos(soloActivos = false)
        listaUsuarios = dbHelper.obtenerUsuarios()
        listaVentasTurno = dbHelper.obtenerVentasCobradas()
        listaVentasCerradas = dbHelper.obtenerVentasCerradas()
        listaCancelaciones = dbHelper.obtenerCancelacionesPendientes()
        ticketsSinCobrar = dbHelper.contarComandasAbiertas()
        turnoAbierto = dbHelper.estaTurnoAbierto()
        fondoInicial = dbHelper.obtenerFondoInicialTurno()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (pestanaActual) {
                                0 -> "Ventas y Cancelaciones"
                                1 -> "Artículos e Inventario"
                                else -> "Equipo y Trabajadores"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Admin: $nombreAdmin",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                actions = {
                    FilledTonalButton(onClick = onIrAComandas) {
                        Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Abrir POS")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaActual == 0,
                    onClick = { recargarTodo(); pestanaActual = 0 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (listaCancelaciones.isNotEmpty()) {
                                    Badge { Text("${listaCancelaciones.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.BarChart, contentDescription = null)
                        }
                    },
                    label = { Text("Ventas") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 1,
                    onClick = { recargarTodo(); pestanaActual = 1 },
                    icon = { Icon(Icons.Default.Coffee, contentDescription = null) },
                    label = { Text("Artículos") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 2,
                    onClick = { recargarTodo(); pestanaActual = 2 },
                    icon = { Icon(Icons.Default.People, contentDescription = null) },
                    label = { Text("Empleados") }
                )
            }
        },
        floatingActionButton = {
            when (pestanaActual) {
                1 -> ExtendedFloatingActionButton(
                    onClick = { mostrarDialogoNuevoProducto = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nuevo Artículo") }
                )
                2 -> ExtendedFloatingActionButton(
                    onClick = { mostrarDialogoNuevoEmpleado = true },
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                    text = { Text("Agregar Trabajador") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (pestanaActual) {
                0 -> SeccionReportesVentas(
                    dbHelper = dbHelper,
                    turnoAbierto = turnoAbierto,
                    fondoInicial = fondoInicial,
                    ticketsSinCobrar = ticketsSinCobrar,
                    cancelacionesPendientes = listaCancelaciones,
                    ventasTurnoActual = listaVentasTurno,
                    ventasCerradas = listaVentasCerradas,
                    onAprobarCancelacion = { idCanc ->
                        dbHelper.aprobarCancelacion(idCanc)
                        recargarTodo()
                        Toast.makeText(context, "Artículo eliminado del ticket", Toast.LENGTH_SHORT).show()
                    },
                    onRechazarCancelacion = { idCanc ->
                        dbHelper.rechazarCancelacion(idCanc)
                        recargarTodo()
                        Toast.makeText(context, "Cancelación rechazada (se mantiene en ticket)", Toast.LENGTH_SHORT).show()
                    },
                    onAbrirTurno = { montoInicial ->
                        dbHelper.abrirNuevoTurno(montoInicial)
                        recargarTodo()
                        Toast.makeText(
                            context,
                            "Nuevo turno abierto con $${String.format(Locale.US, "%.2f", montoInicial)}",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onCerrarTurno = {
                        val cerrados = dbHelper.cerrarTurnoActual()
                        recargarTodo()
                        if (cerrados == -1) {
                            Toast.makeText(
                                context,
                                "No se puede cerrar: aún hay tickets abiertos sin cobrar",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Turno cerrado ($cerrados tickets archivados)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
                1 -> SeccionArticulosInventario(
                    productos = listaProductos,
                    onCambiarVisibilidad = { id, activo ->
                        dbHelper.cambiarVisibilidadProducto(id, activo)
                        recargarTodo()
                    },
                    onEditar = { idProductoEnEdicion = it.id }
                )
                2 -> SeccionGestionEmpleados(
                    usuarios = listaUsuarios,
                    onEliminarEmpleado = { id ->
                        dbHelper.eliminarUsuario(id)
                        recargarTodo()
                        Toast.makeText(context, "Trabajador eliminado", Toast.LENGTH_SHORT).show()
                    },
                    onSolicitarEliminarCuenta = {
                        mostrarDialogoEliminarCuenta = true
                    }
                )
            }
        }
    }

    if (mostrarDialogoNuevoProducto) {
        ProductoFormDialog(
            productoInicial = null,
            onDismiss = { mostrarDialogoNuevoProducto = false },
            onGuardar = { nuevoProducto ->
                dbHelper.insertarProducto(nuevoProducto)
                recargarTodo()
                mostrarDialogoNuevoProducto = false
                Toast.makeText(context, "Artículo agregado", Toast.LENGTH_SHORT).show()
            }
        )
    }

    productoEnEdicion?.let { prod ->
        ProductoFormDialog(
            productoInicial = prod,
            onDismiss = { idProductoEnEdicion = null },
            onGuardar = { productoEditado ->
                dbHelper.actualizarProducto(productoEditado)
                recargarTodo()
                idProductoEnEdicion = null
                Toast.makeText(context, "Artículo actualizado", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (mostrarDialogoNuevoEmpleado) {
        NuevoEmpleadoDialog(
            onDismiss = { mostrarDialogoNuevoEmpleado = false },
            onGuardar = { nombre, usuario, pass ->
                val creado = dbHelper.registrarUsuario(nombre, usuario, pass, "EMPLEADO")
                if (creado != null) {
                    recargarTodo()
                    mostrarDialogoNuevoEmpleado = false
                    Toast.makeText(context, "Trabajador registrado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Ese nombre de usuario ya existe", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (mostrarDialogoEliminarCuenta) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminarCuenta = false },
            title = { Text("¿Eliminar cuenta definitivamente?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Se borrará la cuenta del administrador, todos los empleados registrados, las comandas y el historial de ventas para que otra persona pueda configurar la app desde cero. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoEliminarCuenta = false
                        dbHelper.eliminarCuentaYReiniciarApp()
                        onCuentaEliminada()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Sí, eliminar todo")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminarCuenta = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}


@Composable
private fun SeccionReportesVentas(
    dbHelper: DatabaseHelper,
    turnoAbierto: Boolean,
    fondoInicial: Double,
    ticketsSinCobrar: Int,
    cancelacionesPendientes: List<SolicitudCancelacion>,
    ventasTurnoActual: List<Comanda>,
    ventasCerradas: List<Comanda>,
    onAprobarCancelacion: (Int) -> Unit,
    onRechazarCancelacion: (Int) -> Unit,
    onAbrirTurno: (Double) -> Unit,
    onCerrarTurno: () -> Unit
) {
    var verHistorialCerrado by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoAbrirTurno by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoCorte by rememberSaveable { mutableStateOf(false) }
    var idTicketExpandido by rememberSaveable { mutableStateOf<Int?>(null) }

    val listaVisible = if (verHistorialCerrado) ventasCerradas else ventasTurnoActual

    // Cálculos del turno activo
    val totalTurno = ventasTurnoActual.sumOf { it.total }
    val totalEfectivoTurno = ventasTurnoActual
        .filter { it.metodoPago.equals("Efectivo", ignoreCase = true) }
        .sumOf { it.total }
    val totalTarjetaTurno = ventasTurnoActual
        .filter { it.metodoPago.equals("Tarjeta", ignoreCase = true) }
        .sumOf { it.total }
    val efectivoEsperadoCaja = fondoInicial + totalEfectivoTurno

    // Cálculos de la vista seleccionada
    val totalIngresos = listaVisible.sumOf { it.total }
    val totalEfectivo = listaVisible
        .filter { it.metodoPago.equals("Efectivo", ignoreCase = true) }
        .sumOf { it.total }
    val totalTarjeta = listaVisible
        .filter { it.metodoPago.equals("Tarjeta", ignoreCase = true) }
        .sumOf { it.total }
    val numTickets = listaVisible.size
    val ticketPromedio = if (numTickets > 0) totalIngresos / numTickets else 0.0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bandeja de Cancelaciones Pendientes
        if (cancelacionesPendientes.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Cancelaciones Pendientes (${cancelacionesPendientes.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }

                        cancelacionesPendientes.forEach { sol ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val destino = if (sol.numeroMesa == 0) "Para llevar" else "Mesa #${sol.numeroMesa}"
                                    Text(
                                        text = "${sol.cantidad}x ${sol.nombreProducto} • $${String.format(Locale.US, "%.2f", sol.subtotal)}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$destino • Solicitó: ${sol.empleadoNombre}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Motivo: \"${sol.motivo}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onRechazarCancelacion(sol.id) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Rechazar")
                                        }
                                        Button(
                                            onClick = { onAprobarCancelacion(sol.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Eliminar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selector de Turno Actual
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !verHistorialCerrado,
                    onClick = { verHistorialCerrado = false; idTicketExpandido = null },
                    label = { Text("Turno Actual (${ventasTurnoActual.size})") }
                )
                FilterChip(
                    selected = verHistorialCerrado,
                    onClick = { verHistorialCerrado = true; idTicketExpandido = null },
                    label = { Text("Turnos Cerrados (${ventasCerradas.size})") }
                )
            }
        }

        // Control de Apertura o Cierre
        if (!verHistorialCerrado) {
            item {
                if (!turnoAbierto) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Caja Cerrada",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Abre un nuevo turno indicando el efectivo inicial en caja para comenzar el registro.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = { mostrarDialogoAbrirTurno = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.LockOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Abrir Nuevo Turno", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (fondoInicial > 0.0) {
                            Text(
                                text = "Turno activo • Fondo inicial en caja: $${String.format(Locale.US, "%.2f", fondoInicial)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (ticketsSinCobrar > 0) {
                            OutlinedCard(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Tienes $ticketsSinCobrar ticket(s) abierto(s) en el POS. Cóbralos antes de cerrar el turno.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { mostrarDialogoCorte = true },
                            enabled = ticketsSinCobrar == 0 && (ventasTurnoActual.isNotEmpty() || fondoInicial > 0.0),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (ticketsSinCobrar > 0) "Cierre Bloqueado ($ticketsSinCobrar sin cobrar)"
                                else "Realizar Cierre de Turno / Corte",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Tarjetas principales
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (verHistorialCerrado) "Total Histórico" else "Ventas del Turno",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "$${String.format(Locale.US, "%.2f", totalIngresos)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Tickets", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "$numTickets",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Prom: $${String.format(Locale.US, "%.2f", ticketPromedio)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Desglose Efectivo vs Tarjeta
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedCard(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Efectivo", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", totalEfectivo)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                OutlinedCard(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Tarjeta", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "$${String.format(Locale.US, "%.2f", totalTarjeta)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = if (verHistorialCerrado) "Recibos de Turnos Anteriores" else "Recibos del Turno Activo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (listaVisible.isNotEmpty()) {
                    Text(
                        text = "Toca un recibo para ver qué se pidió en esa orden",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        if (listaVisible.isEmpty()) {
            item {
                Text(
                    text = if (verHistorialCerrado) {
                        "Aún no has realizado ningún cierre de turno."
                    } else {
                        "No hay ventas en el turno actual. Abre el POS para registrar pedidos."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(listaVisible, key = { it.id }) { ticket ->
                val estaExpandido = idTicketExpandido == ticket.id
                val detallesTicket = remember(ticket.id, estaExpandido) {
                    if (estaExpandido) dbHelper.obtenerDetallesComanda(ticket.id) else emptyList()
                }

                Card(
                    onClick = {
                        idTicketExpandido = if (estaExpandido) null else ticket.id
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (ticket.numeroMesa == 0) {
                                        "Recibo #${ticket.id} • Para llevar"
                                    } else {
                                        "Recibo #${ticket.id} • Mesa ${ticket.numeroMesa}"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Atendió: ${ticket.nombreEmpleado} (${ticket.metodoPago})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = ticket.fechaHora,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$${String.format(Locale.US, "%.2f", ticket.total)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = if (estaExpandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (estaExpandido) "Ocultar pedido" else "Ver pedido"
                                )
                            }
                        }

                        if (estaExpandido) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            Text(
                                text = "Productos pedidos:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            if (detallesTicket.isEmpty()) {
                                Text(
                                    text = "Sin detalles registrados.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                detallesTicket.forEach { det ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${det.cantidad}x ${det.nombreProducto}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "$${String.format(Locale.US, "%.2f", det.subtotal)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        if (det.notas.isNotBlank()) {
                                            Text(
                                                text = "   • Nota: ${det.notas}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo para Abrir Nuevo Turno con Fondo Inicial
    if (mostrarDialogoAbrirTurno) {
        var fondoStr by rememberSaveable { mutableStateOf("500.00") }

        AlertDialog(
            onDismissRequest = { mostrarDialogoAbrirTurno = false },
            title = { Text("Abrir Nuevo Turno", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ingresa el monto inicial en efectivo con el que abre la caja (para dar cambio):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = fondoStr,
                        onValueChange = { fondoStr = it },
                        label = { Text("Fondo inicial de caja ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val monto = fondoStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    mostrarDialogoAbrirTurno = false
                    onAbrirTurno(monto)
                }) {
                    Text("Iniciar Turno")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoAbrirTurno = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo de Cierre de Turno / Arqueo de Caja
    if (mostrarDialogoCorte) {
        var efectivoContadoStr by rememberSaveable {
            mutableStateOf(String.format(Locale.US, "%.2f", efectivoEsperadoCaja))
        }
        val efectivoContado = efectivoContadoStr.toDoubleOrNull() ?: 0.0
        val diferencia = efectivoContado - efectivoEsperadoCaja

        AlertDialog(
            onDismissRequest = { mostrarDialogoCorte = false },
            title = { Text("Cierre de Turno / Corte", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Resumen del turno (${ventasTurnoActual.size} tickets):",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text("• Fondo inicial: $${String.format(Locale.US, "%.2f", fondoInicial)}")
                    Text("• Ventas Totales: $${String.format(Locale.US, "%.2f", totalTurno)}", fontWeight = FontWeight.Bold)
                    Text("• Cobros con Tarjeta: $${String.format(Locale.US, "%.2f", totalTarjetaTurno)}")
                    Text("• Ventas en Efectivo: $${String.format(Locale.US, "%.2f", totalEfectivoTurno)}")
                    Text(
                        text = "• Total esperado en caja: $${String.format(Locale.US, "%.2f", efectivoEsperadoCaja)}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider()

                    OutlinedTextField(
                        value = efectivoContadoStr,
                        onValueChange = { efectivoContadoStr = it },
                        label = { Text("Efectivo contado físicamente ($)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val textoDiferencia = when {
                        diferencia > 0.009 -> "Sobrante en caja: +$${String.format(Locale.US, "%.2f", diferencia)}"
                        diferencia < -0.009 -> "Faltante en caja: -$${String.format(Locale.US, "%.2f", -diferencia)}"
                        else -> "Caja cuadrada sin diferencias ($0.00)"
                    }
                    Text(
                        text = textoDiferencia,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (diferencia < -0.009) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    mostrarDialogoCorte = false
                    onCerrarTurno()
                }) {
                    Text("Confirmar Cierre")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCorte = false }) { Text("Cancelar") }
            }
        )
    }
}


@Composable
private fun SeccionArticulosInventario(
    productos: List<Producto>,
    onCambiarVisibilidad: (Int, Boolean) -> Unit,
    onEditar: (Producto) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(productos, key = { it.id }) { prod ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = prod.imagenUrl.ifBlank { null },
                        contentDescription = prod.nombre,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prod.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${prod.categoria} • $${String.format(Locale.US, "%.2f", prod.precio)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "En stock: ${prod.stock} uds",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (prod.stock <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        )
                    }

                    Switch(
                        checked = prod.activo,
                        onCheckedChange = { onCambiarVisibilidad(prod.id, it) }
                    )

                    IconButton(onClick = { onEditar(prod) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                }
            }
        }
    }
}

// =========================================================
// PESTAÑA 3: GESTIÓN DE EMPLEADOS / TRABAJADORES
// =========================================================
@Composable
private fun SeccionGestionEmpleados(
    usuarios: List<Usuario>,
    onEliminarEmpleado: (Int) -> Unit,
    onSolicitarEliminarCuenta: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Personal con acceso al Punto de Venta (${usuarios.size})",
                style = MaterialTheme.typography.titleSmall
            )
        }

        items(usuarios, key = { it.id }) { user ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Usuario: ${user.usuario} • Rol: ${if (user.rol == "ADMIN") "Propietario / Admin" else "Cajero / Barista"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (user.rol != "ADMIN") {
                        IconButton(onClick = { onEliminarEmpleado(user.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar trabajador",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onSolicitarEliminarCuenta,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Eliminar cuenta y reiniciar aplicación")
            }
        }
    }
}

@Composable
private fun NuevoEmpleadoDialog(
    onDismiss: () -> Unit,
    onGuardar: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var nombre by rememberSaveable { mutableStateOf("") }
    var usuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Trabajador", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo del empleado *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = usuario,
                    onValueChange = { usuario = it },
                    label = { Text("Usuario para iniciar sesión *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña / PIN *") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isNotBlank() && usuario.isNotBlank() && password.isNotBlank()) {
                        onGuardar(nombre, usuario, password)
                    } else {
                        Toast.makeText(context, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun ProductoFormDialog(
    productoInicial: Producto?,
    onDismiss: () -> Unit,
    onGuardar: (Producto) -> Unit
) {
    val context = LocalContext.current

    var nombre by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.nombre ?: "") }
    var categoria by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.categoria ?: "Caliente") }
    var precio by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.precio?.toString() ?: "50.0") }
    var stock by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.stock?.toString() ?: "30") }
    var descripcion by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.descripcion ?: "") }
    var ingredientes by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.ingredientes ?: "") }
    var receta by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.pasosPreparacion ?: "") }
    var imagenUrl by rememberSaveable(productoInicial?.id) { mutableStateOf(productoInicial?.imagenUrl ?: "") }

    val categorias = listOf("Caliente", "Fria", "Alimento")

    val selectorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val rutaLocal = guardarImagenEnAlmacenamientoInterno(context, uri)
            if (rutaLocal != null) imagenUrl = rutaLocal
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (productoInicial == null) "Nuevo Artículo" else "Editar Artículo",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (imagenUrl.isNotBlank()) {
                        AsyncImage(
                            model = imagenUrl,
                            contentDescription = "Vista previa",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(32.dp))
                            Text("Sin imagen", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                OutlinedButton(
                    onClick = { selectorGaleria.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Elegir imagen de galería")
                }

                OutlinedTextField(
                    value = imagenUrl,
                    onValueChange = { imagenUrl = it },
                    label = { Text("O pega una URL de imagen") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categorias.forEach { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio ($) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { if (it.all { c -> c.isDigit() }) stock = it },
                        label = { Text("Stock *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ingredientes,
                    onValueChange = { ingredientes = it },
                    label = { Text("Ingredientes (Recetario)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = receta,
                    onValueChange = { receta = it },
                    label = { Text("Pasos de preparación (Recetario)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val precioDouble = precio.toDoubleOrNull() ?: 0.0
                    val stockInt = stock.toIntOrNull() ?: 0
                    if (nombre.isNotBlank()) {
                        onGuardar(
                            Producto(
                                id = productoInicial?.id ?: 0,
                                nombre = nombre,
                                categoria = categoria,
                                precio = precioDouble,
                                descripcion = descripcion.ifBlank { "Especialidad de Cafetería Rulos." },
                                ingredientes = ingredientes.ifBlank { "Ingredientes de la casa." },
                                pasosPreparacion = receta.ifBlank { "Preparar y servir al momento." },
                                imagenUrl = imagenUrl,
                                stock = stockInt,
                                activo = productoInicial?.activo ?: true
                            )
                        )
                    } else {
                        Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

private fun guardarImagenEnAlmacenamientoInterno(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val archivoDestino = File(context.filesDir, "prod_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivoDestino).use { outputStream -> inputStream.copyTo(outputStream) }
        inputStream.close()
        archivoDestino.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}