package com.example.citationapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.citationapp.FavoritesStorage
import com.example.citationapp.ui.components.QuoteCard
import com.example.citationapp.Quote

@Composable
fun FavoritesScreen(
    onFavoritesChanged: () -> Unit = {},
    onQuoteClick: (Quote) -> Unit = {}      // Click on a card to open the details

) {
    // Phone context, Compose version
    val context = LocalContext.current

    // Favorites list, loaded from storage when the screen opens
    var favorites by remember { mutableStateOf(FavoritesStorage.getAll(context)) }

    if (favorites.isEmpty()) {
        // ===== No favorites: display a centered message =====
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aucun favori pour l'instant ⭐",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        // ===== Scrollable list =====
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),            // Outer padding
            verticalArrangement = Arrangement.spacedBy(12.dp)  // Space between cards
        ) {
            // One QuoteCard for each favorite quote
            items(favorites) { quote ->
                QuoteCard(
                    text = quote.text,
                    author = quote.author,
                    isFavorite = true,                 // All quotes here are favorites
                    onFavoriteClick = {
                        // Click on the star: remove from storage
                        FavoritesStorage.remove(context, quote)
                        // Update the displayed list
                        favorites = FavoritesStorage.getAll(context)
                        onFavoritesChanged()
                    },
                    onClick = { onQuoteClick(quote)
                    }
                )
            }
        }
    }
}