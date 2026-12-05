# Team Swim Meet Coach Timer

**A free, offline Android app for coaches and team managers to time their own swimmers at team swim meets.** Tap at each relay changeover and get every swimmer's 50m split, 50m splits in longer races, your view of the finish places, and tidy exports (Excel, PDF, CSV). Coaches on other Android phones can follow along live over Bluetooth.

<br>

## ⬇️ Download the app

### **[Download TeamSwimMeetCoachTimer.apk](https://github.com/imanuk/team-swim-meet-coach-timer/releases/latest/download/TeamSwimMeetCoachTimer.apk)**

Version 0.1.0 · about 120 KB · [Release notes and older versions](https://github.com/imanuk/team-swim-meet-coach-timer/releases)

- **Android phones only (Android 10 or newer).** There is no iPhone app. The code is open, so anyone is welcome to port it.
- Not on the Play Store, so your phone will ask you to allow the install. It takes a minute: see [How to install](#how-to-install-android) below.
- No account, no ads, no tracking. It works with no signal at all.

<br>

## What it is, and what it isn't

You are on the poolside with a phone. At the horn you hit start; for an individual race you tap at the finish; for a relay you tap as each swimmer touches, so **every swimmer's 50m is recorded**. You can note where you think the team finished (1 to 8), then export everything afterwards.

**This is a coach's stopwatch, not an official timing system.** It is for team records, feedback and quick results to hand. It does not replace electronic or official timekeeping, and its times should not be used as official results.

It was built around UK club league formats such as the **Arena League, North Lancs League, Microleague and Diddyleague** (age-group individual events, 4 x 50m free and medley relays, mixed squadron relays). The same shape of meet is common worldwide (club leagues, summer-league dual meets, interclub galas, age-group relay galas), so it should suit those too. This project is not affiliated with or endorsed by any league or governing body; the names only describe the formats it was built for.

## How to install (Android)

You need an Android phone running **Android 10 or newer**. Because the app is downloaded from GitHub and not the Play Store, Android asks for your permission once.

1. **Download** the file using the big link above (open it on your phone, or send yourself the link). Chrome may say *"This type of file can harm your device"*: choose **Keep** / **OK**. It is a normal app file.
2. **Open the downloaded file** (tap the download notification, or find `TeamSwimMeetCoachTimer.apk` in the **Files** or **Downloads** app).
3. If Android says **"For your security, your phone isn't allowed to install unknown apps from this source"**, tap **Settings** and switch on **Allow from this source** for the app you downloaded with (Chrome, Files, etc.), then press Back and tap **Install**. You can switch that permission off again afterwards.
4. If **Google Play Protect** says it does not recognise the app or has not scanned it, choose **More details > Install anyway** (or **Install without scanning**). That message appears for any app that is not from the Play Store.
5. Open **Team Swim Meet Coach Timer**. It asks for permissions only when you use a feature that needs one: *Nearby devices* for Bluetooth sharing, *Camera* for scanning the join QR code.

<details>
<summary><b>It won't install? Common fixes</b></summary>

- **I can't find the "allow unknown apps" setting.** Go to **Settings > Apps > Special app access > Install unknown apps** (on some phones: **Settings > Security > Install unknown apps**), pick the app you downloaded with (Chrome or Files) and switch on **Allow from this source**.
- **Samsung phones: "Blocked by Auto Blocker".** Open **Settings > Security and privacy > Auto Blocker** and turn off the option that blocks installs from unauthorised sources (or turn Auto Blocker off), install the app, then turn it back on.
- **Play Protect blocks it with no "Install anyway" button.** Tap **More details** first, the button is underneath. If your phone is managed by a school or employer, its policy may forbid installing apps from outside the Play Store; use a personal phone.
- **"App not installed".** Most often: not enough storage; or you already have a copy that was built and signed by someone else, so Android refuses to replace it. Uninstall the old copy first (this removes its saved times) and install again. If your phone is older than Android 10 this version will not run.
- **The file won't open, or it opened as a zip or text.** The download may have been interrupted or renamed. Delete it and download again; the name must end in `.apk`.
- **Want to check the file is genuine?** The release notes list its SHA-256 checksum. You can compare it with the one your phone's file manager or a checksum app reports.
</details>

## How it works

1. **Open the app.** It comes with a demo "Test Meet" of made-up swimmers so you can try everything. To use your own team, see [Load your team](#load-your-team) below.
2. **Pick the event.** On the **Events** tab tap an event, or use the arrows at the top of the **Time** tab. You see the swimmers listed for it.
3. **Start.** At the horn press the big green **START** button, or press a **volume key** (the app captures the volume keys so no volume pop-up appears; try it and the "Last key seen" line at the bottom of the Time tab confirms the phone is receiving it).
4. **Individual race:** tap (or press the key) when the swimmer finishes. **STOP** records the time.
5. **Relay:** tap each time a swimmer touches. The screen shows whose leg it is and who is next. Each tap records that swimmer's 50. The last tap is the finish.
6. **Longer individual races (100m and over):** before you start, press **50m splits: OFF** to switch it **ON**, and tap at every 50m. The switch stays as you left it for the next events.
7. **Note the place.** Under "Our place" press 1 to 8 for where you think the team finished.
8. **Next event** with the button, then repeat. Everything is saved on the phone as you go, and a **Recent times** list under the timer lets you scroll back when someone asks for a result.
9. **Export.** On the **Results** tab share **Excel (.xlsx)**, **PDF** or **CSV**, or copy everything as text. Files are also saved to Downloads/SwimTimer.

### If something goes wrong

- **Tapped by accident?** Each tap is listed. Press **Void** on it. A tap less than 15 seconds after the previous counted one is shown as *"Ignored: too soon"* because nobody swims 50m that fast; it is logged but not counted, and you can press **Use this** if it was the real one.
- **Started late or early?** Press **Is start** on the tap that really was the start. Earlier taps are ignored and you can undo the move.
- **Last counted tap wasn't the finish?** The extra tap shows as *"Extra tap (not counted)"*: press **Use instead**.
- **Wrong swimmer or a substitute?** Tap the swimmer's name (it has a pencil). A list shows likely swaps first (same gender and age group), or type a name that isn't listed. Relays also let you swap the order.
- **Timed the wrong event?** **Re-time event** starts again (the earlier attempt is kept and noted), or **Discard run** removes it.
- **Erase everything** needs a typed confirmation and keeps a backup you can restore.

### Load your team

1. On the **Events** tab press **Share entry template**. It saves a small text file of the current list.
2. Edit the swimmers, or send the file to an AI assistant with a photo of the updated team sheet and ask it to return the same file with the swimmers changed. See [docs/ENTRY-LIST-FORMAT.md](docs/ENTRY-LIST-FORMAT.md).
3. Press **Import a new list…**, paste the text, **Check list**, then **Use this list**. (Using a new list clears times already recorded, with a backup you can restore from the Results tab.)

### Sharing with other coaches (experimental, Android to Android)

On the timing phone open **Results > Start sharing** and show the QR code. On each coach's phone open the **Follow** tab and **Scan QR code** (or type the 16-character code). Coaches then see results with no internet, view only; they refresh by opening the app, turning the screen on, or pressing **Sync now**. Keep the app open on the timing phone. Details and limits: [docs/BLUETOOTH.md](docs/BLUETOOTH.md).

## Everything it does

- Volume-key (or on-screen) timing with no volume pop-up. Individual events stop on the next tap; relays record one tap per changeover.
- The 15-second sanity rule, voiding, "is start", "use instead" and re-time, so a stray tap is a fix and not a disaster.
- Optional 50m splits for individual events of 100m and over.
- Finish place (1 to 8) per race, and a Recent times list.
- Swimmer swaps ranked by likelihood, or typed names; import a whole entry list; export a template of the current one.
- Excel, PDF (a styled table) and CSV export. Every export links back to this project.
- Works fully offline. Optional Bluetooth sharing between Android phones (experimental), and an optional live web page you host yourself (experimental, see [live-web/README.md](live-web/README.md)).

## Build it yourself (developers)

You need a JDK (17 or newer), the Android SDK **platform 34** and **build-tools 34.0.0** (the command-line tools are enough), on Windows. In PowerShell:

```powershell
$env:SWIM_SDK = "C:\path\to\android-sdk"      # folder containing platforms\ and build-tools\
cd android
powershell -ExecutionPolicy Bypass -File build.ps1
```

This produces `android/TeamSwimMeetCoachTimer.apk`, signed with a key it creates next to the script (`swim.keystore`, git-ignored). To update an install you already have, copy that install's keystore over as `swim.keystore` first, otherwise Android will refuse the update. The app itself is one file, `web/index.html`, wrapped in a small native shell (`android/src`). It also runs in an ordinary browser (tap-to-time, import and file downloads work; volume keys, Bluetooth and the share sheet need the Android app). Build scripts for other systems, and ports to other platforms, would be very welcome.

## Privacy

No accounts, no ads, **no analytics or tracking**. The app does not phone home. It only uses the internet if you switch on the optional live web page. Swimmers are often children: keep real entry lists and screenshots of real swimmers out of public places, and never commit them here.

## Contributing and licence

Issues and pull requests are welcome, see [CONTRIBUTING.md](CONTRIBUTING.md). If you find it useful, a star or a short note in an issue saying which league or club you time for is lovely to see.

Licensed under the **GNU General Public License v3.0 or later** (see [LICENSE](LICENSE)). In short: use it, change it and share it freely, but if you distribute a modified version you must publish your source under the same licence. Bundled third-party code is listed in [THIRD_PARTY.md](THIRD_PARTY.md).

<sub>Keywords: swim coach timer, team swim meet timing, swim meet stopwatch, swim gala, relay split timer, club swimming league, age group relays, Arena League, North Lancs League, Microleague, Diddyleague, open source, Android, offline, Bluetooth LE.</sub>
