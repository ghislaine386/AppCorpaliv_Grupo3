package com.example.appcorpaliv_grupo3.viewmodel

import android.app.Application
import com.example.appcorpaliv_grupo3.data.EstadoDataStore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class EstadoViewModelTest : StringSpec({

    val dispatcher = UnconfinedTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec {
        Dispatchers.resetMain()
        unmockkAll()
    }

    fun crearViewModel(valorGuardado: Boolean?): EstadoViewModel {
        mockkConstructor(EstadoDataStore::class)
        coEvery { anyConstructed<EstadoDataStore>().obtenerEstado() } returns flowOf(valorGuardado)
        coEvery { anyConstructed<EstadoDataStore>().guardarEstado(any()) } just Runs
        return EstadoViewModel(mockk<Application>(relaxed = true))
    }

    "al iniciar el estado es null y despues carga el valor guardado" {
        val vm = crearViewModel(true)
        vm.activo.value shouldBe null
        dispatcher.scheduler.advanceUntilIdle()
        vm.activo.value shouldBe true
    }

    "si no hay valor guardado el estado queda en false" {
        val vm = crearViewModel(null)
        dispatcher.scheduler.advanceUntilIdle()
        vm.activo.value shouldBe false
    }

    "alternarEstado invierte el valor, lo guarda y muestra el mensaje un momento" {
        val vm = crearViewModel(false)
        dispatcher.scheduler.advanceUntilIdle()

        vm.alternarEstado()
        vm.activo.value shouldBe true
        vm.mostrarMensaje.value shouldBe true
        coVerify { anyConstructed<EstadoDataStore>().guardarEstado(true) }

        dispatcher.scheduler.advanceUntilIdle()
        vm.mostrarMensaje.value shouldBe false
    }
})