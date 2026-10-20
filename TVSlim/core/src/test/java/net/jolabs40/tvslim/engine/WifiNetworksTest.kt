package net.jolabs40.tvslim.engine

import net.jolabs40.tvslim.engine.WifiDumps.SETUPWRAITH
import net.jolabs40.tvslim.engine.WifiDumps.android16Network
import net.jolabs40.tvslim.engine.WifiDumps.section
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Reading who created each saved Wi-Fi network. Anything uncertain must come out null, never as "no network". */
class WifiNetworksTest {

    @Test
    fun `the creator of each network is read, whatever the prefix of its first line`() {
        val dump = section(
            android16Network(0, SETUPWRAITH, prefix = "* "),
            android16Network(1, "android.uid.system:1000", prefix = "- DSBLE "),
        )

        assertEquals(listOf(SETUPWRAITH, "android.uid.system:1000"), WifiNetworks.creators(dump))
    }

    @Test
    fun `networks of a Shield on Android 11 belong to the system`() {
        assertEquals(
            listOf("android.uid.system:1000", "android.uid.system:1000"),
            WifiNetworks.creators(WifiDumps.shieldSystemOnly),
        )
    }

    @Test
    fun `an empty section means no saved network`() {
        assertEquals(emptyList<String>(), WifiNetworks.creators(WifiDumps.ethernetOnly))
    }

    @Test
    fun `only the creator counts, not the app that last changed the network`() {
        val dump = section(android16Network(0, "android.uid.system:1000", lastModifier = SETUPWRAITH))

        assertEquals(listOf("android.uid.system:1000"), WifiNetworks.creators(dump))
    }

    @Test
    fun `networks listed again after the section are not counted twice`() {
        // The full dump repeats every network in the ConfigurationMap section, creator included.
        val dump = listOf(
            "Dump of WifiConfigManager",
            section(android16Network(0, "android.uid.system:1000")),
            "WifiConfigManager - ConfigurationMap Begin ----",
            "mPerId={0=" + android16Network(0, SETUPWRAITH),
            "WifiConfigManager - ConfigurationMap End ----",
        ).joinToString("\n")

        assertEquals(listOf("android.uid.system:1000"), WifiNetworks.creators(dump))
    }

    @Test
    fun `a dump without the section is unreadable`() {
        assertNull(WifiNetworks.creators(WifiDumps.NO_WIFI_SERVICE))
        assertNull(WifiNetworks.creators(""))
        assertNull(WifiNetworks.creators("/system/bin/sh: sed: not found"))
    }

    @Test
    fun `a section cut short is unreadable`() {
        val dump = section(android16Network(0, "android.uid.system:1000")).substringBeforeLast("WifiConfigManager")

        assertNull(WifiNetworks.creators(dump))
    }

    @Test
    fun `a network with no creator shown is unreadable`() {
        val dump = section(
            android16Network(0, "android.uid.system:1000"),
            android16Network(1, SETUPWRAITH).replace("cname=$SETUPWRAITH ", ""),
        )

        assertNull(WifiNetworks.creators(dump))
    }

    @Test
    fun `the command reads only the saved networks section`() {
        assertEquals(
            "dumpsys wifi | sed -n '/WifiConfigManager - Configured networks Begin/,/WifiConfigManager - Configured networks End/p'",
            WifiNetworks.COMMAND,
        )
    }
}
