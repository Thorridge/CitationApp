package com.example.citationapp

data class CategorizedQuote(
    val text: String,
    val author: String,
    val category: String
)

object QuoteCatalog {
    val quotes: List<CategorizedQuote> = listOf(
        CategorizedQuote(
            text = "Aimer, ce n'est pas se regarder l'un l'autre, c'est regarder ensemble dans la même direction.",
            author = "Antoine de Saint-Exupéry",
            category = "amour"
        ),
        CategorizedQuote(
            text = "L'amour est une lumière qui éclaire même les jours les plus sombres.",
            author = "Victor Hugo",
            category = "amour"
        ),
        CategorizedQuote(
            text = "La vie est un livre dont nous tournons les pages sans pouvoir revenir en arrière.",
            author = "Paul Valéry",
            category = "metaphores"
        ),
        CategorizedQuote(
            text = "L'esprit est comme un parachute : il ne fonctionne que s'il est ouvert.",
            author = "Albert Einstein",
            category = "metaphores"
        ),
        CategorizedQuote(
            text = "Le succès, c'est d'aller d'échec en échec sans perdre son enthousiasme.",
            author = "Winston Churchill",
            category = "motivation"
        ),
        CategorizedQuote(
            text = "La seule façon de faire du bon travail est d'aimer ce que vous faites.",
            author = "Steve Jobs",
            category = "motivation"
        ),
        CategorizedQuote(
            text = "Connais-toi toi-même.",
            author = "Socrate",
            category = "sagesse"
        ),
        CategorizedQuote(
            text = "Le temps est un fleuve qui entraîne tout ce qui naît et tout ce qui meurt.",
            author = "Marc Aurèle",
            category = "temps"
        )
    )
}