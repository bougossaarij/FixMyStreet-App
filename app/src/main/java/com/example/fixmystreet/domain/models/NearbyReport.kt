package com.example.fixmystreet.domain.models

/** Un signalement avec sa distance à l'utilisateur (null si sa position est inconnue). */
data class NearbyReport(
    val report: Report,
    val distanceMeters: Int?
)