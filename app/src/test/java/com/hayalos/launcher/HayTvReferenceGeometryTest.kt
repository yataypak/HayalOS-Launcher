package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvReferenceGeometryTest {
    @Test fun signatureTvIsThreeColumnsNotAnAtlasOverlay() {
        val p=HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.SIGNATURE,HayTvAdaptiveKind.TV,960f)
        assertEquals(HayTvReferencePanelMode.SIGNATURE_COLUMNS,p.mode)
        assertEquals(.52f,p.videoFraction,.001f)
        assertEquals(.29f,p.listFraction,.001f)
        assertEquals(.19f,p.infoFraction,.001f)
        assertEquals(1f,p.videoFraction+p.listFraction+p.infoFraction,.001f)
    }
    @Test fun contentSpecificLayoutsAreNotARecolor() {
        val tv=HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.CONTENT,HayTvAdaptiveKind.TV,960f)
        assertEquals(HayTvReferencePanelMode.CONTENT_TV,tv.mode)
        assertEquals(.10f,tv.categoryFraction,.001f)
        assertEquals(.23f,tv.listFraction,.001f)
        assertEquals(HayTvReferencePanelMode.CONTENT_FILM,HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.CONTENT,HayTvAdaptiveKind.FILM,960f).mode)
        assertEquals(HayTvReferencePanelMode.CONTENT_SERIES,HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.CONTENT,HayTvAdaptiveKind.SERIES,960f).mode)
        assertEquals(HayTvReferencePanelMode.CONTENT_RADIO,HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.CONTENT,HayTvAdaptiveKind.RADIO,960f).mode)
        assertEquals(HayTvReferencePanelMode.ATLAS,HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.ATLAS,HayTvAdaptiveKind.TV,960f).mode)
        assertEquals(HayTvReferencePanelMode.PRISM,HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.PRISM,HayTvAdaptiveKind.TV,960f).mode)
    }
    @Test fun narrowLandscapeSignatureUsesSafeSingleList() {
        assertEquals(HayTvReferencePanelMode.STANDARD,HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.SIGNATURE,HayTvAdaptiveKind.TV,680f).mode)
    }
}
