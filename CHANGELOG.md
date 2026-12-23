# Changelog

## 0.3.5 (2026-12-24)

### Fixed

- A voice note that could not be written to your folder (the folder is gone, no space) read as
  saved. It now says "not saved", tells you in a notification, and Retry saves it. When the
  folder is gone the note says that, instead of a system error.
- When encoding a note failed or the app was killed during it, the only complete copy of the
  recording was deleted. It now stays until the encoded file is whole.
- A note that was sent but could not be saved has Retry too, and it only saves; a second tap on
  Retry no longer sends the note twice.
- Notes that were never saved to your folder are no longer removed from the app when the list grows
  past 40.

## 0.3.4 (2026-12-21)

### Changed

- White Noise runs on MarmotKit 0.24 (was 0.18), the post-quantum upgrade. Your groups keep
  working: White Noise groups are moved to the new cipher suite and I Hear You follows them, so
  the voice-note destination and the mention you picked stay with the group. The first start
  upgrades the account database; an older version of I Hear You cannot open it afterwards, so
  there is no going back to 0.3.3 without setting White Noise up again.

## 0.3.3 (2026-11-22)

### Changed

- White Noise runs on MarmotKit 0.18 (was 0.17). The first start migrates the White Noise store
  again (schema 207 to 216); a 0.17 build cannot open it afterwards. Declining an invite that made
  I Hear You an admin steps down first; a voice note whose group moved on during the upload is
  uploaded once more; "the group's last change is still being sent" and "no usable relay" read as
  sentences instead of error names.
- Webhooks: an address typed without a scheme is taken as https://. A plain http:// address is no
  longer refused: the Webhook settings warn that the recording and transcript travel unencrypted
  and ask once for that address ("Use http"), fine on a network that encrypts by itself
  (Tailscale, Nostr VPN, WireGuard). A new address needs its own confirmation.
- White Noise: the chosen group gets "Mention with every note": nobody (the default, unchanged
  behaviour) or one member picked from the group. Every note sent there then carries an invisible
  mention of that member, so an agent that acts only when mentioned (a wn-agent gateway in a group
  with more people) answers. The text is never changed.

### Fixed

- A mention in a reply (@npub1…, nostr:npub1…) is read aloud as the member's name instead of a
  63-character npub.

## 0.3.2 (2026-11-15)

### Changed

- White Noise voice-note delivery now runs on MarmotKit 0.17 (was 0.14), picking up three MDK
  releases' worth of protocol, delivery and security fixes. The first start after this update
  migrates the White Noise account store to the newer format; it cannot be downgraded afterwards.

## 0.3.1 (2026-11-04)

### Changed

- The level reads on the aid's own 1 to 13 scale: one press of the aid's button is one step, and
  the −/+ keys (per aid, for both, and in the notification) move a whole step.
- The audiologist's start level for the current program is shown under the level ("START 9") and
  as a notch beside the fader. It is read again after every program change and written to the
  log, so a fitted difference between the ears (one ear a step louder in some programs) shows as
  intended rather than as a fault. The app never evens the ears out on its own.
- The Now screen fits a 360 dp phone: the fader keeps a usable height and the panel scrolls
  instead of squeezing it; the link status sits under the wordmark; the duplicate
  stream/link/read ruler at the bottom is gone; noise filter and speech clarity share one row and
  bass/middle/treble sits under them. "Save as favourite" moved into the sound sheet; the
  favourites row appears once one is saved (aids without sound controls keep the key).
- The whole aid header opens the aid's page, which leaves room for the full model name.

### Fixed

- Program names, sound keys and tab labels no longer break inside a word with large text: the
  text shrinks to fit, and at very large sizes programs go two to a row.
- "dBm" no longer wraps under the signal reading on narrow plates.

## 0.3.0 (2026-11-03)

### Added

- Sound buttons on the program card: Noise filter and Speech clarity (and, depending on the
  program, Hear everyone, Bass boost or Treble boost). One can be on at a time; pressing it again
  restores the sound from before.
- Bass, middle and treble (−6 to +6 dB) in a sheet over the Now screen, with a reset to the
  audiologist's settings. A short tone in the aid confirms each sound change.
