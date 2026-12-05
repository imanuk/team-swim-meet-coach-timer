# Bluetooth sharing (experimental)

View-only sharing between Android phones running Team Swim Meet Coach Timer, with no internet, no pairing screens and no hosting.

**How it works**

1. On the timing phone: Results tab, **Start sharing**. A QR code and a 16-character code appear.
2. On a follower phone: Follow tab, **Scan QR** (or type the code). Needed once per phone.
3. The timing phone sends a tiny Bluetooth LE beacon (about once a second) containing a 4-byte key tag, a version counter and the number of a Bluetooth LE L2CAP channel it is listening on.
4. A follower only scans when you ask (**Sync now**, reopening the app, screen back on, optional 30 s refresh). If the version changed it opens the channel, reads one gzip-compressed, AES-128-GCM-encrypted snapshot and disconnects. The radio is on for a second or two.

**Why this design**: a persistent connection costs battery on both phones and breaks in a crowded pool hall; pure broadcast makes followers scan continuously and silently loses anything they miss. Fetching a full snapshot on demand is cheap and self-healing.

**Security**: the join code never travels over the air. It derives the AES key and the beacon tag (SHA-256). Anyone who sees the QR can follow. Treat it like the results sheet on the poolside wall.

**Limits**: Android 10 or newer, Bluetooth LE with L2CAP channels. A phone holds only a handful of connections, which is fine for a few coaches. The timing phone must keep the app open. Followers are view-only. Tested between Android phones only. Reports from other devices are very welcome.

Code: `android/src/com/swimtimer/Ble.java` (native) and the "Bluetooth view-only sharing" block in `web/index.html`.
