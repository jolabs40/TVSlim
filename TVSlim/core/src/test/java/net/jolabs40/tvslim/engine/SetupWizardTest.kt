package net.jolabs40.tvslim.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the TV says about its first setup and its home screen, as read before touching setupwraith. */
class SetupWizardTest {

    @Test
    fun `the first setup is over only when both settings read 1`() {
        assertTrue(SetupWizard.setupComplete("1\n1\n"))
        assertTrue(SetupWizard.setupComplete("1\r\n1\r\n"))
        assertFalse(SetupWizard.setupComplete("0\n1"))
        assertFalse(SetupWizard.setupComplete("1\n0"))
        // A key that does not exist reads "null".
        assertFalse(SetupWizard.setupComplete("1\nnull"))
        assertFalse(SetupWizard.setupComplete("1"))
        assertFalse(SetupWizard.setupComplete(""))
    }

    @Test
    fun `the home package is read from the last line of resolve-activity`() {
        assertEquals(
            SetupWizard.PACKAGE,
            SetupWizard.homePackage(
                "priority=1 preferredOrder=0 match=0x108000 specificIndex=-1 isDefault=true\n" +
                    "${SetupWizard.PACKAGE}/.RecoveryActivity\n",
            ),
        )
        // As read on the TCL and the Shield, with StartLight as home.
        assertEquals(
            "net.jolabs40.startlight.debug",
            SetupWizard.homePackage(
                "priority=0 preferredOrder=0 match=0x108000 specificIndex=-1 isDefault=true\r\n" +
                    "net.jolabs40.startlight.debug/net.jolabs40.startlight.HomeActivity\r\n",
            ),
        )
        // Android would ask which launcher to use.
        assertEquals("android", SetupWizard.homePackage("android/com.android.internal.app.ResolverActivity"))
        assertNull(SetupWizard.homePackage("No activity found"))
    }
}
