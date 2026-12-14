package com.example.citationapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.citationapp.ui.components.QuoteCard
import com.example.citationapp.ui.theme.CitationAppTheme
import androidx.compose.ui.platform.LocalContext
import com.example.citationapp.FavoritesStorage
import com.example.citationapp.Quote

data class SearchQuote(
    val text: String,
    val author: String
)

@Composable
fun SearchScreen(
    quotes: List<SearchQuote>,
    onQuoteClick: (Quote) -> Unit = {}

) {
    var authorQuery by rememberSaveable { mutableStateOf("") }
    var keywordQuery by rememberSaveable { mutableStateOf("") }
    // La clé du téléphone (pour ouvrir le carnet à favoris)
    val context = LocalContext.current
    // Les favoris actuels, pour savoir quelles étoiles sont dorées
    var favorites by remember { mutableStateOf(FavoritesStorage.getAll(context)) }

    val filteredQuotes = quotes.filter { quote ->
        quote.author.contains(authorQuery.trim(), ignoreCase = true) &&
                quote.text.contains(keywordQuery.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Rechercher une citation",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = authorQuery,
            onValueChange = { authorQuery = it },
            label = { Text("Auteur") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = keywordQuery,
            onValueChange = { keywordQuery = it },
            label = { Text("Mot-clé") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                authorQuery = ""
                keywordQuery = ""
            }
        ) {
            Text("Réinitialiser")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Résultats trouvés : ${filteredQuotes.size}",
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredQuotes.isEmpty()) {
            Text(
                text = "Aucune citation trouvée.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredQuotes) { quote ->
                    // On transforme en Quote pour pouvoir utiliser le carnet à favoris
                    val q = Quote(text = quote.text, author = quote.author)

                    QuoteCard(
                        text = quote.text,
                        author = quote.author,
                        // Dorée si la citation est dans les favoris
                        isFavorite = q in favorites,
                        onFavoriteClick = {
                            if (q in favorites) {
                                FavoritesStorage.remove(context, q)   // retirer
                            } else {
                                FavoritesStorage.add(context, q)      // ajouter
                            }
                            // Relire les favoris : Compose redessine les étoiles
                            favorites = FavoritesStorage.getAll(context)
                        },
                        onClick = { onQuoteClick(q)
                        }
                    )
                }
            }
        }
    }
}

@Preview(name = "Recherche claire", showBackground = true)
@Composable
fun SearchScreenPreview() {
    CitationAppTheme(darkTheme = false) {
        SearchScreen(
            quotes = listOf(
                SearchQuote("Connais-toi toi-même.", "Socrate"),
                SearchQuote("La vie est belle.", "Auteur fictif"),
                SearchQuote("Chaque jour est une opportunité.", "Auteur fictif")
            )
        )
    }
}