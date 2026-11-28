package com.example.appcorpaliv_grupo3.viewmodel

import com.example.appcorpaliv_grupo3.data.remote.RegistroApiService
import com.example.appcorpaliv_grupo3.model.Registro
import com.example.appcorpaliv_grupo3.repository.RegistroRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ContactoViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    fun llenarValido(vm: ContactoViewModel) {
        vm.onNombreChange("Ghislaine Test")
        vm.onCorreoChange("test@correo.cl")
        vm.onTipoColaboracionChange("Alianza")
        vm.onMensageChange("Mensaje de prueba valido")
        vm.onAceptaTerminos(true)
    }

    val registroOk = Registro(
        id = 1, nombre = "Ghislaine Test", correo = "test@correo.cl",
        tipoColaboracion = "Alianza", mensaje = "Mensaje de prueba valido", estado = "nuevo"
    )

    "formulario vacio no es valido y marca errores" {
        val vm = ContactoViewModel(RegistroRepository(mockk()))
        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.nombre shouldNotBe null
        vm.estado.value.errores.correo shouldNotBe null
    }

    "correo con formato invalido no es valido" {
        val vm = ContactoViewModel(RegistroRepository(mockk()))
        llenarValido(vm)
        vm.onCorreoChange("correo-malo")
        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.correo shouldNotBe null
    }

    "mensaje de mas de 255 caracteres no es valido" {
        val vm = ContactoViewModel(RegistroRepository(mockk()))
        llenarValido(vm)
        vm.onMensageChange("a".repeat(256))
        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.mensaje shouldNotBe null
    }

    "formulario completo es valido" {
        val vm = ContactoViewModel(RegistroRepository(mockk()))
        llenarValido(vm)
        vm.validarFormulario() shouldBe true
    }

    "envio exitoso llama onExito y no deja error" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } returns Response.success(registroOk)
        val vm = ContactoViewModel(RegistroRepository(api))
        llenarValido(vm)

        var exito = false
        vm.enviarRegistro { exito = true }

        exito shouldBe true
        vm.errorEnvio.value shouldBe null
        vm.enviando.value shouldBe false
        coVerify(exactly = 1) { api.crear(any()) }
    }

    "servidor responde 400 y muestra error sin navegar" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } returns Response.error(400, "".toResponseBody())
        val vm = ContactoViewModel(RegistroRepository(api))
        llenarValido(vm)

        var exito = false
        vm.enviarRegistro { exito = true }

        exito shouldBe false
        vm.errorEnvio.value shouldNotBe null
        vm.enviando.value shouldBe false
    }

    "falla de red muestra error sin navegar" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } throws java.io.IOException("sin red")
        val vm = ContactoViewModel(RegistroRepository(api))
        llenarValido(vm)

        var exito = false
        vm.enviarRegistro { exito = true }

        exito shouldBe false
        vm.errorEnvio.value shouldNotBe null
    }

    "limpiarFormulario deja todo vacio" {
        val vm = ContactoViewModel(RegistroRepository(mockk()))
        llenarValido(vm)
        vm.limpiarFormulario()
        vm.estado.value.nombre shouldBe ""
        vm.errorEnvio.value shouldBe null
    }
})