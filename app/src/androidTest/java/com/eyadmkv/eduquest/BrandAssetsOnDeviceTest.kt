package com.eyadmkv.eduquest

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.ui.test.junit4.createEmptyComposeRule

/**
 * The installed app's own icon, photographed on the device.
 *
 * The icon is drawn from the PackageManager's copy of the installed APK's drawable, so it is the
 * adaptive icon the launcher is actually handed rather than a design render. Two limits worth
 * knowing when reading the pictures: drawn at arbitrary bounds the adaptive icon fills the whole
 * square, which the launcher does not do (it insets the foreground), so these show the artwork's
 * shape rather than its on-launcher size; and the launcher's own rendering is the better evidence,
 * which is why the workflow also photographs the app drawer.
 *
 * The cold start is photographed from the host instead of from in here: the system splash window is
 * drawn before the app's first frame exists, and a screenshot taken from inside the app cannot
 * arrive early enough to catch it.
 */
@RunWith(AndroidJUnit4::class)
class BrandAssetsOnDeviceTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val context get() = ApplicationProvider.getApplicationContext<EduQuestApplication>()

    private val outDir: File by lazy {
        File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "screens")
            .apply { mkdirs() }
    }

    private fun save(name: String, bitmap: Bitmap) {
        FileOutputStream(File(outDir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    /** The icon as the launcher gets it, on the two backgrounds a launcher can put behind it. */
    private fun drawIcon(drawable: Drawable, sizePx: Int, background: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(background)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap
    }

    @Test
    fun theInstalledIconAndTheFirstSecond() {
        val pm = context.packageManager
        val info = pm.getApplicationInfo(context.packageName, 0)
        val icon = pm.getApplicationIcon(info)
        val density = context.resources.displayMetrics.density

        val adaptive = (108 * density).toInt()
        val legacy = (48 * density).toInt()
        save("brand-icon-108-light", drawIcon(icon, adaptive, Color.WHITE))
        save("brand-icon-108-dark", drawIcon(icon, adaptive, Color.parseColor("#121212")))
        save("brand-icon-48-light", drawIcon(icon, legacy, Color.WHITE))
        // The round legacy icon comes from the app's own resource: it is a raster that ships in the
        // APK, and the launcher picks it by name on devices that still ask for one.
        context.getDrawable(R.mipmap.ic_launcher_round)?.let { roundDrawable ->
            save("brand-icon-round-48-light", drawIcon(roundDrawable, legacy, Color.WHITE))
            save("brand-icon-round-108-light", drawIcon(roundDrawable, adaptive, Color.WHITE))
        }
    }
}
