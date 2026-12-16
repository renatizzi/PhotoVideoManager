package com.renatizzi.photovideomanager.domain.setup

/**
 * Validazioni F1/F2/F4 pure (T02b e gate Continua). Nessuna I/O.
 */
object SetupPlanValidator {

    data class Result(val ok: Boolean, val message: String? = null)

    fun validateF1(plan: SetupPlan): Result {
        if (plan.instances.isEmpty()) {
            return Result(false, SetupMessageCatalog.MSG_F1_01)
        }
        val locals = plan.instances.count { it.kind == SetupInstanceKind.LOCAL }
        if (locals > 1) {
            return Result(false, SetupMessageCatalog.MSG_F1_03)
        }
        for (kind in listOf(
            SetupInstanceKind.PC,
            SetupInstanceKind.NAS,
            SetupInstanceKind.CLOUD,
        )) {
            val same = plan.instances.filter { it.kind == kind }
            if (same.size >= 2 && same.any { it.label.isBlank() }) {
                return Result(false, SetupMessageCatalog.MSG_F1_02)
            }
        }
        return Result(true)
    }

    fun validateF2(plan: SetupPlan): Result {
        val seatId = plan.seatInstanceId?.takeIf { it.isNotBlank() }
            ?: return Result(false, SetupMessageCatalog.MSG_F2_01)
        if (plan.instances.none { it.id == seatId }) {
            return Result(false, SetupMessageCatalog.MSG_F2_01)
        }
        return Result(true)
    }

    /**
     * Nome Catalogo: regole share PC (V1.4 / Registro MSG-F4-01) quando la sede è PC,
     * altrimenti non vuoto + stesse regole conservative.
     */
    fun validateF4(
        catalogName: String,
        deviceLabel: String,
        seatIsPc: Boolean,
        catalogNameErrorFromScript: String?,
    ): Result {
        if (deviceLabel.isBlank()) {
            return Result(false, SetupMessageCatalog.MSG_F4_02)
        }
        if (seatIsPc || catalogName.isNotBlank()) {
            if (catalogNameErrorFromScript != null) {
                return Result(false, SetupMessageCatalog.MSG_F4_01)
            }
        }
        if (catalogName.isBlank()) {
            return Result(false, SetupMessageCatalog.MSG_F4_01)
        }
        return Result(true)
    }

    /** T02b: due istanze PC in pianificazione = due id distinti. */
    fun twoDistinctPcSlots(plan: SetupPlan): Boolean {
        val pcs = plan.pcInstances()
        return pcs.size >= 2 && pcs.map { it.id }.toSet().size >= 2
    }
}
