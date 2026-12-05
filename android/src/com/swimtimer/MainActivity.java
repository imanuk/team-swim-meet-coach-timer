// SPDX-License-Identifier: GPL-3.0-or-later
package com.swimtimer;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.webkit.PermissionRequest;
import java.util.ArrayList;
import android.content.ContentValues;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private WebView web;
    private volatile boolean passVolume = false;
    private Ble ble;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        ble = new Ble(this, new Ble.Js() { public void run(String c) { js(c); } });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(new Runnable() { public void run() {
                    if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) r.grant(r.getResources());
                    else r.deny();
                } });
            }
        });
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.loadUrl("file:///android_asset/index.html");
    }

    /** Sees volume keys first. If passVolume is true the key still changes the volume as normal. */
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int c = e.getKeyCode();
        if (c == KeyEvent.KEYCODE_VOLUME_UP || c == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
                final String n = c == KeyEvent.KEYCODE_VOLUME_UP ? "VolumeUp" : "VolumeDown";
                web.evaluateJavascript("window.nativeTap&&nativeTap('" + n + "')", null);
            }
            // Always consume the key so Android shows no volume dialog.
            // If the user wants volume to still change, adjust it silently (flags = 0 means no UI).
            if (passVolume && e.getAction() == KeyEvent.ACTION_DOWN) {
                AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                    c == KeyEvent.KEYCODE_VOLUME_UP ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, 0);
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    private String[] blePermList() {
        if (Build.VERSION.SDK_INT >= 31)
            return new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE};
        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private boolean ask(String[] want, int code) {
        ArrayList<String> miss = new ArrayList<String>();
        for (String p : want) if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) miss.add(p);
        if (miss.isEmpty()) return true;
        requestPermissions(miss.toArray(new String[0]), code);
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        boolean ok = res.length > 0;
        for (int r : res) if (r != PackageManager.PERMISSION_GRANTED) ok = false;
        js("window.onPerm&&onPerm(" + code + "," + ok + ")");
    }

    @Override
    public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) js("window.onAppFocus&&onAppFocus()");
    }

    @Override
    public void onBackPressed() { /* ignore: avoids closing the app mid-race */ }

    private void toast(final String m) {
        runOnUiThread(new Runnable() { public void run() { Toast.makeText(MainActivity.this, m, Toast.LENGTH_LONG).show(); } });
    }

    private void js(final String code) {
        runOnUiThread(new Runnable() { public void run() { web.evaluateJavascript(code, null); } });
    }

    private class Bridge {
        @JavascriptInterface
        public void setPassVolume(boolean v) { passVolume = v; }

        /** Opens the project page in the browser. Only github.com links are allowed. */
        @JavascriptInterface
        public void openUrl(final String url) {
            if (url == null || !url.startsWith("https://github.com/")) return;
            runOnUiThread(new Runnable() { public void run() {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ex) { toast("No browser found"); }
            } });
        }

        /** code 1 = Bluetooth permissions, 2 = camera. Returns true if already granted, else asks and calls window.onPerm(code, ok). */
        @JavascriptInterface
        public boolean perm(final int code) {
            final boolean[] r = new boolean[1];
            final java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
            runOnUiThread(new Runnable() { public void run() {
                r[0] = code == 2 ? ask(new String[]{Manifest.permission.CAMERA}, 2) : ask(blePermList(), 1);
                l.countDown();
            } });
            try { l.await(); } catch (InterruptedException e) { }
            return r[0];
        }

        @JavascriptInterface
        public String bleHostStart(String code) { return ble.hostStart(code); }

        @JavascriptInterface
        public void bleHostStop() { ble.hostStop(); }

        @JavascriptInterface
        public void bleHostPublish(String json) { ble.hostPublish(json); }

        @JavascriptInterface
        public void bleSync(String code, int lastVersion, boolean force) { ble.sync(code, lastVersion, force); }

        @JavascriptInterface
        public void shareFile(String name, String mime, String b64) {
            try {
                byte[] data = Base64.decode(b64, Base64.DEFAULT);
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, "Download/SwimTimer");
                final Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("could not create file");
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(data);
                os.close();
                final String fm = mime;
                runOnUiThread(new Runnable() { public void run() {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType(fm);
                    i.putExtra(Intent.EXTRA_STREAM, uri);
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(i, "Share times"));
                } });
                toast("Saved to Downloads/SwimTimer");
            } catch (Exception ex) {
                toast("Could not save file: " + ex.getMessage());
            }
        }

        @JavascriptInterface
        public void postJson(final String url, final String key, final String body, final String cbId) {
            new Thread(new Runnable() { public void run() {
                int code = 0; String text = "";
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                    c.setRequestMethod("POST");
                    c.setConnectTimeout(10000);
                    c.setReadTimeout(12000);
                    c.setDoOutput(true);
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setRequestProperty("X-Live-Key", key);
                    OutputStream os = c.getOutputStream();
                    os.write(body.getBytes("UTF-8"));
                    os.close();
                    code = c.getResponseCode();
                    java.io.InputStream is = code >= 400 ? c.getErrorStream() : c.getInputStream();
                    if (is != null) {
                        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                        byte[] buf = new byte[4096]; int n;
                        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
                        text = bo.toString("UTF-8");
                    }
                    c.disconnect();
                } catch (Exception ex) {
                    text = "{\"ok\":false,\"error\":" + org.json.JSONObject.quote(String.valueOf(ex.getMessage())) + "}";
                }
                js("window.onPostResult&&onPostResult(" + org.json.JSONObject.quote(cbId) + "," + code + "," + org.json.JSONObject.quote(text) + ")");
            } }).start();
        }
    }
}
