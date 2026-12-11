package com.example.appcorpaliv_grupo3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appcorpaliv_grupo3.navigation.Screen
import com.example.appcorpaliv_grupo3.viewmodel.ContactoViewModel
import com.example.appcorpaliv_grupo3.viewmodel.MainViewModel
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun ContactoScreen(
    viewModel: MainViewModel,
    contactoViewModel: ContactoViewModel
) {
    val estado by contactoViewModel.estado.collectAsState()
    val enviando by contactoViewModel.enviando.collectAsState()
    val errorEnvio by contactoViewModel.errorEnvio.collectAsState()
    val tipos = listOf("Donación", "Alianza", "Voluntariado", "Compra de productos", "Capacitación")
    val context = LocalContext.current
    var foto by remember { mutableStateOf<Bitmap?>(null) }
    var avisoCamara by remember { mutableStateOf<String?>(null) }

    val camaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> if (bitmap != null) foto = bitmap }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) camaraLauncher.launch(null)
        else avisoCamara = "Sin permiso de cámara no se puede adjuntar la foto"
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Quiero colaborar", style = MaterialTheme.typography.headlineSmall)
        Text("Para probar, usa solo datos ficticios.", style = MaterialTheme.typography.bodySmall)

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = contactoViewModel::onNombreChange,
            label = { Text("Nombre o institución") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            trailingIcon = {
                if (estado.errores.nombre != null) Icon(Icons.Default.Warning, contentDescription = "Error")
            },
            isError = estado.errores.nombre != null,
            supportingText = { estado.errores.nombre?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = estado.correo,
            onValueChange = contactoViewModel::onCorreoChange,
            label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            trailingIcon = {
                if (estado.errores.correo != null) Icon(Icons.Default.Warning, contentDescription = "Error")
            },
            isError = estado.errores.correo != null,
            supportingText = { estado.errores.correo?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Tipo de colaboración", style = MaterialTheme.typography.titleSmall)
        tipos.forEach { tipo ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = estado.tipoColaboracion == tipo,
                    onClick = { contactoViewModel.onTipoColaboracionChange(tipo) }
                )
                Text(tipo)
            }
        }
        Button(
            onClick = {
                val tienePermiso = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (tienePermiso) camaraLauncher.launch(null)
                else permisoLauncher.launch(Manifest.permission.CAMERA)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Adjuntar foto (opcional)") }

        foto?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Foto adjunta",
                modifier = Modifier.size(120.dp)
            )
        }
        avisoCamara?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        estado.errores.tipoColaboracion?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = estado.mensaje,
            onValueChange = contactoViewModel::onMensageChange,
            label = { Text("Mensaje") },
            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
            trailingIcon = {
                if (estado.errores.mensaje != null) Icon(Icons.Default.Warning, contentDescription = "Error")
            },
            isError = estado.errores.mensaje != null,
            supportingText = { estado.errores.mensaje?.let { Text(it) } },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = estado.aceptaTerminos,
                onCheckedChange = contactoViewModel::onAceptaTerminos
            )
            Text("Acepto el uso de mis datos para ser contactado")
        }
        estado.errores.terminos?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        errorEnvio?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                if (contactoViewModel.validarFormulario()) {
                    contactoViewModel.enviarRegistro {
                        viewModel.navigateTo(Screen.Resumen)
                    }
                } else {
                    vibrar(context)
                }
            },
            enabled = !enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (enviando) "Enviando..." else "Enviar")
        }
    }
}


@Suppress("DEPRECATION")

fun vibrar(context: android.content.Context) {
    android.util.Log.d("Vibracion", "Validacion fallida: vibrando")
    val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        val manager = context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
        manager.defaultVibrator
    } else {
        context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
    }
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        vibrator.vibrate(android.os.VibrationEffect.createOneShot(300, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        vibrator.vibrate(300)
    }
}