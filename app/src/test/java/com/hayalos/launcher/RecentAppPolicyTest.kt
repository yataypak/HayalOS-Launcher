package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class RecentAppPolicyTest {
    @Test fun notificationIsNotRunningAndStoppedOverridesStaleEvidence() {
        val notification = classifyAppRuntimeEvidence(false,false,true,false)
        assertEquals(AppRuntimeEvidence.NOTIFICATION_OR_MEDIA,notification)
        assertEquals(AppRuntimeEvidence.STOPPED,classifyAppRuntimeEvidence(false,true,true,true))
        assertEquals(AppRuntimeEvidence.DISABLED,classifyAppRuntimeEvidence(false,true,true,false,false))
        assertEquals(AppRuntimeEvidence.UNKNOWN,classifyAppRuntimeEvidence(false,true,true,null))
        assertEquals(AppRuntimeEvidence.PROTECTED,classifyAppRuntimeEvidence(true,true,true,false))
    }

    @Test fun batchNeverIncludesNotificationsUnknownDisabledOrProtectedPackages() {
        val evidence=mapOf(
            "com.demo.process" to AppRuntimeEvidence.PROCESS_ACTIVE,
            "com.demo.other" to AppRuntimeEvidence.PROCESS_ACTIVE,
            "com.demo.notification" to AppRuntimeEvidence.NOTIFICATION_OR_MEDIA,
            "com.demo.unknown" to AppRuntimeEvidence.UNKNOWN,
            "com.demo.stopped" to AppRuntimeEvidence.STOPPED,
            "com.demo.disabled" to AppRuntimeEvidence.DISABLED,
            "com.demo.protected" to AppRuntimeEvidence.PROTECTED)
        assertEquals(listOf("com.demo.process","com.demo.other"),RecentAppPolicy.batchTargets(evidence.keys.toList(),evidence))
        assertEquals(listOf("com.demo.other"),RecentAppPolicy.batchTargets(evidence.keys.toList(),evidence,setOf("com.demo.other","com.demo.notification")))
        assertTrue(RecentAppPolicy.batchTargets(listOf("com.demo.process"),evidence+("com.demo.process" to AppRuntimeEvidence.STOPPED)).isEmpty())
        assertFalse(RecentAppPolicy.canStopSingle(AppRuntimeEvidence.PROTECTED))
        assertFalse(RecentAppPolicy.canStopSingle(AppRuntimeEvidence.UNKNOWN))
    }

    @Test fun processSnapshotRequiresMatchingNumericUidAndValidPackageNames() {
        val raw="PID UID NAME\n101 10020 com.demo.app\n102 10021 com.demo.app\n103 10020 com.demo.app\n104 10020 com.demo.nonexistent\n105 bad com.demo.app\n"
        assertEquals(mapOf("com.demo.app" to setOf(101,103)),RecentAppPolicy.verifiedProcessSnapshot(raw){ if(it=="com.demo.app")10020 else null })
        assertNull(RecentAppPolicy.verifiedProcessSnapshot("PID NAME\n101 com.demo.app\n"){10020})
    }

    @Test fun profileAndTurkishSearchRespectAccessAndNames() {
        assertTrue(RecentAppPolicy.canManage(true,false))
        assertFalse(RecentAppPolicy.canManage(false,false))
        assertFalse(RecentAppPolicy.canManage(true,true))
        assertTrue(RecentAppPolicy.matches("İzleme","com.demo.app","izLEME"))
        assertTrue(RecentAppPolicy.matches("Radyo","com.demo.app","demo.app"))
        assertFalse(RecentAppPolicy.matches("Radyo","com.demo.app","film"))
    }
}
