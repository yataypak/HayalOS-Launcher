package com.hayalos.launcher

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeminiReleaseAccessTest {
    @Test fun storesOnlyEncryptedDeviceCredentialAndSupportsRemoval() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = "test_gemini_access"
        val access = GeminiReleaseAccess(context, store)
        val sample = "github_pat_" + java.util.UUID.randomUUID().toString().replace("-", "")
        try {
            access.save("")
            assertEquals("", access.optionalToken())
            access.save(sample)
            assertEquals(sample, access.optionalToken())
            assertEquals(sample, GeminiReleaseAccess(context, store).token())
            val raw = context.getSharedPreferences(store, 0).all
            assertTrue(raw.isNotEmpty())
            assertFalse(raw.toString().contains(sample))
            access.save("")
            assertFalse(access.configured())
            assertEquals("", access.optionalToken())
            assertThrows(IllegalArgumentException::class.java) { access.save(sample + "\ninvalid") }
        } finally {
            context.deleteSharedPreferences(store)
        }
    }
}
