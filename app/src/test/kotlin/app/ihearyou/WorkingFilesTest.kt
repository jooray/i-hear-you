package app.ihearyou

import app.ihearyou.voice.Transcription
import app.ihearyou.voice.WorkingFiles
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkingFilesTest {
    private val dir = createTempDirectory("voice").toFile()

    @AfterTest fun clean() { dir.deleteRecursively() }

    @Test fun `an encode that breaks off leaves nothing that passes for the recording`() {
        val out = File(dir, "audio.m4a")
        assertFailsWith<IllegalStateException> {
            WorkingFiles.writeWhole(out) { it.writeText("half"); error("no space left on device") }
        }
        assertEquals(emptyList(), dir.list()!!.toList())
        WorkingFiles.writeWhole(out) { it.writeText("whole") }
        assertEquals("whole", out.readText())
        assertEquals(listOf("audio.m4a"), dir.list()!!.toList())
    }

    @Test fun `the WAV stays while it is the only copy or a transcript is still to be made`() {
        assertFalse(WorkingFiles.wavDone(encoded = false, Transcription.AUDIO, transcript = false))
        assertFalse(WorkingFiles.wavDone(encoded = false, Transcription.TEXT, transcript = true))
        assertFalse(WorkingFiles.wavDone(encoded = true, Transcription.AUDIO_AND_TEXT, transcript = false))
        assertTrue(WorkingFiles.wavDone(encoded = true, Transcription.AUDIO, transcript = false))
        assertTrue(WorkingFiles.wavDone(encoded = true, Transcription.TEXT, transcript = true))
    }

    @Test fun `pruning never deletes the only copy of a recording`() {
        val (kept, old) = WorkingFiles.prune((1..10).toList(), keep = 3) { it == 7 }
        assertEquals(listOf(1, 2, 3, 7), kept)
        assertEquals(listOf(4, 5, 6, 8, 9, 10), old)
    }

    @Test fun `a WAV with only its header has nothing in it`() {
        val wav = File(dir, "audio.wav")
        assertFalse(WorkingFiles.hasSound(wav))
        wav.writeBytes(ByteArray(44))
        assertFalse(WorkingFiles.hasSound(wav))
        wav.writeBytes(ByteArray(46))
        assertTrue(WorkingFiles.hasSound(wav))
    }
}
