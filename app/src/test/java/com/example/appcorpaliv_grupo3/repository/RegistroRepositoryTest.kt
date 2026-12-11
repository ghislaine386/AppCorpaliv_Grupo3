package com.example.appcorpaliv_grupo3.repository

import com.example.appcorpaliv_grupo3.data.remote.RegistroApiService
import com.example.appcorpaliv_grupo3.model.Registro
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class RegistroRepositoryTest : StringSpec({

    val registro = Registro(
        id = 1, nombre = "Ghislaine Test", correo = "test@correo.cl",
        tipoColaboracion = "Alianza", mensaje = "Mensaje de prueba valido", estado = "nuevo"
    )

    "crear devuelve exito cuando el servidor responde bien" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } returns Response.success(registro)
        val resultado = RegistroRepository(api).crear(registro)
        resultado.isSuccess shouldBe true
        resultado.getOrNull() shouldBe registro
    }

    "crear devuelve fallo cuando el servidor responde 400" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } returns Response.error(400, "".toResponseBody())
        val resultado = RegistroRepository(api).crear(registro)
        resultado.isFailure shouldBe true
        resultado.exceptionOrNull()?.message shouldBe "Error 400"
    }

    "crear devuelve fallo cuando no hay red" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } throws java.io.IOException("sin red")
        RegistroRepository(api).crear(registro).isFailure shouldBe true
    }

    "listar devuelve la lista del servidor" {
        val api = mockk<RegistroApiService>()
        coEvery { api.listar() } returns listOf(registro)
        val resultado = RegistroRepository(api).listar()
        resultado.getOrNull() shouldBe listOf(registro)
    }

    "listar devuelve fallo cuando no hay red" {
        val api = mockk<RegistroApiService>()
        coEvery { api.listar() } throws java.io.IOException("sin red")
        RegistroRepository(api).listar().isFailure shouldBe true
    }

    "eliminar devuelve exito con 204" {
        val api = mockk<RegistroApiService>()
        coEvery { api.eliminar(1) } returns Response.success(Unit)
        RegistroRepository(api).eliminar(1).isSuccess shouldBe true
    }

    "eliminar devuelve fallo con 404" {
        val api = mockk<RegistroApiService>()
        coEvery { api.eliminar(99) } returns Response.error<Unit>(404, "".toResponseBody())
        RegistroRepository(api).eliminar(99).isFailure shouldBe true
    }

    "actualizar devuelve exito" {
        val api = mockk<RegistroApiService>()
        coEvery { api.actualizar(1, any()) } returns Response.success(registro)
        RegistroRepository(api).actualizar(1, registro).getOrNull() shouldBe registro
    }

    "actualizar devuelve fallo con 400" {
        val api = mockk<RegistroApiService>()
        coEvery { api.actualizar(1, any()) } returns Response.error(400, "".toResponseBody())
        RegistroRepository(api).actualizar(1, registro).isFailure shouldBe true
    }

    "cambiarEstado devuelve exito" {
        val api = mockk<RegistroApiService>()
        coEvery { api.cambiarEstado(1, any()) } returns Response.success(registro.copy(estado = "contactado"))
        RegistroRepository(api).cambiarEstado(1, "contactado").getOrNull()?.estado shouldBe "contactado"
    }

    "cambiarEstado devuelve fallo con 404" {
        val api = mockk<RegistroApiService>()
        coEvery { api.cambiarEstado(5, any()) } returns Response.error(404, "".toResponseBody())
        RegistroRepository(api).cambiarEstado(5, "contactado").isFailure shouldBe true
    }

    "crear devuelve fallo cuando el servidor responde exito pero sin cuerpo" {
        val api = mockk<RegistroApiService>()
        coEvery { api.crear(any()) } returns Response.success<Registro>(null)
        RegistroRepository(api).crear(registro).isFailure shouldBe true
    }

    "actualizar devuelve fallo cuando el servidor responde exito pero sin cuerpo" {
        val api = mockk<RegistroApiService>()
        coEvery { api.actualizar(1, any()) } returns Response.success<Registro>(null)
        RegistroRepository(api).actualizar(1, registro).isFailure shouldBe true
    }
})