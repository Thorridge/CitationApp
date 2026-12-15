package com.example.citationapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Favorites storage: a single instance for the entire app (object = singleton)
// The list is stored in SharedPreferences as JSON text
object FavoritesStorage {

    private const val PREFS_NAME = "favorites_prefs"   // Storage name
    private const val KEY_LIST = "favorites_list"       // List key

    // ===== READ the entire favorites list =====
    fun getAll(context: Context): List<Quote> {
        // Open the storage
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Read the JSON text
        val json = preferences.getString(KEY_LIST, null)
        // Nothing saved: return an empty list
        if (json == null) return emptyList()

        // Parse JSON: text -> array
        val array = JSONArray(json)
        // Create an empty list to fill
        val list = mutableListOf<Quote>()

        // For each element in the array
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)          // Get element at index i
            list.add(
                Quote(
                    text = obj.getString("text"),       // Read the text
                    author = obj.getString("author")    // Read the author
                )
            )
        }
        return list
    }

    // ===== WRITE the entire list (used only here, hence private) =====
    private fun saveAll(context: Context, list: List<Quote>) {
        // Convert the list into a JSON array
        val array = JSONArray()
        for (quote in list) {
            val obj = JSONObject()
            obj.put("text", quote.text)       // Write the text
            obj.put("author", quote.author)   // Write the author
            array.put(obj)                    // Add the element to the array
        }
        // Save the JSON text in storage
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_LIST, array.toString())
            .apply()
    }

    // ===== ADD a quote to favorites =====
    fun add(context: Context, quote: Quote) {
        val list = getAll(context).toMutableList()   // Read the list
        if (quote !in list) {                        // Avoid duplicates
            list.add(quote)                          // Add
            saveAll(context, list)                   // Save the updated list
        }
    }

    // ===== REMOVE a quote from favorites =====
    fun remove(context: Context, quote: Quote) {
        val list = getAll(context).toMutableList()   // Read the list
        list.remove(quote)                           // Remove
        saveAll(context, list)                       // Save the updated list
    }

    // ===== Is this quote a favorite? (filled or empty star) =====
    fun isFavorite(context: Context, quote: Quote): Boolean {
        return quote in getAll(context)
    }
}
