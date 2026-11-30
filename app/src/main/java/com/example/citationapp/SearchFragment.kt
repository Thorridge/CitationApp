package com.example.citationapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment

class SearchFragment : Fragment() {

    private lateinit var etAuthor: EditText
    private lateinit var etKeyword: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnReset: Button
    private lateinit var tvResultCount: TextView
    private lateinit var tvResults: TextView

    private val categories = listOf(
        "Tous",
        "amour",
        "metaphores",
        "sagesse",
        "motivation",
        "temps"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        etAuthor = view.findViewById(R.id.etSearchAuthor)
        etKeyword = view.findViewById(R.id.etSearchKeyword)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        btnReset = view.findViewById(R.id.btnResetFilters)
        tvResultCount = view.findViewById(R.id.tvResultCount)
        tvResults = view.findViewById(R.id.tvSearchResults)

        setupCategorySpinner()
        setupListeners()
        applyCumulativeFilters()

        return view
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerCategory.adapter = adapter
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

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                applyCumulativeFilters()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        btnReset.setOnClickListener {
            etAuthor.text.clear()
            etKeyword.text.clear()
            spinnerCategory.setSelection(0)
            applyCumulativeFilters()
        }
    }

    private fun applyCumulativeFilters() {
        val authorQuery = etAuthor.text.toString().trim().lowercase()
        val keywordQuery = etKeyword.text.toString().trim().lowercase()
        val selectedCategory = spinnerCategory.selectedItem?.toString()?.lowercase() ?: "tous"

        // Filtrage cumulatif : tous les critères actifs doivent être satisfaits
        val filtered = QuoteCatalog.quotes.filter { item ->
            val matchesCategory = selectedCategory == "tous" ||
                    item.category.lowercase() == selectedCategory
            val matchesAuthor = authorQuery.isEmpty() ||
                    item.author.lowercase().contains(authorQuery)
            val matchesKeyword = keywordQuery.isEmpty() ||
                    item.text.lowercase().contains(keywordQuery) ||
                    item.category.lowercase().contains(keywordQuery)

            matchesCategory && matchesAuthor && matchesKeyword
        }

        tvResultCount.text = "Résultats trouvés : ${filtered.size}"

        if (filtered.isEmpty()) {
            tvResults.text = "Aucune citation ne correspond à ces critères cumulés."
        } else {
            tvResults.text = filtered.joinToString("\n\n-----------------------------\n\n") { q ->
                "\"${q.text}\"\n— ${q.author} [${q.category}]"
            }
        }
    }
}