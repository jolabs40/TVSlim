package net.jolabs40.tvslim.catalog

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Untested entries, described from others' inventories or lists without TV Slim having tried them. They can be
 * disabled one by one; a profile selects them only once others confirmed them.
 */
class UntestedEntriesTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `an entry is tested unless the catalog says otherwise`() {
        val entry = json.decodeFromString(
            PackageEntry.serializer(),
            """{"paquet":"com.tcl.pub","nom":"Pub","description":"","categorie":"bloatware_tcl"}""",
        )

        assertTrue(entry.tested)
    }

    @Test
    fun `a profile never covers an untested entry, even once translated`() {
        val catalog = Catalog(
            entries = listOf(
                PackageEntry("com.tcl.pub", "Pub", "", "pub"),
                PackageEntry("org.droidtv.welcome", "Welcome", "", "pub", tested = false),
            ),
        ).translated(Translations(entries = mapOf("org.droidtv.welcome" to EntryText(name = "Accueil"))))

        val profile = Profile(id = "pub", name = "Pub", description = "", categories = listOf("pub"))

        assertEquals(listOf("com.tcl.pub"), catalog.profileEntries(profile).map { it.packageName })
        // Translation changes the text, never the status.
        val translated = catalog.entries.single { it.packageName == "org.droidtv.welcome" }
        assertEquals("Accueil", translated.name)
        assertFalse(translated.tested)
    }

    @Test
    fun `a profile covers an untested entry that others confirmed`() {
        val catalog = Catalog(
            entries = listOf(
                PackageEntry("com.xiaomi.statistic", "Stats", "", "pub", tested = false, confirmations = 12),
                PackageEntry("org.droidtv.welcome", "Welcome", "", "pub", tested = false),
            ),
        ).translated(Translations(entries = mapOf("com.xiaomi.statistic" to EntryText(name = "Statistiques"))))

        val profile = Profile(id = "pub", name = "Pub", description = "", categories = listOf("pub"))

        assertEquals(listOf("com.xiaomi.statistic"), catalog.profileEntries(profile).map { it.packageName })
        assertEquals(12, catalog.entries.first().confirmations)
        assertTrue(catalog.entries.first().confirmed)
    }

    @Test
    fun `a tested entry is not called confirmed`() {
        assertFalse(PackageEntry("com.tcl.pub", "Pub", "", "pub", confirmations = 5).confirmed)
    }

    @Test
    fun `the catalogue confirms only untested advertising, telemetry or demo entries seen on three models`() {
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val catalog = json.decodeFromString(Catalog.serializer(), File("src/main/assets/catalogue.json").readText())
        val confirmed = catalog.entries.filter { it.confirmations > 0 }
        val categories = setOf("pub_telemetrie", "demo_magasin")

        assertTrue(confirmed.isNotEmpty())
        confirmed.forEach { entry ->
            assertFalse("${entry.packageName} is tested", entry.tested)
            assertTrue("${entry.packageName}: ${entry.confirmations} models", entry.confirmations >= 3)
            assertTrue("${entry.packageName} in ${entry.category}", entry.category in categories)
            assertTrue("${entry.packageName} is ${entry.risk}", entry.risk == Risk.NONE || entry.risk == Risk.LOW)
        }
    }
}
