package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.repository.AplikasiTernakKU
import com.example.ternakku.uicontroller.routes.DestinasiDetail
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import com.example.ternakku.uicontroller.routes.DestinasiEntry
import com.example.ternakku.uicontroller.routes.DestinasiHome
import com.example.ternakku.uicontroller.routes.DestinasiLogin
import com.example.ternakku.uicontroller.routes.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as AplikasiTernakKU
    val startDestination = if (app.container.repositoryAuth.isLoggedIn()) {
        DestinasiHome.route
    } else {
        DestinasiLogin.route
    }

    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.navigateUp()
                }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                navigateToEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToDetail = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntry.route) {
            HalamanEntry(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.hewanIdArg) { type = NavType.IntType })
        ) {
            HalamanDetail(
                navigateToEdit = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.hewanIdArg) { type = NavType.IntType })
        ) {
            HalamanEdit(
                navigateBack = {
                    navController.popBackStack(DestinasiHome.route, inclusive = false)
                },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}