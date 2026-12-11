package com.example.trackeros_store

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun PantallaVendedor(usuario: Usuario, viewModel: TrackerOsViewModel) {
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panel Vendedor • TrackerOS", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(usuario.nombre, fontSize = 12.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cerrarSesion() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Salir", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E293B),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventario") },
                    label = { Text("Mis Productos") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.AddBox, contentDescription = "Publicar") },
                    label = { Text("Publicar") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = "Ventas") },
                    label = { Text("Ventas / Envíos") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (tab) {
                0 -> VistaInventarioVendedor(viewModel)
                1 -> VistaPublicarProducto(viewModel) { tab = 0 }
                2 -> VistaVentasVendedor(viewModel)
            }
        }
    }
}

// HUO 7: Publicar Producto
@Composable
fun VistaPublicarProducto(viewModel: TrackerOsViewModel, onPublicado: () -> Unit) {
    val categorias by viewModel.categorias.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var especificaciones by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var idCat by remember { mutableIntStateOf(0) }

    LaunchedEffect(categorias) {
        if (categorias.isNotEmpty() && idCat == 0) idCat = categorias.first().idCategoria
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Publicar Nuevo Artículo", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Categoría:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            categorias.forEach { cat ->
                FilterChip(
                    selected = idCat == cat.idCategoria,
                    onClick = { idCat = cat.idCategoria },
                    label = { Text(cat.nombre, fontSize = 11.sp) }
                )
            }
        }
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del producto") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción comercial") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = especificaciones, onValueChange = { especificaciones = it }, label = { Text("Especificaciones técnicas") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio MXN (ej. 1250.00)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Piezas disponibles (stock)") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                viewModel.publicarProducto(idCat, nombre, descripcion, especificaciones, precio, stock)
                onPublicado()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Publicar en Catálogo")
        }
    }
}

// HUO 8: Editar precio, inventario y estado activo
@Composable
fun VistaInventarioVendedor(viewModel: TrackerOsViewModel) {
    val misProductos by viewModel.productosVendedor.collectAsState()
    var productoEditar by remember { mutableStateOf<Producto?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Text("Mi Inventario (${misProductos.size})", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(misProductos) { prod ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.nombre, fontWeight = FontWeight.Bold)
                            Text(
                                "Precio: $${
                                    String.format(
                                        "%.2f",
                                        prod.precio
                                    )
                                } | Stock: ${prod.stock}", fontSize = 13.sp
                            )
                            Text(
                                if (prod.activo) "Visible en tienda" else "Desactivado",
                                fontSize = 12.sp,
                                color = if (prod.activo) Color(0xFF16A34A) else Color.Red
                            )
                        }
                        IconButton(onClick = { productoEditar = prod }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                    }
                }
            }
        }
    }

    productoEditar?.let { prod ->
        var precioTxt by remember { mutableStateOf(prod.precio.toString()) }
        var stockTxt by remember { mutableStateOf(prod.stock.toString()) }
        var activo by remember { mutableStateOf(prod.activo) }

        AlertDialog(
            onDismissRequest = { productoEditar = null },
            title = { Text("Editar: ${prod.nombre}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = precioTxt, onValueChange = { precioTxt = it }, label = { Text("Nuevo precio") })
                    OutlinedTextField(value = stockTxt, onValueChange = { stockTxt = it }, label = { Text("Nuevo stock") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = activo, onCheckedChange = { activo = it })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (activo) "Producto Activo" else "Producto Oculto")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val p = precioTxt.toDoubleOrNull() ?: prod.precio
                    val s = stockTxt.toIntOrNull() ?: prod.stock
                    viewModel.actualizarProductoVendedor(prod, p, s, activo)
                    productoEditar = null
                }) { Text("Guardar Cambios") }
            },
            dismissButton = {
                TextButton(onClick = { productoEditar = null }) { Text("Cancelar") }
            }
        )
    }
}

// HUO 9: Control de ventas y envíos
@Composable
fun VistaVentasVendedor(viewModel: TrackerOsViewModel) {
    val pedidos by viewModel.todosPedidos.collectAsState()
    val detalles by viewModel.todosDetalles.collectAsState()
    val productos by viewModel.todosProductos.collectAsState()
    val direcciones by viewModel.todasDirecciones.collectAsState()
    val estados = listOf("Pendiente", "Preparando", "En camino", "Entregado")

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Text("Control de Ventas y Envíos", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(pedidos) { pedido ->
                val dir = direcciones.find { it.idDireccion == pedido.idDireccion }
                val itemsOrden = detalles.filter { it.idPedido == pedido.idPedido }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Folio: ${pedido.folio} • Total: $${
                                String.format(
                                    "%.2f",
                                    pedido.total
                                )
                            }", fontWeight = FontWeight.Bold
                        )
                        dir?.let {
                            Text(
                                "Enviar a: ${it.destinatario} (${it.calleNumero}, ${it.colonia}, ${it.ciudad})",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        itemsOrden.forEach { det ->
                            val nombreProd =
                                productos.find { it.idProducto == det.idProducto }?.nombre
                                    ?: "Producto"
                            Text("• ${det.cantidad}x $nombreProd", fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Cambiar estatus:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            estados.forEach { est ->
                                FilterChip(
                                    selected = pedido.estadoEnvio == est,
                                    onClick = {
                                        viewModel.cambiarEstadoPedido(
                                            pedido.idPedido,
                                            est
                                        )
                                    },
                                    label = { Text(est, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// HUO 10: Panel de Administrador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdmin(usuario: Usuario, viewModel: TrackerOsViewModel) {
    var tab by remember { mutableIntStateOf(0) }
    val categorias by viewModel.categorias.collectAsState()
    val usuarios by viewModel.todosUsuarios.collectAsState()
    var nuevaCatNombre by remember { mutableStateOf("") }
    var nuevaCatDesc by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administración TrackerOS", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                actions = {
                    IconButton(onClick = { viewModel.cerrarSesion() }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Salir", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF312E81),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Category, contentDescription = "Categorías") },
                    label = { Text("Categorías") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Usuarios") },
                    label = { Text("Cuentas") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(14.dp)) {
            if (tab == 0) {
                Text("Gestión de Categorías", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = nuevaCatNombre, onValueChange = { nuevaCatNombre = it }, label = { Text("Nueva categoría") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = nuevaCatDesc, onValueChange = { nuevaCatDesc = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        viewModel.crearCategoria(nuevaCatNombre, nuevaCatDesc)
                        nuevaCatNombre = ""
                        nuevaCatDesc = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Agregar Categoría") }

                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categorias) { cat ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.nombre, fontWeight = FontWeight.Bold)
                                    Text(
                                        cat.descripcion ?: "",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(onClick = { viewModel.eliminarCategoria(cat) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Text("Moderación de Usuarios", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(usuarios) { user ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${user.nombre} (${user.tipoUsuario})",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(user.correo, fontSize = 12.sp, color = Color.Gray)
                                }
                                Switch(
                                    checked = user.activo,
                                    onCheckedChange = { viewModel.alternarEstadoUsuario(user) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}