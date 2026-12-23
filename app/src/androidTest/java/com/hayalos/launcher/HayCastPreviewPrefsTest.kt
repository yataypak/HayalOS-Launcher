package com.hayalos.launcher

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test

class HayCastPreviewPrefsTest {
    @Test fun previewSettingsPersistAndClamp() {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val p=ctx.getSharedPreferences("haycast_preview",android.content.Context.MODE_PRIVATE)
        val original=HayCastPreviewPrefs.read(ctx)
        try {
            HayCastPreviewPrefs.setEnabled(ctx,false)
            HayCastPreviewPrefs.setQuality(ctx,100)
            HayCastPreviewPrefs.setInterval(ctx,0)
            assertEquals(HayCastPreviewSettings(false,85,1),HayCastPreviewPrefs.read(ctx))
            HayCastPreviewPrefs.setEnabled(ctx,true)
            HayCastPreviewPrefs.setQuality(ctx,20)
            HayCastPreviewPrefs.setInterval(ctx,20)
            assertEquals(HayCastPreviewSettings(true,35,8),HayCastPreviewPrefs.read(ctx))
        } finally {
            HayCastPreviewPrefs.setEnabled(ctx,original.enabled)
            HayCastPreviewPrefs.setQuality(ctx,original.quality)
            HayCastPreviewPrefs.setInterval(ctx,original.intervalSeconds)
        }
    }
}
