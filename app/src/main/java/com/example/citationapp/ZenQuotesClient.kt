package com.example.citationapp

import android.os.Looper
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import android.os.Handler

data class Quote(
    val text: String,
    val author: String
)
object ZenQuotesClient {

    private const val RANDOM_QUOTE_URL = "https://dummyjson.com/quotes/random"
    private const val ALL_QUOTES_URL = "https://dummyjson.com/quotes?limit=0"

    // Thread en arrière-plan pour les requêtes réseau
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    interface ResultCallback<T> {
        fun onSuccess(result: T)
        fun onError(errorMessage: String)
    }

    fun getQuoteOfTheDay(callback: ResultCallback<Quote>) {
        fetch(RANDOM_QUOTE_URL, callback, ::parseQuote)
    }

    fun getRandomQuote(callback: ResultCallback<Quote>) {
        fetch(RANDOM_QUOTE_URL, callback, ::parseQuote)
    }

    fun getAllQuotes(callback: ResultCallback<List<Quote>>) {
        fetch(ALL_QUOTES_URL, callback, ::parseQuoteList)
    }

    // DummyJSON : {"id":..., "quote":"...", "author":"..."}
    private fun parseQuote(response: String): Quote? {
        val obj = JSONObject(response)
        val text = obj.optString("quote", "")
        if (text.isBlank()) return null
        return Quote(text = text, author = obj.optString("author", "Inconnu"))
    }

    // DummyJSON : {"quotes":[{...}, {...}], "total":..., ...}
    private fun parseQuoteList(response: String): List<Quote>? {
        val array = JSONObject(response).getJSONArray("quotes")
        val list = mutableListOf<Quote>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val text = obj.optString("quote", "")
            if (text.isNotBlank()) {
                list.add(Quote(text = text, author = obj.optString("author", "Inconnu")))
            }
        }
        return list.ifEmpty { null }
    }

    private fun <T> fetch(
        endpointUrl: String,
        callback: ResultCallback<T>,
        parser: (String) -> T?,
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
                    setRequestProperty("Accept", "application/json")
                    connectTimeout = 20000
                    readTimeout = 20000
                }

                val responseCode = connection.responseCode

                // Redirection : on relance avec la nouvelle URL ET le même parser
                if (responseCode in listOf(301, 302, 307, 308)) {
                    val location = connection.getHeaderField("Location")
                    if (!location.isNullOrBlank()) {
                        val nextUrl = URL(url, location).toString()
                        fetch(nextUrl, callback, parser, redirectCount + 1)
                    } else {
                        mainHandler.post {
                            callback.onError("Redirection HTTP $responseCode sans Location.")
                        }
                    }
                    return@execute
                }

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    mainHandler.post { callback.onError("Erreur serveur HTTP : $responseCode") }
                    return@execute
                }

                val response = BufferedReader(
                    InputStreamReader(connection.inputStream, Charsets.UTF_8)
                ).use { it.readText() }

                val result = parser(response)
                mainHandler.post {
                    if (result != null) callback.onSuccess(result)
                    else callback.onError("Aucune citation reçue.")
                }

            } catch (e: JSONException) {
                mainHandler.post { callback.onError("Réponse invalide du serveur.") }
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