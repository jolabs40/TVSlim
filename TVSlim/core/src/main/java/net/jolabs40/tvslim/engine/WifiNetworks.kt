package net.jolabs40.tvslim.engine

/**
 * Creators of the Wi-Fi networks saved on the TV, read from the `WifiConfigManager` section of `dumpsys wifi`.
 *
 * Android deletes the networks an app created when that app is disabled. On Google TV, a network joined during first
 * setup is created by setupwraith; one joined later from the TV's settings belongs to `android.uid.system:1000`.
 * Same section and fields on Android 11, 14 and 16.
 */
internal object WifiNetworks {

    private const val BEGIN = "WifiConfigManager - Configured networks Begin"
    private const val END = "WifiConfigManager - Configured networks End"

    /** Only that section: the whole dump runs past a megabyte on a Shield with a dozen saved networks. */
    const val COMMAND = "dumpsys wifi | sed -n '/$BEGIN/,/$END/p'"

    /** Opens each saved network; prefixed with `* ` when connected, `- DSBLE ` when disabled. */
    private val NETWORK = Regex("""\bID: -?\d+ SSID: """)

    /** Package of the creator, or a shared UID name such as `android.uid.system:1000`. */
    private val CREATOR = Regex("""\bcname=(\S+)""")

    /**
     * The creator of each saved network, empty when none is saved. Null when the section is missing or cut short, or
     * when a network shows no creator: an unknown format must not pass for a TV without Wi-Fi networks.
     */
    fun creators(output: String): List<String>? {
        val lines = output.lines()
        val begin = lines.indexOfFirst { BEGIN in it }
        if (begin < 0) return null
        val length = lines.subList(begin + 1, lines.size).indexOfFirst { END in it }
        if (length < 0) return null

        val section = lines.subList(begin + 1, begin + 1 + length)
        val networks = section.sumOf { NETWORK.findAll(it).count() }
        val creators = section.flatMap { line -> CREATOR.findAll(line).map { it.groupValues[1] } }
        return creators.takeIf { it.size == networks }
    }
}
