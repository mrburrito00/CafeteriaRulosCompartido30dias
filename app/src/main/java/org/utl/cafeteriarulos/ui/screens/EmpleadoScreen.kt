package org.utl.cafeteriarulos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.utl.cafeteriarulos.database.DatabaseHelper
import org.utl.cafeteriarulos.models.Comanda
import org.utl.cafeteriarulos.models.Producto
import org.utl.cafeteriarulos.models.Usuario
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadoScreen(
    dbHelper: DatabaseHelper,
    usuario: Usuario,
    onVolverAdmin: (() -> Unit)? = null,
    onCerrarSesion: () -> Unit
) {
    var pestanaSeleccionada by rememberSaveable { mutableIntStateOf(0) }
    var productosActivos by remember { mutableStateOf(dbHelper.obtenerProductos(soloActivos = true)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (pestanaSeleccionada == 0) "Punto de Venta" else "Recetario de Barra",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (usuario.rol == "ADMIN") "Admin" else "Cajero"}: ${usuario.nombre}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                navigationIcon = {
                    if (onVolverAdmin != null) {
                        IconButton(onClick = onVolverAdmin) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a Admin")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                    label = { Text("Caja / Tickets") }
                )
                NavigationBarItem(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                    label = { Text("Recetario") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (pestanaSeleccionada == 0) {
                SeccionPuntoDeVenta(
                    dbHelper = dbHelper,
                    usuario = usuario,
                    productosDisponibles = productosActivos,
                    onActualizarStockLocal = {
                        productosActivos = dbHelper.obtenerProductos(soloActivos = true)
                    }
                )
            } else {
                SeccionRecetarioSoloLectura(productos = productosActivos)
            }
        }
    }
}

@Composable
private fun SeccionPuntoDeVenta(
    dbHelper: DatabaseHelper,
    usuario: Usuario,
    productosDisponibles: List<Producto>,
    onActualizarStockLocal: () -> Unit
) {
    val context = LocalContext.current
    val mesas = (1..8).toList()
    val esAdmin = usuario.rol == "ADMIN"

    var turnoAbierto by remember { mutableStateOf(dbHelper.estaTurnoAbierto()) }
    var comandasAbiertas by remember { mutableStateOf(dbHelper.obtenerComandasAbiertas()) }
    var mesasOcupadas by remember { mutableStateOf(dbHelper.obtenerMesasOcupadas()) }

    var idComandaSeleccionada by rememberSaveable {
        mutableIntStateOf(comandasAbiertas.firstOrNull()?.id ?: -1)
    }

    var comandaActual by remember(idComandaSeleccionada) {
        mutableStateOf(
            if (idComandaSeleccionada != -1) dbHelper.obtenerComandaPorId(idComandaSeleccionada) else null
        )
    }
    var detalles by remember(comandaActual?.id) {
        mutableStateOf(
            comandaActual?.let { dbHelper.obtenerDetallesComanda(it.id) } ?: emptyList()
        )
    }
    var idsPendientesCancelacion by remember(comandaActual?.id) {
        mutableStateOf(
            comandaActual?.let { dbHelper.obtenerIdsDetallesConCancelacionPendiente(it.id) } ?: emptySet()
        )
    }

    var mostrarSelectorDestino by rememberSaveable { mutableStateOf(false) }
    var mostrarCatalogo by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoCobro by rememberSaveable { mutableStateOf(false) }
    var mostrarDialogoAbrirTurno by rememberSaveable { mutableStateOf(false) }
    var idDetalleEditandoNota by rememberSaveable { mutableStateOf<Int?>(null) }
    var idDetalleSolicitandoCancelacion by rememberSaveable { mutableStateOf<Int?>(null) }

    fun refrescarTodo() {
        turnoAbierto = dbHelper.estaTurnoAbierto()
        comandasAbiertas = dbHelper.obtenerComandasAbiertas()
        mesasOcupadas = dbHelper.obtenerMesasOcupadas()
        comandaActual = if (idComandaSeleccionada != -1) {
            dbHelper.obtenerComandaPorId(idComandaSeleccionada)
        } else {
            null
        }
        if (comandaActual == null && comandasAbiertas.isNotEmpty()) {
            idComandaSeleccionada = comandasAbiertas.first().id
            comandaActual = dbHelper.obtenerComandaPorId(idComandaSeleccionada)
        }
        detalles = comandaActual?.let { dbHelper.obtenerDetallesComanda(it.id) } ?: emptyList()
        idsPendientesCancelacion = comandaActual?.let {
            dbHelper.obtenerIdsDetallesConCancelacionPendiente(it.id)
        } ?: emptySet()
    }

    fun nombreDestino(comanda: Comanda): String {
        return if (comanda.numeroMesa == 0) "Para llevar" else "Mesa #${comanda.numeroMesa}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Banner cuando la caja está cerrada
        if (!turnoAbierto) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "Turno cerrado. Abre un turno para crear órdenes, agregar artículos y cobrar.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { mostrarDialogoAbrirTurno = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Abrir Turno", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Barra superior: Nueva Orden (bloqueado si el turno está cerrado) + cuentas abiertas
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = {
                    turnoAbierto = dbHelper.estaTurnoAbierto()
                    if (turnoAbierto) {
                        mesasOcupadas = dbHelper.obtenerMesasOcupadas()
                        mostrarSelectorDestino = true
                    } else {
                        mostrarDialogoAbrirTurno = true
                    }
                },
                enabled = turnoAbierto
            ) {
                Icon(
                    imageVector = if (turnoAbierto) Icons.Default.Add else Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Nueva Orden")
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(comandasAbiertas, key = { it.id }) { cuenta ->
                    FilterChip(
                        selected = cuenta.id == comandaActual?.id,
                        onClick = { idComandaSeleccionada = cuenta.id },
                        label = {
                            Text(
                                text = if (cuenta.numeroMesa == 0) "Para llevar #${cuenta.id}" else "Mesa ${cuenta.numeroMesa}"
                            )
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val ordenActiva = comandaActual
        if (ordenActiva == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (turnoAbierto) "No hay ninguna orden activa" else "Caja cerrada",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (turnoAbierto) {
                            "Selecciona una mesa disponible o inicia un pedido para llevar."
                        } else {
                            "Abre un nuevo turno con fondo inicial para comenzar a tomar pedidos."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (turnoAbierto) {
                        Button(onClick = {
                            mesasOcupadas = dbHelper.obtenerMesasOcupadas()
                            mostrarSelectorDestino = true
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Elegir Mesa o Para llevar")
                        }
                    } else {
                        Button(onClick = { mostrarDialogoAbrirTurno = true }) {
                            Icon(Icons.Default.LockOpen, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Abrir Turno")
                        }
                    }
                }
            }
        } else {
            // Encabezado del ticket actual
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = nombreDestino(ordenActiva),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (ordenActiva.numeroMesa == 0) "Sin mesa asignada • ${detalles.sumOf { it.cantidad }} ítems"
                        else "Mesa ocupada hasta cobrar • ${detalles.sumOf { it.cantidad }} ítems",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Button(
                    onClick = {
                        turnoAbierto = dbHelper.estaTurnoAbierto()
                        if (turnoAbierto) {
                            mostrarCatalogo = true
                        } else {
                            Toast.makeText(context, "Abre un turno para agregar artículos", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = turnoAbierto
                ) {
                    Icon(
                        imageVector = if (turnoAbierto) Icons.Default.Add else Icons.Default.Lock,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Artículos")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lista de artículos del ticket actual
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (detalles.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = when {
                                    !turnoAbierto -> "Turno cerrado. Abre un turno para agregar productos."
                                    idsPendientesCancelacion.isNotEmpty() -> "Artículos enviados a cancelación. Si el cliente se retiró, puedes desocupar la mesa."
                                    else -> "Ticket vacío. Pulsa '+ Artículos' para agregar bebidas o postres."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )

                            OutlinedButton(
                                onClick = {
                                    val eliminada = dbHelper.eliminarComandaVacia(ordenActiva.id)
                                    if (eliminada) {
                                        val siguiente = dbHelper.obtenerComandasAbiertas().firstOrNull()
                                        idComandaSeleccionada = siguiente?.id ?: -1
                                        refrescarTodo()
                                        val mensaje = if (ordenActiva.numeroMesa == 0) {
                                            "Orden para llevar eliminada"
                                        } else {
                                            "Mesa ${ordenActiva.numeroMesa} desocupada"
                                        }
                                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Desocupar mesa"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (ordenActiva.numeroMesa == 0) {
                                        "Cancelar / Eliminar orden"
                                    } else {
                                        "Desocupar / Eliminar mesa"
                                    }
                                )
                            }
                        }
                    }
                } else {
                    items(detalles, key = { it.id }) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.cantidad}x ${item.nombreProducto}",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", item.precioUnitario)} c/u",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (item.notas.isNotBlank()) {
                                        Text(
                                            text = "Nota: ${item.notas}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                // Botón de Nota
                                IconButton(
                                    onClick = { idDetalleEditandoNota = item.id },
                                    enabled = turnoAbierto
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Agregar nota",
                                        tint = if (item.notas.isNotBlank()) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Botón para agregar más unidades (+) disponible para Admin y Cajero
                                IconButton(
                                    onClick = {
                                        dbHelper.cambiarCantidadDetalle(
                                            item.id,
                                            ordenActiva.id,
                                            item.cantidad + 1,
                                            item.precioUnitario
                                        )
                                        refrescarTodo()
                                    },
                                    enabled = turnoAbierto
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Agregar unidad")
                                }

                                // Si es ADMIN puede restar directo; si es EMPLEADO envía a cancelaciones
                                if (esAdmin) {
                                    IconButton(
                                        onClick = {
                                            dbHelper.cambiarCantidadDetalle(
                                                item.id,
                                                ordenActiva.id,
                                                item.cantidad - 1,
                                                item.precioUnitario
                                            )
                                            refrescarTodo()
                                        },
                                        enabled = turnoAbierto
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Quitar")
                                    }
                                } else {
                                    IconButton(
                                        onClick = { idDetalleSolicitandoCancelacion = item.id },
                                        enabled = turnoAbierto
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = "Enviar a cancelaciones",
                                            tint = if (!turnoAbierto) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Text(
                                    text = "$${String.format(Locale.US, "%.2f", item.subtotal)}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Botón de Cobrar
            if (!turnoAbierto || detalles.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Button(
                    onClick = {
                        turnoAbierto = dbHelper.estaTurnoAbierto()
                        if (turnoAbierto) {
                            mostrarDialogoCobro = true
                        } else {
                            mostrarDialogoAbrirTurno = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (!turnoAbierto) {
                        Icon(Icons.Default.LockOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ABRIR TURNO PARA OPERAR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "COBRAR   $${String.format(Locale.US, "%.2f", ordenActiva.total)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Diálogo para enviar un artículo a Cancelaciones (Cajero / Barista)
    val detalleCancelacionActual = remember(idDetalleSolicitandoCancelacion, detalles) {
        detalles.find { it.id == idDetalleSolicitandoCancelacion }
    }
    if (turnoAbierto && detalleCancelacionActual != null && comandaActual != null) {
        var motivoCancelacion by rememberSaveable(detalleCancelacionActual.id) { mutableStateOf("") }
        val motivosRapidos = listOf(
            "Error de captura",
            "Cliente cambió de opinión",
            "Producto agotado",
            "Demora en preparación"
        )

        AlertDialog(
            onDismissRequest = { idDetalleSolicitandoCancelacion = null },
            title = { Text("Enviar a Cancelaciones", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Artículo: ${detalleCancelacionActual.cantidad}x ${detalleCancelacionActual.nombreProducto} ($${String.format(Locale.US, "%.2f", detalleCancelacionActual.subtotal)})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "El artículo desaparecerá de tu cuenta y pasará a revisión del Administrador. Selecciona o escribe el motivo:",
                        style = MaterialTheme.typography.bodySmall
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(motivosRapidos) { sugerencia ->
                            AssistChip(
                                onClick = { motivoCancelacion = sugerencia },
                                label = { Text(sugerencia) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = motivoCancelacion,
                        onValueChange = { motivoCancelacion = it },
                        label = { Text("Motivo de cancelación *") },
                        placeholder = { Text("Ej. Se marcó por error...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (motivoCancelacion.isBlank()) {
                            Toast.makeText(context, "Escribe o elige un motivo", Toast.LENGTH_SHORT).show()
                        } else {
                            val enviada = dbHelper.solicitarCancelacionDetalle(
                                idDetalle = detalleCancelacionActual.id,
                                idComanda = comandaActual!!.id,
                                numeroMesa = comandaActual!!.numeroMesa,
                                nombreProducto = detalleCancelacionActual.nombreProducto,
                                cantidad = detalleCancelacionActual.cantidad,
                                subtotal = detalleCancelacionActual.subtotal,
                                motivo = motivoCancelacion,
                                empleadoNombre = usuario.nombre
                            )
                            idDetalleSolicitandoCancelacion = null
                            refrescarTodo()
                            if (enviada) {
                                Toast.makeText(context, "Artículo retirado y enviado a cancelaciones", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Enviar Solicitud")
                }
            },
            dismissButton = {
                TextButton(onClick = { idDetalleSolicitandoCancelacion = null }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo para abrir un nuevo turno con fondo inicial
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
                    dbHelper.abrirNuevoTurno(monto)
                    mostrarDialogoAbrirTurno = false
                    refrescarTodo()
                    Toast.makeText(
                        context,
                        "Turno abierto con $${String.format(Locale.US, "%.2f", monto)}",
                        Toast.LENGTH_SHORT
                    ).show()
                }) {
                    Text("Iniciar Turno")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoAbrirTurno = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo para escribir o elegir notas rápidas del producto
    val detalleNotaActual = remember(idDetalleEditandoNota, detalles) {
        detalles.find { it.id == idDetalleEditandoNota }
    }
    if (turnoAbierto && detalleNotaActual != null) {
        var textoNota by rememberSaveable(detalleNotaActual.id) { mutableStateOf(detalleNotaActual.notas) }
        val sugerencias = listOf(
            "Leche deslactosada",
            "Leche de almendra",
            "Sin azúcar",
            "Extra caliente",
            "Poco hielo",
            "Para llevar"
        )

        AlertDialog(
            onDismissRequest = { idDetalleEditandoNota = null },
            title = {
                Text(
                    text = "Nota para ${detalleNotaActual.nombreProducto}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Opciones rápidas:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sugerencias) { opcion ->
                            AssistChip(
                                onClick = {
                                    textoNota = if (textoNota.isBlank()) {
                                        opcion
                                    } else if (!textoNota.contains(opcion, ignoreCase = true)) {
                                        "$textoNota, $opcion"
                                    } else {
                                        textoNota
                                    }
                                },
                                label = { Text(opcion) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = textoNota,
                        onValueChange = { textoNota = it },
                        label = { Text("Especificación del cliente") },
                        placeholder = { Text("Ej. Leche deslactosada, sin canela...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    dbHelper.actualizarNotaDetalle(detalleNotaActual.id, textoNota)
                    idDetalleEditandoNota = null
                    refrescarTodo()
                }) {
                    Text("Guardar Nota")
                }
            },
            dismissButton = {
                TextButton(onClick = { idDetalleEditandoNota = null }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo para elegir Mesa Libre o "Para Llevar" (solo si turnoAbierto)
    if (turnoAbierto && mostrarSelectorDestino) {
        AlertDialog(
            onDismissRequest = { mostrarSelectorDestino = false },
            title = { Text("Seleccionar Destino de Orden", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedCard(
                        onClick = {
                            if (!dbHelper.estaTurnoAbierto()) {
                                mostrarSelectorDestino = false
                                refrescarTodo()
                                return@OutlinedCard
                            }
                            val nuevoLlevar = dbHelper.crearPedidoParaLlevar(usuario.id)
                            idComandaSeleccionada = nuevoLlevar.id
                            mostrarSelectorDestino = false
                            refrescarTodo()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Para llevar (Sin mesa)", fontWeight = FontWeight.Bold)
                                Text("Pedido rápido de mostrador", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    HorizontalDivider()
                    Text("Mesas disponibles:", style = MaterialTheme.typography.labelLarge)

                    mesas.chunked(2).forEach { parMesas ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            parMesas.forEach { numMesa ->
                                val estaOcupada = mesasOcupadas.contains(numMesa)
                                OutlinedButton(
                                    onClick = {
                                        if (!dbHelper.estaTurnoAbierto()) {
                                            mostrarSelectorDestino = false
                                            refrescarTodo()
                                            return@OutlinedButton
                                        }
                                        val comandaMesa = dbHelper.obtenerOCrearComandaMesa(numMesa, usuario.id)
                                        idComandaSeleccionada = comandaMesa.id
                                        mostrarSelectorDestino = false
                                        refrescarTodo()
                                    },
                                    enabled = !estaOcupada,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (estaOcupada) Icons.Default.Lock else Icons.Default.TableRestaurant,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (estaOcupada) "Mesa $numMesa (Ocupada)" else "Mesa $numMesa")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarSelectorDestino = false }) { Text("Cerrar") }
            }
        )
    }

    // Catálogo de productos (solo si turnoAbierto)
    val ordenParaCatalogo = comandaActual
    if (turnoAbierto && mostrarCatalogo && ordenParaCatalogo != null) {
        var categoriaFiltro by rememberSaveable { mutableStateOf("Todos") }
        val categorias = listOf("Todos", "Caliente", "Fria", "Alimento")
        val filtrados = remember(categoriaFiltro, productosDisponibles) {
            if (categoriaFiltro == "Todos") productosDisponibles
            else productosDisponibles.filter { it.categoria.equals(categoriaFiltro, ignoreCase = true) }
        }

        AlertDialog(
            onDismissRequest = { mostrarCatalogo = false },
            title = { Text("Agregar a ${nombreDestino(ordenParaCatalogo)}") },
            text = {
                Column {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(categorias) { cat ->
                            FilterChip(
                                selected = categoriaFiltro == cat,
                                onClick = { categoriaFiltro = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtrados) { prod ->
                            val cantidadEnCuenta = detalles
                                .filter { it.idProducto == prod.id }
                                .sumOf { it.cantidad }

                            OutlinedCard(
                                onClick = {
                                    if (!dbHelper.estaTurnoAbierto()) {
                                        mostrarCatalogo = false
                                        refrescarTodo()
                                        return@OutlinedCard
                                    }
                                    if (prod.stock > cantidadEnCuenta) {
                                        dbHelper.agregarProductoAComanda(ordenParaCatalogo.id, prod)
                                        refrescarTodo()
                                        Toast.makeText(
                                            context,
                                            "${cantidadEnCuenta + 1}x ${prod.nombre}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(context, "Sin existencias en inventario", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = prod.imagenUrl.ifBlank { null },
                                        contentDescription = prod.nombre,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (cantidadEnCuenta > 0) "${prod.nombre} (${cantidadEnCuenta} en orden)" else prod.nombre,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Stock: ${prod.stock}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", prod.precio)}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarCatalogo = false }) { Text("Listo") }
            }
        )
    }

    // Pantalla de Cobro
    val ordenParaCobro = comandaActual
    if (turnoAbierto && mostrarDialogoCobro && ordenParaCobro != null && detalles.isNotEmpty()) {
        var metodoPago by rememberSaveable { mutableStateOf("Efectivo") }
        var pagoCon by rememberSaveable(ordenParaCobro.id, ordenParaCobro.total) {
            mutableStateOf(ordenParaCobro.total.toString())
        }
        val montoRecibido = pagoCon.toDoubleOrNull() ?: 0.0
        val cambio = (montoRecibido - ordenParaCobro.total).coerceAtLeast(0.0)

        AlertDialog(
            onDismissRequest = { mostrarDialogoCobro = false },
            title = { Text("Cobrar ${nombreDestino(ordenParaCobro)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Total a pagar: $${String.format(Locale.US, "%.2f", ordenParaCobro.total)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Efectivo", "Tarjeta").forEach { metodo ->
                            FilterChip(
                                selected = metodoPago == metodo,
                                onClick = { metodoPago = metodo },
                                label = { Text(metodo) }
                            )
                        }
                    }

                    if (metodoPago == "Efectivo") {
                        OutlinedTextField(
                            value = pagoCon,
                            onValueChange = { pagoCon = it },
                            label = { Text("Efectivo recibido ($)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Cambio: $${String.format(Locale.US, "%.2f", cambio)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!dbHelper.estaTurnoAbierto()) {
                            mostrarDialogoCobro = false
                            refrescarTodo()
                            Toast.makeText(context, "El turno está cerrado", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        dbHelper.cobrarComanda(ordenParaCobro.id, usuario.id, metodoPago)
                        mostrarDialogoCobro = false
                        val siguiente = dbHelper.obtenerComandasAbiertas().firstOrNull()
                        idComandaSeleccionada = siguiente?.id ?: -1
                        refrescarTodo()
                        onActualizarStockLocal()
                        Toast.makeText(context, "Cobrado y cuenta liberada", Toast.LENGTH_SHORT).show()
                    },
                    enabled = turnoAbierto && (metodoPago == "Tarjeta" || montoRecibido >= ordenParaCobro.total)
                ) {
                    Text("Confirmar Venta")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCobro = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SeccionRecetarioSoloLectura(productos: List<Producto>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(productos) { prod ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${prod.nombre} (${prod.categoria})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Ingredientes:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(prod.ingredientes, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Preparación:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(prod.pasosPreparacion, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}