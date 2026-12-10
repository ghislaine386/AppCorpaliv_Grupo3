package com.example.appcorpaliv_grupo3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appcorpaliv_grupo3.model.Usuario
import com.example.appcorpaliv_grupo3.viewmodel.FormularioUsuario
import com.example.appcorpaliv_grupo3.viewmodel.MainViewModel
import com.example.appcorpaliv_grupo3.viewmodel.ROL_ADMIN
import com.example.appcorpaliv_grupo3.viewmodel.ROL_VINCULACION
import com.example.appcorpaliv_grupo3.viewmodel.UsuariosViewModel

@Composable
fun UsuariosScreen(viewModel: MainViewModel, usuariosViewModel: UsuariosViewModel) {
    val state by usuariosViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Al abrir la pantalla se pide la lista al microservicio
    LaunchedEffect(Unit) { usuariosViewModel.cargarUsuarios() }

    // Muestra el aviso de éxito (creado, actualizado, eliminado) y lo borra del estado
    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            usuariosViewModel.mensajeMostrado()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Gestión de usuarios", style = MaterialTheme.typography.headlineSmall)
            Text("Equipo de vinculación", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = usuariosViewModel::abrirFormularioNuevo) { Text("Nuevo usuario") }
                OutlinedButton(
                    onClick = usuariosViewModel::cargarUsuarios,
                    enabled = !state.cargando
                ) { Text("Actualizar") }
            }
            Spacer(modifier = Modifier.height(12.dp))

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            when {
                state.cargando && state.usuarios.isEmpty() -> Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                state.usuarios.isEmpty() && state.error == null ->
                    Text("No hay usuarios registrados")

                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.usuarios, key = { it.id ?: it.correo }) { usuario ->
                        TarjetaUsuario(
                            usuario = usuario,
                            onEditar = { usuariosViewModel.abrirFormularioEditar(usuario) },
                            onEliminar = { usuariosViewModel.pedirEliminar(usuario) }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    state.formulario?.let { FormularioDialog(it, usuariosViewModel) }

    state.usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = usuariosViewModel::cancelarEliminar,
            title = { Text("Eliminar usuario") },
            text = { Text("¿Seguro que quieres eliminar a ${usuario.nombre}? No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = usuariosViewModel::confirmarEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = usuariosViewModel::cancelarEliminar) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaUsuario(usuario: Usuario, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
            Text(usuario.correo, style = MaterialTheme.typography.bodyMedium)
            Text("Rol: ${usuario.rol ?: "sin rol"}", style = MaterialTheme.typography.bodySmall)
            Row {
                TextButton(onClick = onEditar) { Text("Editar") }
                TextButton(onClick = onEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun FormularioDialog(form: FormularioUsuario, vm: UsuariosViewModel) {
    AlertDialog(
        onDismissRequest = { if (!form.guardando) vm.cerrarFormulario() },
        title = { Text(if (form.esEdicion) "Editar usuario" else "Nuevo usuario") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = form.nombre,
                    onValueChange = vm::onNombreChange,
                    label = { Text("Nombre") },
                    singleLine = true,
                    isError = form.errorNombre != null,
                    supportingText = { form.errorNombre?.let { Text(it) } },
                    enabled = !form.guardando,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.correo,
                    onValueChange = vm::onCorreoChange,
                    label = { Text("Correo") },
                    singleLine = true,
                    isError = form.errorCorreo != null,
                    supportingText = { form.errorCorreo?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    enabled = !form.guardando,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.contrasena,
                    onValueChange = vm::onContrasenaChange,
                    label = { Text(if (form.esEdicion) "Contraseña (obligatoria al guardar)" else "Contraseña") },
                    singleLine = true,
                    isError = form.errorContrasena != null,
                    supportingText = { form.errorContrasena?.let { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    enabled = !form.guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Rol", style = MaterialTheme.typography.labelLarge)
                listOf(ROL_VINCULACION, ROL_ADMIN).forEach { rol ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = form.rol == rol,
                            onClick = { vm.onRolChange(rol) },
                            enabled = !form.guardando
                        )
                        Text(rol)
                    }
                }

                form.errorGeneral?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = vm::guardar, enabled = !form.guardando) {
                if (form.guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = vm::cerrarFormulario, enabled = !form.guardando) { Text("Cancelar") }
        }
    )
}