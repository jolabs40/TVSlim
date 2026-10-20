package net.jolabs40.tvslim.device

import kotlinx.coroutines.test.runTest
import net.jolabs40.tvslim.journal.JournalRepository
import net.jolabs40.tvslim.journal.ActionType
import net.jolabs40.tvslim.shell.DirectExecutor
import net.jolabs40.tvslim.shell.DirectResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException

/** Reboot: a single command, never retried, and one journal entry. */
class RebootTest {

    private class FakeTv(
        private val failing: Boolean = false,
        private val answer: DirectResponse = DirectResponse(code = null, output = ""),
    ) : DirectExecutor {
        val commands = mutableListOf<String>()

        override suspend fun executeOnce(command: String): DirectResponse {
            commands += command
            if (failing) throw IOException("Connection reset")
            return answer
        }
    }

    private fun journal() = JournalRepository(File.createTempFile("journal", ".json").also { it.delete() })

    @Test
    fun `a normal reboot runs once and is logged without an undo`() = runTest {
        val tv = FakeTv()
        val journal = journal()

        Reboot(tv, journal).reboot()

        assertEquals(listOf(Reboot.COMMAND), tv.commands)
        val line = journal.actions.value.single()
        assertEquals(ActionType.COMMAND, line.type)
        assertEquals(Reboot.COMMAND, line.target)
        assertEquals("", line.undoCommand)
    }

    @Test
    fun `the reboot goes through the power manager, which writes pending package changes first`() {
        // A plain reboot within ten seconds of `pm disable-user` brings the package back enabled.
        assertEquals("svc power reboot", Reboot.COMMAND.substringBefore(" ||"))
    }

    @Test
    fun `the fallback plain reboot waits out Android's delayed write`() {
        val fallback = Reboot.COMMAND.substringAfter("|| ")
        val wait = Regex("""sleep (\d+);""").find(fallback)?.groupValues?.get(1)?.toInt()

        assertTrue("fallback: $fallback", wait != null && wait > 10)
        assertTrue("fallback: $fallback", fallback.endsWith("reboot; }"))
    }

    @Test
    fun `only a normal reboot, never recovery, bootloader or power off`() {
        val words = Reboot.COMMAND.split(Regex("""[\s;{}|]+""")).filter { it.isNotEmpty() }

        assertEquals(listOf("svc", "power", "reboot", "sleep", "15", "reboot"), words)
    }

    @Test
    fun `the connection dropping mid-command is the expected outcome`() = runTest {
        val tv = FakeTv(failing = true)
        val journal = journal()

        Reboot(tv, journal).reboot()

        assertEquals(1, tv.commands.size)
        assertEquals(1, journal.actions.value.size)
    }

    @Test
    fun `a TV that answers instead of rebooting gets no second command`() = runTest {
        val tv = FakeTv(answer = DirectResponse(code = 127, output = "/system/bin/sh: svc: not found"))

        Reboot(tv, journal()).reboot()

        assertEquals(1, tv.commands.size)
    }
}
