package com.example.trackeros_store

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackerOsDao {

    // --- USUARIOS (Login, Registro y Admin HUO 10) ---
    @Query("SELECT * FROM usuarios WHERE correo = :correo AND contrasena = :contrasena LIMIT 1")
    suspend fun iniciarSesion(correo: String, contrasena: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE idUsuario = :id LIMIT 1")
    suspend fun obtenerUsuarioPorId(id: Int): Usuario?

    @Query("SELECT * FROM usuarios ORDER BY idUsuario ASC")
    fun observarTodosUsuarios(): Flow<List<Usuario>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarUsuario(usuario: Usuario): Long

    @Query("UPDATE usuarios SET activo = :activo WHERE idUsuario = :idUsuario")
    suspend fun cambiarEstadoUsuario(idUsuario: Int, activo: Boolean)

    // --- CATEGORIAS (HUO 1 y Admin HUO 10) ---
    @Query("SELECT * FROM categorias ORDER BY idCategoria ASC")
    fun observarCategorias(): Flow<List<Categoria>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarCategoria(categoria: Categoria): Long

    @Update
    suspend fun actualizarCategoria(categoria: Categoria)

    @Delete
    suspend fun eliminarCategoria(categoria: Categoria)

    // --- PRODUCTOS (Catálogo HUO 1, Detalle HUO 2, Vendedor HUO 7 y HUO 8) ---
    @Query("SELECT * FROM productos WHERE activo = 1 ORDER BY idProducto DESC")
    fun observarProductosActivos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos ORDER BY idProducto DESC")
    fun observarTodosProductos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE idVendedor = :idVendedor ORDER BY idProducto DESC")
    fun observarProductosVendedor(idVendedor: Int): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE idProducto = :idProducto LIMIT 1")
    suspend fun obtenerProductoPorId(idProducto: Int): Producto?

    @Insert
    suspend fun insertarProducto(producto: Producto): Long

    @Update
    suspend fun actualizarProducto(producto: Producto)

    @Query("UPDATE productos SET stock = stock - :cantidad WHERE idProducto = :idProducto AND stock >= :cantidad")
    suspend fun descontarStock(idProducto: Int, cantidad: Int): Int

    // --- CARRITO (HUO 3) ---
    @Query("SELECT * FROM carrito WHERE idUsuario = :idUsuario")
    fun observarCarritoUsuario(idUsuario: Int): Flow<List<CarritoItem>>

    @Query("SELECT * FROM carrito WHERE idUsuario = :idUsuario AND idProducto = :idProducto LIMIT 1")
    suspend fun buscarItemCarrito(idUsuario: Int, idProducto: Int): CarritoItem?

    @Insert
    suspend fun insertarCarrito(item: CarritoItem)

    @Update
    suspend fun actualizarCarrito(item: CarritoItem)

    @Delete
    suspend fun eliminarCarrito(item: CarritoItem)

    @Query("DELETE FROM carrito WHERE idUsuario = :idUsuario")
    suspend fun vaciarCarrito(idUsuario: Int)

    // --- DIRECCIONES DE ENVIO (HUO 4) ---
    @Query("SELECT * FROM direcciones_envio WHERE idUsuario = :idUsuario ORDER BY idDireccion DESC")
    fun observarDireccionesUsuario(idUsuario: Int): Flow<List<DireccionEnvio>>

    @Insert
    suspend fun insertarDireccion(direccion: DireccionEnvio): Long

    // --- PEDIDOS Y DETALLE_PEDIDO (HUO 5 y Vendedor HUO 9) ---
    @Query("SELECT * FROM pedidos WHERE idUsuario = :idUsuario ORDER BY idPedido DESC")
    fun observarPedidosUsuario(idUsuario: Int): Flow<List<Pedido>>

    @Query("SELECT * FROM pedidos ORDER BY idPedido DESC")
    fun observarTodosPedidos(): Flow<List<Pedido>>

    @Query("SELECT * FROM detalle_pedido")
    fun observarTodosDetalles(): Flow<List<DetallePedido>>

    @Query("SELECT * FROM direcciones_envio")
    fun observarTodasDirecciones(): Flow<List<DireccionEnvio>>

    @Insert
    suspend fun insertarPedido(pedido: Pedido): Long

    @Insert
    suspend fun insertarDetalles(detalles: List<DetallePedido>)

    @Query("UPDATE pedidos SET estadoEnvio = :nuevoEstado WHERE idPedido = :idPedido")
    suspend fun actualizarEstadoEnvio(idPedido: Int, nuevoEstado: String)

    // Transacción atómica de compra (HUO 5)
    @Transaction
    suspend fun procesarCompraTransaccion(
        idUsuario: Int,
        idDireccion: Int,
        metodoPago: String,
        fechaPedido: String,
        folio: String,
        itemsCarrito: List<CarritoItem>
    ): Result<String> {
        if (itemsCarrito.isEmpty()) {
            return Result.failure(Exception("El carrito está vacío."))
        }
        var totalCalculado = 0.0
        val listaDetalles = mutableListOf<DetallePedido>()

        for (item in itemsCarrito) {
            val prod = obtenerProductoPorId(item.idProducto)
                ?: return Result.failure(Exception("Un producto ya no existe."))
            if (!prod.activo || prod.stock < item.cantidad) {
                return Result.failure(Exception("Stock insuficiente para '${prod.nombre}'. Disponible: ${prod.stock}"))
            }
            val filasAfectadas = descontarStock(prod.idProducto, item.cantidad)
            if (filasAfectadas == 0) {
                return Result.failure(Exception("No se pudo apartar el inventario de '${prod.nombre}'."))
            }
            totalCalculado += prod.precio * item.cantidad
            listaDetalles.add(
                DetallePedido(
                    idPedido = 0, // Se asigna tras insertar el pedido
                    idProducto = prod.idProducto,
                    cantidad = item.cantidad,
                    precioUnitario = prod.precio
                )
            )
        }

        val idPedidoGenerado = insertarPedido(
            Pedido(
                folio = folio,
                idUsuario = idUsuario,
                idDireccion = idDireccion,
                fechaPedido = fechaPedido,
                metodoPago = metodoPago,
                total = totalCalculado,
                estadoEnvio = "Pendiente"
            )
        ).toInt()

        val detallesConId = listaDetalles.map { it.copy(idPedido = idPedidoGenerado) }
        insertarDetalles(detallesConId)
        vaciarCarrito(idUsuario)
        return Result.success(folio)
    }

    // --- RECARGAS_SIM (HUO 6) ---
    @Query("SELECT * FROM recargas_sim WHERE idUsuario = :idUsuario ORDER BY idRecarga DESC")
    fun observarRecargasUsuario(idUsuario: Int): Flow<List<RecargaSim>>

    @Insert
    suspend fun insertarRecargaSim(recarga: RecargaSim)

    // --- MÉTODOS DE SINCRONIZACIÓN CON LA NUBE ---
    @Query("SELECT * FROM carrito")
    fun observarTodoCarrito(): Flow<List<CarritoItem>>

    @Query("SELECT * FROM recargas_sim")
    fun observarTodasRecargas(): Flow<List<RecargaSim>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsuarios(lista: List<Usuario>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategorias(lista: List<Categoria>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProductos(lista: List<Producto>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDirecciones(lista: List<DireccionEnvio>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCarrito(lista: List<CarritoItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPedidos(lista: List<Pedido>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDetalles(lista: List<DetallePedido>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecargas(lista: List<RecargaSim>)
}