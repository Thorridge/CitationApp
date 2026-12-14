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
    onQuoteClick: (Quote) -> Unit = {}      // clic sur une carte puis ouvrir le détail

) {
    // La clé du téléphone, version Compose
    val context = LocalContext.current

    // La liste des favoris, lue dans le carnet à l'ouverture de l'écran
    var favorites by remember { mutableStateOf(FavoritesStorage.getAll(context)) }

    if (favorites.isEmpty()) {
        // ===== Aucun favori : un message au centre =====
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
        // ===== La liste qui défile =====
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),            // marge autour
            verticalArrangement = Arrangement.spacedBy(12.dp)  // espace entre les cartes
        ) {
            // Une QuoteCard pour chaque citation favorite
            items(favorites) { quote ->
                QuoteCard(
                    text = quote.text,
                    author = quote.author,
                    isFavorite = true,                 // ici, tout est favori
                    onFavoriteClick = {
                        // Clic sur l'étoile : retirer du carnet
                        FavoritesStorage.remove(context, quote)
                        //et mettre à jour la liste affichée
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