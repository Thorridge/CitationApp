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

    // The quote opened in full view (null = none)
    var selectedQuote by remember { mutableStateOf<Quote?>(null) }

    // Phone back button ◀️
    BackHandler(enabled = selectedQuote != null || selectedItem != 0) {
        if (selectedQuote != null) {
            selectedQuote = null      // Details -> back to the list
        } else {
            selectedItem = 0          // Search/Favorites -> back to Home
        }
    }

    val openedQuote = selectedQuote
    if (openedQuote != null) {
        // Detail screen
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
                            isFavorite = isFavorite,            // Pass the favorite status
                            onFavoriteClick = onFavoriteClick   // Pass the click action
                        )
                    }

                    1 -> {
                        SearchRoute(
                            onQuoteClick = { selectedQuote = it }   // Open the details
                        )
                    }

                    2 -> {
                        FavoritesScreen(
                            onFavoritesChanged = onFavoritesChanged,
                            onQuoteClick = { selectedQuote = it }   // Open the details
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