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
}
