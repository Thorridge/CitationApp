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

                // Is the displayed quote a favorite?
                // remember(quote): recalculate whenever the quote changes

                var isFavorite by remember(quote) {
                    mutableStateOf(
                        quote?.let { FavoritesStorage.isFavorite(context, it) } ?: false
                    )
                }

                // ===== QUOTE OF THE DAY: check local storage first =====
                // If this is the initial launch (not a click on "Nouvelle Citation")
                // AND the storage already contains today's quote...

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
                                // Save the new quote in local storage (with today's date)
                                QuoteStorage.save(context, result)
                                isLoading = false
                                isRefreshing = false
                            }

                            override fun onError(result: String) {
                                // No internet connection: check local storage
                                val saved = QuoteStorage.load(context)

                                if (saved != null) {
                                    // A previously saved quote exists: display it
                                    quote = saved
                                } else {
                                    // Storage is empty: display the error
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
                                // Star: highlighted if favorite, gray otherwise
                                isFavorite = isFavorite,
                                // Click on the star: add or remove from favorites
                                onFavoriteClick = {
                                    if (isFavorite) {
                                        FavoritesStorage.remove(context, currentQuote)
                                    } else {
                                        FavoritesStorage.add(context, currentQuote)
                                    }
                                    isFavorite = !isFavorite   // Toggle: true -> false, false -> true
                                },
                                // Favorites changed on another screen: update the star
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