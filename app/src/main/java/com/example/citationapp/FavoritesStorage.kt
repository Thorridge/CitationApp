package com.example.citationapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Carnet des favoris : un seul dans toute l'appli (object = singleton)
// La liste est rangée dans les SharedPreferences sous forme de texte JSON
object FavoritesStorage {

    private const val PREFS_NAME = "favorites_prefs"   // nom du carnet
    private const val KEY_LIST = "favorites_list"       // étiquette de la liste

    // ===== LIRE toute la liste des favoris =====
    fun getAll(context: Context): List<Quote> {
        // Ouvrir le carnet
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Lire le texte JSON
        val json = prefs.getString(KEY_LIST, null)
        // Rien d'enregistré : liste vide
        if (json == null) return emptyList()

        // Déplier le JSON : texte -> tableau
        val array = JSONArray(json)
        // Une boîte vide qu'on va remplir
        val list = mutableListOf<Quote>()

        // Pour chaque case du tableau
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)          // prendre la case n° i
            list.add(
                Quote(
                    text = obj.getString("text"),       // lire le texte
                    author = obj.getString("author")    // lire l'auteur
                )
            )
        }
        return list
    }

    // ===== ÉCRIRE toute la liste (utilisée seulement ici, d'où private) =====
    private fun saveAll(context: Context, list: List<Quote>) {
        // Plier la liste : liste -> tableau JSON
        val array = JSONArray()
        for (quote in list) {
            val obj = JSONObject()
            obj.put("text", quote.text)       // écrire le texte
            obj.put("author", quote.author)   // écrire l'auteur
            array.put(obj)                    // ajouter la case au tableau
        }
        // Écrire le texte JSON dans le carnet
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_LIST, array.toString())
            .apply()
    }

    // ===== AJOUTER une citation aux favoris =====
    fun add(context: Context, quote: Quote) {
        val list = getAll(context).toMutableList()   // lire la liste
        if (quote !in list) {                        // éviter les doublons
            list.add(quote)                          // ajouter
            saveAll(context, list)                   // réécrire
        }
    }

    // ===== RETIRER une citation des favoris =====
    fun remove(context: Context, quote: Quote) {
        val list = getAll(context).toMutableList()   // lire la liste
        list.remove(quote)                           // retirer
        saveAll(context, list)                       // réécrire
    }

    // ===== Cette citation est-elle en favori ? (étoile pleine ou vide) =====
    fun isFavorite(context: Context, quote: Quote): Boolean {
        return quote in getAll(context)
    }
}