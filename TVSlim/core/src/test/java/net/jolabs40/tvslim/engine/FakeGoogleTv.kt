package net.jolabs40.tvslim.engine

import net.jolabs40.tvslim.device.RemoteReader
import net.jolabs40.tvslim.shell.CommandExecutor
import net.jolabs40.tvslim.shell.ShellResult

/**
 * A Google TV as the engine sees it. HOME opens on the highest-priority enabled home screen: launcherx (2), then
 * setupwraith's RecoveryActivity (1) when [recoveryTakesHome], then the third-party launcher (0). Every command is
 * recorded.
 */
internal class FakeGoogleTv(
    disabled: Set<String> = emptySet(),
    var wifi: ShellResult = ShellResult(0, WifiDumps.ethernetOnly),
    var setup: String = "1\n1",
    private val recoveryTakesHome: Boolean = true,
    /** Packages whose disable the TV refuses. */
    private val refused: Set<String> = emptySet(),
) : CommandExecutor {

    val commands = mutableListOf<String>()
    val disabled = disabled.toMutableSet()

    override suspend fun execute(command: String): ShellResult {
        commands += command
        val packageName = command.substringAfterLast(' ')
        return when {
            command == WifiNetworks.COMMAND -> wifi
            command == SetupWizard.SETUP_COMMAND -> ShellResult(0, setup)
            command == RemoteReader.HOME_COMMAND -> ShellResult(0, "priority=0 preferredOrder=0 match=0x108000 specificIndex=-1 isDefault=true\n${home()}")
            command.startsWith("pm disable-user") && packageName in refused -> ShellResult(1, "Error: unable to disable $packageName")
            command.startsWith("pm disable-user") -> {
                disabled += packageName
                ShellResult(0, "Package $packageName new state: disabled-user")
            }
            command.startsWith("pm enable") -> {
                disabled -= packageName
                ShellResult(0, "Package $packageName new state: enabled")
            }
            else -> ShellResult(0, "")
        }
    }

    private fun home(): String = when {
        LAUNCHERX !in disabled -> "$LAUNCHERX/.MainActivity"
        recoveryTakesHome && SetupWizard.PACKAGE !in disabled -> "${SetupWizard.PACKAGE}/.RecoveryActivity"
        else -> "net.jolabs40.startlight/.HomeActivity"
    }

    companion object {
        const val LAUNCHERX = "com.google.android.apps.tv.launcherx"
    }
}
