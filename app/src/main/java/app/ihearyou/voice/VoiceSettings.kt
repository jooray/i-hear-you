package app.ihearyou.voice

import android.content.Context
import androidx.annotation.StringRes
import app.ihearyou.R
import app.ihearyou.button.Gesture
import app.ihearyou.domain.AidSides

/** Where a finished voice note goes. Every destination saves the recording first. */
enum class Destination(@StringRes val labelRes: Int, @StringRes val hintRes: Int) {
    SAVE(R.string.voice_dest_save, R.string.voice_dest_save_hint),
    WHITE_NOISE(R.string.voice_dest_white_noise, R.string.voice_dest_white_noise_hint),
    WEBHOOK(R.string.voice_dest_webhook, R.string.voice_dest_webhook_hint),
    SHARE(R.string.voice_dest_share, R.string.voice_dest_share_hint),
}

/** What is sent. A transcript, when made, is always saved next to the audio. */
enum class Transcription(@StringRes val labelRes: Int, @StringRes val hintRes: Int) {
    AUDIO(R.string.voice_tx_audio, R.string.voice_tx_audio_hint),
    AUDIO_AND_TEXT(R.string.voice_tx_both, R.string.voice_tx_both_hint),
    TEXT(R.string.voice_tx_text, R.string.voice_tx_text_hint),
}

/** Which incoming White Noise messages are played into the aids. */
enum class ReplyMode(@StringRes val labelRes: Int, @StringRes val hintRes: Int) {
    OFF(R.string.voice_replies_off, R.string.voice_replies_off_hint),
    AFTER_NOTE(R.string.voice_replies_after, R.string.voice_replies_after_hint),
    ALWAYS(R.string.voice_replies_always, R.string.voice_replies_always_hint),
}

/** Voice-note preferences. Stored locally, no cloud. */
class VoiceSettings(context: Context) {

    companion object {
        /**
         * The preference edits that move group [old]'s settings to [new]: what to write and what
         * to remove. [values] are the stored strings by key.
         */
        fun groupMove(values: Map<String, String?>, old: String, new: String): Pair<Map<String, String>, Set<String>> {
            val put = mutableMapOf<String, String>()
            val remove = mutableSetOf<String>()
            if (values["wn_group"] == old) put["wn_group"] = new
            for (prefix in listOf("wn_mention:", "wn_mention_name:")) {
                val v = values[prefix + old] ?: continue
                if (values[prefix + new] == null) put[prefix + new] = v
                remove += prefix + old
            }
            return put to remove
        }

        /**
         * Old id to successor id, for each [known] group id that is no longer [listed] and that MDK
         * now reports under another id ([current] is null for a group it does not know). Once the
         * successor of a re-initialised group joins, the old id leaves the group list and MDK
         * answers for the successor when asked by the old id.
         */
        suspend fun successors(known: Set<String>, listed: Set<String>, current: suspend (String) -> String?): Map<String, String> =
            (known - listed).mapNotNull { old -> current(old)?.takeIf { it != old }?.let { old to it } }.toMap()

        val LENGTHS_MIN = listOf(2, 5, 10, 25, 60)
        const val DEFAULT_LENGTH_MIN = 5
        /** Replies after a note are read for this long when the mode is AFTER_NOTE. */
        const val REPLY_WINDOW_MIN = 15
        const val DEFAULT_REPLY_IGNORE = "\uD83C\uDF99\uFE0F"

        fun isHttps(url: String?): Boolean = url?.trim()?.lowercase()?.let { it.startsWith("https://") && it.length > "https://".length } ?: false

        fun isHttp(url: String?): Boolean = url?.trim()?.lowercase()?.let { it.startsWith("http://") && it.length > "http://".length } ?: false

        private const val PUBKEY_HEX_LENGTH = 64

        /** A member's account pubkey as a mention stores it: 64 lowercase hex characters, else null. */
        fun pubkeyHex(value: String?): String? =
            value?.takeIf { it.length == PUBKEY_HEX_LENGTH && it.all { c -> c in "0123456789abcdef" } }

        /** The webhook address as typed, with https:// assumed when no scheme is given; null when blank. */
        fun webhookUrl(raw: String?): String? {
            val u = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return if ("://" in u) u else "https://$u"
        }

        /**
         * Where a note is posted: https, or plain http the user confirmed for this address (a
         * webhook on a Tailscale, Nostr VPN or WireGuard address is encrypted by that layer); it
         * carries the recording and its transcript. Null: nowhere to send.
         */
        fun webhookTarget(raw: String?, cleartextConfirmed: Boolean): String? =
            webhookUrl(raw)?.takeIf { isHttps(it) || (isHttp(it) && cleartextConfirmed) }
    }

    private val appContext = context.applicationContext
    private val prefs = context.getSharedPreferences("voice", Context.MODE_PRIVATE)

    var maxMinutes: Int
        get() = prefs.getInt("max_minutes", DEFAULT_LENGTH_MIN)
        set(v) = prefs.edit().putInt("max_minutes", v).apply()

    var transcription: Transcription
        get() = enumOr(prefs.getString("transcription", null), Transcription.AUDIO)
        set(v) = prefs.edit().putString("transcription", v.name).apply()

    /** Explicit OSTT (or other recognition service) component, flattened; null picks the best found. */
    var transcriber: String?
        get() = prefs.getString("transcriber", null)
        set(v) = prefs.edit().putString("transcriber", v).apply()

    /** Record from the aids' own microphones when they offer one (else the phone's). */
    var aidMic: Boolean
        get() = prefs.getBoolean("aid_mic", true)
        set(v) = prefs.edit().putBoolean("aid_mic", v).apply()

