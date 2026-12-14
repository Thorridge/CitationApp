package com.example.citationapp.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    onNewQuote: () -> Unit,
    isFavorite: Boolean = false,          // la citation est-elle en favori ?
    onFavoriteClick: () -> Unit = {}      // action quand on clique sur l'étoile
) {
    // La clé du téléphone (pour lancer le partage)
    val context = LocalContext.current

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
                author = author,
                isFavorite = isFavorite,            // on transmet l'info
                onFavoriteClick = onFavoriteClick   // on transmet l'action
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onNewQuote
            ) {
                Text("Nouvelle Citation")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ===== Bouton PARTAGER (notre fonctionnalité personnelle) =====
            OutlinedButton(
                onClick = {
                    // 1. Préparer le message : "je veux ENVOYER du texte"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"                                   // c'est du texte
                        putExtra(Intent.EXTRA_TEXT, "\"$text\" — $author")    // le texte à partager
                    }
                    // 2. Android ouvre la liste des applis (WhatsApp, SMS, Gmail...)
                    context.startActivity(
                        Intent.createChooser(intent, "Partager la citation")
                    )
                }
            ) {
                Text("Partager 📤")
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