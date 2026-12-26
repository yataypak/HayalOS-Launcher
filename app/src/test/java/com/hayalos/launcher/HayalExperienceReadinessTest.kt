package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayalExperienceReadinessTest {
    private fun facts() = ExperienceFacts(
        castEnabled = true, localServer = true, relayConnected = false, localNetwork = true,
        pairedCount = 1, remoteScope = true, mediaScope = true, screenScope = false,
        tvSending = false, tvReceiving = false, externalInput = false, usageAccess = false,
        privilegedStop = false, installAllowed = false, guest = false
    )
    private fun card(f: ExperienceFacts, id: String) = ExperienceReadinessPolicy.cards(f).single { it.id == id }
    @Test fun localDoesNotRequireInternetRelay() {
        assertEquals(ExperienceState.READY, card(facts(), "local").state)
        assertEquals(ExperienceState.ACTION, card(facts(), "relay").state)
    }
    @Test fun disabledCastNeverShowsStaleConnectedState() {
        val disabled = facts().copy(castEnabled=false, relayConnected=true, tvSending=true)
        listOf("local","relay","paired","remote","media","tv_to_phone","phone_to_tv")
            .forEach { assertEquals(ExperienceState.DISABLED, card(disabled,it).state) }
    }
    @Test fun permissionsAloneAreNotAnActiveStream() {
        val allowed = facts().copy(screenScope=true)
        assertEquals(ExperienceState.ACTION,card(allowed,"tv_to_phone").state)
        assertEquals(ExperienceState.ACTIVE,card(allowed.copy(tvSending=true),"tv_to_phone").state)
        assertEquals(ExperienceState.ACTIVE,card(allowed.copy(tvReceiving=true),"phone_to_tv").state)
    }
    @Test fun guestManagementRemainsRestricted() {
        val guest = facts().copy(guest=true,privilegedStop=true,usageAccess=true)
        assertEquals(ExperienceState.DISABLED,card(guest,"apps").state)
        assertEquals(ExperienceState.DISABLED,card(guest,"apk").state)
    }
    @Test fun unprivilegedStopIsNotClaimedReady() {
        assertEquals(ExperienceState.ACTION,card(facts().copy(usageAccess=true),"apps").state)
        assertEquals(ExperienceState.READY,card(facts().copy(privilegedStop=true),"apps").state)
    }
}
