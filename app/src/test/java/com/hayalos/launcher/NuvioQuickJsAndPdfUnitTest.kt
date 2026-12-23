package com.hayalos.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NuvioQuickJsAndPdfUnitTest {

    @Test
    fun pdfComponentIsRegisteredAndQuickJsRemoved() {
        val entries = HayalComponent.entries.toSet()
        assertTrue(HayalComponent.PDF in entries)
        assertEquals("HayalOS-PDF.apk", HayalComponent.PDF.asset)
        assertEquals("com.hayalos.components.pdf.PdfTextService", HayalComponent.PDF.entry)

        val descriptors = HayalComponentCatalog.all().associateBy { it.component }
        assertTrue(descriptors.containsKey(HayalComponent.PDF))
        assertTrue(descriptors[HayalComponent.PDF]!!.description.contains("PDFBox"))
        assertFalse(entries.any { it.name.contains("QUICKJS", ignoreCase = true) })
    }

    @Test
    fun castSenderDefaultsToOfficialDefaultReceiverWhenCustomIdUnset() {
        val effective = HayalCastSender.effectiveReceiverAppId()
        assertTrue(effective.isNotBlank())
        assertFalse(HayalCastSender.receiverModeLabel().isBlank())
        assertTrue(HayalCastProtocol.readiness(receiverAppId = effective, sdkBundled = true).ready)
    }
}
