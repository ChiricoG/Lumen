package dev.odinportal.lumen.home

import android.app.Application
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import dev.odinportal.lumen.home.display.SecondScreenActivity
import dev.odinportal.lumen.home.report.ISSUES_URL
import dev.odinportal.lumen.home.update.GitHubReleaseSource
import dev.odinportal.lumen.privileged.LumenPackages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** This Lumen is its own app: it lives next to the original one, and updates and problem reports go to its own repository. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ForkIdentityTest {
    private val context: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `Lumen knows its own package and the original's`() {
        assertTrue(LumenPackages.isLumen(BuildConfig.APPLICATION_ID))
        assertTrue(LumenPackages.isLumen("io.github.chiricog.lumen"))
        assertTrue(LumenPackages.isLumen("dev.odinportal.lumen.home"))
        assertFalse(LumenPackages.isLumen("io.github.chiricog.lumenish"))
        assertFalse(LumenPackages.isLumen("com.retroarch"))
    }

    @Test
    fun `its tasks are never shared with another Lumen`() {
        val activities = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_ACTIVITIES.toLong()))
            .activities.orEmpty().associateBy { it.name }
        listOf(SecondScreenActivity::class.java, RecoveryActivity::class.java).forEach { activity ->
            val affinity = activities.getValue(activity.name).taskAffinity.orEmpty()
            assertTrue(affinity, affinity.startsWith("${context.packageName}."))
        }
    }

    @Test
    fun `updates and problem reports go to the same repository`() {
        assertEquals("ChiricoG/Lumen", GitHubReleaseSource.PUBLIC_REPO)
        assertEquals("https://github.com/ChiricoG/Lumen/issues", ISSUES_URL)
    }
}
