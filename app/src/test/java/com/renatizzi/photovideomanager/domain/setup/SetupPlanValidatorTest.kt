package com.renatizzi.photovideomanager.domain.setup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T2 — T02b e gate F1/F2/F4. */
class SetupPlanValidatorTest {

    @Test
    fun t02b_twoPcInstances_distinctIds() {
        val plan = SetupPlan(
            instances = listOf(
                SetupPlanInstance("pc-a", SetupInstanceKind.PC, "PC Casa"),
                SetupPlanInstance("pc-b", SetupInstanceKind.PC, "PC Lavoro"),
            ),
        )
        assertTrue(SetupPlanValidator.twoDistinctPcSlots(plan))
        assertTrue(SetupPlanValidator.validateF1(plan).ok)
    }

    @Test
    fun f1_empty_failsMsg01() {
        val r = SetupPlanValidator.validateF1(SetupPlan())
        assertFalse(r.ok)
        assertEquals(SetupMessageCatalog.MSG_F1_01, r.message)
    }

    @Test
    fun f1_twoLocal_failsMsg03() {
        val plan = SetupPlan(
            instances = listOf(
                SetupPlanInstance("l1", SetupInstanceKind.LOCAL, "Tel"),
                SetupPlanInstance("l2", SetupInstanceKind.LOCAL, "Tel2"),
            ),
        )
        val r = SetupPlanValidator.validateF1(plan)
        assertFalse(r.ok)
        assertEquals(SetupMessageCatalog.MSG_F1_03, r.message)
    }

    @Test
    fun f1_twoPcWithoutLabels_failsMsg02() {
        val plan = SetupPlan(
            instances = listOf(
                SetupPlanInstance("a", SetupInstanceKind.PC, ""),
                SetupPlanInstance("b", SetupInstanceKind.PC, ""),
            ),
        )
        val r = SetupPlanValidator.validateF1(plan)
        assertFalse(r.ok)
        assertEquals(SetupMessageCatalog.MSG_F1_02, r.message)
    }

    @Test
    fun f2_requiresSeat() {
        val plan = SetupPlan(
            instances = listOf(SetupPlanInstance("l1", SetupInstanceKind.LOCAL, "Tel")),
        )
        val r = SetupPlanValidator.validateF2(plan)
        assertFalse(r.ok)
        assertEquals(SetupMessageCatalog.MSG_F2_01, r.message)
    }

    @Test
    fun f4_requiresDeviceLabel() {
        val r = SetupPlanValidator.validateF4(
            catalogName = "MyMedia",
            deviceLabel = "",
            seatIsPc = false,
            catalogNameErrorFromScript = null,
        )
        assertFalse(r.ok)
        assertEquals(SetupMessageCatalog.MSG_F4_02, r.message)
    }

    @Test
    fun codec_roundTrip_preservesTwoPc() {
        val plan = SetupPlan(
            instances = listOf(
                SetupPlanInstance("pc-a", SetupInstanceKind.PC, "A", deviceProfileId = "prof-a"),
                SetupPlanInstance("pc-b", SetupInstanceKind.PC, "B"),
            ),
            seatInstanceId = "pc-a",
            catalogName = "MyCat",
            deviceLabel = "S25",
            checkpoint1Saved = true,
            suspensionA = true,
        )
        val restored = SetupPlanCodec.decode(SetupPlanCodec.encode(plan))
        assertEquals(2, restored.pcInstances().size)
        assertEquals("pc-a", restored.seatInstanceId)
        assertEquals("prof-a", restored.instances[0].deviceProfileId)
        assertTrue(restored.checkpoint1Saved)
        assertTrue(restored.suspensionA)
        assertTrue(SetupPlanValidator.twoDistinctPcSlots(restored))
    }
}
