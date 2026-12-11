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
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    "navigateTo emite un evento NavigateTo con todos los parametros" {
        val vm = MainViewModel()
        val eventos = mutableListOf<NavigationEvent>()
        val job = launch(UnconfinedTestDispatcher()) { vm.navigationEvents.toList(eventos) }

        vm.navigateTo(Screen.Contacto, popUpToRoute = Screen.Inicio, inclusive = true, singleTop = true)
        job.cancel()

        eventos.size shouldBe 1
        val evento = eventos[0] as NavigationEvent.NavigateTo
        evento.route shouldBe Screen.Contacto
        evento.popUpToRoute shouldBe Screen.Inicio
        evento.inclusive shouldBe true
        evento.singleTop shouldBe true
    }

    "navigateTo usa valores por defecto cuando solo se indica la pantalla" {
        val vm = MainViewModel()
        val eventos = mutableListOf<NavigationEvent>()
        val job = launch(UnconfinedTestDispatcher()) { vm.navigationEvents.toList(eventos) }

        vm.navigateTo(Screen.Inicio)
        job.cancel()

        val evento = eventos[0] as NavigationEvent.NavigateTo
        evento.route shouldBe Screen.Inicio
        evento.popUpToRoute shouldBe null
        evento.inclusive shouldBe false
        evento.singleTop shouldBe false
    }

    "navigateBack emite PopBackStack" {
        val vm = MainViewModel()
        val eventos = mutableListOf<NavigationEvent>()
        val job = launch(UnconfinedTestDispatcher()) { vm.navigationEvents.toList(eventos) }

        vm.navigateBack()
        job.cancel()

        eventos.size shouldBe 1
        eventos[0] shouldBe NavigationEvent.PopBackStack
    }

    "navigateUp emite NavigateUp" {
        val vm = MainViewModel()
        val eventos = mutableListOf<NavigationEvent>()
        val job = launch(UnconfinedTestDispatcher()) { vm.navigationEvents.toList(eventos) }

        vm.navigateUp()
        job.cancel()

        eventos.size shouldBe 1
        eventos[0] shouldBe NavigationEvent.NavigateUp
    }
})