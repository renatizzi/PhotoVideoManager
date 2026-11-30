package com.renatizzi.photovideomanager.data.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafPathLabelsTest {
    @Test
    fun humanizeDocumentId_primaryPictures() {
        // Nota ter: niente «Memoria principale» nel path UI.
        assertEquals(
            "Pictures",
            SafPathLabels.humanizeDocumentId("primary:Pictures"),
        )
    }

    @Test
    fun humanizeDocumentId_decodesUrlPath() {
        assertEquals(
            "Movies/Revive",
            SafPathLabels.humanizeDocumentId("primary%3AMovies%2FRevive"),
        )
    }

    @Test
    fun humanizeDocumentId_secondaryOmitsSchedaSd() {
        assertEquals(
            "Pictures",
            SafPathLabels.humanizeDocumentId("ABCD-EF01:Pictures"),
        )
    }

    @Test
    fun stripVolumeWords_removesLegacyLabels() {
        assertEquals(
            "Pictures",
            SafPathLabels.stripVolumeWords("Scheda SD / memoria secondaria/Pictures"),
        )
        assertEquals(
            "Pictures/Camera",
            SafPathLabels.stripVolumeWords("Memoria principale/Pictures/Camera"),
        )
        assertEquals("", SafPathLabels.stripVolumeWords("Memoria principale"))
    }

    @Test
    fun volumeLabel_primary() {
        assertEquals("Memoria principale", SafPathLabels.volumeLabel("primary"))
    }

    @Test
    fun humanize_doesNotLookLikeEncodedToken() {
        val label = SafPathLabels.humanizeDocumentId("primary:DCIM/Camera")
        assertFalse(label.contains("encoded=", ignoreCase = true))
        assertFalse(label.startsWith("acc="))
    }

    @Test
    fun folderTitle_rootVolumeUsesExplicitName() {
        val path = SafPathLabels.humanizeDocumentId("primary:")
        val relative = path.substringAfter('/', missingDelimiterValue = "")
        val title = if (relative.isBlank()) SafPathLabels.ROOT_FOLDER_TITLE
        else relative.substringAfterLast('/')
        assertEquals(SafPathLabels.ROOT_FOLDER_TITLE, title)
    }

    @Test
    fun providerOfAuthority_drive() {
        assertEquals(
            SafPathLabels.SafProvider.GOOGLE_DRIVE,
            SafPathLabels.providerOfAuthority("com.google.android.apps.docs.storage"),
        )
    }

    @Test
    fun providerOfAuthority_localExternalStorage() {
        assertEquals(
            SafPathLabels.SafProvider.LOCAL_STORAGE,
            SafPathLabels.providerOfAuthority("com.android.externalstorage.documents"),
        )
    }

    @Test
    fun providerOfAuthority_smbIsNetworkNas_notCloud() {
        assertEquals(
            SafPathLabels.SafProvider.NETWORK_NAS,
            SafPathLabels.providerOfAuthority("com.google.android.sambadocumentsprovider"),
        )
        assertEquals(
            SafPathLabels.SafProvider.NETWORK_NAS,
            SafPathLabels.providerOfAuthority("com.synology.dsfile.documents"),
        )
        assertEquals(
            SafPathLabels.SafProvider.OTHER,
            SafPathLabels.providerOfAuthority("com.example.unknown.cloud"),
        )
        assertEquals("Disco di rete / NAS", SafPathLabels.DEVICE_NETWORK_NAS)
        assertEquals("PC Windows", SafPathLabels.DEVICE_PC_NOTEBOOK)
    }

    @Test
    fun networkDeviceLabel_mediaManagerCatalogShareIsPcWithoutHostSuffix() {
        assertEquals(
            SafPathLabels.DEVICE_PC_NOTEBOOK,
            SafPathLabels.networkDeviceLabelFromHints(
                displayHint = "MediaManagerCatalog",
                path = "",
                uriString = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/smb%3A%2F%2Fpc%2FMediaManagerCatalog",
            ),
        )
    }

    @Test
    fun networkDeviceLabel_myMediaShareIsPcWindows() {
        assertEquals(
            SafPathLabels.DEVICE_PC_NOTEBOOK,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "MyMedia",
                path = "MyMedia",
                uriString = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/smb%3A%2F%2F192.168.68.65%2FMyMedia",
            ),
        )
    }

    @Test
    fun networkDeviceLabel_mediaManagerFolderOnShareIsNas() {
        assertEquals(
            SafPathLabels.DEVICE_NETWORK_NAS,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "MediaManager(sda1)",
                path = "MediaManager(sda1)",
                uriString = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/smb%3A%2F%2Ftest3_SDA1%2FMediaManager(sda1)",
            ),
        )
    }

    @Test
    fun lock107_nasVolume_notPromotedToPc_evenIfMediaManagerShareRemembered() {
        // `\bMediaManager\b` matcherebbe dentro MediaManager(sda1) senza guardia NAS.
        SafPathLabels.rememberPcCatalogShare("MediaManager")
        assertEquals(
            SafPathLabels.DEVICE_NETWORK_NAS,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "MediaManager(sda1)",
                path = "MediaManager(sda1)",
                uriString = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/smb%3A%2F%2Ftest3_SDA1%2FMediaManager(sda1)",
            ),
        )
    }

    @Test
    fun lock107_forgetPcDiskConnection_clearsNasPoison() {
        SafPathLabels.clearPcDiskConnectionsForTests()
        val nasUri =
            "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/" +
                "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee%3AMediaManager(sda1)"
        SafPathLabels.rememberPcDiskConnection(nasUri, "C:\\")
        assertTrue(SafPathLabels.isRememberedPcDiskConnection(nasUri))
        assertTrue(SafPathLabels.forgetPcDiskConnection(nasUri))
        assertTrue(!SafPathLabels.isRememberedPcDiskConnection(nasUri))
        SafPathLabels.clearPcDiskConnectionsForTests()
    }

    @Test
    fun lock107_extractHost_test3Sda1_fromSmbUri() {
        val uri =
            "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/" +
                "smb%3A%2F%2Ftest3_SDA1%2FMediaManager(sda1)"
        assertEquals(
            "test3_SDA1",
            SafPathLabels.extractNetworkHostHint(uri, displayHint = "MediaManager(sda1)"),
        )
        assertTrue(SafPathLabels.looksLikeNasVolumeName("MediaManager(sda1)"))
        assertTrue(!SafPathLabels.looksLikeNasVolumeName("test3_SDA1"))
    }

    @Test
    fun networkDeviceLabel_synologyIsNas() {
        assertEquals(
            SafPathLabels.DEVICE_NETWORK_NAS,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "photos",
                path = "",
                uriString = "content://com.synology.dsfile.documents/tree/share",
            ),
        )
    }

    @Test
    fun networkDeviceLabel_genericShareDefaultsToNas() {
        assertEquals(
            SafPathLabels.DEVICE_NETWORK_NAS,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "Foto",
                path = "",
                uriString = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/smb",
            ),
        )
    }

    @Test
    fun networkDeviceLabel_rememberedCatalogShareIsPcWindows() {
        SafPathLabels.rememberPcCatalogShare("FotoCasa")
        assertEquals(
            SafPathLabels.DEVICE_PC_NOTEBOOK,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "FotoCasa",
                path = "FotoCasa",
                uriString = "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/smb%3A%2F%2F192.168.1.10%2FFotoCasa",
            ),
        )
    }

    @Test
    fun networkDeviceLabel_opaqueCifsTreeUuid_withKnownShareNameIsPcWindows() {
        // Screenshot Renato: Shared URI = tree/UUID opaco (niente smb:// nel content URI).
        SafPathLabels.rememberPcCatalogShare("MyCatalog")
        val opaque =
            "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/" +
                "c8353c54-96f1-4896-a525-296d49ad9b15%3A"
        assertEquals(
            SafPathLabels.DEVICE_PC_NOTEBOOK,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "MyCatalog",
                path = "",
                uriString = opaque,
            ),
        )
        assertEquals(
            SafPathLabels.DEVICE_NETWORK_NAS,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "SSD_SHARED",
                path = "",
                uriString = opaque.replace("c8353c54", "aaaaaaaa"),
            ),
        )
    }

    @Test
    fun networkDeviceLabel_myCatalogWithPortIsPcAfterRememberFromTreeUri() {
        // CIFS Documents Provider: smb://192.168.68.72:445/MyCatalog/ (screenshot Renato).
        val tree =
            "content://com.wa2c.android.cifsdocumentsprovider.documents/tree/" +
                "smb%3A%2F%2F192.168.68.72%3A445%2FMyCatalog"
        assertEquals("MyCatalog", SafPathLabels.extractSmbShareSegment(tree))
        SafPathLabels.rememberPcCatalogShareFromTreeUri(tree)
        assertEquals(
            SafPathLabels.DEVICE_PC_NOTEBOOK,
            SafPathLabels.networkDeviceKindFromHints(
                displayHint = "MyCatalog",
                path = "MyCatalog",
                uriString = tree,
            ),
        )
    }

    @Test
    fun extractNetworkHostHint_fromSmbUri() {
        assertEquals(
            "192.168.1.20",
            SafPathLabels.extractNetworkHostHint(
                "content://x/tree/smb%3A%2F%2F192.168.1.20%2FFoto",
            ),
        )
    }

    @Test
    fun extractNetworkHostHint_stripsSmbPort() {
        assertEquals(
            "192.168.68.72",
            SafPathLabels.extractNetworkHostHint(
                "content://x/tree/smb%3A%2F%2F192.168.68.72%3A445%2FMyCatalog",
            ),
        )
    }

    @Test
    fun humanizeDocumentId_opaqueWithoutColon_notMemoriaPrincipale() {
        val label = SafPathLabels.humanizeDocumentId("opaqueDriveDocId123")
        assertFalse(label.contains("Memoria principale"))
        assertNotEquals(SafPathLabels.ROOT_FOLDER_TITLE, label)
    }

    @Test
    fun stripDevicePrefix_removesGoogleDriveDuplicate() {
        assertEquals(
            "test2_mediamanager",
            SafPathLabels.stripDevicePrefix("Google Drive/test2_mediamanager"),
        )
        assertEquals(
            "share/famiglia",
            SafPathLabels.stripDevicePrefix("Rete / NAS/share/famiglia"),
        )
        assertEquals(
            "Cartella Drive",
            SafPathLabels.stripDevicePrefix("Cartella Drive"),
        )
    }

    @Test
    fun pathUnderName_stripsDeviceAndLeafName() {
        assertEquals(
            "",
            SafPathLabels.pathUnderName("Google Drive/FilmoraGo", "FilmoraGo", "Google Drive"),
        )
        assertEquals(
            "Pictures",
            SafPathLabels.pathUnderName(
                "Memoria principale/Pictures/MediaManager_test",
                "MediaManager_test",
                "Tab S9 di RENATO",
            ),
        )
        assertEquals(
            "",
            SafPathLabels.pathUnderName("Rete / NAS/MediaManager", "MediaManager", "Rete / NAS"),
        )
        // displayName = foglia cartella → path sotto il nome resta vuoto dopo strip volume.
        assertEquals(
            "",
            SafPathLabels.pathUnderName(
                "Scheda SD / memoria secondaria/Pictures",
                "Pictures",
                "Tab S9 di RENATO",
            ),
        )
        assertEquals(
            "Pictures",
            SafPathLabels.pathUnderName(
                "Scheda SD / memoria secondaria/Pictures/Camera",
                "Camera",
                "Tab S9 di RENATO",
            ),
        )
    }
}
