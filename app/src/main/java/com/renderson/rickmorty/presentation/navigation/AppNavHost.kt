package com.renderson.rickmorty.presentation.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.renderson.rickmorty.presentation.detail.CharacterDetailScreen
import com.renderson.rickmorty.presentation.favorites.FavoritesScreen
import com.renderson.rickmorty.presentation.list.CharacterListScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    // Padding da bottom bar; consumido para que o Scaffold de cada tela não some o inset de novo.
    val topLevelModifier = Modifier.padding(contentPadding).consumeWindowInsets(contentPadding)
    val openDetail: (Int) -> Unit = { id -> navController.navigate(Route.CharacterDetail(id)) }

    NavHost(
        navController = navController,
        startDestination = Route.CharacterList,
        modifier = modifier,
    ) {
        composable<Route.CharacterList> {
            CharacterListScreen(
                onCharacterClick = openDetail,
                modifier = topLevelModifier,
            )
        }
        composable<Route.Favorites> {
            FavoritesScreen(
                onCharacterClick = openDetail,
                modifier = topLevelModifier,
            )
        }
        composable<Route.CharacterDetail> { entry ->
            val route = entry.toRoute<Route.CharacterDetail>()
            CharacterDetailScreen(
                characterId = route.characterId,
                onBack = { navController.navigateUp() },
            )
        }
    }
}
