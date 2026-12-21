package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemAccessAndRemoteTest {

    @Test
    fun shizukuCommandPolicyAcceptsOnlyPackageNames() {
        assertTrue(ShizukuCommandPolicy.acceptsPackageName("com.example.player"))
        assertTrue(ShizukuCommandPolicy.acceptsPackageName("org.example.app_2"))
        assertFalse(ShizukuCommandPolicy.acceptsPackageName(""))
        assertFalse(ShizukuCommandPolicy.acceptsPackageName("com.example;reboot"))
        assertFalse(ShizukuCommandPolicy.acceptsPackageName("com.example app"))
        assertFalse(ShizukuCommandPolicy.acceptsPackageName("example"))
        assertFalse(ShizukuCommandPolicy.acceptsPackageName("com..example"))
    }

    @Test
    fun systemAccessStateLabelsMatchTurkishUiContract() {
        assertEquals("Verildi", SystemAccessState.GRANTED.label)
        assertEquals("Verilmedi", SystemAccessState.DENIED.label)
        assertEquals("Kısmen verildi", SystemAccessState.PARTIAL.label)
        assertEquals("Kullanıcı onayı bekleniyor", SystemAccessState.AWAITING_USER_APPROVAL.label)
        assertEquals("Sistem tarafından kısıtlandı", SystemAccessState.RESTRICTED_BY_SYSTEM.label)
        assertEquals("Cihaz desteklemiyor", SystemAccessState.UNSUPPORTED.label)
        assertEquals("Servis bağlantısı bekleniyor", SystemAccessState.AWAITING_SERVICE_CONNECTION.label)
        assertEquals("Yapılandırma gerekiyor", SystemAccessState.CONFIGURATION_REQUIRED.label)
        assertEquals("Bu özellik için gerekli değil", SystemAccessState.NOT_REQUIRED.label)
    }

    @Test
    fun permissionPolicyResolvesRuntimeMediaAndServiceStatesHonestly() {
        assertEquals(SystemAccessState.UNSUPPORTED, SystemPermissionPolicy.resolveRuntimeState(supported = false, granted = true))
        assertEquals(SystemAccessState.RESTRICTED_BY_SYSTEM, SystemPermissionPolicy.resolveRuntimeState(supported = true, granted = false, restricted = true))
        assertEquals(SystemAccessState.DENIED, SystemPermissionPolicy.resolveRuntimeState(supported = true, granted = false))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveRuntimeState(supported = true, granted = true))

        assertEquals(SystemAccessState.PARTIAL, SystemPermissionPolicy.resolveMediaState(sdkInt = 34, grantedCount = 1, totalCount = 4, visualUserSelectedGranted = true))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveMediaState(sdkInt = 34, grantedCount = 4, totalCount = 4, visualUserSelectedGranted = true))
        assertEquals(SystemAccessState.DENIED, SystemPermissionPolicy.resolveMediaState(sdkInt = 33, grantedCount = 0, totalCount = 3))

        assertEquals(SystemAccessState.NOT_REQUIRED, SystemPermissionPolicy.resolveSpecialServiceState(applicable = false, enabledInSettings = false, connected = false))
        assertEquals(SystemAccessState.AWAITING_SERVICE_CONNECTION, SystemPermissionPolicy.resolveSpecialServiceState(applicable = true, enabledInSettings = true, connected = false))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveSpecialServiceState(applicable = true, enabledInSettings = true, connected = true))
        assertEquals(SystemAccessState.RESTRICTED_BY_SYSTEM, SystemPermissionPolicy.resolveSpecialServiceState(applicable = true, enabledInSettings = false, connected = false, restrictedBySystem = true))

        assertEquals(SystemAccessState.UNSUPPORTED, SystemPermissionPolicy.resolveBluetoothState(supported = false, sdkInt = 34, connectGranted = false, advertiseGranted = false))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveBluetoothState(supported = true, sdkInt = 30, connectGranted = false, advertiseGranted = false))
        assertEquals(SystemAccessState.PARTIAL, SystemPermissionPolicy.resolveBluetoothState(supported = true, sdkInt = 34, connectGranted = true, advertiseGranted = false))

        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveExactAlarmState(sdkInt = 30, allowed = false))
        assertEquals(SystemAccessState.DENIED, SystemPermissionPolicy.resolveExactAlarmState(sdkInt = 33, allowed = false))

        assertEquals(SystemAccessState.DENIED, SystemPermissionPolicy.resolveNotificationState(sdkInt = 33, postGranted = false, appNotificationsEnabled = true))
        assertEquals(SystemAccessState.DENIED, SystemPermissionPolicy.resolveNotificationState(sdkInt = 30, postGranted = true, appNotificationsEnabled = false))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveNotificationState(sdkInt = 34, postGranted = true, appNotificationsEnabled = true))

        assertEquals(SystemAccessState.NOT_REQUIRED, SystemPermissionPolicy.resolveOptionalDeclaredState(declaredInManifest = false, granted = false))
        assertEquals(SystemAccessState.RESTRICTED_BY_SYSTEM, SystemPermissionPolicy.resolveOptionalDeclaredState(declaredInManifest = true, granted = false, isSystemOnly = true))
        assertEquals(SystemAccessState.CONFIGURATION_REQUIRED, SystemPermissionPolicy.resolveExternalConfigState(configured = false))
        assertTrue(SystemPermissionPolicy.android17LocalNetworkPlanNote(34).contains("ACCESS_LOCAL_NETWORK"))
        assertTrue(SystemPermissionPolicy.android17LocalNetworkPlanNote(37).contains("aktif"))
    }

    @Test
    fun deviceCompatibilityMatrixCoversRequiredDeviceFamilies() {
        val matrix = SystemPermissionPolicy.deviceCompatibilityMatrix()
        val names = matrix.map { it.deviceType }
        assertTrue(names.any { it.contains("Android TV") })
        assertTrue(names.any { it.contains("Google TV") })
        assertTrue(names.any { it.contains("Mi Box") })
        assertTrue(names.any { it.contains("Mi Stick") })
        assertTrue(names.any { it.contains("Fire TV") })
        assertTrue(names.any { it.contains("TV Box") })
        assertTrue(names.any { it.contains("Telefon") })
        assertTrue(names.any { it.contains("Tablet") })
        assertTrue(matrix.all { it.androidRange.isNotBlank() && it.homeRole.isNotBlank() && it.notes.isNotBlank() })
    }

    @Test
    fun elevatedToolPolicyAndRuntimeEvidenceAreHonest() {
        assertEquals(SystemAccessState.NOT_REQUIRED, SystemPermissionPolicy.resolveElevatedToolState(toolAvailable = false, permissionGranted = false))
        assertEquals(SystemAccessState.CONFIGURATION_REQUIRED, SystemPermissionPolicy.resolveElevatedToolState(toolAvailable = true, permissionGranted = false, requiresManualSetup = true))
        assertEquals(SystemAccessState.AWAITING_USER_APPROVAL, SystemPermissionPolicy.resolveElevatedToolState(toolAvailable = true, permissionGranted = false, requiresManualSetup = false))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveElevatedToolState(toolAvailable = true, permissionGranted = true))

        assertEquals(SystemAccessState.NOT_REQUIRED, SystemPermissionPolicy.resolveShizukuState(managerInstalled = false, binderAvailable = false, permissionGranted = false))
        assertEquals(SystemAccessState.AWAITING_SERVICE_CONNECTION, SystemPermissionPolicy.resolveShizukuState(managerInstalled = true, binderAvailable = false, permissionGranted = false))
        assertEquals(SystemAccessState.AWAITING_USER_APPROVAL, SystemPermissionPolicy.resolveShizukuState(managerInstalled = true, binderAvailable = true, permissionGranted = false))
        assertEquals(SystemAccessState.GRANTED, SystemPermissionPolicy.resolveShizukuState(managerInstalled = true, binderAvailable = true, permissionGranted = true))

        assertEquals(
            AppRuntimeEvidence.PROTECTED,
            classifyAppRuntimeEvidence(isProtected = true, inRunningProcesses = true, hasActiveNotificationOrMedia = true, isFlagStopped = false)
        )
        assertEquals(
            AppRuntimeEvidence.PROCESS_ACTIVE,
            classifyAppRuntimeEvidence(isProtected = false, inRunningProcesses = true, hasActiveNotificationOrMedia = false, isFlagStopped = false)
        )
        assertEquals(
            AppRuntimeEvidence.NOTIFICATION_OR_MEDIA,
            classifyAppRuntimeEvidence(isProtected = false, inRunningProcesses = false, hasActiveNotificationOrMedia = true, isFlagStopped = false)
        )
        assertEquals(
            AppRuntimeEvidence.NOT_STOPPED_UNCONFIRMED,
            classifyAppRuntimeEvidence(isProtected = false, inRunningProcesses = false, hasActiveNotificationOrMedia = false, isFlagStopped = false)
        )
        assertEquals(
            AppRuntimeEvidence.STOPPED,
            classifyAppRuntimeEvidence(isProtected = false, inRunningProcesses = false, hasActiveNotificationOrMedia = false, isFlagStopped = true)
        )
    }

    @Test
    fun remoteTimingPolicyDefaultsAndClamping() {
        assertEquals(550L, RemoteTimingPolicy.DEFAULT_LONG_PRESS_MS)
        assertEquals(380L, RemoteTimingPolicy.DEFAULT_DOUBLE_PRESS_MS)
        assertEquals(650L, RemoteTimingPolicy.DEFAULT_MENU_DOUBLE_PRESS_MS)
        assertEquals(1200L, RemoteTimingPolicy.DEFAULT_BACK_ESCAPE_MS)

        assertEquals(350L, RemoteTimingPolicy.clampLongPress(100L))
        assertEquals(1800L, RemoteTimingPolicy.clampLongPress(5000L))
        assertEquals(200L, RemoteTimingPolicy.clampDoublePress(50L))
        assertEquals(900L, RemoteTimingPolicy.clampDoublePress(2000L))
        assertEquals(300L, RemoteTimingPolicy.clampMenuDoublePress(100L))
        assertEquals(1200L, RemoteTimingPolicy.clampMenuDoublePress(3000L))
        assertEquals(600L, RemoteTimingPolicy.clampBackEscape(100L))
        assertEquals(3000L, RemoteTimingPolicy.clampBackEscape(9000L))
    }

    @Test
    fun remoteTimingPolicyNextOptionCyclesSafely() {
        val options = RemoteTimingPolicy.LONG_PRESS_OPTIONS
        assertEquals(options.first(), RemoteTimingPolicy.nextOption(9999L, options))
        assertEquals(750L, RemoteTimingPolicy.nextOption(550L, options))
        assertEquals(options.first(), RemoteTimingPolicy.nextOption(options.last(), options))
    }

    @Test
    fun notificationStateStoreTracksReadUnreadMuteAndPruning() {
        val store = NotificationStateStore()
        val keys = listOf("a", "b", "b", "c", "")

        assertEquals(3, store.unreadCount(keys))
        assertFalse(store.isRead("a"))

        assertTrue(store.markRead("a"))
        assertTrue(store.isRead("a"))
        assertEquals(2, store.unreadCount(keys))

        store.markAllRead(listOf("a", "b", "c"))
        assertEquals(0, store.unreadCount(keys))

        store.removeKey("b")
        assertFalse(store.isRead("b"))
        assertEquals(1, store.unreadCount(keys))

        store.prune(setOf("a"))
        assertEquals(setOf("a"), store.readSnapshot())

        store.clearReadKeys()
        assertTrue(store.readSnapshot().isEmpty())

        assertFalse(store.isMuted("com.example.app"))
        assertTrue(store.toggleMute("com.example.app"))
        assertTrue(store.isMuted("com.example.app"))
        assertEquals(setOf("com.example.app"), store.mutedSnapshot())
        assertFalse(store.toggleMute("com.example.app"))
        assertFalse(store.isMuted("com.example.app"))
        assertFalse(store.toggleMute("   "))
    }
}