    /** SAF tree chosen by the user; null saves to Documents/I Hear You. */
    var folderUri: String?
        get() = prefs.getString("folder", null)
        set(v) = prefs.edit().putString("folder", v).apply()

    /** Stored with its scheme (https:// added when typed without one). A new address drops [webhookCleartext]. */
    var webhookUrl: String
        get() = prefs.getString("webhook_url", "") ?: ""
        set(v) {
            val url = webhookUrl(v).orEmpty()
            val edit = prefs.edit().putString("webhook_url", url)
            if (url != webhookUrl) edit.putBoolean("webhook_cleartext", false)
            edit.apply()
        }

    /** The user confirmed posting to this plain http:// [webhookUrl] (unencrypted unless a VPN encrypts it). */
    var webhookCleartext: Boolean
        get() = prefs.getBoolean("webhook_cleartext", false)
        set(v) = prefs.edit().putBoolean("webhook_cleartext", v).apply()

    /** Where notes are posted now: see [webhookTarget]. */
    val webhookTarget: String? get() = webhookTarget(webhookUrl, webhookCleartext)

    /** Sent as the Authorization header value when not blank, e.g. "Bearer …". */
    var webhookAuth: String
        get() = prefs.getString("webhook_auth", "") ?: ""
        set(v) = prefs.edit().putString("webhook_auth", v.trim()).apply()

    /** The advanced White Noise destination: own identity, a joined group, replies. */
    var whiteNoise: Boolean
        get() = prefs.getBoolean("white_noise", false)
        set(v) = prefs.edit().putBoolean("white_noise", v).apply()

    /** The White Noise identity's display name (what group members see); null is "I Hear You". */
    var whiteNoiseName: String?
        get() = prefs.getString("wn_name", null)
        set(v) = prefs.edit().putString("wn_name", v?.trim()?.ifEmpty { null }).apply()

    var group: String?
        get() = prefs.getString("wn_group", null)
        set(v) = prefs.edit().putString("wn_group", v).apply()

    /**
     * A member (account pubkey hex) every note sent to [groupId] mentions with a `["p", hex]` tag,
     * for agents that act only when mentioned (wn-agent groupActivation=mention). Null, the
     * default: no mention; the text is never changed.
     */
    fun mention(groupId: String): String? = pubkeyHex(prefs.getString("wn_mention:$groupId", null))

    /** The mentioned member's name when it was picked, shown while the member list loads. */
    fun mentionName(groupId: String): String? = prefs.getString("wn_mention_name:$groupId", null)

    /** The groups this app keeps settings for: the destination and any with a mention. */
    fun groupIds(): Set<String> =
        prefs.all.keys.mapNotNull { k -> k.removePrefix("wn_mention:").takeIf { it != k } }.toSet() + listOfNotNull(group)

    /**
     * Hands [old]'s settings to [new], its successor after an MLS ReInit (MarmotKit 0.24 upgrades a
     * group to the post-quantum ciphersuite that way, under a new id): the destination follows,
     * and the mention moves unless [new] has its own.
     */
    fun moveGroup(old: String, new: String) {
        val (put, remove) = groupMove(prefs.all.mapValues { it.value as? String }, old, new)
        prefs.edit().apply {
            put.forEach { (k, v) -> putString(k, v) }
            remove.forEach { remove(it) }
        }.apply()
    }

    fun setMention(groupId: String, pubkey: String?, name: String?) {
        val hex = pubkeyHex(pubkey)
        prefs.edit()
            .putString("wn_mention:$groupId", hex)
            .putString("wn_mention_name:$groupId", if (hex == null) null else name?.trim()?.ifEmpty { null })
            .apply()
    }

    var replies: ReplyMode
        get() = enumOr(prefs.getString("replies", null), ReplyMode.AFTER_NOTE)
        set(v) = prefs.edit().putString("replies", v.name).apply()

    /**
     * Replies containing any of these are not played. Default: the microphone emoji, which marks
     * the transcript of your own voice note when the agent echoes it back.
     */
    var replyIgnore: List<String>
        get() = (if (prefs.contains("reply_ignore")) prefs.getString("reply_ignore", "") ?: "" else DEFAULT_REPLY_IGNORE)
            .lines().map { it.trim() }.filter { it.isNotEmpty() }
        set(v) = prefs.edit().putString("reply_ignore", v.map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")).apply()

    /** Off: only voice replies play, text is not read out (ask the agent to answer in voice). */
    var replyReadText: Boolean
        get() = prefs.getBoolean("reply_read_text", true)
        set(v) = prefs.edit().putBoolean("reply_read_text", v).apply()

    /** Destination for the press that ends a recording, per ear (see [AidSides]) and gesture. */
    fun finish(address: String, gesture: Gesture): Destination {
        val side = AidSides.of(appContext, address) ?: return Destination.SAVE
        return enumOr(prefs.getString(finishKey(side, gesture), null), Destination.SAVE)
    }

    fun setFinish(address: String, gesture: Gesture, destination: Destination) {
        val side = AidSides.of(appContext, address) ?: return
        prefs.edit().putString(finishKey(side, gesture), destination.name).apply()
    }

    /** Destinations that are set up enough to pick. */
    fun available(): List<Destination> = Destination.entries.filter {
        when (it) {
            Destination.SAVE, Destination.SHARE -> true
            Destination.WEBHOOK -> webhookTarget != null
            Destination.WHITE_NOISE -> whiteNoise
        }
    }

    private fun finishKey(side: String, gesture: Gesture) = "finish:$side:${gesture.name}"

    private inline fun <reified E : Enum<E>> enumOr(name: String?, fallback: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: fallback
}
