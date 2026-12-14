package com.example.citationapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.citationapp.ui.components.BottomNavigationBar
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.citationapp.Quote

@Composable
fun MainScreen(
    text: String,
    author: String,
    onNewQuote: () -> Unit,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onFavoritesChanged: () -> Unit = {}
) {
    var selectedItem by rememberSaveable {
        mutableIntStateOf(0)
    }

    // La citation ouverte en grand (null = aucune)
    var selectedQuote by remember { mutableStateOf<Quote?>(null) }

    // Bouton retour ◀️ du téléphone
    BackHandler(enabled = selectedQuote != null || selectedItem != 0) {
        if (selectedQuote != null) {
            selectedQuote = null      // Détail --> retour à la liste
        } else {
            selectedItem = 0          // Recherche/Favoris --< retour à l'Accueil
        }
    }

    val openedQuote = selectedQuote
    if (openedQuote != null) {
        // Écran Détail
        DetailScreen(
            quote = openedQuote,
            onBack = { selectedQuote = null }
        )
    } else {

        Scaffold(
            bottomBar = {
                BottomNavigationBar(
                    selectedItem = selectedItem,
                    onItemSelected = { selectedItem = it }
                )
            }
        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selectedItem) {
                    0 -> {
                        HomeScreen(
                            text = text,
                            author = author,
                            onNewQuote = onNewQuote,
                            isFavorite = isFavorite,            // on transmet
                            onFavoriteClick = onFavoriteClick   // on transmet
                        )
                    }

                    1 -> {
                        SearchRoute(
                            onQuoteClick = { selectedQuote = it }   // ouvrir le détail
                        )
                    }

                    2 -> {
                        FavoritesScreen(
                            onFavoritesChanged = onFavoritesChanged,
                            onQuoteClick = { selectedQuote = it }   // ouvrir le détail
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MainScreen(
        text = "Connais-toi toi-même.",
        author = "Socrate",
        onNewQuote = {}
    )
}