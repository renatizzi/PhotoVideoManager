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
 * T5: copy MSG-SEATSRC-BLOCK-01 (Registro approvato F2-R); supersede ML2-B generico.
 */
class SeatProtectedSourceRemoval :
    IllegalStateException(
        com.renatizzi.photovideomanager.domain.setup.SetupMessageCatalog.MSG_SEATSRC_BLOCK_01,
    )
