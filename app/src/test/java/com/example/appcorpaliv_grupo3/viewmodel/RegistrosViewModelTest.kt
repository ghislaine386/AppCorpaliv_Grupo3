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
class RegistrosViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val registro = Registro(
        id = 1, nombre = "Ghislaine Test", correo = "test@correo.cl",
        tipoColaboracion = "Alianza", mensaje = "Mensaje de prueba valido", estado = "nuevo"
    )

    fun crearApi(): RegistroApiService {
        val api = mockk<RegistroApiService>()
        coEvery { api.listar() } returns listOf(registro)
        return api
    }

    "cargar deja los registros del servidor en el estado" {
        val vm = RegistrosViewModel(RegistroRepository(crearApi()))
        vm.cargar()
        vm.registros.value shouldBe listOf(registro)
        vm.cargando.value shouldBe false
        vm.error.value shouldBe null
    }

    "cargar muestra error cuando no hay red" {
        val api = mockk<RegistroApiService>()
        coEvery { api.listar() } throws java.io.IOException("sin red")
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.cargar()
        vm.error.value shouldNotBe null
        vm.cargando.value shouldBe false
    }

    "eliminar llama a la API y recarga la lista" {
        val api = crearApi()
        coEvery { api.eliminar(1) } returns Response.success(Unit)
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.eliminar(1)
        coVerify(exactly = 1) { api.eliminar(1) }
        coVerify(exactly = 1) { api.listar() }
        vm.error.value shouldBe null
    }

    "eliminar muestra error cuando el servidor responde 404" {
        val api = crearApi()
        coEvery { api.eliminar(99) } returns Response.error<Unit>(404, "".toResponseBody())
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.eliminar(99)
        vm.error.value shouldNotBe null
    }

    "cambiarEstado envia el nuevo estado y recarga" {
        val api = crearApi()
        coEvery { api.cambiarEstado(1, any()) } returns Response.success(registro.copy(estado = "contactado"))
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.cambiarEstado(1, "contactado")
        coVerify(exactly = 1) { api.cambiarEstado(1, mapOf("estado" to "contactado")) }
        vm.error.value shouldBe null
    }

    "cambiarEstado muestra error cuando el servidor responde 404" {
        val api = crearApi()
        coEvery { api.cambiarEstado(5, any()) } returns Response.error(404, "".toResponseBody())
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.cambiarEstado(5, "contactado")
        vm.error.value shouldNotBe null
    }

    "actualizar llama a la API con el id del registro" {
        val api = crearApi()
        coEvery { api.actualizar(1, any()) } returns Response.success(registro)
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.actualizar(registro)
        coVerify(exactly = 1) { api.actualizar(1, registro) }
        vm.error.value shouldBe null
    }

    "actualizar sin id no llama a la API" {
        val api = crearApi()
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.actualizar(registro.copy(id = null))
        coVerify(exactly = 0) { api.actualizar(any(), any()) }
    }

    "actualizar muestra error cuando el servidor responde 400" {
        val api = crearApi()
        coEvery { api.actualizar(1, any()) } returns Response.error(400, "".toResponseBody())
        val vm = RegistrosViewModel(RegistroRepository(api))
        vm.actualizar(registro)
        vm.error.value shouldNotBe null
    }
})