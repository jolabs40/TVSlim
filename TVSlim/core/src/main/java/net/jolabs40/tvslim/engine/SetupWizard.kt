package net.jolabs40.tvslim.engine

/**
 * When setupwraith, the Google TV setup wizard, may be disabled. Its RecoveryActivity answers HOME at priority 1, above
 * any third-party launcher, so it takes over home once the stock home screens are off: that is the one reason to
 * disable it. Otherwise it stays, since a Wi-Fi network it created would go with it and an unfinished first setup
 * still needs it.
 */
internal object SetupWizard {

    const val PACKAGE = "com.google.android.tungsten.setupwraith"

    /** One line each; both read 1 once the first setup is over. */
    const val SETUP_COMMAND = "settings get global device_provisioned; settings get secure user_setup_complete"

    fun setupComplete(output: String): Boolean = output.lines().map { it.trim() }.filter { it.isNotEmpty() } == listOf("1", "1")

    /**
     * Package the home screen opens on, from `resolve-activity --brief`, whose last line is the component; `android`
     * when Android would ask which launcher to use.
     */
    fun homePackage(output: String): String? = output.lines().lastOrNull { '/' in it }?.trim()?.substringBefore('/')
}
