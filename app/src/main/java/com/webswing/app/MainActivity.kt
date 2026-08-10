package com.webswing.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.webswing.app.ui.game.GameScreen
import com.webswing.app.ui.menu.MainMenuScreen
import com.webswing.app.ui.theme.WebSwingTheme
import com.webswing.app.ui.workshop.ArmWorkshopScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WebSwingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0A0E17)
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "menu"
                    ) {
                        composable("menu") {
                            MainMenuScreen(
                                onPlay = { navController.navigate("game") },
                                onWorkshop = { navController.navigate("workshop") }
                            )
                        }
                        composable("game") {
                            GameScreen(
                                onExit = { navController.popBackStack() }
                            )
                        }
                        composable("workshop") {
                            ArmWorkshopScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
