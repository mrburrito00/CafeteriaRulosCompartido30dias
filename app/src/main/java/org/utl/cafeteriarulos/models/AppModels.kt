package org.utl.cafeteriarulos.models

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val usuario: String,
    val rol: String
)

data class Producto(
    val id: Int = 0,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    val descripcion: String,
    val ingredientes: String,
    val pasosPreparacion: String,
    val imagenUrl: String,
    val stock: Int = 50,
    val activo: Boolean = true
)

data class Comanda(
    val id: Int = 0,
    val numeroMesa: Int,
    val idEmpleado: Int,
    val nombreEmpleado: String = "",
    val estado: String,
    val metodoPago: String = "Efectivo",
    val total: Double,
    val fechaHora: String
)

data class DetalleComanda(
    val id: Int = 0,
    val idComanda: Int,
    val idProducto: Int,
    val nombreProducto: String = "",
    val precioUnitario: Double = 0.0,
    val cantidad: Int,
    val subtotal: Double,
    val notas: String = ""
)