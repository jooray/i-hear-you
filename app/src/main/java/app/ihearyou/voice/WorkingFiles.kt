package app.ihearyou.voice

import java.io.File

/** Rules for a note's working files that keep a recording from being lost. */
object WorkingFiles {

    /**
     * [write]s beside [out] and renames when done: an existing [out] is always whole. A file cut
     * short (the process killed while encoding, a full disk) would otherwise pass for the finished
     * recording, and the WAV it came from is deleted.
     */
    fun writeWhole(out: File, write: (File) -> Unit) {
        val part = File(out.path + ".part")
        part.delete()
        try {
            write(part)
            if (!part.renameTo(out)) error("could not write ${out.name}")
        } finally {
            part.delete()
        }
    }

    /**
     * Whether the WAV can go: only once the encoded file exists ([encoded]), and no transcript is
     * still to be made from it.
     */
    fun wavDone(encoded: Boolean, transcription: Transcription, transcript: Boolean): Boolean =
        encoded && (transcript || transcription == Transcription.AUDIO)
}
