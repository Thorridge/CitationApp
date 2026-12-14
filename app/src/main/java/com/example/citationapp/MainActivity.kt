package com.example.citationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.citationapp.ui.screens.LoadingScreen
import com.example.citationapp.ui.screens.ErrorScreen
import com.example.citationapp.ui.theme.CitationAppTheme
import com.example.citationapp.ui.screens.MainScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CitationAppTheme {

                var isLoading by remember { mutableStateOf(true) }
                var errorMessage by remember { mutableStateOf<String?>(null) }
                var quote by remember { mutableStateOf<Quote?>(null) }

                var requestCount by remember { mutableIntStateOf(0) }
                var isRefreshing by remember { mutableStateOf(false) }
                val context = this@MainActivity

                // La citation affichée est-elle en favori ?
                // remember(quote) : on recalcule à chaque nouvelle citation

                var isFavorite by remember(quote) {
                    mutableStateOf(
                        quote?.let { FavoritesStorage.isFavorite(context, it) } ?: false
                    )
                }

                // ===== CITATION DU JOUR : on regarde d'abord notre carnet =====
                // Si c'est le démarrage (pas un clic sur "Nouvelle Citation")
                // ET que le carnet contient déjà la citation d'aujourd'hui...

                LaunchedEffect(requestCount) {
                    if (requestCount == 0 && QuoteStorage.isFromToday(context)) {
                        val saved = QuoteStorage.load(context)
                        if (saved != null) {
                            quote = saved
                            isLoading = false
                            return@LaunchedEffect
                        }
                    }

                    isLoading = quote == null
                    errorMessage = null

                    ZenQuotesClient.getRandomQuote(
                        object : ZenQuotesClient.ResultCallback<Quote> {

                            override fun onSuccess(result: Quote) {
                                quote = result
                                // On écrit la nouvelle citation dans le carnet (avec la date du jour)
                                QuoteStorage.save(context, result)
                                isLoading = false
                                isRefreshing = false
                            }

                            override fun onError(result: String) {
                                // Pas d'internet : on regarde dans le carnet
                                val saved = QuoteStorage.load(context)

                                if (saved != null) {
                                    // Le carnet a une ancienne citation : on l'affiche
                                    quote = saved
                                } else {
                                    // Le carnet est vide : on affiche l'erreur
                                    errorMessage = result
                                }

                                isLoading = false
                                isRefreshing = false
                            }
                        }
                    )
                }

                when {
                    isLoading -> {
                        LoadingScreen()
                    }

                    errorMessage != null -> {
                        ErrorScreen(
                            errorMessage = errorMessage ?: "Erreur inconnue",
                            onRetry = {
                                requestCount++
                            }
                        )
                    }

                    quote != null -> {
                        quote?.let { currentQuote ->
                            MainScreen(
                                text = currentQuote.text,
                                author = currentQuote.author,
                                onNewQuote = {
                                    if (!isRefreshing) {
                                        isRefreshing = true
                                        requestCount++
                                    }
                                },
                                // L'étoile : dorée si favori, grise sinon
                                isFavorite = isFavorite,
                                // Clic sur l'étoile : ajouter ou retirer
                                onFavoriteClick = {
                                    if (isFavorite) {
                                        FavoritesStorage.remove(context, currentQuote)
                                    } else {
                                        FavoritesStorage.add(context, currentQuote)
                                    }
                                    isFavorite = !isFavorite   // inverser : oui ➜ non, non ➜ oui
                                },
                                // Les favoris ont changé dans l'autre écran : on revérifie l'étoile
                                onFavoritesChanged = {
                                    isFavorite = FavoritesStorage.isFavorite(context, currentQuote)
                                }

                            )
                        }
                    }
                }
            }
        }
    }
}
