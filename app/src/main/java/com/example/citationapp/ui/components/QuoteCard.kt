package com.example.citationapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.citationapp.ui.theme.CitationAppTheme
import com.example.citationapp.ui.theme.FavoriteGold

@Composable
fun QuoteCard(
    text: String,
    author: String,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onClick: () -> Unit = {}          // Click anywhere on the card to open the details.)
) {
    Card(
    modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick),   // The entire card is clickable.
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(
                        top = 32.dp,
                        bottom = 8.dp,
                        start = 8.dp,
                        end = 8.dp
                    )
                    .fillMaxWidth()
            ) {
                Text(
                    text = "“$text”",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "— $author",
                    fontSize = 20.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            Icon(
                imageVector = if (isFavorite) {
                    Icons.Filled.Star
                } else {
                    Icons.Outlined.Star
                },
                contentDescription = if (isFavorite) {
                    "Retirer des favoris"
                } else {
                    "Ajouter aux favoris"
                },
                // Gold when favorited, gray otherwise: the button reflects its state.
                tint = if (isFavorite) FavoriteGold else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp)
                    .clickable(onClick = onFavoriteClick)
            )
        }
    }
}
@Preview(name = "Light mode", showBackground = true)
@Composable
fun QuoteCardLightPreview() {

    var isFavorite by remember {
        mutableStateOf(false)
    }

    CitationAppTheme(darkTheme = false) {
        QuoteCard(
            text = "Connais-toi toi-même.",
            author =  "Socrate",
            isFavorite = isFavorite,            // We share the information
            onFavoriteClick = {
                isFavorite = !isFavorite
            }
        )
    }
}

@Preview(name = "Dark mode", showBackground = true)
@Composable
fun QuoteCardDarkPreview() {

    var isFavorite by remember {
        mutableStateOf(true)
    }

    CitationAppTheme(darkTheme = true) {
        QuoteCard(
            text = "Connais-toi toi-même.",
            author = "Socrate",
            isFavorite = isFavorite,
            onFavoriteClick = {
                isFavorite = !isFavorite
            }
        )
    }
}