- On top-tier aids: noise reduction, speech focus, wind noise and DNR controls, and the sound
  buttons set them too.
- Stream level (TV streamer, telecoil and similar inputs) next to the surroundings level, and
  while streaming quick buttons for call/stream focus, hear all, or bass/treble boost.
- Tinnitus sound controls on programs the audiologist fitted with tinnitus.
- Find my hearing aid: a closer/farther meter per aid from the Bluetooth signal, with an optional
  tick on the phone speaker and the time an aid was last connected. No location is used.
- Favourites: save the program, levels and sound under a name and bring them back with one tap.
- A notice when an aid reports a problem with its in-ear receiver.
- Everything sound-related works on GN protocols 4 and 5. Every change is read back from the aid,
  nothing is written while an aid is charging, and the audiologist's fitting is never changed.
- Includes the 0.2.2 fixes below.

### Fixed

- Bottom sheets (Buttons action choice, voice-note destination, sound) no longer put their last
  row under the navigation bar, and close on a swipe down.
- The mute key's label is no longer cut off on narrow screens.
- With an aid in the charger the Now screen says so, instead of claiming only one program is
  fitted (an aid in the charger offers only its first program).

## 0.2.2 (2026-11-03)

### Fixed

- Linked hearing aids: when a press on one aid also changes the other one (aids set to change
  volume or program on both ears), the app now restores both aids, not only the one that was
  pressed. A mapped volume or program step is applied to both, as the aids would do themselves.

### Changed

- Every transcript is copied to the clipboard, whatever the destination (before: only for "Save").

## 0.2.1 (2026-11-03)

### Fixed

- A voice note no longer records silence when the hearing aids' microphone fails. If the aids
  deliver no sound within 8 seconds, or go silent mid-recording (for example an aid switched off
  by holding its button too long), the recording moves to the phone's microphone and continues in
  the same file. Three falling notes tell you it happened. Before, the app only warned and kept
  recording silence.
- While the aids' microphone is still coming up (it takes 2 to 3.5 seconds on LE Audio), an empty
  read no longer ends the recording as "no audio from the microphone".

## 0.2.0 (2026-11-03)

First public release.

### What the app does

- Remote for GN hearing aids (tested on a ReSound Nexia pair with a CROS transmitter): volume and
  mute per aid or for both ears, program switching, battery and charging state, signal, stream
  state, tap control and a read-only view of the Sound Enhancer features.
- The aid's own button mapped to phone actions per ear and per gesture (short, long, double
  press): play/pause, next/previous track, phone volume, the aid's program, or a voice note. The
  app can undo the program or volume change the aid makes on its own.
- Voice notes recorded from the aids' microphones with the aid's button, transcribed on the phone
  by Offline Speech to Text and saved, shared, sent to an HTTPS webhook or posted to a White Noise
  (Marmot) group. Spoken cues tell you when to start talking and where the note went.
- Reconnects on its own after a dropped link, including after reboot and app updates.
- Pairing inside the app (GN boot bond, power cycle in the charger, finalize). Bond keys are
  sealed with an Android Keystore key.
- English, Slovak, Czech, German and Spanish. Light, dark and system themes.
- Quick Settings mute tile and notification actions.

### Fixed in this release

- Aids that are already paired with Android are now listed for pairing right away. Before, the
  app relied on a scan, and the scan could not find them because a connected aid stops
  advertising.
- Button mappings and voice-note endings belong to the left or right ear, read from the aid
  itself, instead of to a Bluetooth address. They survive re-pairing and a replaced aid.
- On a fresh install the app found no aids until it was restarted, because it listed them before
  the Bluetooth permission was granted. It now lists them as soon as the permission arrives.
- Buttons size to their label. A full-width button could push its neighbour off screen (the
  nsec "Hide" button) and stretched the warning band on the Now screen down the whole screen.

### Release

- Release APKs are signed with the publisher key (certificate SHA-256
  `79750fb49349ec3729be5a3e825507a15e47c6d987e854ae91d5d50a20b3a24d`).
- The version shown in the app comes from the build (`versionName` 0.2.0, `versionCode` 2).
