# Contributing

Team Swim Meet Coach Timer is free software (GPL-3.0-or-later). By sending a change you agree it is released under the same licence.

- Small, focused pull requests are easiest to review. Please say what you tested and on which phone.
- **No real swimmer data, ever**: names, times, photos or screenshots of real children. Use the made-up "Sample" swimmers in `examples/`.
- Never commit signing keys (`*.keystore`), live-page keys or `swim-live-config.json`. They are in `.gitignore`; keep it that way.
- The app is intentionally a single HTML file with no frameworks and no network calls of its own (the live web page and Bluetooth sharing are opt-in). Please keep it that way.
- If you fork and publish a modified version, the licence requires you to publish your source under the same licence.
