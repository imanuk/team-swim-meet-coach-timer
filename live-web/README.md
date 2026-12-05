# Live web page (experimental, optional)

The app can push results to a small PHP receiver on ordinary shared hosting; phones then poll a static page. It is opt-in and off by default. The receiver here is **lightly reviewed but not yet tested against a real server**, so test with fake data first.

- `update.php`: receives results (checks a secret key hash, whitelists and clamps every field, writes JSON atomically).
- `viewer.html`: the public page (`noindex`), polls every few seconds.
- `htaccess.txt`: becomes `.htaccess` (no caching of data, blocks the key file).
- `build-live.js`: `node build-live.js https://your-site.example/swim/` creates `swim-live/` (upload its contents) and `swim-live-config.json` (url + key: keep private, never upload, never commit).

Children's names and times are public on that page. Use a separate folder and key per team, keep the wipe button handy, and only switch publishing on deliberately.
