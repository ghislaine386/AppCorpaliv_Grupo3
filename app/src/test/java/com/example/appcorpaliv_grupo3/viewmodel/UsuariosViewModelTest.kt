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
class UsuariosViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val kevin = Usuario(id = 1L, nombre = "Kevin Pincheira", correo = "kevin@corpaliv.cl", rol = "VINCULACION")
    val ana = Usuario(id = 2L, nombre = "Ana Soto", correo = "ana@corpaliv.cl", rol = "ADMIN")

    // Repositorio simulado que ya responde a listar (el ViewModel lo vuelve a llamar tras cada cambio)
    fun repoConLista(lista: List<Usuario> = listOf(kevin, ana)): UsuarioRepository {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listar() } returns ApiResult.Exito(lista)
        return repo
    }

    fun UsuariosViewModel.llenarFormularioValido() {
        onNombreChange("Carla Rojas")
        onCorreoChange("carla@corpaliv.cl")
        onContrasenaChange("123456")
    }

    // ---------- Listar ----------

    "cargarUsuarios guarda la lista y apaga la carga" {
        val vm = UsuariosViewModel(repoConLista())

        vm.cargarUsuarios()

        val estado = vm.uiState.value
        estado.usuarios shouldBe listOf(kevin, ana)
        estado.cargando shouldBe false
        estado.error.shouldBeNull()
    }

    "cargarUsuarios sin conexión muestra el error de red" {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listar() } returns ApiResult.Error(TipoError.RED)
        val vm = UsuariosViewModel(repo)

        vm.cargarUsuarios()

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.error.shouldNotBeNull() shouldContain "No se pudo conectar"
    }

    // ---------- Crear ----------

    "abrirFormularioNuevo abre un formulario vacío en modo creación" {
        val vm = UsuariosViewModel(repoConLista())

        vm.abrirFormularioNuevo()

        val form = vm.uiState.value.formulario.shouldNotBeNull()
        form.esEdicion shouldBe false
        form.nombre shouldBe ""
    }

    "guardar un usuario nuevo válido lo crea, cierra el formulario y recarga la lista" {
        val repo = repoConLista()
        coEvery { repo.crear(any()) } returns ApiResult.Exito(kevin)
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioNuevo()
        vm.llenarFormularioValido()
        vm.guardar()

        val estado = vm.uiState.value
        estado.formulario.shouldBeNull()
        estado.mensaje shouldBe "Usuario creado"
        coVerify(exactly = 1) { repo.crear(any()) }
        coVerify(exactly = 1) { repo.listar() }
    }

    "guardar con nombre corto marca el error y no llama al repositorio" {
        val repo = repoConLista()
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioNuevo()
        vm.llenarFormularioValido()
        vm.onNombreChange("Al")
        vm.guardar()

        vm.uiState.value.formulario.shouldNotBeNull().errorNombre.shouldNotBeNull()
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "guardar con correo inválido marca el error y no llama al repositorio" {
        val repo = repoConLista()
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioNuevo()
        vm.llenarFormularioValido()
        vm.onCorreoChange("sin-arroba")
        vm.guardar()

        vm.uiState.value.formulario.shouldNotBeNull().errorCorreo shouldBe "Correo inválido"
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "guardar con contraseña corta marca el error y no llama al repositorio" {
        val repo = repoConLista()
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioNuevo()
        vm.llenarFormularioValido()
        vm.onContrasenaChange("123")
        vm.guardar()

        vm.uiState.value.formulario.shouldNotBeNull().errorContrasena.shouldNotBeNull()
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "guardar con correo repetido deja el formulario abierto con el aviso" {
        val repo = repoConLista()
        coEvery { repo.crear(any()) } returns ApiResult.Error(TipoError.CONFLICTO, 409)
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioNuevo()
        vm.llenarFormularioValido()
        vm.guardar()

        val form = vm.uiState.value.formulario.shouldNotBeNull()
        form.errorGeneral shouldBe "Ya existe un usuario con ese correo"
        form.guardando shouldBe false
    }

    // ---------- Editar ----------

    "abrirFormularioEditar carga los datos del usuario y deja la contraseña vacía" {
        val vm = UsuariosViewModel(repoConLista())

        vm.abrirFormularioEditar(kevin)

        val form = vm.uiState.value.formulario.shouldNotBeNull()
        form.esEdicion shouldBe true
        form.id shouldBe 1L
        form.nombre shouldBe "Kevin Pincheira"
        form.correo shouldBe "kevin@corpaliv.cl"
        form.contrasena shouldBe ""
    }

    "guardar una edición válida actualiza el usuario" {
        val repo = repoConLista()
        coEvery { repo.actualizar(any(), any()) } returns ApiResult.Exito(kevin)
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioEditar(kevin)
        vm.onNombreChange("Kevin P.")
        vm.onContrasenaChange("nueva123")
        vm.guardar()

        vm.uiState.value.formulario.shouldBeNull()
        vm.uiState.value.mensaje shouldBe "Usuario actualizado"
        coVerify(exactly = 1) { repo.actualizar(1L, any()) }
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "cerrarFormulario cierra el formulario sin guardar" {
        val repo = repoConLista()
        val vm = UsuariosViewModel(repo)

        vm.abrirFormularioNuevo()
        vm.cerrarFormulario()

        vm.uiState.value.formulario.shouldBeNull()
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    // ---------- Eliminar ----------

    "pedirEliminar guarda el usuario pendiente y cancelarEliminar lo borra" {
        val repo = repoConLista()
        val vm = UsuariosViewModel(repo)

        vm.pedirEliminar(ana)
        vm.uiState.value.usuarioAEliminar shouldBe ana

        vm.cancelarEliminar()
        vm.uiState.value.usuarioAEliminar.shouldBeNull()
        coVerify(exactly = 0) { repo.eliminar(any()) }
    }

    "confirmarEliminar elimina al usuario y recarga la lista" {
        val repo = repoConLista()
        coEvery { repo.eliminar(2L) } returns ApiResult.Exito(Unit)
        val vm = UsuariosViewModel(repo)

        vm.pedirEliminar(ana)
        vm.confirmarEliminar()

        vm.uiState.value.usuarioAEliminar.shouldBeNull()
        vm.uiState.value.mensaje shouldBe "Usuario eliminado"
        coVerify(exactly = 1) { repo.eliminar(2L) }
        coVerify(exactly = 1) { repo.listar() }
    }

    "confirmarEliminar sin conexión muestra el error" {
        val repo = repoConLista()
        coEvery { repo.eliminar(any()) } returns ApiResult.Error(TipoError.RED)
        val vm = UsuariosViewModel(repo)

        vm.pedirEliminar(ana)
        vm.confirmarEliminar()

        vm.uiState.value.error.shouldNotBeNull() shouldContain "No se pudo conectar"
    }

    "mensajeMostrado borra el aviso" {
        val repo = repoConLista()
        coEvery { repo.eliminar(any()) } returns ApiResult.Exito(Unit)
        val vm = UsuariosViewModel(repo)

        vm.pedirEliminar(ana)
        vm.confirmarEliminar()
        vm.mensajeMostrado()

        vm.uiState.value.mensaje.shouldBeNull()
    }
})