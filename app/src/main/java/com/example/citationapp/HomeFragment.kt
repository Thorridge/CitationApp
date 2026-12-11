package com.example.citationapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    private lateinit var tvQuote: TextView
    private lateinit var tvAuthor: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Gonflement du design XML
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        tvQuote = view.findViewById(R.id.tvQuote)
        tvAuthor = view.findViewById(R.id.tvAuthor)

        // Charger la citation du jour via notre client
        loadQuoteOfTheDay()

        return view
    }

    private fun loadQuoteOfTheDay() {
        //si la citation en cache date d'aujourd'hui, je l'affiche et je fais un return pour ne pas appeler l'API.
        if(QuoteStorage.isFromToday(requireContext())){
            val saved = QuoteStorage.load(requireContext())
            if(saved != null){
                tvQuote.text = "\"${saved.text}\""
                tvAuthor.text = "- ${saved.author}"
            }
            return
        }

        //si nn on l'appel
        //la foonction qui v chercher une citation
        //on demande au facteur ZenQuotesClient la sitation et lui donner QuoteCallback un numero de rappel
        ZenQuotesClient.getQuoteOfTheDay(object : ZenQuotesClient.QuoteCallback {
            override fun onSuccess(quote: Quote) {
                if (isAdded) { // Vérifie que le fragment est bien affiché à l'écran
                    //on save
                    QuoteStorage.save(requireContext(),quote)
                    tvQuote.text = "\"${quote.text}\""
                    tvAuthor.text = "- ${quote.author}"
                }
            }

            override fun onError(errorMessage: String) {
                if (isAdded) {
                    // 1. Lire le carnet
                    val saved = QuoteStorage.load(requireContext())

                    if (saved != null) {
                        // 2. Le carnet a une citation ➜ on l'affiche
                        tvQuote.text = "\"${saved.text}\""
                        tvAuthor.text = "- ${saved.author} (hors-ligne)"
                    } else {

                        tvQuote.text = errorMessage
                    }
                }
            }
        })
    }

}