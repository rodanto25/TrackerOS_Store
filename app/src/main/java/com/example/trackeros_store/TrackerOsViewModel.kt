package com.example.trackeros_store

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class TrackerOsViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = TrackerOsDatabase.obtenerInstancia(application).dao()

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _mensajeEvento = MutableStateFlow<String?>(null)
    val mensajeEvento: StateFlow<String?> = _mensajeEvento.asStateFlow()

    // Flujos globales
    val categorias: StateFlow<List<Categoria>> = dao.observarCategorias()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productosActivos: StateFlow<List<Producto>> = dao.observarProductosActivos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosProductos: StateFlow<List<Producto>> = dao.observarTodosProductos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosUsuarios: StateFlow<List<Usuario>> = dao.observarTodosUsuarios()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosPedidos: StateFlow<List<Pedido>> = dao.observarTodosPedidos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosDetalles: StateFlow<List<DetallePedido>> = dao.observarTodosDetalles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todasDirecciones: StateFlow<List<DireccionEnvio>> = dao.observarTodasDirecciones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flujos dependientes del usuario activo
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val carritoUsuario: StateFlow<List<CarritoItem>> = _usuarioActual.flatMapLatest { user ->
        if (user != null) dao.observarCarritoUsuario(user.idUsuario) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val direccionesUsuario: StateFlow<List<DireccionEnvio>> = _usuarioActual.flatMapLatest { user ->
        if (user != null) dao.observarDireccionesUsuario(user.idUsuario) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val pedidosUsuario: StateFlow<List<Pedido>> = _usuarioActual.flatMapLatest { user ->
        if (user != null) dao.observarPedidosUsuario(user.idUsuario) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val recargasUsuario: StateFlow<List<RecargaSim>> = _usuarioActual.flatMapLatest { user ->
        if (user != null) dao.observarRecargasUsuario(user.idUsuario) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val productosVendedor: StateFlow<List<Producto>> = _usuarioActual.flatMapLatest { user ->
        if (user != null) dao.observarProductosVendedor(user.idUsuario) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        sincronizarInicialConNube()
    }

    private fun sincronizarInicialConNube() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Esperar a que Room termine de crear los datos iniciales
                val usuariosLocales = dao.observarTodosUsuarios().first { it.isNotEmpty() }
                val usuariosNube = CloudClient.api.obtenerUsuarios()

                if (usuariosNube.isNullOrEmpty()) {
                    // Primera vez: subir las 8 tablas semilla a Firebase
                    usuariosLocales.forEach { CloudClient.api.guardarUsuario("id_${it.idUsuario}", it) }
                    dao.observarCategorias().first().forEach { CloudClient.api.guardarCategoria("id_${it.idCategoria}", it) }
                    dao.observarTodosProductos().first().forEach { CloudClient.api.guardarProducto("id_${it.idProducto}", it) }
                    dao.observarTodasDirecciones().first().forEach { CloudClient.api.guardarDireccion("id_${it.idDireccion}", it) }
                } else {
                    // Descargar datos existentes en Firebase hacia Room
                    dao.upsertUsuarios(usuariosNube.values.toList())
                    CloudClient.api.obtenerCategorias()?.values?.let { dao.upsertCategorias(it.toList()) }
                    CloudClient.api.obtenerProductos()?.values?.let { dao.upsertProductos(it.toList()) }
                    CloudClient.api.obtenerDirecciones()?.values?.let { dao.upsertDirecciones(it.toList()) }
                    CloudClient.api.obtenerCarrito()?.values?.let { dao.upsertCarrito(it.toList()) }
                    CloudClient.api.obtenerPedidos()?.values?.let { dao.upsertPedidos(it.toList()) }
                    CloudClient.api.obtenerDetallesPedido()?.values?.let { dao.upsertDetalles(it.toList()) }
                    CloudClient.api.obtenerRecargasSim()?.values?.let { dao.upsertRecargas(it.toList()) }
                }
            } catch (_: Exception) {
                // Si no hay internet, la app sigue funcionando con Room local
            }
        }
    }

    private fun subirTablaCompletaAsync() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                dao.observarTodosUsuarios().first().forEach { CloudClient.api.guardarUsuario("id_${it.idUsuario}", it) }
                dao.observarCategorias().first().forEach { CloudClient.api.guardarCategoria("id_${it.idCategoria}", it) }
                dao.observarTodosProductos().first().forEach { CloudClient.api.guardarProducto("id_${it.idProducto}", it) }
                dao.observarTodasDirecciones().first().forEach { CloudClient.api.guardarDireccion("id_${it.idDireccion}", it) }
                dao.observarTodoCarrito().first().forEach { CloudClient.api.guardarCarritoItem("id_${it.idCarrito}", it) }
                dao.observarTodosPedidos().first().forEach { CloudClient.api.guardarPedido("id_${it.idPedido}", it) }
                dao.observarTodosDetalles().first().forEach { CloudClient.api.guardarDetallePedido("id_${it.idDetalle}", it) }
                dao.observarTodasRecargas().first().forEach { CloudClient.api.guardarRecargaSim("id_${it.idRecarga}", it) }
            } catch (_: Exception) { }
        }
    }

    fun limpiarMensaje() {
        _mensajeEvento.value = null
    }

    // --- AUTENTICACIÓN ---
    fun iniciarSesion(correo: String, contrasena: String) {
        if (correo.isBlank() || contrasena.isBlank()) {
            _mensajeEvento.value = "Ingresa correo y contraseña."
            return
        }
        viewModelScope.launch {
            val user = dao.iniciarSesion(correo.trim(), contrasena.trim())
            when {
                user == null -> _mensajeEvento.value = "Credenciales incorrectas."
                !user.activo -> _mensajeEvento.value = "Esta cuenta está suspendida por el administrador."
                else -> _usuarioActual.value = user
            }
        }
    }

    fun registrarUsuario(nombre: String, correo: String, contrasena: String, telefono: String, rol: String) {
        if (nombre.isBlank() || correo.isBlank() || contrasena.length < 4 || telefono.length < 10) {
            _mensajeEvento.value = "Completa todos los campos (teléfono 10 dígitos, contraseña mín. 4 caracteres)."
            return
        }
        viewModelScope.launch {
            try {
                val idNuevo = dao.insertarUsuario(
                    Usuario(
                        nombre = nombre.trim(),
                        correo = correo.trim(),
                        contrasena = contrasena.trim(),
                        telefono = telefono.trim(),
                        tipoUsuario = rol
                    )
                ).toInt()
                val nuevoUsuario = dao.obtenerUsuarioPorId(idNuevo)
                _usuarioActual.value = nuevoUsuario
                nuevoUsuario?.let {
                    withContext(Dispatchers.IO) {
                        runCatching { CloudClient.api.guardarUsuario("id_${it.idUsuario}", it) }
                    }
                }
                _mensajeEvento.value = "Cuenta creada y sincronizada en la nube."
            } catch (e: Exception) {
                _mensajeEvento.value = "Ese correo ya está registrado."
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }

    // --- HUO 3: CARRITO DE COMPRAS ---
    fun agregarAlCarrito(producto: Producto) {
        val user = _usuarioActual.value ?: return
        if (producto.stock <= 0) {
            _mensajeEvento.value = "Producto agotado."
            return
        }
        viewModelScope.launch {
            val existente = dao.buscarItemCarrito(user.idUsuario, producto.idProducto)
            if (existente != null) {
                if (existente.cantidad < producto.stock) {
                    val actualizado = existente.copy(cantidad = existente.cantidad + 1)
                    dao.actualizarCarrito(actualizado)
                    withContext(Dispatchers.IO) {
                        runCatching { CloudClient.api.guardarCarritoItem("id_${actualizado.idCarrito}", actualizado) }
                    }
                    _mensajeEvento.value = "Cantidad actualizada en el carrito."
                } else {
                    _mensajeEvento.value = "Alcanzaste el máximo disponible (${producto.stock} pzas)."
                }
            } else {
                dao.insertarCarrito(
                    CarritoItem(idUsuario = user.idUsuario, idProducto = producto.idProducto, cantidad = 1)
                )
                subirTablaCompletaAsync()
                _mensajeEvento.value = "Agregado al carrito."
            }
        }
    }

    fun cambiarCantidadCarrito(item: CarritoItem, delta: Int, stockMaximo: Int) {
        viewModelScope.launch {
            val nuevaCantidad = item.cantidad + delta
            when {
                nuevaCantidad <= 0 -> eliminarDeCarrito(item)
                nuevaCantidad > stockMaximo -> _mensajeEvento.value = "Solo hay $stockMaximo piezas disponibles."
                else -> {
                    val actualizado = item.copy(cantidad = nuevaCantidad)
                    dao.actualizarCarrito(actualizado)
                    withContext(Dispatchers.IO) {
                        runCatching { CloudClient.api.guardarCarritoItem("id_${actualizado.idCarrito}", actualizado) }
                    }
                }
            }
        }
    }

    fun eliminarDeCarrito(item: CarritoItem) {
        viewModelScope.launch {
            dao.eliminarCarrito(item)
            withContext(Dispatchers.IO) {
                runCatching { CloudClient.api.eliminarCarritoItem("id_${item.idCarrito}") }
            }
        }
    }

    // --- HUO 4: DIRECCIONES DE ENVÍO ---
    fun guardarDireccion(
        destinatario: String,
        telefono: String,
        calleNumero: String,
        colonia: String,
        ciudad: String,
        cp: String,
        referencias: String
    ) {
        val user = _usuarioActual.value ?: return
        if (destinatario.isBlank() || calleNumero.isBlank() || colonia.isBlank() || ciudad.isBlank()) {
            _mensajeEvento.value = "Completa los campos obligatorios de la dirección."
            return
        }
        if (!telefono.all { it.isDigit() } || telefono.length < 10) {
            _mensajeEvento.value = "El teléfono debe contener al menos 10 dígitos numéricos."
            return
        }
        if (!cp.all { it.isDigit() } || cp.length != 5) {
            _mensajeEvento.value = "El código postal debe tener exactamente 5 números."
            return
        }
        viewModelScope.launch {
            val idDir = dao.insertarDireccion(
                DireccionEnvio(
                    idUsuario = user.idUsuario,
                    destinatario = destinatario.trim(),
                    telefonoContacto = telefono.trim(),
                    calleNumero = calleNumero.trim(),
                    colonia = colonia.trim(),
                    ciudad = ciudad.trim(),
                    codigoPostal = cp.trim(),
                    referencias = referencias.trim().ifBlank { null }
                )
            ).toInt()
            subirTablaCompletaAsync()
            _mensajeEvento.value = "Dirección #$idDir guardada en la nube."
        }
    }

    // --- HUO 5: PASARELA DE PAGO Y CREACIÓN DE PEDIDO ---
    fun confirmarCompra(idDireccion: Int, metodoPago: String, onExito: (String) -> Unit) {
        val user = _usuarioActual.value ?: return
        val items = carritoUsuario.value
        viewModelScope.launch {
            val fechaHoy = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            val folioGenerado = "TRK-2026-${(100..999).random()}"
            val resultado = dao.procesarCompraTransaccion(
                idUsuario = user.idUsuario,
                idDireccion = idDireccion,
                metodoPago = metodoPago,
                fechaPedido = fechaHoy,
                folio = folioGenerado,
                itemsCarrito = items
            )
            resultado.onSuccess { folio ->
                // Borrar ítems comprados del carrito en Firebase y subir pedido + stock actualizado
                withContext(Dispatchers.IO) {
                    items.forEach { runCatching { CloudClient.api.eliminarCarritoItem("id_${it.idCarrito}") } }
                }
                subirTablaCompletaAsync()
                _mensajeEvento.value = "¡Compra confirmada y subida a la nube! Folio: $folio"
                onExito(folio)
            }.onFailure { error ->
                _mensajeEvento.value = error.message ?: "Error al procesar el pago."
            }
        }
    }

    // --- HUO 6: RECARGAS SIM GSM ---
    fun procesarRecargaSim(numeroSim: String, plan: String, monto: Double) {
        val user = _usuarioActual.value ?: return
        if (!numeroSim.all { it.isDigit() } || numeroSim.length !in 10..20) {
            _mensajeEvento.value = "Ingresa un número telefónico (10 dígitos) o código SIM válido."
            return
        }
        viewModelScope.launch {
            val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val cal = Calendar.getInstance()
            val fechaActual = formato.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 30)
            val fechaVence = formato.format(cal.time)

            dao.insertarRecargaSim(
                RecargaSim(
                    idUsuario = user.idUsuario,
                    numeroSim = numeroSim.trim(),
                    planContratado = plan,
                    monto = monto,
                    fechaRecarga = fechaActual,
                    fechaVencimiento = fechaVence
                )
            )
            subirTablaCompletaAsync()
            _mensajeEvento.value = "Recarga SIM aplicada y registrada en la nube."
        }
    }

    // --- HUO 7 y HUO 8: VENDEDOR (PUBLICAR Y EDITAR PRODUCTOS) ---
    fun publicarProducto(
        idCategoria: Int,
        nombre: String,
        descripcion: String,
        especificaciones: String,
        precioTexto: String,
        stockTexto: String
    ) {
        val user = _usuarioActual.value ?: return
        val precio = precioTexto.toDoubleOrNull()
        val stock = stockTexto.toIntOrNull()
        if (nombre.isBlank() || descripcion.isBlank() || especificaciones.isBlank() || precio == null || precio <= 0.0 || stock == null || stock < 0) {
            _mensajeEvento.value = "Verifica nombre, especificaciones, precio mayor a 0 y stock válido."
            return
        }
        viewModelScope.launch {
            dao.insertarProducto(
                Producto(
                    idVendedor = user.idUsuario,
                    idCategoria = idCategoria,
                    nombre = nombre.trim(),
                    descripcion = descripcion.trim(),
                    especificaciones = especificaciones.trim(),
                    precio = precio,
                    stock = stock,
                    activo = true
                )
            )
            subirTablaCompletaAsync()
            _mensajeEvento.value = "Producto publicado en el catálogo y la nube."
        }
    }

    fun actualizarProductoVendedor(producto: Producto, nuevoPrecio: Double, nuevoStock: Int, activo: Boolean) {
        if (nuevoPrecio <= 0.0 || nuevoStock < 0) {
            _mensajeEvento.value = "Precio debe ser mayor a 0 y stock no negativo."
            return
        }
        viewModelScope.launch {
            val actualizado = producto.copy(precio = nuevoPrecio, stock = nuevoStock, activo = activo)
            dao.actualizarProducto(actualizado)
            withContext(Dispatchers.IO) {
                runCatching { CloudClient.api.guardarProducto("id_${actualizado.idProducto}", actualizado) }
            }
            _mensajeEvento.value = "Inventario actualizado en la nube."
        }
    }

    // --- HUO 9: VENDEDOR (ESTADO DE ENVÍOS) ---
    fun cambiarEstadoPedido(idPedido: Int, nuevoEstado: String) {
        viewModelScope.launch {
            dao.actualizarEstadoEnvio(idPedido, nuevoEstado)
            subirTablaCompletaAsync()
            _mensajeEvento.value = "Estado del pedido actualizado a '$nuevoEstado'."
        }
    }

    // --- HUO 10: ADMINISTRADOR (CATEGORÍAS Y USUARIOS) ---
    fun crearCategoria(nombre: String, descripcion: String) {
        if (nombre.isBlank()) {
            _mensajeEvento.value = "Escribe el nombre de la categoría."
            return
        }
        viewModelScope.launch {
            try {
                dao.insertarCategoria(Categoria(nombre = nombre.trim(), descripcion = descripcion.trim()))
                subirTablaCompletaAsync()
                _mensajeEvento.value = "Categoría agregada."
            } catch (e: Exception) {
                _mensajeEvento.value = "Esa categoría ya existe."
            }
        }
    }

    fun eliminarCategoria(categoria: Categoria) {
        viewModelScope.launch {
            try {
                dao.eliminarCategoria(categoria)
                withContext(Dispatchers.IO) {
                    runCatching { CloudClient.api.eliminarCategoria("id_${categoria.idCategoria}") }
                }
                _mensajeEvento.value = "Categoría eliminada."
            } catch (e: Exception) {
                _mensajeEvento.value = "No se puede borrar una categoría que ya tiene productos."
            }
        }
    }

    fun alternarEstadoUsuario(usuario: Usuario) {
        if (usuario.idUsuario == _usuarioActual.value?.idUsuario) {
            _mensajeEvento.value = "No puedes suspender tu propia cuenta activa."
            return
        }
        viewModelScope.launch {
            dao.cambiarEstadoUsuario(usuario.idUsuario, !usuario.activo)
            subirTablaCompletaAsync()
            _mensajeEvento.value = if (!usuario.activo) "Cuenta activada." else "Cuenta suspendida."
        }
    }
}