package com.example.appcorpaliv_grupo3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcorpaliv_grupo3.model.Registro
import com.example.appcorpaliv_grupo3.viewmodel.RegistrosViewModel

private fun siguienteEstado(actual: String?): String = when (actual) {
    "nuevo" -> "contactado"
    "contactado" -> "concretado"
    else -> "nuevo"
}

@Composable
fun RegistrosScreen(registrosViewModel: RegistrosViewModel) {
    val registros by registrosViewModel.registros.collectAsState()
    val cargando by registrosViewModel.cargando.collectAsState()
    val error by registrosViewModel.error.collectAsState()
    var editando by remember { mutableStateOf<Registro?>(null) }

    LaunchedEffect(Unit) { registrosViewModel.cargar() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Registros recibidos", style = MaterialTheme.typography.headlineSmall)
        if (cargando) Text("Cargando...")
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(registros) { registro ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(registro.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(registro.correo)
                        Text("Tipo: ${registro.tipoColaboracion}")
                        Text(registro.mensaje)
                        Text("Estado: ${registro.estado ?: "-"}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { editando = registro }) { Text("Editar") }
                            TextButton(onClick = {
                                registro.id?.let {
                                    registrosViewModel.cambiarEstado(it, siguienteEstado(registro.estado))
                                }
                            }) { Text("Cambiar estado") }
                            TextButton(onClick = {
                                registro.id?.let { registrosViewModel.eliminar(it) }
                            }) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }

    editando?.let { registro ->
        var nombre by remember { mutableStateOf(registro.nombre) }
        var mensaje by remember { mutableStateOf(registro.mensaje) }
        val valido = nombre.trim().length >= 3 && mensaje.trim().length in 10..255

        AlertDialog(
            onDismissRequest = { editando = null },
            title = { Text("Editar registro") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
                    OutlinedTextField(value = mensaje, onValueChange = { mensaje = it }, label = { Text("Mensaje") })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = valido,
                    onClick = {
                        registrosViewModel.actualizar(registro.copy(nombre = nombre.trim(), mensaje = mensaje.trim()))
                        editando = null
                    }
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editando = null }) { Text("Cancelar") } }
        )
    }
}