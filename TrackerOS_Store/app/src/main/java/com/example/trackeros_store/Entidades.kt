package com.example.trackeros_store

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabla 1: USUARIOS
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val idUsuario: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val telefono: String,
    val tipoUsuario: String, // "Motociclista", "Repartidor", "Flotilla", "Vendedor", "Admin"
    val activo: Boolean = true
)

// Tabla 2: CATEGORIAS
@Entity(
    tableName = "categorias",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class Categoria(
    @PrimaryKey(autoGenerate = true) val idCategoria: Int = 0,
    val nombre: String,
    val descripcion: String? = null
)

// Tabla 3: PRODUCTOS
@Entity(
    tableName = "productos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idVendedor"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["idCategoria"],
            childColumns = ["idCategoria"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("idVendedor"), Index("idCategoria")]
)
data class Producto(
    @PrimaryKey(autoGenerate = true) val idProducto: Int = 0,
    val idVendedor: Int,
    val idCategoria: Int,
    val nombre: String,
    val descripcion: String,
    val especificaciones: String,
    val precio: Double,
    val stock: Int,
    val imagenUrl: String = "",
    val activo: Boolean = true
)

// Tabla 4: DIRECCIONES_ENVIO
@Entity(
    tableName = "direcciones_envio",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idUsuario")]
)
data class DireccionEnvio(
    @PrimaryKey(autoGenerate = true) val idDireccion: Int = 0,
    val idUsuario: Int,
    val destinatario: String,
    val telefonoContacto: String,
    val calleNumero: String,
    val colonia: String,
    val ciudad: String = "Tuxtla Gutiérrez",
    val codigoPostal: String,
    val referencias: String? = null
)

// Tabla 5: CARRITO
@Entity(
    tableName = "carrito",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["idProducto"],
            childColumns = ["idProducto"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idUsuario"), Index("idProducto")]
)
data class CarritoItem(
    @PrimaryKey(autoGenerate = true) val idCarrito: Int = 0,
    val idUsuario: Int,
    val idProducto: Int,
    val cantidad: Int
)

// Tabla 6: PEDIDOS
@Entity(
    tableName = "pedidos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DireccionEnvio::class,
            parentColumns = ["idDireccion"],
            childColumns = ["idDireccion"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["folio"], unique = true), Index("idUsuario"), Index("idDireccion")]
)
data class Pedido(
    @PrimaryKey(autoGenerate = true) val idPedido: Int = 0,
    val folio: String,
    val idUsuario: Int,
    val idDireccion: Int,
    val fechaPedido: String,
    val metodoPago: String,
    val total: Double,
    val estadoEnvio: String = "Pendiente" // Pendiente, Preparando, En camino, Entregado
)

// Tabla 7: DETALLE_PEDIDO
@Entity(
    tableName = "detalle_pedido",
    foreignKeys = [
        ForeignKey(
            entity = Pedido::class,
            parentColumns = ["idPedido"],
            childColumns = ["idPedido"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["idProducto"],
            childColumns = ["idProducto"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("idPedido"), Index("idProducto")]
)
data class DetallePedido(
    @PrimaryKey(autoGenerate = true) val idDetalle: Int = 0,
    val idPedido: Int,
    val idProducto: Int,
    val cantidad: Int,
    val precioUnitario: Double
)

// Tabla 8: RECARGAS_SIM
@Entity(
    tableName = "recargas_sim",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idUsuario")]
)
data class RecargaSim(
    @PrimaryKey(autoGenerate = true) val idRecarga: Int = 0,
    val idUsuario: Int,
    val numeroSim: String,
    val planContratado: String,
    val monto: Double,
    val fechaRecarga: String,
    val fechaVencimiento: String
)