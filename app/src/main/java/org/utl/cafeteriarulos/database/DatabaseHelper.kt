package org.utl.cafeteriarulos.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.utl.cafeteriarulos.models.Comanda
import org.utl.cafeteriarulos.models.DetalleComanda
import org.utl.cafeteriarulos.models.DrinkItem
import org.utl.cafeteriarulos.models.MealItem
import org.utl.cafeteriarulos.models.Producto
import org.utl.cafeteriarulos.models.Usuario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val turnoPrefs = context.getSharedPreferences("cafeteria_turno_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val DATABASE_NAME = "cafeteria_rulos.db"
        private const val DATABASE_VERSION = 3

        // Tabla Usuarios
        const val TABLE_USUARIOS = "usuarios"
        const val COL_USER_ID = "id"
        const val COL_USER_NOMBRE = "nombre"
        const val COL_USER_USUARIO = "usuario"
        const val COL_USER_PASS = "password"
        const val COL_USER_ROL = "rol"

        // Tabla Productos
        const val TABLE_PRODUCTOS = "productos"
        const val COL_PROD_ID = "id"
        const val COL_PROD_NOMBRE = "nombre"
        const val COL_PROD_CATEGORIA = "categoria"
        const val COL_PROD_PRECIO = "precio"
        const val COL_PROD_DESC = "descripcion"
        const val COL_PROD_ING = "ingredientes"
        const val COL_PROD_RECETA = "pasos_preparacion"
        const val COL_PROD_IMAGEN = "imagen_url"
        const val COL_PROD_STOCK = "stock"
        const val COL_PROD_ACTIVO = "activo"

        // Tabla Comandas
        const val TABLE_COMANDAS = "comandas"
        const val COL_COM_ID = "id"
        const val COL_COM_MESA = "numero_mesa"
        const val COL_COM_EMPLEADO_ID = "id_empleado"
        const val COL_COM_ESTADO = "estado"
        const val COL_COM_TOTAL = "total"
        const val COL_COM_METODO_PAGO = "metodo_pago"
        const val COL_COM_FECHA = "fecha_hora"

        // Tabla Detalle Comanda
        const val TABLE_DETALLE = "detalle_comanda"
        const val COL_DET_ID = "id"
        const val COL_DET_COMANDA_ID = "id_comanda"
        const val COL_DET_PRODUCTO_ID = "id_producto"
        const val COL_DET_CANTIDAD = "cantidad"
        const val COL_DET_PRECIO = "precio_unitario"
        const val COL_DET_SUBTOTAL = "subtotal"
        const val COL_DET_NOTAS = "notas"

        // Tabla Cancelaciones
        const val TABLE_CANCELACIONES = "cancelaciones"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USUARIOS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_NOMBRE TEXT NOT NULL,
                $COL_USER_USUARIO TEXT UNIQUE NOT NULL,
                $COL_USER_PASS TEXT NOT NULL,
                $COL_USER_ROL TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_PRODUCTOS (
                $COL_PROD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PROD_NOMBRE TEXT NOT NULL,
                $COL_PROD_CATEGORIA TEXT NOT NULL,
                $COL_PROD_PRECIO REAL NOT NULL,
                $COL_PROD_DESC TEXT NOT NULL,
                $COL_PROD_ING TEXT NOT NULL,
                $COL_PROD_RECETA TEXT NOT NULL,
                $COL_PROD_IMAGEN TEXT NOT NULL,
                $COL_PROD_STOCK INTEGER NOT NULL DEFAULT 30,
                $COL_PROD_ACTIVO INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_COMANDAS (
                $COL_COM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_COM_MESA INTEGER NOT NULL,
                $COL_COM_EMPLEADO_ID INTEGER NOT NULL,
                $COL_COM_ESTADO TEXT NOT NULL,
                $COL_COM_TOTAL REAL NOT NULL,
                $COL_COM_METODO_PAGO TEXT NOT NULL DEFAULT 'Efectivo',
                $COL_COM_FECHA TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_DETALLE (
                $COL_DET_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DET_COMANDA_ID INTEGER NOT NULL,
                $COL_DET_PRODUCTO_ID INTEGER NOT NULL,
                $COL_DET_CANTIDAD INTEGER NOT NULL,
                $COL_DET_PRECIO REAL NOT NULL,
                $COL_DET_SUBTOTAL REAL NOT NULL,
                $COL_DET_NOTAS TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )

        crearTablaCancelacionesSiNoExiste(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        crearTablaCancelacionesSiNoExiste(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CANCELACIONES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DETALLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_COMANDAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        onCreate(db)
    }

    private fun crearTablaCancelacionesSiNoExiste(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_CANCELACIONES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_comanda INTEGER NOT NULL,
                id_detalle INTEGER NOT NULL,
                numero_mesa INTEGER NOT NULL,
                nombre_producto TEXT NOT NULL,
                cantidad INTEGER NOT NULL,
                subtotal REAL NOT NULL,
                motivo TEXT NOT NULL,
                empleado_nombre TEXT NOT NULL,
                estado TEXT NOT NULL DEFAULT 'PENDIENTE',
                fecha_hora TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    private fun insertarProductosIniciales(db: SQLiteDatabase) {
        val productosBase = listOf(
            Producto(
                nombre = "Espresso Doble",
                categoria = "Caliente",
                precio = 42.0,
                descripcion = "Extracción intensa de 60 ml de grano arábica tostado medio.",
                ingredientes = "18 g de café molido fino, 60 ml de agua filtrada a 93°C.",
                pasosPreparacion = "1. Purgar grupo.\n2. Dosificar y compactar 18 g.\n3. Extraer durante 28 segundos.",
                imagenUrl = "https://images.unsplash.com/photo-1510591509098-f4fdc6d0ff04?w=400",
                stock = 50
            ),
            Producto(
                nombre = "Capuccino Clásico",
                categoria = "Caliente",
                precio = 58.0,
                descripcion = "Espresso equilibrado con leche texturizada y microespuma sedosa.",
                ingredientes = "1 shot de espresso, 150 ml de leche entera o deslactosada, cacao en polvo.",
                pasosPreparacion = "1. Extraer espresso en taza de 180 ml.\n2. Cremar leche a 60°C.\n3. Verter con espuma densa.",
                imagenUrl = "https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400",
                stock = 40
            ),
            Producto(
                nombre = "Latte Vainilla",
                categoria = "Caliente",
                precio = 64.0,
                descripcion = "Café suave con leche vaporizada y jarabe natural de vainilla.",
                ingredientes = "1 shot de espresso, 200 ml de leche, 15 ml de jarabe de vainilla.",
                pasosPreparacion = "1. Servir jarabe en el fondo.\n2. Agregar espresso.\n3. Incorporar leche vaporizada.",
                imagenUrl = "https://images.unsplash.com/photo-1561047029-3000c68339ca?w=400",
                stock = 35
            ),
            Producto(
                nombre = "Cold Brew Naranja",
                categoria = "Fria",
                precio = 68.0,
                descripcion = "Infusión en frío por 16 horas con hielo y rodaja de naranja deshidratada.",
                ingredientes = "150 ml de concentrado Cold Brew, 80 ml de agua tónica, hielo, naranja.",
                pasosPreparacion = "1. Llenar vaso con hielo.\n2. Añadir agua tónica.\n3. Verter Cold Brew suavemente.",
                imagenUrl = "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=400",
                stock = 25
            ),
            Producto(
                nombre = "Frappé Mocha",
                categoria = "Fria",
                precio = 74.0,
                descripcion = "Bebida frappé de café con salsa de chocolate oscuro y crema batida.",
                ingredientes = "1 shot de espresso frío, 120 ml de leche, 25 ml de chocolate, hielo, crema.",
                pasosPreparacion = "1. Licuar ingredientes con hielo.\n2. Decorar vaso con chocolate.\n3. Coronar con crema.",
                imagenUrl = "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=400",
                stock = 30
            ),
            Producto(
                nombre = "Rol de Canela Glaseado",
                categoria = "Alimento",
                precio = 52.0,
                descripcion = "Pan artesanal horneado con canela ceilán y glaseado de queso crema.",
                ingredientes = "Masa brioche, mantequilla, azúcar mascabado, canela, glaseado.",
                pasosPreparacion = "1. Calentar 15 segundos.\n2. Servir en plato tibio con cubiertos.",
                imagenUrl = "https://images.unsplash.com/photo-1509365465985-25d11c17e812?w=400",
                stock = 18
            )
        )

        productosBase.forEach { prod ->
            val values = ContentValues().apply {
                put(COL_PROD_NOMBRE, prod.nombre)
                put(COL_PROD_CATEGORIA, prod.categoria)
                put(COL_PROD_PRECIO, prod.precio)
                put(COL_PROD_DESC, prod.descripcion)
                put(COL_PROD_ING, prod.ingredientes)
                put(COL_PROD_RECETA, prod.pasosPreparacion)
                put(COL_PROD_IMAGEN, prod.imagenUrl)
                put(COL_PROD_STOCK, prod.stock)
                put(COL_PROD_ACTIVO, 1)
            }
            db.insert(TABLE_PRODUCTOS, null, values)
        }
    }



    fun estaTurnoAbierto(): Boolean = turnoPrefs.getBoolean("turno_abierto", false)

    fun obtenerFondoInicialTurno(): Double = turnoPrefs.getFloat("fondo_inicial", 0f).toDouble()

    fun abrirNuevoTurno(fondoInicial: Double) {
        val fechaApertura = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        turnoPrefs.edit()
            .putBoolean("turno_abierto", true)
            .putFloat("fondo_inicial", fondoInicial.toFloat())
            .putString("fecha_apertura", fechaApertura)
            .apply()
    }

    fun limpiarComandasVacias() {
        val db = writableDatabase
        db.execSQL(
            """
            DELETE FROM $TABLE_COMANDAS
            WHERE $COL_COM_ESTADO = 'ABIERTA'
              AND $COL_COM_ID NOT IN (
                  SELECT DISTINCT $COL_DET_COMANDA_ID 
                  FROM $TABLE_DETALLE
                  WHERE $COL_DET_ID NOT IN (
                      SELECT id_detalle FROM $TABLE_CANCELACIONES WHERE estado IN ('PENDIENTE', 'APROBADA')
                  )
              )
            """.trimIndent()
        )
    }

    fun contarComandasAbiertas(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT COUNT(DISTINCT c.$COL_COM_ID)
            FROM $TABLE_COMANDAS c
            INNER JOIN $TABLE_DETALLE d ON c.$COL_COM_ID = d.$COL_DET_COMANDA_ID
            WHERE c.$COL_COM_ESTADO = 'ABIERTA'
              AND d.$COL_DET_ID NOT IN (
                  SELECT id_detalle FROM $TABLE_CANCELACIONES WHERE estado IN ('PENDIENTE', 'APROBADA')
              )
            """.trimIndent(),
            null
        )
        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        return total
    }

    fun cerrarTurnoActual(): Int {
        limpiarComandasVacias()
        if (contarComandasAbiertas() > 0) {
            return -1
        }
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_COM_ESTADO, "CERRADA")
        }
        val actualizados = db.update(TABLE_COMANDAS, values, "$COL_COM_ESTADO = ?", arrayOf("COBRADA"))
        turnoPrefs.edit()
            .putBoolean("turno_abierto", false)
            .putFloat("fondo_inicial", 0f)
            .apply()
        return actualizados
    }



    fun existeAdministrador(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_USUARIOS WHERE $COL_USER_ROL = 'ADMIN'",
            null
        )
        var existe = false
        if (cursor.moveToFirst()) {
            existe = cursor.getInt(0) > 0
        }
        cursor.close()
        return existe
    }

    fun registrarUsuario(nombre: String, usuario: String, password: String, rol: String): Usuario? {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_NOMBRE, nombre.trim())
            put(COL_USER_USUARIO, usuario.trim())
            put(COL_USER_PASS, password.trim())
            put(COL_USER_ROL, rol)
        }
        val id = db.insert(TABLE_USUARIOS, null, values)
        return if (id != -1L) {
            Usuario(id.toInt(), nombre.trim(), usuario.trim(), rol)
        } else {
            null
        }
    }

    fun iniciarSesion(usuario: String, password: String): Usuario? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USUARIOS WHERE $COL_USER_USUARIO = ? AND $COL_USER_PASS = ?",
            arrayOf(usuario.trim(), password.trim())
        )
        var user: Usuario? = null
        if (cursor.moveToFirst()) {
            user = Usuario(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NOMBRE)),
                usuario = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USUARIO)),
                rol = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROL))
            )
        }
        cursor.close()
        return user
    }

    fun registrarAdministrador(nombre: String, usuario: String, password: String): Usuario? {
        if (existeAdministrador()) return null
        return registrarUsuario(nombre, usuario, password, "ADMIN")
    }

    fun validarLogin(usuario: String, password: String): Usuario? = iniciarSesion(usuario, password)

    fun obtenerUsuarios(): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USUARIOS ORDER BY $COL_USER_ID ASC", null)
        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    Usuario(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NOMBRE)),
                        usuario = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_USUARIO)),
                        rol = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROL))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun eliminarUsuario(idUsuario: Int) {
        val db = writableDatabase
        db.delete(TABLE_USUARIOS, "$COL_USER_ID = ? AND $COL_USER_ROL != 'ADMIN'", arrayOf(idUsuario.toString()))
    }


    fun obtenerProductos(soloActivos: Boolean = false): List<Producto> {
        val lista = mutableListOf<Producto>()
        val db = readableDatabase
        val query = if (soloActivos) {
            "SELECT * FROM $TABLE_PRODUCTOS WHERE $COL_PROD_ACTIVO = 1 ORDER BY $COL_PROD_CATEGORIA, $COL_PROD_NOMBRE"
        } else {
            "SELECT * FROM $TABLE_PRODUCTOS ORDER BY $COL_PROD_CATEGORIA, $COL_PROD_NOMBRE"
        }
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    Producto(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_ID)),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_NOMBRE)),
                        categoria = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_CATEGORIA)),
                        precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROD_PRECIO)),
                        descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_DESC)),
                        ingredientes = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_ING)),
                        pasosPreparacion = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_RECETA)),
                        imagenUrl = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROD_IMAGEN)),
                        stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_STOCK)),
                        activo = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROD_ACTIVO)) == 1
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun insertarProducto(prod: Producto): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_PROD_NOMBRE, prod.nombre)
            put(COL_PROD_CATEGORIA, prod.categoria)
            put(COL_PROD_PRECIO, prod.precio)
            put(COL_PROD_DESC, prod.descripcion)
            put(COL_PROD_ING, prod.ingredientes)
            put(COL_PROD_RECETA, prod.pasosPreparacion)
            put(COL_PROD_IMAGEN, prod.imagenUrl)
            put(COL_PROD_STOCK, prod.stock)
            put(COL_PROD_ACTIVO, if (prod.activo) 1 else 0)
        }
        return db.insert(TABLE_PRODUCTOS, null, values)
    }

    fun actualizarProducto(prod: Producto) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_PROD_NOMBRE, prod.nombre)
            put(COL_PROD_CATEGORIA, prod.categoria)
            put(COL_PROD_PRECIO, prod.precio)
            put(COL_PROD_DESC, prod.descripcion)
            put(COL_PROD_ING, prod.ingredientes)
            put(COL_PROD_RECETA, prod.pasosPreparacion)
            put(COL_PROD_IMAGEN, prod.imagenUrl)
            put(COL_PROD_STOCK, prod.stock)
            put(COL_PROD_ACTIVO, if (prod.activo) 1 else 0)
        }
        db.update(TABLE_PRODUCTOS, values, "$COL_PROD_ID = ?", arrayOf(prod.id.toString()))
    }

    fun cambiarVisibilidadProducto(idProducto: Int, activo: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_PROD_ACTIVO, if (activo) 1 else 0)
        }
        db.update(TABLE_PRODUCTOS, values, "$COL_PROD_ID = ?", arrayOf(idProducto.toString()))
    }

    // =========================================================
    // COMANDAS, DETALLES Y COBROS (POS)
    // =========================================================

    fun obtenerComandaPorId(idComanda: Int): Comanda? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT c.*, COALESCE(u.$COL_USER_NOMBRE, 'Staff') AS emp_nombre
            FROM $TABLE_COMANDAS c
            LEFT JOIN $TABLE_USUARIOS u ON c.$COL_COM_EMPLEADO_ID = u.$COL_USER_ID
            WHERE c.$COL_COM_ID = ?
            """.trimIndent(),
            arrayOf(idComanda.toString())
        )
        var comanda: Comanda? = null
        if (cursor.moveToFirst()) {
            comanda = Comanda(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_COM_ID)),
                numeroMesa = cursor.getInt(cursor.getColumnIndexOrThrow(COL_COM_MESA)),
                idEmpleado = cursor.getInt(cursor.getColumnIndexOrThrow(COL_COM_EMPLEADO_ID)),
                nombreEmpleado = cursor.getString(cursor.getColumnIndexOrThrow("emp_nombre")),
                estado = cursor.getString(cursor.getColumnIndexOrThrow(COL_COM_ESTADO)),
                total = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_COM_TOTAL)),
                metodoPago = cursor.getString(cursor.getColumnIndexOrThrow(COL_COM_METODO_PAGO)),
                fechaHora = cursor.getString(cursor.getColumnIndexOrThrow(COL_COM_FECHA))
            )
        }
        cursor.close()
        return comanda
    }

    fun obtenerComandasAbiertas(): List<Comanda> {
        val lista = mutableListOf<Comanda>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_COM_ID FROM $TABLE_COMANDAS WHERE $COL_COM_ESTADO = 'ABIERTA' ORDER BY $COL_COM_ID ASC",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                obtenerComandaPorId(id)?.let { lista.add(it) }
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun obtenerMesasOcupadas(): Set<Int> {
        val ocupadas = mutableSetOf<Int>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT DISTINCT $COL_COM_MESA FROM $TABLE_COMANDAS WHERE $COL_COM_ESTADO = 'ABIERTA' AND $COL_COM_MESA > 0",
            null
        )
        if (cursor.moveToFirst()) {
            do {
                ocupadas.add(cursor.getInt(0))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return ocupadas
    }

    fun obtenerOCrearComandaMesa(numeroMesa: Int, idEmpleado: Int): Comanda {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_COM_ID FROM $TABLE_COMANDAS WHERE $COL_COM_MESA = ? AND $COL_COM_ESTADO = 'ABIERTA' LIMIT 1",
            arrayOf(numeroMesa.toString())
        )
        if (cursor.moveToFirst()) {
            val idExistente = cursor.getInt(0)
            cursor.close()
            return obtenerComandaPorId(idExistente)!!
        }
        cursor.close()
        return crearComanda(numeroMesa, idEmpleado)
    }

    fun crearPedidoParaLlevar(idEmpleado: Int): Comanda {
        return crearComanda(0, idEmpleado)
    }

    private fun crearComanda(numeroMesa: Int, idEmpleado: Int): Comanda {
        val db = writableDatabase
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_COM_MESA, numeroMesa)
            put(COL_COM_EMPLEADO_ID, idEmpleado)
            put(COL_COM_ESTADO, "ABIERTA")
            put(COL_COM_TOTAL, 0.0)
            put(COL_COM_METODO_PAGO, "Efectivo")
            put(COL_COM_FECHA, fecha)
        }
        val id = db.insert(TABLE_COMANDAS, null, values).toInt()
        return obtenerComandaPorId(id)!!
    }

    fun obtenerDetallesComanda(idComanda: Int): List<DetalleComanda> {
        val lista = mutableListOf<DetalleComanda>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT d.*, COALESCE(p.$COL_PROD_NOMBRE, 'Producto eliminado') AS prod_nombre
            FROM $TABLE_DETALLE d
            LEFT JOIN $TABLE_PRODUCTOS p ON d.$COL_DET_PRODUCTO_ID = p.$COL_PROD_ID
            WHERE d.$COL_DET_COMANDA_ID = ?
              AND d.$COL_DET_ID NOT IN (
                  SELECT id_detalle FROM $TABLE_CANCELACIONES
                  WHERE estado IN ('PENDIENTE', 'APROBADA')
              )
            ORDER BY d.$COL_DET_ID ASC
            """.trimIndent(),
            arrayOf(idComanda.toString())
        )
        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    DetalleComanda(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DET_ID)),
                        idComanda = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DET_COMANDA_ID)),
                        idProducto = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DET_PRODUCTO_ID)),
                        nombreProducto = cursor.getString(cursor.getColumnIndexOrThrow("prod_nombre")),
                        cantidad = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DET_CANTIDAD)),
                        precioUnitario = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DET_PRECIO)),
                        subtotal = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DET_SUBTOTAL)),
                        notas = cursor.getString(cursor.getColumnIndexOrThrow(COL_DET_NOTAS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun agregarProductoAComanda(idComanda: Int, producto: Producto) {
        val db = writableDatabase
        val cursor = db.rawQuery(
            """
            SELECT $COL_DET_ID, $COL_DET_CANTIDAD 
            FROM $TABLE_DETALLE 
            WHERE $COL_DET_COMANDA_ID = ? 
              AND $COL_DET_PRODUCTO_ID = ? 
              AND TRIM(COALESCE($COL_DET_NOTAS, '')) = ''
              AND $COL_DET_ID NOT IN (
                  SELECT id_detalle FROM $TABLE_CANCELACIONES WHERE estado IN ('PENDIENTE', 'APROBADA')
              )
            ORDER BY $COL_DET_ID ASC
            LIMIT 1
            """.trimIndent(),
            arrayOf(idComanda.toString(), producto.id.toString())
        )
        if (cursor.moveToFirst()) {
            val idDet = cursor.getInt(0)
            val nuevaCant = cursor.getInt(1) + 1
            cursor.close()
            cambiarCantidadDetalle(idDet, idComanda, nuevaCant, producto.precio)
        } else {
            cursor.close()
            val values = ContentValues().apply {
                put(COL_DET_COMANDA_ID, idComanda)
                put(COL_DET_PRODUCTO_ID, producto.id)
                put(COL_DET_CANTIDAD, 1)
                put(COL_DET_PRECIO, producto.precio)
                put(COL_DET_SUBTOTAL, producto.precio)
                put(COL_DET_NOTAS, "")
            }
            db.insert(TABLE_DETALLE, null, values)
            recalcularTotalComanda(idComanda)
        }
    }

    fun cambiarCantidadDetalle(idDetalle: Int, idComanda: Int, nuevaCantidad: Int, precioUnitario: Double) {
        val db = writableDatabase
        if (nuevaCantidad <= 0) {
            db.delete(TABLE_DETALLE, "$COL_DET_ID = ?", arrayOf(idDetalle.toString()))
        } else {
            val values = ContentValues().apply {
                put(COL_DET_CANTIDAD, nuevaCantidad)
                put(COL_DET_SUBTOTAL, nuevaCantidad * precioUnitario)
            }
            db.update(TABLE_DETALLE, values, "$COL_DET_ID = ?", arrayOf(idDetalle.toString()))
        }
        recalcularTotalComanda(idComanda)
    }

    fun actualizarNotaDetalle(idDetalle: Int, nota: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_DET_NOTAS, nota.trim())
        }
        db.update(TABLE_DETALLE, values, "$COL_DET_ID = ?", arrayOf(idDetalle.toString()))
    }

    private fun recalcularTotalComanda(idComanda: Int) {
        val db = writableDatabase
        val cursor = db.rawQuery(
            """
            SELECT COALESCE(SUM($COL_DET_SUBTOTAL), 0.0) 
            FROM $TABLE_DETALLE 
            WHERE $COL_DET_COMANDA_ID = ?
              AND $COL_DET_ID NOT IN (
                  SELECT id_detalle FROM $TABLE_CANCELACIONES
                  WHERE estado IN ('PENDIENTE', 'APROBADA')
              )
            """.trimIndent(),
            arrayOf(idComanda.toString())
        )
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()

        val values = ContentValues().apply {
            put(COL_COM_TOTAL, total)
        }
        db.update(TABLE_COMANDAS, values, "$COL_COM_ID = ?", arrayOf(idComanda.toString()))
    }

    fun cobrarComanda(idComanda: Int, idEmpleado: Int, metodoPago: String) {
        val db = writableDatabase
        val detalles = obtenerDetallesComanda(idComanda)
        detalles.forEach { det ->
            db.execSQL(
                "UPDATE $TABLE_PRODUCTOS SET $COL_PROD_STOCK = MAX(0, $COL_PROD_STOCK - ?) WHERE $COL_PROD_ID = ?",
                arrayOf(det.cantidad, det.idProducto)
            )
        }

        recalcularTotalComanda(idComanda)

        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put(COL_COM_ESTADO, "COBRADA")
            put(COL_COM_EMPLEADO_ID, idEmpleado)
            put(COL_COM_METODO_PAGO, metodoPago)
            put(COL_COM_FECHA, fecha)
        }
        db.update(TABLE_COMANDAS, values, "$COL_COM_ID = ?", arrayOf(idComanda.toString()))
    }

    fun obtenerVentasCobradas(): List<Comanda> = obtenerComandasPorEstado("COBRADA")

    fun obtenerVentasCerradas(): List<Comanda> = obtenerComandasPorEstado("CERRADA")

    private fun obtenerComandasPorEstado(estado: String): List<Comanda> {
        val lista = mutableListOf<Comanda>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_COM_ID FROM $TABLE_COMANDAS WHERE $COL_COM_ESTADO = ? ORDER BY $COL_COM_ID DESC",
            arrayOf(estado)
        )
        if (cursor.moveToFirst()) {
            do {
                obtenerComandaPorId(cursor.getInt(0))?.let { lista.add(it) }
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }


    fun solicitarCancelacionDetalle(
        idDetalle: Int,
        idComanda: Int,
        numeroMesa: Int,
        nombreProducto: String,
        cantidad: Int,
        subtotal: Double,
        motivo: String,
        empleadoNombre: String
    ): Boolean {
        val db = writableDatabase
        val check = db.rawQuery(
            "SELECT id FROM $TABLE_CANCELACIONES WHERE id_detalle = ? AND estado = 'PENDIENTE'",
            arrayOf(idDetalle.toString())
        )
        val yaExiste = check.moveToFirst()
        check.close()
        if (yaExiste) return false

        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val values = ContentValues().apply {
            put("id_comanda", idComanda)
            put("id_detalle", idDetalle)
            put("numero_mesa", numeroMesa)
            put("nombre_producto", nombreProducto)
            put("cantidad", cantidad)
            put("subtotal", subtotal)
            put("motivo", motivo.ifBlank { "Sin motivo especificado" })
            put("empleado_nombre", empleadoNombre)
            put("estado", "PENDIENTE")
            put("fecha_hora", fecha)
        }
        val insertado = db.insert(TABLE_CANCELACIONES, null, values) != -1L
        if (insertado) {
            recalcularTotalComanda(idComanda)
        }
        return insertado
    }

    fun obtenerIdsDetallesConCancelacionPendiente(idComanda: Int): Set<Int> {
        val ids = mutableSetOf<Int>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id_detalle FROM $TABLE_CANCELACIONES WHERE id_comanda = ? AND estado = 'PENDIENTE'",
            arrayOf(idComanda.toString())
        )
        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return ids
    }

    fun obtenerCancelacionesPendientes(): List<SolicitudCancelacion> {
        val lista = mutableListOf<SolicitudCancelacion>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT id, id_comanda, id_detalle, numero_mesa, nombre_producto,
                   cantidad, subtotal, motivo, empleado_nombre, estado, fecha_hora
            FROM $TABLE_CANCELACIONES
            WHERE estado = 'PENDIENTE'
            ORDER BY id DESC
            """.trimIndent(),
            null
        )
        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    SolicitudCancelacion(
                        id = cursor.getInt(0),
                        idComanda = cursor.getInt(1),
                        idDetalle = cursor.getInt(2),
                        numeroMesa = cursor.getInt(3),
                        nombreProducto = cursor.getString(4),
                        cantidad = cursor.getInt(5),
                        subtotal = cursor.getDouble(6),
                        motivo = cursor.getString(7),
                        empleadoNombre = cursor.getString(8),
                        estado = cursor.getString(9),
                        fechaHora = cursor.getString(10)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun aprobarCancelacion(idCancelacion: Int) {
        val db = writableDatabase
        val cursor = db.rawQuery(
            "SELECT id_comanda, id_detalle FROM $TABLE_CANCELACIONES WHERE id = ?",
            arrayOf(idCancelacion.toString())
        )
        if (cursor.moveToFirst()) {
            val idComanda = cursor.getInt(0)
            val idDetalle = cursor.getInt(1)
            cursor.close()

            db.delete(TABLE_DETALLE, "$COL_DET_ID = ?", arrayOf(idDetalle.toString()))

            val sumCursor = db.rawQuery(
                "SELECT COALESCE(SUM($COL_DET_SUBTOTAL), 0), COUNT(*) FROM $TABLE_DETALLE WHERE $COL_DET_COMANDA_ID = ?",
                arrayOf(idComanda.toString())
            )
            var nuevoTotal = 0.0
            var itemsRestantes = 0
            if (sumCursor.moveToFirst()) {
                nuevoTotal = sumCursor.getDouble(0)
                itemsRestantes = sumCursor.getInt(1)
            }
            sumCursor.close()

            if (itemsRestantes == 0) {
                db.delete(
                    TABLE_COMANDAS,
                    "$COL_COM_ID = ? AND $COL_COM_ESTADO = 'ABIERTA'",
                    arrayOf(idComanda.toString())
                )
            } else {
                val comValues = ContentValues().apply {
                    put(COL_COM_TOTAL, nuevoTotal)
                }
                db.update(TABLE_COMANDAS, comValues, "$COL_COM_ID = ?", arrayOf(idComanda.toString()))
            }

            val cancValues = ContentValues().apply {
                put("estado", "APROBADA")
            }
            db.update(TABLE_CANCELACIONES, cancValues, "id = ?", arrayOf(idCancelacion.toString()))
        } else {
            cursor.close()
        }
    }

    fun rechazarCancelacion(idCancelacion: Int) {
        val db = writableDatabase
        val cursor = db.rawQuery(
            "SELECT id_comanda FROM $TABLE_CANCELACIONES WHERE id = ?",
            arrayOf(idCancelacion.toString())
        )
        var idComanda = -1
        if (cursor.moveToFirst()) {
            idComanda = cursor.getInt(0)
        }
        cursor.close()

        val values = ContentValues().apply {
            put("estado", "RECHAZADA")
        }
        db.update(TABLE_CANCELACIONES, values, "id = ?", arrayOf(idCancelacion.toString()))

        if (idComanda != -1) {
            recalcularTotalComanda(idComanda)
        }
    }



    fun tieneProductos(): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_PRODUCTOS", null)
        var hayCatalogoCompleto = false
        if (cursor.moveToFirst()) {
            hayCatalogoCompleto = cursor.getInt(0) > 10
        }
        cursor.close()
        return hayCatalogoCompleto
    }

    fun insertarBebidasDesdeApi(
        bebidas: List<DrinkItem>,
        precioBase: Double
    ) {
        val db = writableDatabase
        bebidas.forEach { item ->
            val nombre = item.strDrink?.trim().orEmpty()
            if (nombre.isNotBlank() && !existeProductoPorNombre(nombre)) {
                val values = ContentValues().apply {
                    put(COL_PROD_NOMBRE, nombre)
                    put(
                        COL_PROD_CATEGORIA,
                        if (nombre.contains("Iced", true) || nombre.contains("Cold", true) || nombre.contains("Frappe", true)) "Fria" else "Caliente"
                    )
                    put(COL_PROD_PRECIO, precioBase)
                    put(COL_PROD_DESC, "Bebida de cafetería: $nombre")
                    put(COL_PROD_ING, "Café de especialidad, agua filtrada y complementos de barra.")
                    put(COL_PROD_RECETA, "1. Preparar base de café.\n2. Integrar ingredientes.\n3. Servir al momento.")
                    put(COL_PROD_IMAGEN, item.strDrinkThumb ?: "")
                    put(COL_PROD_STOCK, 30)
                    put(COL_PROD_ACTIVO, 1)
                }
                db.insert(TABLE_PRODUCTOS, null, values)
            }
        }
    }

    fun insertarAlimentosDesdeApi(
        alimentos: List<MealItem>,
        precioBase: Double
    ) {
        val db = writableDatabase
        alimentos.forEach { item ->
            val nombre = item.strMeal?.trim().orEmpty()
            if (nombre.isNotBlank() && !existeProductoPorNombre(nombre)) {
                val values = ContentValues().apply {
                    put(COL_PROD_NOMBRE, nombre)
                    put(COL_PROD_CATEGORIA, "Alimento")
                    put(COL_PROD_PRECIO, precioBase)
                    put(COL_PROD_DESC, "Postre artesanal: $nombre")
                    put(COL_PROD_ING, "Harina seleccionada, mantequilla, azúcar y toppings de la casa.")
                    put(COL_PROD_RECETA, "1. Emplatar porción.\n2. Decorar y servir.")
                    put(COL_PROD_IMAGEN, item.strMealThumb ?: "")
                    put(COL_PROD_STOCK, 20)
                    put(COL_PROD_ACTIVO, 1)
                }
                db.insert(TABLE_PRODUCTOS, null, values)
            }
        }
    }

    fun cargarRespaldoSampleApi() {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_PRODUCTOS", null)
        var total = 0
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }
        cursor.close()

        if (total == 0) {
            insertarProductosIniciales(writableDatabase)
        }
    }

    private fun existeProductoPorNombre(nombre: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM $TABLE_PRODUCTOS WHERE LOWER($COL_PROD_NOMBRE) = LOWER(?) LIMIT 1",
            arrayOf(nombre)
        )
        val existe = cursor.moveToFirst()
        cursor.close()
        return existe
    }



    fun eliminarComandaVacia(idComanda: Int): Boolean {
        val db = writableDatabase
        val cursor = db.rawQuery(
            """
            SELECT COUNT(*) FROM $TABLE_DETALLE 
            WHERE $COL_DET_COMANDA_ID = ?
              AND $COL_DET_ID NOT IN (
                  SELECT id_detalle FROM $TABLE_CANCELACIONES WHERE estado IN ('PENDIENTE', 'APROBADA')
              )
            """.trimIndent(),
            arrayOf(idComanda.toString())
        )
        var tieneArticulosActivos = false
        if (cursor.moveToFirst()) {
            tieneArticulosActivos = cursor.getInt(0) > 0
        }
        cursor.close()

        if (tieneArticulosActivos) return false

        // Eliminamos los detalles huérfanos que ya fueron enviados a cancelaciones (el registro de auditoría queda en TABLE_CANCELACIONES)
        db.delete(TABLE_DETALLE, "$COL_DET_COMANDA_ID = ?", arrayOf(idComanda.toString()))

        val eliminadas = db.delete(
            TABLE_COMANDAS,
            "$COL_COM_ID = ? AND $COL_COM_ESTADO = 'ABIERTA'",
            arrayOf(idComanda.toString())
        )
        return eliminadas > 0
    }

    fun eliminarCuentaYReiniciarApp() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_CANCELACIONES, null, null)
            db.delete(TABLE_DETALLE, null, null)
            db.delete(TABLE_COMANDAS, null, null)
            db.delete(TABLE_USUARIOS, null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }

        turnoPrefs.edit()
            .putBoolean("turno_abierto", false)
            .putFloat("fondo_inicial", 0f)
            .remove("fecha_apertura")
            .apply()
    }
}

data class SolicitudCancelacion(
    val id: Int,
    val idComanda: Int,
    val idDetalle: Int,
    val numeroMesa: Int,
    val nombreProducto: String,
    val cantidad: Int,
    val subtotal: Double,
    val motivo: String,
    val empleadoNombre: String,
    val estado: String,
    val fechaHora: String
)