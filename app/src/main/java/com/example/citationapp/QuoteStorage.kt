package com.example.citationapp

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
//singleton-->il n'existe qu'une seule fois dans l'application.
//Comme ça, tout le monde lit et écrit dans le même stockage.
object QuoteStorage {
    private const val PREFS_NAME = "citation_prefs"
    private const val KEY_TEXT = "quote_text"
    private const val KEY_AUTHOR = "quote_author"
    private const val KEY_DATE = "quote_date"

    //donne la date du jour
    //Elle sert à savoir si la citation enregistrée date d'aujourd'hui.
    fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    //getSharedPreferences: ouvre un carnet rangé dans le téléphone et te le donne
    //Si le carnet n'existe pas encore, elle le crée automatiquemen
    fun save(context : Context, quote: Quote){
        // ca sera ranger dans citation_prefs.xml
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        //pour ecrir et enrgister
        prefs.edit()
            .putString(KEY_TEXT,quote.text)
            .putString(KEY_AUTHOR,quote.author)
            .putString(KEY_DATE,today())
            .apply()
    }

    fun load(context : Context): Quote?{
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        //Je lis le texte avec getString
        val text = prefs.getString(KEY_TEXT, null)
        if (text == null) return null
        //si c null on met Inconnu
        val autor = prefs.getString(KEY_AUTHOR,"Inconnu") ?:"Inconnu"
        return Quote(text = text, author = autor)
    }

    fun isFromToday(context : Context) : Boolean{
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDate  = prefs.getString(KEY_DATE,null)
        return savedDate == today()
    }
}