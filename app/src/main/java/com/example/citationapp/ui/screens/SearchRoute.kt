package com.example.citationapp.ui.screens


import com.example.citationapp.Quote
import com.example.citationapp.ZenQuotesClient

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun SearchRoute(
    onQuoteClick: (Quote) -> Unit = {}

) {

    var quotes by remember {
        mutableStateOf<List<SearchQuote>?>(null)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var retryCount by remember {
        mutableIntStateOf(0)
    }

    DisposableEffect(retryCount) {

        var active = true

        ZenQuotesClient.getAllQuotes(
            object : ZenQuotesClient.ResultCallback<List<Quote>> {

                override fun onSuccess(result: List<Quote>) {
                    if (active) {
                        quotes = result.map { quote ->
                            SearchQuote(
                                text = quote.text,
                                author = quote.author
                            )
                        }
                        errorMessage = null
                    }
                }

                override fun onError(result: String) {
                    if (active) {
                        errorMessage = result
                    }
                }
            }
        )

        onDispose {
            active = false
        }
    }

    when {
        errorMessage != null -> {
            ErrorScreen(
                errorMessage = errorMessage ?: "Erreur inconnue",
                onRetry = {
                    quotes = null
                    errorMessage = null
                    retryCount++
                }
            )
        }

        quotes == null -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        else -> {
            SearchScreen(
                quotes = quotes.orEmpty(),
                onQuoteClick = onQuoteClick

            )
        }
    }
}