package com.example.ui.blur

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.TabEntity
import com.example.ui.isComposeOnlyTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ZenBackdropBlurTest {

    @Test
    fun `transparent bitmap is rejected so blank captures never overwrite blur`() {
        val blank = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        blank.eraseColor(Color.TRANSPARENT)

        assertFalse(ZenBackdropBlur.hasVisibleContent(blank))
        assertNull(ZenBackdropBlur.toValidSnapshotOrNull(blank))
        blank.recycle()
    }

    @Test
    fun `opaque homescreen bitmap is accepted and blurred cleanly`() {
        val homeBmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        homeBmp.eraseColor(Color.BLACK)
        homeBmp.setPixel(64, 64, Color.rgb(255, 120, 80))

        assertTrue(ZenBackdropBlur.hasVisibleContent(homeBmp))
        val snap = ZenBackdropBlur.toValidSnapshotOrNull(homeBmp)
        assertNotNull(snap)
        val blurred = ZenBackdropBlur.blur(snap!!, 24f)
        assertEquals(snap.bitmap.width, blurred.width)
        assertEquals(snap.bitmap.height, blurred.height)
        assertTrue(ZenBackdropBlur.hasVisibleContent(blurred))

        snap.bitmap.recycle()
        blurred.recycle()
        homeBmp.recycle()
    }

    @Test
    fun `compose only viewport helper identifies homescreen and internal screens`() {
        assertTrue(isComposeOnlyTab(null))
        assertTrue(isComposeOnlyTab(TabEntity(id = "t1", workspaceId = "w1", title = "New Tab", url = "zen://home")))
        assertTrue(isComposeOnlyTab(TabEntity(id = "t2", workspaceId = "w1", title = "Blank", url = "")))
        assertTrue(isComposeOnlyTab(TabEntity(id = "t3", workspaceId = "w1", title = "Unloaded", url = "https://example.com", isUnloaded = true)))
        assertTrue(isComposeOnlyTab(TabEntity(id = "t4", workspaceId = "w1", title = "Search", url = "zen://search?q=test")))
        assertTrue(isComposeOnlyTab(TabEntity(id = "t5", workspaceId = "w1", title = "Offline", url = "zen://offline?id=1")))
        assertFalse(isComposeOnlyTab(TabEntity(id = "t6", workspaceId = "w1", title = "Example", url = "https://example.com", isUnloaded = false)))
    }
}
