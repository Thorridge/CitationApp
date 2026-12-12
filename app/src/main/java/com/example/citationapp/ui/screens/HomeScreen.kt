package com.example.citationapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.citationapp.ui.components.QuoteCard
import com.example.citationapp.ui.theme.CitationAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    text: String,
    author: String,
    onNewQuote: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Citation App",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            QuoteCard(
                text = text,
                author = author
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onNewQuote
            ) {
                Text("Nouvelle Citation")
            }
        }
    }
}

@Preview(
    name = "Mode clair",
    showBackground = true
)
@Composable
fun HomeScreenLightPreview() {
    CitationAppTheme(darkTheme = false) {
        HomeScreen(
            text = "Connais-toi toi-même.",
            author = "Socrate",
            onNewQuote = {}
        )
    }
}

@Preview(
    name = "Mode sombre",
    showBackground = true
)
@Composable
fun HomeScreenDarkPreview() {
    CitationAppTheme(darkTheme = true) {
        HomeScreen(
            text = "Connais-toi toi-même.",
            author = "Socrate",
            onNewQuote = {}
        )
    }
}