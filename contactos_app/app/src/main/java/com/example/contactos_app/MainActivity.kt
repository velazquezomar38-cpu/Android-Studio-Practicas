package com.example.contactos_app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.contactos_app.data.DatabaseHelper
import com.example.contactos_app.iu.DetalleContactoScreen
import com.example.contactos_app.iu.FormularioContactoScreen
import com.example.contactos_app.iu.ListaContactosScreen
import com.example.contactos_app.ui.theme.ContactosAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ContactosAppTheme {
                App()
            }
        }
    }
}

@Composable
fun App() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val db = remember { DatabaseHelper(context) }

    NavHost(navController = navController, startDestination = "lista") {

        composable("lista") {
            ListaContactosScreen(
                db = db,
                onAgregar = { navController.navigate("formulario/-1") },
                onContactoClick = { id -> navController.navigate("detalle/$id") }
            )
        }

        composable(
            "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id") ?: return@composable
            DetalleContactoScreen(
                db = db,
                contactoId = id,
                onVolver = { navController.popBackStack() },
                onEditar = { navController.navigate("formulario/$id") }
            )
        }

        composable(
            "formulario/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id") ?: -1
            FormularioContactoScreen(
                db = db,
                contactoId = id,
                onGuardar = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
