package com.example.citationapp

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Singleton: only one instance exists in the entire application.
// This way, everyone reads and writes to the same storage.
object QuoteStorage {
    private const val PREFS_NAME = "citation_prefs"
    private const val KEY_TEXT = "quote_text"
    private const val KEY_AUTHOR = "quote_author"
    private const val KEY_DATE = "quote_date"

    // Returns today's date
    // Used to check whether the saved quote is from today.
    fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // getSharedPreferences: opens a storage file on the phone
    // If the storage file does not exist, it is created automatically
    fun save(context : Context, quote: Quote){
        // Stored in citation_prefs.xml
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Write and save the data
        prefs.edit()
            .putString(KEY_TEXT,quote.text)
            .putString(KEY_AUTHOR,quote.author)
            .putString(KEY_DATE,today())
            .apply()
    }

    fun load(context : Context): Quote?{
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Read the text using getString
        val text = prefs.getString(KEY_TEXT, null)
        if (text == null) return null

        // If null, use "Inconnu" as the default value
        val author = prefs.getString(KEY_AUTHOR,"Inconnu") ?:"Inconnu"
        return Quote(text = text, author = author)
    }

    fun isFromToday(context : Context) : Boolean{
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDate  = prefs.getString(KEY_DATE,null)
        return savedDate == today()
    }
}
