package com.example.trackeros_store

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TrackerOsViewModel = viewModel()
            val usuarioActual by viewModel.usuarioActual.collectAsState()
            val mensaje by viewModel.mensajeEvento.collectAsState()
            val context = LocalContext.current

            LaunchedEffect(mensaje) {
                mensaje?.let {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    viewModel.limpiarMensaje()
                }
            }

            when (val user = usuarioActual) {
                null -> PantallaAcceso(viewModel = viewModel)
                else -> when (user.tipoUsuario) {
                    "Vendedor" -> PantallaVendedor(usuario = user, viewModel = viewModel)
                    "Admin" -> PantallaAdmin(usuario = user, viewModel = viewModel)
                    else -> PantallaComprador(usuario = user, viewModel = viewModel)
                }
            }
        }
    }
}