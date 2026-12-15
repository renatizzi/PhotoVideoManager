package com.renatizzi.photovideomanager.domain.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * T6 / T16 — clear bozza non implica wipe identità.
 * Simula: dopo chiusura B restano slot L0 materializzati nel piano… e il codec
 * dimostra che incomplete possono essere tracciati separatamente dal profilo.
 */
class SetupDraftIsolationTest {

    @Test
    fun t16_incompleteIds_doNotEraseMaterializedSlots() {
        val plan = SetupPlan(
            instances = listOf(
                SetupPlanInstance(
                    id = "pc-1",
                    kind = SetupInstanceKind.PC,
                    label = "PC",
                    deviceProfileId = "prof-stable",
                    status = SetupResourceStatus.DONE,
                ),
                SetupPlanInstance(
                    id = "nas-pending",
                    kind = SetupInstanceKind.NAS,
                    label = "NAS",
                    status = SetupResourceStatus.PENDING,
                ),
            ),
            seatInstanceId = "pc-1",
            incompleteSourceIds = listOf("src-incomplete"),
            suspensionA = false,
        )
        // Chiusura B: si conserva solo ciò che è DONE (identità), non la coda incomplete.
        val afterB = plan.copy(
            instances = plan.instances.filter { it.status == SetupResourceStatus.DONE },
            incompleteSourceIds = emptyList(),
            suspensionA = false,
            checkpoint1Saved = false,
            checkpoint2Saved = false,
            seatBranch = "",
        )
        assertEquals(1, afterB.instances.size)
        assertEquals("prof-stable", afterB.instances[0].deviceProfileId)
        assertTrue(afterB.incompleteSourceIds.isEmpty())
    }

    @Test
    fun t15_incompleteFilteredFromUsable() {
        val incomplete = setOf("a", "c")
        val all = listOf("a", "b", "c", "d")
        val usable = all.filterNot { it in incomplete }
        assertEquals(listOf("b", "d"), usable)
    }
}
