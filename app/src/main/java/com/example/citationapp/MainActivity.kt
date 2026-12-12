package com.example.citationapp

import Quote
import ZenQuotesClient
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


                LaunchedEffect(requestCount) {

                    isLoading = quote == null
                    errorMessage = null

                    ZenQuotesClient.getRandomQuote(
                        object : ZenQuotesClient.ResultCallback<Quote> {

                            override fun onSuccess(result: Quote) {
                                quote = result
                                isLoading = false
                                isRefreshing = false
                            }

                            override fun onError(result: String) {
                                errorMessage = result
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
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
