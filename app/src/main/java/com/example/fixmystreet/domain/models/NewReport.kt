package com.example.fixmystreet.domain.models

/** Données d'un signalement avant son envoi. La photo est encore un fichier local. */
data class NewReport(
    val authorId: String,
    val title: String,
    val description: String,
    val category: ReportCategory,
    val location: ReportLocation,
    val photoUri: String
)