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
    //pour ne pas bloquer l'écran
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
        endpointUrl: String,// L'adresse internet à appeler
        callback: QuoteCallback,// a qui donner la répose
        redirectCount: Int = 0 // Combien de fois on a été redirigé (commence à 0)
    ) {
        executor.execute {
            if (redirectCount > 5) {
                mainHandler.post { callback.onError("Trop de redirections HTTP.") }
                return@execute
            }

            // Une boîte vide pour la connexion (null = rien dedans pour l'instant)
            var connection: HttpURLConnection? = null
            try {
                val url = URL(endpointUrl)
                //on ouvre la connexion au site puis on regle les opions
                connection = (url.openConnection() as HttpURLConnection).apply {
                    //lire
                    requestMethod = "GET"
                    // on suit pas les redirections  tt seul on le fait nous mm
                    instanceFollowRedirects = false
                    //reponds moi en json
                    setRequestProperty("Accept", "application/json")
                    // attandre 20sec pour se connecter
                    connectTimeout = 20000
                    // pour recvoir la reponse
                    readTimeout = 20000
                }

                val responseCode = connection.responseCode
                //les codes la pour dire que je suis a une autre adreese
                if (responseCode in listOf(301, 302, 307, 308)) {
                    // recuperer le nouvelle adresse
                    val location = connection.getHeaderField("Location")
                    //on ferme la connection actuelle
                    connection.disconnect()
                    if (!location.isNullOrBlank()) {
                        //on construit l'adresse complète
                        val nextUrl = URL(url, location).toString()
                        //on recommence
                        fetchQuote(nextUrl, callback, redirectCount + 1)
                    } else {
                        //pas de nouvelle adresse
                        mainHandler.post {
                            callback.onError("Redirection HTTP $responseCode sans Location.")
                        }
                    }
                    return@execute
                }
                // ca veut dire 200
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