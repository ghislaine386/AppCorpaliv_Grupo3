package com.example.appcorpaliv_grupo3.viewmodel

import com.example.appcorpaliv_grupo3.data.EstadoDataStore
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class EstadoViewModelTest : StringSpec({

    // Dispatcher de prueba con tiempo virtual: los delay(1500) y delay(2000) se "adelantan"
    // a mano con advanceTimeBy / advanceUntilIdle, sin esperar de verdad.
    var dispatcher = StandardTestDispatcher()
    beforeTest {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
    }
    afterTest { Dispatchers.resetMain() }

    fun dataStoreCon(valorGuardado: Boolean?): EstadoDataStore {
        val store = mockk<EstadoDataStore>()
        every { store.obtenerEstado() } returns flowOf(valorGuardado)
        coEvery { store.guardarEstado(any()) } just Runs
        return store
    }

    // ---------- Carga inicial ----------

    "mientras carga, el estado es null y no hay mensaje" {
        val vm = EstadoViewModel(dataStoreCon(true))

        vm.activo.value shouldBe null
        vm.mostrarMensaje.value shouldBe false
    }

    "antes de los 1500 ms sigue cargando, y después muestra el valor guardado" {
        val vm = EstadoViewModel(dataStoreCon(true))

        dispatcher.scheduler.advanceTimeBy(1000)
        dispatcher.scheduler.runCurrent()
        vm.activo.value shouldBe null

        dispatcher.scheduler.advanceUntilIdle()
        vm.activo.value shouldBe true
    }

    "si nunca se guardó nada, el estado queda en false" {
        val vm = EstadoViewModel(dataStoreCon(null))

        dispatcher.scheduler.advanceUntilIdle()

        vm.activo.value shouldBe false
    }

    // ---------- Alternar ----------

    "alternarEstado de false a true lo guarda y muestra el mensaje un momento" {
        val store = dataStoreCon(false)
        val vm = EstadoViewModel(store)
        dispatcher.scheduler.advanceUntilIdle() // termina la carga inicial

        vm.alternarEstado()
        dispatcher.scheduler.runCurrent() // ejecuta hasta el delay de 2000 ms

        vm.activo.value shouldBe true
        vm.mostrarMensaje.value shouldBe true
        coVerify(exactly = 1) { store.guardarEstado(true) }

        dispatcher.scheduler.advanceUntilIdle() // pasan los 2000 ms
        vm.mostrarMensaje.value shouldBe false
        vm.activo.value shouldBe true
    }

    "alternarEstado de true a false guarda false" {
        val store = dataStoreCon(true)
        val vm = EstadoViewModel(store)
        dispatcher.scheduler.advanceUntilIdle()

        vm.alternarEstado()
        dispatcher.scheduler.advanceUntilIdle()

        vm.activo.value shouldBe false
        coVerify(exactly = 1) { store.guardarEstado(false) }
    }

    "alternarEstado antes de que termine la carga lo trata como si estuviera apagado" {
        val store = dataStoreCon(true)
        val vm = EstadoViewModel(store)

        vm.alternarEstado() // todavía activo == null
        dispatcher.scheduler.runCurrent()

        coVerify(exactly = 1) { store.guardarEstado(true) }
        vm.activo.value shouldBe true
    }
})