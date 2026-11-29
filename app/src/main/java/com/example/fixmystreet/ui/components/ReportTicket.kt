package com.example.fixmystreet.ui.components

import com.example.fixmystreet.domain.models.Report

/** Numéro de ticket affiché : les six premiers caractères de l'identifiant, en majuscules. */
fun Report.ticketNumber(): String = "FM-" + id.take(TICKET_LENGTH).uppercase()

private const val TICKET_LENGTH = 6