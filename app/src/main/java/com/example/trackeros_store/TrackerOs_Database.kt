package com.example.trackeros_store

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Usuario::class,
        Categoria::class,
        Producto::class,
        DireccionEnvio::class,
        CarritoItem::class,
        Pedido::class,
        DetallePedido::class,
        RecargaSim::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TrackerOsDatabase : RoomDatabase() {

    abstract fun dao(): TrackerOsDao

    companion object {
        @Volatile
        private var INSTANCE: TrackerOsDatabase? = null

        fun obtenerInstancia(context: Context): TrackerOsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TrackerOsDatabase::class.java,
                    "trackeros_store_db"
                )
                    .addCallback(SemillaCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SemillaCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    poblarDatosIniciales(database.dao())
                }
            }
        }

        private suspend fun poblarDatosIniciales(dao: TrackerOsDao) {
            // 1. Usuarios iniciales (Comprador, Vendedor y Administrador)
            val idComprador = dao.insertarUsuario(
                Usuario(
                    nombre = "Ángel Soto Pérez",
                    correo = "moto@trackeros.mx",
                    contrasena = "1234",
                    telefono = "9611234567",
                    tipoUsuario = "Motociclista"
                )
            ).toInt()

            val idVendedor = dao.insertarUsuario(
                Usuario(
                    nombre = "MotoSeguridad Chiapas",
                    correo = "ventas@trackeros.mx",
                    contrasena = "1234",
                    telefono = "9619876543",
                    tipoUsuario = "Vendedor"
                )
            ).toInt()

            dao.insertarUsuario(
                Usuario(
                    nombre = "Admin TrackerOS",
                    correo = "admin@trackeros.mx",
                    contrasena = "1234",
                    telefono = "9610001122",
                    tipoUsuario = "Admin"
                )
            )

            // 2. Categorías oficiales
            val idCatTracker = dao.insertarCategoria(
                Categoria(nombre = "Unidades TrackerOS", descripcion = "Módulos GPS/GSM de rastreo y corte remoto")
            ).toInt()
            val idCatCascos = dao.insertarCategoria(
                Categoria(nombre = "Cascos", descripcion = "Cascos certificados DOT y ECE para motociclistas")
            ).toInt()
            val idCatRefacciones = dao.insertarCategoria(
                Categoria(nombre = "Refacciones", descripcion = "Sensores, arneses, balatas y componentes de mantenimiento")
            ).toInt()

            // 3. Productos iniciales
            dao.insertarProducto(
                Producto(
                    idVendedor = idVendedor,
                    idCategoria = idCatTracker,
                    nombre = "TrackerOS Pro 4G LTE + Corte de Motor",
                    descripcion = "Unidad telemática inteligente con geocercas, alerta de movimiento y apagado remoto desde la app.",
                    especificaciones = "Voltaje: 9V-90V DC | Red: 4G LTE / GSM | Batería respaldo: 450 mAh | Certificación IP67",
                    precio = 1490.00,
                    stock = 12
                )
            )
            dao.insertarProducto(
                Producto(
                    idVendedor = idVendedor,
                    idCategoria = idCatTracker,
                    nombre = "TrackerOS Mini Flotilla OBD/Batería",
                    descripcion = "Localizador compacto ideal para motocicletas de reparto y flotillas comerciales en Chiapas.",
                    especificaciones = "Precisión GPS: < 2.5m | Consumo reposo: 5mA | Antena interna dual",
                    precio = 980.00,
                    stock = 8
                )
            )
            dao.insertarProducto(
                Producto(
                    idVendedor = idVendedor,
                    idCategoria = idCatCascos,
                    nombre = "Casco Integral RiderGuard ECE 22.06",
                    descripcion = "Casco aerodinámico de doble visor con ventilación frontal y broche micrométrico reforzado.",
                    especificaciones = "Calota: Policarbonato ABS | Certificación: ECE 22.06 y DOT | Peso: 1,450 g | Talla: L",
                    precio = 2350.00,
                    stock = 5
                )
            )
            dao.insertarProducto(
                Producto(
                    idVendedor = idVendedor,
                    idCategoria = idCatCascos,
                    nombre = "Casco Abatible UrbanPro Visor Humo",
                    descripcion = "Ideal para repartidores urbanos, interior desmontable lavable y preparación para intercomunicador.",
                    especificaciones = "Certificación: DOT FMVSS 218 | Visor antirayaduras UV400 | Peso: 1,580 g",
                    precio = 1890.00,
                    stock = 0 // Agotado para probar validación de HUO 2
                )
            )
            dao.insertarProducto(
                Producto(
                    idVendedor = idVendedor,
                    idCategoria = idCatRefacciones,
                    nombre = "Kit Balatas Sinterizadas Delantera/Trasera",
                    descripcion = "Juego de pastillas de freno de alto rendimiento para uso intensivo en ciudad y carretera.",
                    especificaciones = "Compuesto: Cobre sinterizado | Compatibilidad: Motos 150cc - 250cc",
                    precio = 420.00,
                    stock = 20
                )
            )

            // 4. Dirección inicial en Tuxtla Gutiérrez
            dao.insertarDireccion(
                DireccionEnvio(
                    idUsuario = idComprador,
                    destinatario = "Ángel Soto Pérez",
                    telefonoContacto = "9611234567",
                    calleNumero = "Carretera Panamericana Km 1080",
                    colonia = "Terán",
                    ciudad = "Tuxtla Gutiérrez",
                    codigoPostal = "29050",
                    referencias = "Frente al Tecnológico Nacional de México"
                )
            )
        }
    }
}