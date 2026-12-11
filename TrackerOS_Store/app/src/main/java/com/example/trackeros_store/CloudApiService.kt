package com.example.trackeros_store

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface FirebaseStoreApi {

    // 1. USUARIOS
    @GET("usuarios.json")
    suspend fun obtenerUsuarios(): Map<String, Usuario>?

    @PUT("usuarios/{key}.json")
    suspend fun guardarUsuario(@Path("key") key: String, @Body usuario: Usuario): Usuario

    // 2. CATEGORIAS
    @GET("categorias.json")
    suspend fun obtenerCategorias(): Map<String, Categoria>?

    @PUT("categorias/{key}.json")
    suspend fun guardarCategoria(@Path("key") key: String, @Body categoria: Categoria): Categoria

    @DELETE("categorias/{key}.json")
    suspend fun eliminarCategoria(@Path("key") key: String)

    // 3. PRODUCTOS
    @GET("productos.json")
    suspend fun obtenerProductos(): Map<String, Producto>?

    @PUT("productos/{key}.json")
    suspend fun guardarProducto(@Path("key") key: String, @Body producto: Producto): Producto

    // 4. DIRECCIONES_ENVIO
    @GET("direcciones_envio.json")
    suspend fun obtenerDirecciones(): Map<String, DireccionEnvio>?

    @PUT("direcciones_envio/{key}.json")
    suspend fun guardarDireccion(@Path("key") key: String, @Body direccion: DireccionEnvio): DireccionEnvio

    // 5. CARRITO
    @GET("carrito.json")
    suspend fun obtenerCarrito(): Map<String, CarritoItem>?

    @PUT("carrito/{key}.json")
    suspend fun guardarCarritoItem(@Path("key") key: String, @Body item: CarritoItem): CarritoItem

    @DELETE("carrito/{key}.json")
    suspend fun eliminarCarritoItem(@Path("key") key: String)

    // 6. PEDIDOS
    @GET("pedidos.json")
    suspend fun obtenerPedidos(): Map<String, Pedido>?

    @PUT("pedidos/{key}.json")
    suspend fun guardarPedido(@Path("key") key: String, @Body pedido: Pedido): Pedido

    // 7. DETALLE_PEDIDO
    @GET("detalle_pedido.json")
    suspend fun obtenerDetallesPedido(): Map<String, DetallePedido>?

    @PUT("detalle_pedido/{key}.json")
    suspend fun guardarDetallePedido(@Path("key") key: String, @Body detalle: DetallePedido): DetallePedido

    // 8. RECARGAS_SIM
    @GET("recargas_sim.json")
    suspend fun obtenerRecargasSim(): Map<String, RecargaSim>?

    @PUT("recargas_sim/{key}.json")
    suspend fun guardarRecargaSim(@Path("key") key: String, @Body recarga: RecargaSim): RecargaSim
}

object CloudClient {
    // PEGA AQUÍ LA URL DE TU FIREBASE REALTIME DATABASE (terminada en /)
    private const val BASE_URL = "https://trackeros-store-default-rtdb.firebaseio.com/"

    val api: FirebaseStoreApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FirebaseStoreApi::class.java)
    }
}