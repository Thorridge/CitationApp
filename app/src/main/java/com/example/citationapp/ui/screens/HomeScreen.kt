package com.example.citationapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.citationapp.ui.components.QuoteCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    text: String,
    author : String,
){
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Citation App")
                }
            )
        }
    ){ padding ->
        Column(
            modifier = Modifier.padding(padding)
        ) {
            QuoteCard(
                text = text,
                author = author
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
            text = "Connais-toi toi-même.",
            author = "Socrate",
        )
}

