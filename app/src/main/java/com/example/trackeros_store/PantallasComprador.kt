package com.example.trackeros_store

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaComprador(usuario: Usuario, viewModel: TrackerOsViewModel) {
    var pestanaActual by remember { mutableIntStateOf(0) }
    val carrito by viewModel.carritoUsuario.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TrackerOS Store", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${usuario.nombre} (${usuario.tipoUsuario})", fontSize = 12.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cerrarSesion() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Salir", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestanaActual == 0,
                    onClick = { pestanaActual = 0 },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "Catálogo") },
                    label = { Text("Tienda") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 1,
                    onClick = { pestanaActual = 1 },
                    icon = {
                        BadgedBox(badge = {
                            if (carrito.isNotEmpty()) Badge { Text("${carrito.sumOf { it.cantidad }}") }
                        }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito")
                        }
                    },
                    label = { Text("Carrito") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 2,
                    onClick = { pestanaActual = 2 },
                    icon = { Icon(Icons.Default.SimCard, contentDescription = "SIM") },
                    label = { Text("Recarga SIM") }
                )
                NavigationBarItem(
                    selected = pestanaActual == 3,
                    onClick = { pestanaActual = 3 },
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = "Pedidos") },
                    label = { Text("Mis Pedidos") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (pestanaActual) {
                0 -> VistaCatalogo(viewModel)
                1 -> VistaCarritoYCheckout(viewModel)
                2 -> VistaRecargasSim(viewModel)
                3 -> VistaPedidosComprador(viewModel)
            }
        }
    }
}

// HUO 1 y HUO 2
@Composable
fun VistaCatalogo(viewModel: TrackerOsViewModel) {
    val productos by viewModel.productosActivos.collectAsState()
    val categorias by viewModel.categorias.collectAsState()
    var busqueda by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableIntStateOf(0) } // 0 = Todas
    var productoDetalle by remember { mutableStateOf<Producto?>(null) }

    val filtrados = productos.filter { prod ->
        val coincideCat = categoriaSeleccionada == 0 || prod.idCategoria == categoriaSeleccionada
        val coincideTexto = prod.nombre.contains(busqueda, ignoreCase = true) ||
                prod.descripcion.contains(busqueda, ignoreCase = true)
        coincideCat && coincideTexto
    }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar GPS, cascos, refacciones...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = categoriaSeleccionada == 0,
                    onClick = { categoriaSeleccionada = 0 },
                    label = { Text("Todas") }
                )
            }
            items(categorias) { cat ->
                FilterChip(
                    selected = categoriaSeleccionada == cat.idCategoria,
                    onClick = { categoriaSeleccionada = cat.idCategoria },
                    label = { Text(cat.nombre) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtrados) { prod ->
                val nombreCat = categorias.find { it.idCategoria == prod.idCategoria }?.nombre ?: "General"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { productoDetalle = prod },
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(60.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when {
                                        nombreCat.contains("Casco", true) -> Icons.Default.SportsMotorsports
                                        nombreCat.contains("Tracker", true) -> Icons.Default.GpsFixed
                                        else -> Icons.Default.Build
                                    },
                                    contentDescription = null,
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(nombreCat, fontSize = 11.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                            Text(prod.nombre, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("$${String.format("%.2f", prod.precio)} MXN", fontWeight = FontWeight.SemiBold, color = Color(0xFF16A34A))
                            Text(
                                text = if (prod.stock > 0) "Disponibles: ${prod.stock} pzas" else "AGOTADO",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (prod.stock > 0) Color.Gray else Color.Red
                            )
                        }
                    }
                }
            }
        }
    }

    // HUO 2: Modal de Detalles del Producto
    productoDetalle?.let { prod ->
        AlertDialog(
            onDismissRequest = { productoDetalle = null },
            title = { Text(prod.nombre, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(prod.descripcion, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Especificaciones Técnicas:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                    Text(prod.especificaciones, fontSize = 13.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Precio: $${String.format("%.2f", prod.precio)} MXN", fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                    Text("Inventario: ${prod.stock} piezas", fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.agregarAlCarrito(prod)
                        productoDetalle = null
                    },
                    enabled = prod.stock > 0
                ) {
                    Text(if (prod.stock > 0) "Agregar al carrito" else "Sin existencias")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoDetalle = null }) { Text("Cerrar") }
            }
        )
    }
}

