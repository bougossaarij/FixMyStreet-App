package com.example.fixmystreet.data.sync

import com.example.fixmystreet.domain.models.AppNotification

/**
 * Contrat : « afficher ces notifications dans la barre d'état ». La couche Data le définit,
 * la couche UI l'implémente : Data ne dépend ainsi d'aucun détail d'affichage Android.
 */
interface NotificationPresenter {

    /** Renvoie false si les notifications n'ont pas pu être affichées (permission refusée, par exemple). */
    fun show(notifications: List<AppNotification>): Boolean
}