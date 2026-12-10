package com.example.appcorpaliv_grupo3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appcorpaliv_grupo3.navigation.Screen
import com.example.appcorpaliv_grupo3.viewmodel.LoginViewModel
import com.example.appcorpaliv_grupo3.viewmodel.MainViewModel

@Composable
fun LoginScreen(viewModel: MainViewModel, loginViewModel: LoginViewModel) {
    val state by loginViewModel.uiState.collectAsState()

    // Cuando el login sale bien: va al inicio (borrando el Login del historial) y apaga el aviso
    LaunchedEffect(state.loginExitoso) {
        if (state.loginExitoso) {
            loginViewModel.loginConsumido()
            viewModel.navigateTo(Screen.Usuarios, popUpToRoute = Screen.Login, inclusive = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Iniciar sesión", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Acceso para el equipo de vinculación",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = state.correo,
            onValueChange = loginViewModel::onCorreoChange,
            label = { Text("Correo") },
            singleLine = true,
            isError = state.errorCorreo != null,
            supportingText = { state.errorCorreo?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            enabled = !state.cargando,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = state.contrasena,
            onValueChange = loginViewModel::onContrasenaChange,
            label = { Text("Contraseña") },
            singleLine = true,
            isError = state.errorContrasena != null,
            supportingText = { state.errorContrasena?.let { Text(it) } },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !state.cargando,
            modifier = Modifier.fillMaxWidth()
        )

        // Error que viene del microservicio o de la red
        state.errorGeneral?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = loginViewModel::iniciarSesion,
            enabled = !state.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.cargando) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Ingresar")
            }
        }

        TextButton(onClick = { viewModel.navigateTo(Screen.Inicio) }) {
            Text("Volver al inicio")
        }
    }
}