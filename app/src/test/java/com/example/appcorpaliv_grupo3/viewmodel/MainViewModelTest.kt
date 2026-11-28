package com.example.appcorpaliv_grupo3.viewmodel

import com.example.appcorpaliv_grupo3.navigation.NavigationEvent
import com.example.appcorpaliv_grupo3.navigation.Screen
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "navigateTo con solo la pantalla emite NavigateTo con los valores por defecto" {
        runTest(UnconfinedTestDispatcher()) {
            val vm = MainViewModel()
            val eventos = mutableListOf<NavigationEvent>()
            // Hay que escuchar ANTES de emitir: el flujo no guarda eventos pasados
            backgroundScope.launch { vm.navigationEvents.toList(eventos) }

            vm.navigateTo(Screen.Contacto)

            eventos shouldBe listOf(
                NavigationEvent.NavigateTo(
                    route = Screen.Contacto,
                    popUpToRoute = null,
                    inclusive = false,
                    singleTop = false
                )
            )
        }
    }

    "navigateTo con todos los parámetros los entrega en el evento" {
        runTest(UnconfinedTestDispatcher()) {
            val vm = MainViewModel()
            val eventos = mutableListOf<NavigationEvent>()
            backgroundScope.launch { vm.navigationEvents.toList(eventos) }

            vm.navigateTo(
                Screen.Usuarios,
                popUpToRoute = Screen.Login,
                inclusive = true,
                singleTop = true
            )

            eventos shouldBe listOf(
                NavigationEvent.NavigateTo(Screen.Usuarios, Screen.Login, true, true)
            )
        }
    }

    "navigateBack emite PopBackStack" {
        runTest(UnconfinedTestDispatcher()) {
            val vm = MainViewModel()
            val eventos = mutableListOf<NavigationEvent>()
            backgroundScope.launch { vm.navigationEvents.toList(eventos) }

            vm.navigateBack()

            eventos shouldBe listOf(NavigationEvent.PopBackStack)
        }
    }

    "navigateUp emite NavigateUp" {
        runTest(UnconfinedTestDispatcher()) {
            val vm = MainViewModel()
            val eventos = mutableListOf<NavigationEvent>()
            backgroundScope.launch { vm.navigationEvents.toList(eventos) }

            vm.navigateUp()

            eventos shouldBe listOf(NavigationEvent.NavigateUp)
        }
    }

    "varios eventos llegan en el mismo orden en que se enviaron" {
        runTest(UnconfinedTestDispatcher()) {
            val vm = MainViewModel()
            val eventos = mutableListOf<NavigationEvent>()
            backgroundScope.launch { vm.navigationEvents.toList(eventos) }

            vm.navigateTo(Screen.Inicio)
            vm.navigateTo(Screen.Impacto)
            vm.navigateBack()

            eventos shouldBe listOf(
                NavigationEvent.NavigateTo(Screen.Inicio),
                NavigationEvent.NavigateTo(Screen.Impacto),
                NavigationEvent.PopBackStack
            )
        }
    }
})