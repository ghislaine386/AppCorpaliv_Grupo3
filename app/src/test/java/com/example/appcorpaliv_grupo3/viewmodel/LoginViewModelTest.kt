package com.example.appcorpaliv_grupo3.viewmodel

import com.example.appcorpaliv_grupo3.data.remote.ApiResult
import com.example.appcorpaliv_grupo3.data.remote.TipoError
import com.example.appcorpaliv_grupo3.model.Usuario
import com.example.appcorpaliv_grupo3.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    // viewModelScope usa el hilo principal de Android, que no existe en las pruebas:
    // se reemplaza por un dispatcher de prueba que ejecuta las corrutinas al tiro.
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val usuario = Usuario(id = 1L, nombre = "Kevin Pincheira", correo = "kevin@corpaliv.cl", rol = "VINCULACION")

    fun viewModelCon(repo: UsuarioRepository) = LoginViewModel(repo)

    // ---------- Camino feliz ----------

    "login correcto marca loginExitoso, guarda el usuario y limpia la contraseña" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login("kevin@corpaliv.cl", "123456") } returns ApiResult.Exito(usuario)
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.onContrasenaChange("123456")
        vm.iniciarSesion()

        val estado = vm.uiState.value
        estado.loginExitoso shouldBe true
        estado.usuarioActual shouldBe usuario
        estado.cargando shouldBe false
        estado.errorGeneral.shouldBeNull()
        estado.contrasena shouldBe ""
    }

    // ---------- Caminos alternativos ----------

    "credenciales inválidas muestran el mensaje y no inician sesión" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login(any(), any()) } returns ApiResult.Error(TipoError.CREDENCIALES, 401)
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.onContrasenaChange("mala")
        vm.iniciarSesion()

        val estado = vm.uiState.value
        estado.loginExitoso shouldBe false
        estado.usuarioActual.shouldBeNull()
        estado.cargando shouldBe false
        estado.errorGeneral shouldBe "Correo o contraseña incorrectos"
    }

    "error de red muestra el aviso de conexión" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login(any(), any()) } returns ApiResult.Error(TipoError.RED)
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.onContrasenaChange("123456")
        vm.iniciarSesion()

        val estado = vm.uiState.value
        estado.loginExitoso shouldBe false
        estado.cargando shouldBe false
        estado.errorGeneral.shouldNotBeNull() shouldContain "No se pudo conectar"
    }

    "error del servidor incluye el código en el mensaje" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login(any(), any()) } returns ApiResult.Error(TipoError.SERVIDOR, 500)
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.onContrasenaChange("123456")
        vm.iniciarSesion()

        vm.uiState.value.errorGeneral.shouldNotBeNull() shouldContain "500"
    }

    // ---------- Validaciones (no deben llamar al microservicio) ----------

    "correo vacío marca error y no llama al repositorio" {
        val repo = mockk<UsuarioRepository>()
        val vm = viewModelCon(repo)

        vm.onContrasenaChange("123456")
        vm.iniciarSesion()

        vm.uiState.value.errorCorreo shouldBe "Ingresa tu correo"
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    "correo con formato inválido marca error y no llama al repositorio" {
        val repo = mockk<UsuarioRepository>()
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin-sin-arroba")
        vm.onContrasenaChange("123456")
        vm.iniciarSesion()

        vm.uiState.value.errorCorreo shouldBe "Correo inválido"
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    "contraseña vacía marca error y no llama al repositorio" {
        val repo = mockk<UsuarioRepository>()
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.iniciarSesion()

        vm.uiState.value.errorContrasena shouldBe "Ingresa tu contraseña"
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    // ---------- Otras funciones del ViewModel ----------

    "escribir en un campo borra su error" {
        val repo = mockk<UsuarioRepository>()
        val vm = viewModelCon(repo)

        vm.iniciarSesion() // deja errores en ambos campos
        vm.onCorreoChange("k")
        vm.onContrasenaChange("1")

        val estado = vm.uiState.value
        estado.errorCorreo.shouldBeNull()
        estado.errorContrasena.shouldBeNull()
    }

    "loginConsumido apaga loginExitoso pero conserva el usuario" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login(any(), any()) } returns ApiResult.Exito(usuario)
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.onContrasenaChange("123456")
        vm.iniciarSesion()
        vm.loginConsumido()

        vm.uiState.value.loginExitoso shouldBe false
        vm.uiState.value.usuarioActual shouldBe usuario
    }

    "cerrarSesion vuelve al estado inicial" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.login(any(), any()) } returns ApiResult.Exito(usuario)
        val vm = viewModelCon(repo)

        vm.onCorreoChange("kevin@corpaliv.cl")
        vm.onContrasenaChange("123456")
        vm.iniciarSesion()
        vm.cerrarSesion()

        vm.uiState.value shouldBe LoginUiState()
    }
})