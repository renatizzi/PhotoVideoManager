package com.renatizzi.photovideomanager.domain.device

import org.junit.Assert.assertEquals
import org.junit.Test

/** LOCK F0 #1: policy unica + reason stabili (casi LOCK 103). */
class DeviceKindClassifierTest {

    @Test
    fun picturesFolder_isPcWindows_withWindowsUserFolderReason() {
        val c = DeviceKindClassifier.classify(displayName = "Pictures", treeIdOrPath = "Users/renato/Pictures")
        assertEquals(DeviceKind.PC_WINDOWS, c.kind)
        assertEquals(DeviceClassificationReason.WINDOWS_USER_FOLDER, c.reason)
    }

    @Test
    fun usersPath_isPcWindows() {
        val c = DeviceKindClassifier.classify(
            displayName = "MyMedia",
            treeIdOrPath = """C:\Users\renato\MyMedia""",
        )
        assertEquals(DeviceKind.PC_WINDOWS, c.kind)
        assertEquals(DeviceClassificationReason.WINDOWS_USERS_PATH, c.reason)
    }

    @Test
    fun mediaManagerSda1_isNas_withVolumePattern() {
        val c = DeviceKindClassifier.classify(
            displayName = "MediaManager(sda1)",
            treeIdOrPath = "MediaManager(sda1)",
            authority = "com.wa2c.android.cifsdocumentsprovider.documents",
        )
        assertEquals(DeviceKind.NAS, c.kind)
        assertEquals(DeviceClassificationReason.NAS_VOLUME_PATTERN, c.reason)
    }

    @Test
    fun synologyAuthority_isNas() {
        val c = DeviceKindClassifier.classify(
            displayName = "photos",
            authority = "com.synology.dsfile.documents",
        )
        assertEquals(DeviceKind.NAS, c.kind)
        assertEquals(DeviceClassificationReason.NAS_AUTHORITY_HINT, c.reason)
    }

    @Test
    fun pcHintInAuthority_isPcWindows() {
        val c = DeviceKindClassifier.classify(
            displayName = "share",
            authority = "smb://pc-renato/share",
            treeIdOrPath = "pc-renato/share",
        )
        assertEquals(DeviceKind.PC_WINDOWS, c.kind)
        assertEquals(DeviceClassificationReason.PC_AUTHORITY_HINT, c.reason)
    }

    @Test
    fun catalogSeatKinds_haveStableReasons() {
        assertEquals(
            DeviceClassificationReason.CATALOG_SEAT_PC,
            DeviceKindClassifier.fromCatalogSeatKind(isPc = true).reason,
        )
        assertEquals(
            DeviceKind.NAS,
            DeviceKindClassifier.fromCatalogSeatKind(isPc = false).kind,
        )
        assertEquals(
            DeviceClassificationReason.LEGACY_PC_DISK_BINDING,
            DeviceKindClassifier.fromLegacyPcDiskBinding().reason,
        )
    }

    @Test
    fun unknown_whenNoSignals() {
        val c = DeviceKindClassifier.classify(displayName = "xyz", treeIdOrPath = "abc")
        assertEquals(DeviceKind.UNKNOWN, c.kind)
        assertEquals(DeviceClassificationReason.UNKNOWN, c.reason)
    }
}
