package com.example.citationapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class SearchFragment : Fragment() {

    private lateinit var etAuthor: EditText
    private lateinit var etKeyword: EditText
    private lateinit var btnReset: Button
    private lateinit var tvResultCount: TextView
    private lateinit var tvResults: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        etAuthor = view.findViewById(R.id.etSearchAuthor)
        etKeyword = view.findViewById(R.id.etSearchKeyword)
        btnReset = view.findViewById(R.id.btnResetFilters)
        tvResultCount = view.findViewById(R.id.tvResultCount)
        tvResults = view.findViewById(R.id.tvSearchResults)

        setupListeners()
        applyCumulativeFilters()

        return view
    }

    private fun setupListeners() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                applyCumulativeFilters()
            }
        }

        etAuthor.addTextChangedListener(watcher)
        etKeyword.addTextChangedListener(watcher)

        btnReset.setOnClickListener {
            etAuthor.text.clear()
            etKeyword.text.clear()
        }
    }

    private fun applyCumulativeFilters() {
        val authorQuery = etAuthor.text.toString().trim().lowercase()
        val keywordQuery = etKeyword.text.toString().trim().lowercase()

        // Filtrage cumulatif : tous les critères actifs doivent être satisfaits
        val filtered = QuoteCatalog(requireContext()).loadAllQuotesFromJSON().filter { item ->
            val matchesAuthor = authorQuery.isEmpty() ||
                    item.author.lowercase().contains(authorQuery)
            val matchesKeyword = keywordQuery.isEmpty() ||
                    item.text.lowercase().contains(keywordQuery)
            matchesAuthor && matchesKeyword
        }

        tvResultCount.text = "Résultats trouvés : ${filtered.size}"

        if (filtered.isEmpty()) {
            tvResults.text = "Aucune citation ne correspond à ces critères cumulés."
        } else {
            tvResults.text = filtered.joinToString("\n\n-----------------------------\n\n") { q ->
                "\"${q.text}\"\n— ${q.author}"
            }
        }
    }
}