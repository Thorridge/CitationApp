package com.example.citationapp

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Modèle de données représentant une citation.
 */
data class Quote(
    val text: String,
    val author: String,
    val html: String = ""
)

/**
 * Client réseau pour récupérer des citations.
 * Compatible Android 7.0 (API 24+) sans bibliothèque externe.
 */
object ZenQuotesClient {

    private const val RANDOM_QUOTE_URL = "https://dummyjson.com/quotes/random"
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    interface QuoteCallback {
        fun onSuccess(quote: Quote)
        fun onError(errorMessage: String)
    }

    fun getQuoteOfTheDay(callback: QuoteCallback) {
        fetchQuote(RANDOM_QUOTE_URL, callback)
    }

    fun getRandomQuote(callback: QuoteCallback) {
        fetchQuote(RANDOM_QUOTE_URL, callback)
    }

    private fun fetchQuote(
        endpointUrl: String,
        callback: QuoteCallback,
        redirectCount: Int = 0
    ) {
        executor.execute {
            if (redirectCount > 5) {
                mainHandler.post { callback.onError("Trop de redirections HTTP.") }
                return@execute
            }

            var connection: HttpURLConnection? = null
            try {
                val url = URL(endpointUrl)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "application/json")
                    connectTimeout = 20000
                    readTimeout = 20000
                }

                val responseCode = connection.responseCode
                if (responseCode in listOf(301, 302, 307, 308)) {
                    val location = connection.getHeaderField("Location")
                    connection.disconnect()
                    if (!location.isNullOrBlank()) {
                        val nextUrl = URL(url, location).toString()
                        fetchQuote(nextUrl, callback, redirectCount + 1)
                    } else {
                        mainHandler.post {
                            callback.onError("Redirection HTTP $responseCode sans Location.")
                        }
                    }
                    return@execute
                }

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = BufferedReader(
                        InputStreamReader(connection.inputStream, Charsets.UTF_8)
                    ).use { it.readText() }

                    // DummyJSON renvoie un objet JSON : {"id":..., "quote":"...", "author":"..."}
                    val jsonObject = JSONObject(response)
                    val quoteText = jsonObject.optString("quote", "")
                    val authorName = jsonObject.optString("author", "Inconnu")

                    if (quoteText.isNotBlank()) {
                        val quote = Quote(
                            text = quoteText,
                            author = authorName,
                            html = ""
                        )
                        mainHandler.post { callback.onSuccess(quote) }
                    } else {
                        mainHandler.post { callback.onError("Aucune citation reçue.") }
                    }
                } else {
                    mainHandler.post { callback.onError("Erreur serveur HTTP : $responseCode") }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    callback.onError("Erreur réseau : ${e.localizedMessage ?: "Inconnue"}")
                }
            } finally {
                connection?.disconnect()
            }
        }
    }
}