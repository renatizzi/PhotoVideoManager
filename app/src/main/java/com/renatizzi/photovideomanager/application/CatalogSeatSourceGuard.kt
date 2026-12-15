package com.renatizzi.photovideomanager.application

import com.renatizzi.photovideomanager.data.storage.SafTreeIdentity

/**
 * Mini-LOCK G1 / V1.4 D-SEATSRC2: decide se un locator SAF coincide con la sede Catalogo attiva.
 *
 * Solo URI / chiave canonica ([SafTreeIdentity.sameTree]) — **non** euristiche
 * displayName / share / hub usate da [SourceRegistry] per le etichette Acquisisci.
 */
object CatalogSeatSourceGuard {
    fun isActiveSeatTree(locationLocator: String?, seatTreeUri: String?): Boolean {
        val locator = locationLocator?.trim().orEmpty()
        val seat = seatTreeUri?.trim().orEmpty()
        if (locator.isEmpty() || seat.isEmpty()) return false
        if (locator == seat) return true
        return SafTreeIdentity.sameTree(locator, seat)
    }
}

/**
 * Rimozione Fonte bloccata perché coincide con la sede attiva.
 * [message] resta null così i call site UI usano il fallback generico già presente
 * («Impossibile rimuovere la sorgente») — ML2 scelta B.
 */
class SeatProtectedSourceRemoval : IllegalStateException()
