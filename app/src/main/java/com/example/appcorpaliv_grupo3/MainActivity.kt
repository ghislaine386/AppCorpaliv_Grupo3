package com.example.appcorpaliv_grupo3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appcorpaliv_grupo3.navigation.NavigationEvent
import com.example.appcorpaliv_grupo3.navigation.Screen
import com.example.appcorpaliv_grupo3.ui.screens.CatalogoScreen
import com.example.appcorpaliv_grupo3.ui.screens.ContactoScreen
import com.example.appcorpaliv_grupo3.ui.screens.HomeScreen
import com.example.appcorpaliv_grupo3.ui.screens.ImpactoScreen
import com.example.appcorpaliv_grupo3.ui.screens.ProgramaScreen
import com.example.appcorpaliv_grupo3.ui.screens.EstadoScreen
import com.example.appcorpaliv_grupo3.ui.screens.LoginScreen
import com.example.appcorpaliv_grupo3.viewmodel.EstadoViewModel
import com.example.appcorpaliv_grupo3.ui.theme.AppCorpaliv_Grupo3Theme
import com.example.appcorpaliv_grupo3.viewmodel.MainViewModel
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcorpaliv_grupo3.viewmodel.ContactoViewModel
import kotlinx.coroutines.launch
import com.example.appcorpaliv_grupo3.ui.screens.ResumenScreen
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.example.appcorpaliv_grupo3.navigation.Screen.Impacto
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.activity.SystemBarStyle

import com.example.appcorpaliv_grupo3.viewmodel.RegistrosViewModel
import com.example.appcorpaliv_grupo3.ui.screens.RegistrosScreen
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appcorpaliv_grupo3.data.EstadoDataStore
import com.example.appcorpaliv_grupo3.data.remote.RetrofitInstance
import com.example.appcorpaliv_grupo3.data.remote.UsuarioApiService
import com.example.appcorpaliv_grupo3.repository.UsuarioRepository
import com.example.appcorpaliv_grupo3.viewmodel.LoginViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.appcorpaliv_grupo3.ui.screens.UsuariosScreen
import com.example.appcorpaliv_grupo3.viewmodel.UsuariosViewModel


@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            AppCorpaliv_Grupo3Theme {
                val viewModel: MainViewModel = viewModel()
                val contactoViewModel: ContactoViewModel = viewModel()
                val registrosViewModel: RegistrosViewModel = viewModel()
                // EstadoViewModel recibe su DataStore por el constructor (para poder probarlo)
                val estadoViewModel: EstadoViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { EstadoViewModel(EstadoDataStore(applicationContext)) }
                    }
                )
                // El repositorio se crea una vez y se entrega al ViewModel por el constructor
                val usuarioRepository = remember {
                    UsuarioRepository(RetrofitInstance.retrofitUsuarios.create(UsuarioApiService::class.java))
                }
                val loginViewModel: LoginViewModel = viewModel(
                    factory = viewModelFactory { initializer { LoginViewModel(usuarioRepository) } }
                )
                // ViewModel del CRUD de usuarios (usa el mismo repositorio)
                val usuariosViewModel: UsuariosViewModel = viewModel(
                    factory = viewModelFactory { initializer { UsuariosViewModel(usuarioRepository) } }
                )
                // Estado de la sesion: permite mostrar u ocultar opciones del menu
                val sesion by loginViewModel.uiState.collectAsState()
                val navController = rememberNavController()

                LaunchedEffect(Unit) {
                    viewModel.navigationEvents.collectLatest { event ->
                        when (event) {
                            is NavigationEvent.NavigateTo -> {
                                navController.navigate(event.route.route){
                                    event.popUpToRoute?.let {
                                        popUpTo(it.route) { inclusive = event.inclusive}
                                    }
                                    launchSingleTop = event.singleTop
                                    restoreState = true
                                }
                            }
                            is NavigationEvent.PopBackStack -> navController.popBackStack()
                            is NavigationEvent.NavigateUp -> navController.navigateUp()
                        }
                    }
                }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val destinos = listOf(Screen.Inicio, Impacto, Screen.Contacto, Screen.Registros, Screen.Estado)
                val etiquetas = listOf("Inicio", "Impacto", "Contacto", "Registros", "Modo Accesible")

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            // Column ocupatodo el alto del menu para poder dejar el login abajo
                            Column(modifier = Modifier.fillMaxHeight()) {
                                Text("Menú", modifier = Modifier.padding(16.dp))
                                // opciones principales: se generan recorriendo las listas destinos y etiquetas
                                destinos.forEachIndexed { index, screen ->
                                    NavigationDrawerItem(
                                        label = { Text(etiquetas[index]) },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() } // cierra el menu al elegir
                                            viewModel.navigateTo(screen) // el ViewModel emite el evento de navegacion
                                        }
                                    )
                                }

                                // Ocupa el espacio sobrante y empuja el login hacia el fondo del menu
                                Spacer(modifier = Modifier.weight(1f))

                                if (sesion.usuarioActual != null) {
                                    // Con sesion iniciada: gestion de usuarios y cerrar sesion
                                    NavigationDrawerItem(
                                        label = { Text("Gestión de usuarios") },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            viewModel.navigateTo(Screen.Usuarios)
                                        }
                                    )
                                    NavigationDrawerItem(
                                        label = { Text("Cerrar sesión") },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            loginViewModel.cerrarSesion()
                                            viewModel.navigateTo(
                                                Screen.Inicio,
                                                popUpToRoute = Screen.Inicio,
                                                inclusive = true
                                            )
                                        },
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                } else {
                                    // Sin sesion: opcion de inicio de sesion, abajo a la izquierda y con el logo
                                    NavigationDrawerItem(
                                        label = { Text("Iniciar sesión") },
                                        icon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.logo),
                                                contentDescription = "Logo CORPALIV",
                                                modifier = Modifier.size(28.dp)
                                            )
                                        },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            viewModel.navigateTo(Screen.Login)
                                        },
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = { Text("CORPALIV · Alba Lab") },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primary,          // fondo azul
                                    titleContentColor = MaterialTheme.colorScheme.onPrimary,     // título blanco
                                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary  // ícono hamburguesa blanco
                                )
                            )

                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Inicio.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Screen.Inicio.route) { HomeScreen(viewModel) }
                            composable(Screen.Programas.route) { ProgramaScreen(viewModel) }
                            composable(Screen.Catalogo.route) { CatalogoScreen(viewModel) }
                            composable(Impacto.route) { ImpactoScreen(viewModel) }
                            composable(Screen.Contacto.route) { ContactoScreen(viewModel, contactoViewModel) }
                            composable(Screen.Resumen.route) { ResumenScreen(viewModel, contactoViewModel) }
                            composable(Screen.Estado.route) { EstadoScreen(estadoViewModel) }
                            composable(Screen.Registros.route) { RegistrosScreen(registrosViewModel) }
                            // Ruta de la pantalla de inicio de sesion (se abre desde el menu lateral)
                            composable(Screen.Login.route) { LoginScreen(viewModel, loginViewModel) }
                            // Pantalla de gestion de usuarios (CRUD), se abre tras iniciar sesion
                            composable(Screen.Usuarios.route) { UsuariosScreen(viewModel, usuariosViewModel) }

                        }
                    }
                }
            }
        }
    }
}