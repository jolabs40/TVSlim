package net.jolabs40.tvslim.engine

/**
 * `dumpsys wifi` sections shaped like real ones, SSIDs made up: an Android 16 emulator (one network per block), a
 * Shield on Android 11 (`- DSBLE ` before a disabled network, shared UID as creator) and a TCL on Android 14 over
 * Ethernet (empty section).
 */
internal object WifiDumps {

    const val SETUPWRAITH = "com.google.android.tungsten.setupwraith"

    /** One network as Android 16 prints it; [prefix] is `* ` for the connected one. */
    fun android16Network(id: Int, creator: String, lastModifier: String = creator, prefix: String = "") = """
        |${prefix}ID: $id SSID: "Network$id" PROVIDER-NAME: null BSSID: null FQDN: null HOME-PROVIDER-NETWORK: false PRIO: 0 HIDDEN: false PMF: false CarrierId: -1 SubscriptionId: -1 SubscriptionGroup: null Currently Connected: false User Selected: false
        | NetworkSelectionStatus NETWORK_SELECTION_ENABLED
        | hasEverConnected: true
        | KeyMgmt: WPA_PSK Protocols: WPA RSN
        | PSK/SAE: *
        |IP config:
        |IP assignment: DHCP
        |Proxy settings: NONE
        | cuid=10033 cname=$creator luid=10033 lname=$lastModifier lcuid=10033 allowAutojoin=true noInternetAccessExpected=false mostRecentlyConnected=false
        |
        |numRebootsSinceLastUse: 0
        |HasEncryptedPreSharedKey: false
        | setWifi7Enabled=true
    """.trimMargin()

    /** The section as `sed` cuts it out of the dump. */
    fun section(vararg networks: String) = (
        listOf("WifiConfigManager - Configured networks Begin ----") +
            networks +
            "WifiConfigManager - Configured networks End ----"
        ).joinToString("\n")

    val ethernetOnly = section()

    val shieldSystemOnly = section(
        """
        |ID: 0 SSID: "Upstairs" PROVIDER-NAME: null BSSID: null FQDN: null HOME-PROVIDER-NETWORK: false PRIO: 0 HIDDEN: true PMF: falseCarrierId: -1
        | NetworkSelectionStatus NETWORK_SELECTION_ENABLED
        | hasEverConnected: false
        |IP config:
        |IP assignment: DHCP
        |Proxy settings: NONE
        | cuid=1000 cname=android.uid.system:1000 luid=1000 lname=android.uid.system:1000 lcuid=1000 allowAutojoin=true noInternetAccessExpected=false mostRecentlyConnected=false
        |recentFailure: Association Rejection code: 0
        |
        """.trimMargin(),
        """
        |- DSBLE ID: 6 SSID: "Guest" PROVIDER-NAME: null BSSID: null FQDN: null HOME-PROVIDER-NETWORK: false PRIO: 0 HIDDEN: false PMF: falseCarrierId: -1
        | NetworkSelectionStatus NETWORK_SELECTION_PERMANENTLY_DISABLED
        | hasEverConnected: true
        |IP config:
        |IP assignment: DHCP
        |Proxy settings: NONE
        | cuid=1000 cname=android.uid.system:1000 luid=1000 lname=android.uid.system:1000 lcuid=1000 allowAutojoin=true noInternetAccessExpected=false mostRecentlyConnected=false
        |recentFailure: Association Rejection code: 0
        """.trimMargin(),
    )

    val ownedBySetupwraith = section(android16Network(0, SETUPWRAITH, prefix = "* "))

    /** What a TV without a Wi-Fi service answers. */
    const val NO_WIFI_SERVICE = "Can't find service: wifi"
}
