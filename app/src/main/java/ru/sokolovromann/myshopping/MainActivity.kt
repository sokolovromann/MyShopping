package ru.sokolovromann.myshopping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ru.sokolovromann.myshopping.core.navigation.Screen
import ru.sokolovromann.myshopping.core.ui.theme.MyShoppingTheme
import androidx.compose.runtime.collectAsState
import ru.sokolovromann.myshopping.feature.about.AboutScreen
import ru.sokolovromann.myshopping.feature.carts.ui.component.ArchiveScreen
import ru.sokolovromann.myshopping.feature.carts.ui.component.PurchasesScreen
import ru.sokolovromann.myshopping.feature.dictionary.ui.component.AddEditSuggestionScreen
import ru.sokolovromann.myshopping.feature.dictionary.ui.component.SuggestionsScreen
import ru.sokolovromann.myshopping.feature.settings.ui.component.SettingsScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val mainState = mainViewModel.mainState
        installSplashScreen().apply {
            setKeepOnScreenCondition { mainState.value.isWaiting }
        }

        setContent {
            MyShoppingTheme(
                themeType = mainState.collectAsState().value.themeType,
                fontSize = mainState.collectAsState().value.themeFontSize
            ) {
                val navController = rememberNavController()
                LaunchedEffect(Unit) {
                    mainViewModel.navigationActions.collect { action ->
                        when (action) {
                            is NavigationAction.NavigateTo -> navController.navigate(action.screen)
                            NavigationAction.NavigateBack -> navController.popBackStack()
                            NavigationAction.Finish -> finish()
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Screen.Purchases
                ) {
                    composable<Screen.Purchases> { PurchasesScreen() }
                    composable<Screen.Archive> { ArchiveScreen() }
                    composable<Screen.Trash> { TextScreen("Trash Screen") }
                    composable<Screen.Suggestions> { SuggestionsScreen() }
                    composable<Screen.AddEditSuggestion> { AddEditSuggestionScreen() }
                    composable<Screen.Settings> { SettingsScreen() }
                    composable<Screen.About> { AboutScreen() }
                }
            }
        }
    }

    @Composable
    private fun TextScreen(text: String) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = { Text(text) }
        )
    }
}