// HUO 3, HUO 4 y HUO 5
@Composable
fun VistaCarritoYCheckout(viewModel: TrackerOsViewModel) {
    val carrito by viewModel.carritoUsuario.collectAsState()
    val productos by viewModel.todosProductos.collectAsState()
    val direcciones by viewModel.direccionesUsuario.collectAsState()

    var mostrarCheckout by remember { mutableStateOf(false) }
    var mostrarNuevaDireccion by remember { mutableStateOf(false) }
    var direccionSeleccionadaId by remember { mutableIntStateOf(0) }
    var metodoPago by remember { mutableStateOf("Tarjeta de Crédito / Débito") }

    // Campos dirección HUO 4
    var dest by remember { mutableStateOf("") }
    var tel by remember { mutableStateOf("") }
    var calle by remember { mutableStateOf("") }
    var col by remember { mutableStateOf("") }
    var ciudad by remember { mutableStateOf("Tuxtla Gutiérrez") }
    var cp by remember { mutableStateOf("") }
    var ref by remember { mutableStateOf("") }

    LaunchedEffect(direcciones) {
        if (direcciones.isNotEmpty() && direccionSeleccionadaId == 0) {
            direccionSeleccionadaId = direcciones.first().idDireccion
        }
    }

    val total = carrito.sumOf { item ->
        val prod = productos.find { it.idProducto == item.idProducto }
        (prod?.precio ?: 0.0) * item.cantidad
    }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Text("Mi Carrito de Compras", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (carrito.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Tu carrito está vacío. Explora la tienda para agregar productos.", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(carrito) { item ->
                    val prod = productos.find { it.idProducto == item.idProducto } ?: return@items
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.nombre, fontWeight = FontWeight.Bold)
                                Text("$${String.format("%.2f", prod.precio)} c/u", fontSize = 13.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.cambiarCantidadCarrito(item, -1, prod.stock) }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Menos")
                            }
                            Text("${item.cantidad}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { viewModel.cambiarCantidadCarrito(item, 1, prod.stock) }) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = "Más")
                            }
                            IconButton(onClick = { viewModel.eliminarDeCarrito(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Quitar", tint = Color.Red)
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total a pagar:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("$${String.format("%.2f", total)} MXN", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF16A34A))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { mostrarCheckout = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continuar a Envío y Pago")
                    }
                }
            }
        }
    }

    // Diálogo HUO 4 y HUO 5
    if (mostrarCheckout) {
        AlertDialog(
            onDismissRequest = { mostrarCheckout = false },
            title = { Text("Dirección de Envío y Pago", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Selecciona Dirección en Chiapas:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    direcciones.forEach { dir ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { direccionSeleccionadaId = dir.idDireccion }
                        ) {
                            RadioButton(
                                selected = direccionSeleccionadaId == dir.idDireccion,
                                onClick = { direccionSeleccionadaId = dir.idDireccion }
                            )
                            Text("${dir.calleNumero}, Col. ${dir.colonia}, ${dir.ciudad} CP ${dir.codigoPostal}", fontSize = 12.sp)
                        }
                    }
                    TextButton(onClick = { mostrarNuevaDireccion = true }) {
                        Text("+ Registrar nueva dirección")
                    }

                    Text("2. Método de Pago:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    listOf("Tarjeta de Crédito / Débito", "Transferencia SPEI", "Pago contra entrega").forEach { metodo ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { metodoPago = metodo }
                        ) {
                            RadioButton(selected = metodoPago == metodo, onClick = { metodoPago = metodo })
                            Text(metodo, fontSize = 13.sp)
                        }
                    }
                    Text("Total final: $${String.format("%.2f", total)} MXN", fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmarCompra(direccionSeleccionadaId, metodoPago) {
                            mostrarCheckout = false
                        }
                    },
                    enabled = direccionSeleccionadaId != 0
                ) { Text("Confirmar y Pagar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCheckout = false }) { Text("Cancelar") }
            }
        )
    }

    // Modal Nueva Dirección (HUO 4)
    if (mostrarNuevaDireccion) {
        AlertDialog(
            onDismissRequest = { mostrarNuevaDireccion = false },
            title = { Text("Nueva Dirección de Entrega") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = dest, onValueChange = { dest = it }, label = { Text("Nombre quien recibe") }, singleLine = true)
                    OutlinedTextField(value = tel, onValueChange = { tel = it }, label = { Text("Teléfono (10 dígitos)") }, singleLine = true)
                    OutlinedTextField(value = calle, onValueChange = { calle = it }, label = { Text("Calle y número") }, singleLine = true)
                    OutlinedTextField(value = col, onValueChange = { col = it }, label = { Text("Colonia") }, singleLine = true)
                    OutlinedTextField(value = ciudad, onValueChange = { ciudad = it }, label = { Text("Ciudad / Municipio") }, singleLine = true)
                    OutlinedTextField(value = cp, onValueChange = { cp = it }, label = { Text("Código Postal (5 dígitos)") }, singleLine = true)
                    OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Referencias (opcional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.guardarDireccion(dest, tel, calle, col, ciudad, cp, ref)
                    mostrarNuevaDireccion = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarNuevaDireccion = false }) { Text("Cancelar") }
            }
        )
    }
}

