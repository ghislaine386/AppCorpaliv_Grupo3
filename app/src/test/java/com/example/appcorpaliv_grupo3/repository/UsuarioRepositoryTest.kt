package com.example.appcorpaliv_grupo3.repository

import com.example.appcorpaliv_grupo3.data.remote.ApiResult
import com.example.appcorpaliv_grupo3.data.remote.TipoError
import com.example.appcorpaliv_grupo3.data.remote.UsuarioApiService
import com.example.appcorpaliv_grupo3.model.LoginRequest
import com.example.appcorpaliv_grupo3.model.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryTest : StringSpec({

    val usuario = Usuario(id = 1L, nombre = "Kevin Pincheira", correo = "kevin@corpaliv.cl", rol = "VINCULACION")

    // Respuesta de error HTTP con el código indicado (cuerpo vacío)
    fun <T> respuestaError(codigo: Int): Response<T> =
        Response.error(codigo, "".toResponseBody("application/json".toMediaTypeOrNull()))

    // ---------- login ----------

    "login correcto devuelve Exito con el usuario" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.login(LoginRequest("kevin@corpaliv.cl", "123456")) } returns Response.success(usuario)

            val resultado = UsuarioRepository(api).login("kevin@corpaliv.cl", "123456")

            resultado shouldBe ApiResult.Exito(usuario)
        }
    }

    "login con 401 devuelve Error de credenciales" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.login(any()) } returns respuestaError(401)

            val resultado = UsuarioRepository(api).login("kevin@corpaliv.cl", "mala")

            resultado shouldBe ApiResult.Error(TipoError.CREDENCIALES, 401)
        }
    }

    "login sin conexión devuelve Error de red" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.login(any()) } throws IOException("sin red")

            val resultado = UsuarioRepository(api).login("kevin@corpaliv.cl", "123456")

            resultado shouldBe ApiResult.Error(TipoError.RED)
        }
    }

    // ---------- CRUD ----------

    "listar devuelve la lista de usuarios" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.listar() } returns Response.success(listOf(usuario))

            UsuarioRepository(api).listar() shouldBe ApiResult.Exito(listOf(usuario))
        }
    }

    "obtener con id inexistente devuelve NO_ENCONTRADO" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.obtener(99L) } returns respuestaError(404)

            UsuarioRepository(api).obtener(99L) shouldBe ApiResult.Error(TipoError.NO_ENCONTRADO, 404)
        }
    }

    "crear devuelve el usuario creado" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.crear(usuario) } returns Response.success(usuario)

            UsuarioRepository(api).crear(usuario) shouldBe ApiResult.Exito(usuario)
        }
    }

    "crear con correo repetido devuelve CONFLICTO" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.crear(any()) } returns respuestaError(409)

            UsuarioRepository(api).crear(usuario) shouldBe ApiResult.Error(TipoError.CONFLICTO, 409)
        }
    }

    "crear con datos inválidos devuelve DATOS_INVALIDOS" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.crear(any()) } returns respuestaError(400)

            UsuarioRepository(api).crear(usuario) shouldBe ApiResult.Error(TipoError.DATOS_INVALIDOS, 400)
        }
    }

    "actualizar devuelve el usuario actualizado" {
        runTest {
            val api = mockk<UsuarioApiService>()
            val editado = usuario.copy(nombre = "Kevin P.")
            coEvery { api.actualizar(1L, editado) } returns Response.success(editado)

            UsuarioRepository(api).actualizar(1L, editado) shouldBe ApiResult.Exito(editado)
        }
    }

    "eliminar correcto devuelve Exito" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.eliminar(1L) } returns Response.success(Unit)

            UsuarioRepository(api).eliminar(1L) shouldBe ApiResult.Exito(Unit)
        }
    }

    "un código inesperado devuelve Error de servidor con su código" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.listar() } returns respuestaError(500)

            UsuarioRepository(api).listar() shouldBe ApiResult.Error(TipoError.SERVIDOR, 500)
        }
    }

    "listar sin conexión devuelve Error de red" {
        runTest {
            val api = mockk<UsuarioApiService>()
            coEvery { api.listar() } throws IOException("servidor apagado")

            UsuarioRepository(api).listar() shouldBe ApiResult.Error(TipoError.RED)
        }
    }
})