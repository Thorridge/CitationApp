package com.example.citationapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.citationapp.ui.components.BottomNavigationBar

@Composable
fun MainScreen(
    text: String,
    author: String,
    onNewQuote: () -> Unit
) {
    var selectedItem by rememberSaveable {
        mutableIntStateOf(0)
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = selectedItem,
                onItemSelected = { selectedItem = it }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedItem) {
                0 -> {
                    HomeScreen(
                        text = text,
                        author = author,
                        onNewQuote = onNewQuote
                    )
                }

                1 -> {
                    Text(
                        text = "Recherche : bientôt disponible",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                2 -> {
                    Text(
                        text = "Favoris : bientôt disponible",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MainScreen(
        text = "Connais-toi toi-même.",
        author = "Socrate",
        onNewQuote = {}
    )
}