# Team Swim Meet Coach Timer

**A free, offline Android app for coaches and team managers to time their own swimmers at team swim meets.** Start the clock, tap at each relay changeover and get every swimmer's 50m split, 50m splits in longer races, your view of the finish places, and tidy exports (Excel, PDF, CSV). Coaches on other Android phones can follow along live over Bluetooth.

**This is a coach's stopwatch, not an official timing system.** It is for team records, feedback and quick results to hand, run by someone on the poolside with a phone. It does not replace electronic or official timekeeping, and its times should not be used as official results. (A proper timing-system companion or fork is a separate job; ideas welcome.)

Built around the formats used in UK club leagues such as the **Arena League, North Lancs League, Microleague and Diddyleague** (age-group individual events, 4 x 50m free and medley relays, mixed squadron relays). The same shape of meet is common worldwide (club leagues, summer-league dual meets, interclub galas, age-group relay galas), so it should suit those too. This project is not affiliated with or endorsed by any league or governing body; the names only describe the formats it was built for.

> The demo meet inside the app uses made-up swimmers ("Ava Sample" and friends). Import your own entry list before a real gala.

## What it does

- **Start with a key or a tap.** The Android app captures the **volume keys** (no volume pop-up) so you can time without looking at the screen. Individual events stop on the next tap; relays take one tap per changeover, so each swimmer's 50 is recorded.
- **Fixes for the real world.** Taps within 15 s of the previous counted tap are logged but ignored (nobody swims 50m that fast) and can be swapped in. Void any tap, or promote any tap to be the start, or swap an extra tap in as the finish.
- **Optional 50m splits** for individual events of 100m and over. One switch, stays as you left it for the next events.
- **Perceived finish place** (1 to 8) per race.
- **Swimmer swaps.** A dropdown ranked by likelihood (same gender and age band first), or type a name that is not listed.
- **Import a whole entry list** (plain text), and export a template of the current list to edit. Handy with an AI assistant and a photo of the updated team sheet. See [docs/ENTRY-LIST-FORMAT.md](docs/ENTRY-LIST-FORMAT.md).
- **Recent times** listed under the timer so you can scroll to them when asked.
- **Export** Excel (.xlsx), PDF (a styled table) and CSV, saved to Downloads/SwimTimer and offered to the share sheet. Every export links back to this project.
- **Safer erase.** Erasing everything needs a typed confirmation and keeps a backup you can restore.
- **Works offline.** Times are stored on the phone.
- **Bluetooth sharing (experimental).** Coaches with Android phones can follow the results live with no internet. See [docs/BLUETOOTH.md](docs/BLUETOOTH.md).
- **Live web page (experimental, optional).** Push results to your own web hosting. See [live-web/README.md](live-web/README.md).

## Install

There is no store listing. Choose one:

1. **Releases page**: download `SwimTimer.apk` and install it (Android: allow installing from your browser or files app when asked). Needs Android 10 or newer.
2. **Build it yourself** (Windows, no Android Studio needed): see below.
3. **Browser**: open `web/index.html` in a browser. Tap-to-time, import and CSV/XLSX/PDF downloads work; volume keys, Bluetooth sharing and the share sheet need the Android app. iPhones are not supported by the app; the browser page works but without physical keys.

## Build the Android app

You need a JDK (17 or newer), the Android SDK **platform 34** and **build-tools 34.0.0** (the command-line tools are enough). Then, in PowerShell:

```powershell
$env:SWIM_SDK = "C:\path\to\android-sdk"      # folder containing platforms\ and build-tools\
cd android
powershell -ExecutionPolicy Bypass -File build.ps1
```

This produces `android/SwimTimer.apk`, signed with a key it creates next to the script (`swim.keystore`, git-ignored). To update an install you already have, copy that install's keystore over as `swim.keystore` first, otherwise Android will refuse the update. A build script for macOS/Linux would be a welcome contribution.

## Privacy

No accounts, no ads, **no analytics or tracking**. The app does not phone home. It only uses the internet if you switch on the optional live web page. Permissions: Bluetooth ("Nearby devices") for the experimental sharing, camera to scan the join QR, internet for the optional live page. Swimmers are often children: keep entry lists and screenshots of real swimmers out of public places, and never commit them here.

## Contributing and licence

Issues and pull requests are welcome, see [CONTRIBUTING.md](CONTRIBUTING.md). If you find it useful, a star or a short note in an issue saying which league or club you time for is lovely to see.

Licensed under the **GNU General Public License v3.0 or later** (see [LICENSE](LICENSE)). In short: use it, change it and share it freely, but if you distribute a modified version you must publish your source under the same licence. Bundled third-party code is listed in [THIRD_PARTY.md](THIRD_PARTY.md).

<sub>Keywords: swim coach timer, team swim meet timing, swim meet stopwatch, swim gala, relay split timer, club swimming league, age group relays, Arena League, North Lancs League, Microleague, Diddyleague, open source, Android, offline, Bluetooth LE.</sub>
