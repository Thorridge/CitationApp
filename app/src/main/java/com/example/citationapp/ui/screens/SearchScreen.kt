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

    // Phone context (used to access favorites storage)
    val context = LocalContext.current

    // Current favorites, used to determine which stars are highlighted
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
                    // Convert to Quote to use favorites storage
                    val q = Quote(text = quote.text, author = quote.author)

                    QuoteCard(
                        text = quote.text,
                        author = quote.author,
                        // Highlight the star if the quote is in favorites
                        isFavorite = q in favorites,
                        onFavoriteClick = {
                            if (q in favorites) {
                                FavoritesStorage.remove(context, q)   // Remove
                            } else {
                                FavoritesStorage.add(context, q)      // Add
                            }
                            // Reload favorites so Compose updates the stars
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