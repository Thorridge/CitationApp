package com.example.citationapp

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.collections.mutableListOf

data class CategorizedQuote(
    val text: String,
    val author: String,
    val category: String
)

// Read and write all quotes stored in the JSON file when necessary
class QuoteCatalog(private val context: Context){

    private val fileQuotes = File(context.filesDir, "Quotes.json")

    fun saveAllQuoteInJSON(){
        ZenQuotesClient.getAllQuotes(object : ZenQuotesClient.ResultCallback<List<Quote>>{
            override fun onSuccess(result: List<Quote>) {
                val tableau = JSONArray()
                for (quote in result) {
                    val obj = JSONObject()
                    obj.put("quote", quote.text)
                    obj.put("author", quote.author)
                    tableau.put(obj)
                }

                try {
                    fileQuotes.writeText(tableau.toString(2))
                    Log.d("QuoteCatalog", "${result.size} citations enregistrées dans ${fileQuotes.path}")
                } catch (e: Exception) {
                    Log.e("QuoteCatalog", "Impossible d'écrire le fichier", e)
                }
            }
            override fun onError(errorMessage: String) {

            }
        })
    }

    fun loadAllQuotesFromJSON(): List<Quote> {
        val text = fileQuotes.readText()
        val tab = JSONArray(text)
        val list = mutableListOf<Quote>()
        for (i in 0 until tab.length()) {
            val obj = tab.getJSONObject(i)
            val quote = Quote(
                text = obj.getString("quote"),
                author = obj.getString("author")
            )
            list.add(quote)
        }
        return list
    }
}