// HUO 6: Recarga SIM GSM
@Composable
fun VistaRecargasSim(viewModel: TrackerOsViewModel) {
    val recargas by viewModel.recargasUsuario.collectAsState()
    var numeroSim by remember { mutableStateOf("") }
    var planSeleccionado by remember { mutableStateOf("Plan Mensual Individual (30 días)") }
    var montoSeleccionado by remember { mutableDoubleStateOf(149.0) }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Text("Renovación de Datos SIM TrackerOS", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = numeroSim,
            onValueChange = { numeroSim = it },
            label = { Text("Número telefónico o ICCID de SIM (10-20 dígitos)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text("Elige paquete de conectividad:", fontWeight = FontWeight.SemiBold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = montoSeleccionado == 149.0,
                onClick = {
                    planSeleccionado = "Plan Mensual Individual (30 días)"
                    montoSeleccionado = 149.0
                },
                label = { Text("Individual $149") }
            )
            FilterChip(
                selected = montoSeleccionado == 599.0,
                onClick = {
                    planSeleccionado = "Paquete Flotilla 5 SIMs (30 días)"
                    montoSeleccionado = 599.0
                },
                label = { Text("Flotilla $599") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                viewModel.procesarRecargaSim(numeroSim, planSeleccionado, montoSeleccionado)
                numeroSim = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pagar Recarga ($${String.format("%.2f", montoSeleccionado)} MXN)")
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Historial de Recargas:", fontWeight = FontWeight.Bold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(recargas) { rec ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("SIM: ${rec.numeroSim} • $${String.format("%.2f", rec.monto)}", fontWeight = FontWeight.Bold)
                        Text(rec.planContratado, fontSize = 13.sp)
                        Text("Pagado: ${rec.fechaRecarga} | Vence: ${rec.fechaVencimiento}", fontSize = 12.sp, color = Color(0xFF0284C7))
                    }
                }
            }
        }
    }
}

// Seguimiento de Pedidos (HUO 5 / HUO 9)
@Composable
fun VistaPedidosComprador(viewModel: TrackerOsViewModel) {
    val pedidos by viewModel.pedidosUsuario.collectAsState()
    val detalles by viewModel.todosDetalles.collectAsState()
    val productos by viewModel.todosProductos.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Text("Mis Pedidos Realizados", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (pedidos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aún no has realizado compras.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(pedidos) { pedido ->
                    val itemsPedido = detalles.filter { it.idPedido == pedido.idPedido }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(pedido.folio, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Surface(
                                    color = Color(0xFFDBEAFE),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        pedido.estadoEnvio,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1D4ED8)
                                    )
                                }
                            }
                            Text("Fecha: ${pedido.fechaPedido} • ${pedido.metodoPago}", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            itemsPedido.forEach { det ->
                                val nombreProd = productos.find { it.idProducto == det.idProducto }?.nombre ?: "Artículo"
                                Text("• ${det.cantidad}x $nombreProd ($${det.precioUnitario})", fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Total: $${String.format("%.2f", pedido.total)} MXN", fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }
                    }
                }
            }
        }
    }
}