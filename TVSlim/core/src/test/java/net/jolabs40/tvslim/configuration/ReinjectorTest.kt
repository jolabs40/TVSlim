package net.jolabs40.tvslim.configuration

import kotlinx.coroutines.test.runTest
import net.jolabs40.tvslim.catalog.Catalog
import net.jolabs40.tvslim.catalog.PackageEntry
import net.jolabs40.tvslim.device.PackageState
import net.jolabs40.tvslim.device.DeviceInfo
import net.jolabs40.tvslim.device.InstalledLauncher
import net.jolabs40.tvslim.device.RemoteReader
import net.jolabs40.tvslim.journal.JournalRepository
import net.jolabs40.tvslim.engine.DebloatEngine
import net.jolabs40.tvslim.engine.EngineReason
import net.jolabs40.tvslim.engine.FakeGoogleTv
import net.jolabs40.tvslim.engine.SetupWizard
import net.jolabs40.tvslim.engine.WifiDumps
import net.jolabs40.tvslim.engine.WifiNetworks
import net.jolabs40.tvslim.shell.ShellResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Reinjection goes through the engine in an order that never leaves the TV without a home screen. */
class ReinjectorTest {

    private fun entry(packageName: String, order: Int = 100, home: Boolean = false) = PackageEntry(
        packageName = packageName,
        name = packageName,
        description = "",
        category = "test",
        order = order,
        requiresThirdPartyLauncher = home,
    )

    private val demo = entry("com.tcl.demo")
    private val setupwraith = entry(SetupWizard.PACKAGE, order = 3, home = true)
    private val launcherx = entry(FakeGoogleTv.LAUNCHERX, order = 2, home = true)
    private val catalog = Catalog(entries = listOf(demo, setupwraith, launcherx))

    private val states = mapOf(
        demo.packageName to PackageState.DISABLED,
        setupwraith.packageName to PackageState.ACTIVE,
        launcherx.packageName to PackageState.ACTIVE,
    )

    private val startlight = "net.jolabs40.startlight.debug/net.jolabs40.startlight.HomeActivity"

    private val tcl = DeviceInfo(
        currentHome = "com.google.android.apps.tv.launcherx",
        homeComponent = "com.google.android.apps.tv.launcherx/.home.HomeActivity",
        thirdPartyLaunchers = listOf(InstalledLauncher("net.jolabs40.startlight.debug", "Startlight", startlight)),
    )

    private fun journal() = JournalRepository(File.createTempFile("journal", ".json").also { it.delete() })

    private fun plan(home: HomeChange?) = ReinjectionPlan(
        configuration = TvConfiguration(TvConfiguration.APPLICATION, TvConfiguration.FORMAT, savedAt = 0),
        toEnable = listOf(demo),
        // Reversed on purpose: the engine decides the order.
        toDisable = listOf(setupwraith, launcherx),
        ignores = emptyList(),
        home = home,
    )

    private val toStartlight = HomeChange("net.jolabs40.startlight.debug", "Startlight", startlight)

    @Test
    fun `enables first, disables the stock home screen before setupwraith, and sets the home screen last`() = runTest {
        val tv = FakeGoogleTv(disabled = setOf(demo.packageName))
        val steps = mutableListOf<Pair<Int, Int>>()

        val results = Reinjector(DebloatEngine(tv, journal())).reinject(
            plan = plan(toStartlight),
            catalog = catalog,
            states = states,
            info = tcl,
            onProgress = { done, total -> steps += done to total },
        )

        assertEquals(
            listOf(
                "pm enable com.tcl.demo",
                SetupWizard.SETUP_COMMAND,
                WifiNetworks.COMMAND,
                "pm disable-user --user 0 com.google.android.apps.tv.launcherx",
                RemoteReader.HOME_COMMAND,
                "pm disable-user --user 0 com.google.android.tungsten.setupwraith",
                "cmd package set-home-activity $startlight",
            ),
            tv.commands,
        )
        assertTrue("Everything must succeed: $results", results.all { it.succeeded })
        assertEquals(4 to 4, steps.last())
    }

    @Test
    fun `without a third-party launcher, the factory home stays in place despite the backup`() = runTest {
        val tv = FakeGoogleTv(disabled = setOf(demo.packageName))

        val results = Reinjector(DebloatEngine(tv, journal())).reinject(
            plan = plan(HomeChange("net.jolabs40.startlight.debug", "Startlight", component = "")),
            catalog = catalog,
            states = states,
            info = tcl.copy(thirdPartyLaunchers = emptyList()),
        )

        assertEquals(listOf("pm enable com.tcl.demo"), tv.commands)
        assertEquals(2, results.count { !it.succeeded })
    }

    @Test
    fun `a setup wizard that owns the Wi-Fi network keeps the stock home screen, and the home is not set`() = runTest {
        val tv = FakeGoogleTv(disabled = setOf(demo.packageName), wifi = ShellResult(0, WifiDumps.ownedBySetupwraith))

        val results = Reinjector(DebloatEngine(tv, journal())).reinject(
            plan = plan(toStartlight),
            catalog = catalog,
            states = states,
            info = tcl,
        )

        // With launcherx still enabled, set-home-activity would answer Success and change nothing.
        assertEquals(listOf("pm enable com.tcl.demo", SetupWizard.SETUP_COMMAND, WifiNetworks.COMMAND), tv.commands)
        assertEquals(
            listOf(EngineReason.SetupWizardKept, EngineReason.OwnsWifiNetwork),
            results.filterNot { it.succeeded }.map { it.reason },
        )
    }

    @Test
    fun `a setup wizard that does not take over home stays, and the home is still set`() = runTest {
        val tv = FakeGoogleTv(disabled = setOf(demo.packageName), recoveryTakesHome = false)

        val results = Reinjector(DebloatEngine(tv, journal())).reinject(
            plan = plan(toStartlight),
            catalog = catalog,
            states = states,
            info = tcl,
        )

        assertEquals(listOf(EngineReason.SetupWizardNotHome), results.filterNot { it.succeeded }.map { it.reason })
        assertTrue(setupwraith.packageName !in tv.disabled)
        assertEquals("cmd package set-home-activity $startlight", tv.commands.last())
    }
}
