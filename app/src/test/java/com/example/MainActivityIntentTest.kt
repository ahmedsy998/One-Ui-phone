package com.example

import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-420dpi")
class MainActivityIntentTest {

    @Test
    fun `main activity handles tel view intent on startup without crashing`() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("tel:+966501234567")).apply {
            setClass(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
        }
        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()
        assertEquals("الهاتف", controller.get().getString(R.string.app_name))
        controller.pause().stop().destroy()
    }
}
