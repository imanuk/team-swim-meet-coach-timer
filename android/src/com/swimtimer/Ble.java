// SPDX-License-Identifier: GPL-3.0-or-later
package com.swimtimer;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.le.AdvertiseCallback;
import android.bluetooth.le.AdvertiseData;
import android.bluetooth.le.AdvertiseSettings;
import android.bluetooth.le.BluetoothLeAdvertiser;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * View-only sharing between Android phones, no internet and no pairing.
 *
 * Host: advertises a tiny connectable BLE beacon (service data = 4-byte key tag, 2-byte version, 2-byte L2CAP PSM)
 *       and listens on an insecure LE L2CAP channel. Each client that connects is sent one encrypted snapshot and closed.
 * Viewer: scans (only when asked) for the beacon with the matching tag, compares the version, and only if it changed
 *       opens the L2CAP channel, reads the snapshot, disconnects. The radio is on for a second or two per sync.
 * The join code (from the QR) never travels over the air: it derives an AES-GCM key and the 4-byte beacon tag.
 */
class Ble {
    interface Js { void run(String code); }

    static final ParcelUuid SVC = ParcelUuid.fromString("0000a5e1-0000-1000-8000-00805f9b34fb");
    private static final int MAX_PAYLOAD = 400000;

    private final Context ctx;
    private final Js js;
    private final BluetoothAdapter ad;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SecureRandom rnd = new SecureRandom();

    // host state
    private volatile boolean hosting = false;
    private BluetoothServerSocket server;
    private BluetoothLeAdvertiser adv;
    private AdvertiseCallback advCb;
    private volatile byte[] payload = new byte[0];
    private volatile int version = 0, psm = 0, served = 0;
    private byte[] hostTag;
    private SecretKeySpec hostKey;
    private final Runnable advLater = new Runnable() { public void run() { advertise(); } };

    // viewer state
    private final AtomicBoolean syncing = new AtomicBoolean(false);

    Ble(Context c, Js js) {
        this.ctx = c; this.js = js;
        BluetoothManager m = (BluetoothManager) c.getSystemService(Context.BLUETOOTH_SERVICE);
        this.ad = m == null ? null : m.getAdapter();
    }

    private void emit(String kind, String a, String b) {
        js.run("window.onBle&&onBle(" + JSONObject.quote(kind) + "," + JSONObject.quote(a) + "," + JSONObject.quote(b == null ? "" : b) + ")");
    }

    private static byte[] sha(String s) throws Exception {
        return MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));
    }

    private static String norm(String code) {
        return code == null ? "" : code.toUpperCase().replaceAll("[^A-Z0-9]", "");
    }

    /* ---------------- host ---------------- */

    String hostStart(String code) {
        try {
            if (ad == null) return "This phone has no Bluetooth.";
            if (!ad.isEnabled()) return "Turn Bluetooth on first.";
            code = norm(code);
            if (code.length() < 12) return "Bad code.";
            hostStop();
            byte[] h = sha("swt1|" + code);
            hostKey = new SecretKeySpec(h, 0, 16, "AES");
            hostTag = new byte[]{h[16], h[17], h[18], h[19]};
            server = ad.listenUsingInsecureL2capChannel();
            psm = server.getPsm();
            hosting = true;
            served = 0;
            version = rnd.nextInt(65536); // new host session: viewers must not mistake it for the old one
            final BluetoothServerSocket srv = server;
            Thread t = new Thread(new Runnable() { public void run() { acceptLoop(srv); } });
            t.setDaemon(true); t.start();
            advertise();
            return "ok";
        } catch (Throwable ex) {
            hosting = false;
            return "Could not start: " + ex.getMessage();
        }
    }

    void hostStop() {
        hosting = false;
        main.removeCallbacks(advLater);
        try { if (adv != null && advCb != null) adv.stopAdvertising(advCb); } catch (Throwable e) { }
        adv = null;
        try { if (server != null) server.close(); } catch (Throwable e) { }
        server = null;
    }

    boolean isHosting() { return hosting; }

    void hostPublish(String json) {
        try {
            if (!hosting) return;
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            GZIPOutputStream gz = new GZIPOutputStream(bo);
            gz.write(json.getBytes("UTF-8"));
            gz.close();
            byte[] iv = new byte[12];
            rnd.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, hostKey, new GCMParameterSpec(128, iv));
            byte[] ct = c.doFinal(bo.toByteArray());
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            payload = out;
            version = (version + 1) & 0xFFFF;
            main.removeCallbacks(advLater);
            main.postDelayed(advLater, 1200); // batch bursts of taps into one beacon update
            emit("host", "published", String.valueOf(out.length));
        } catch (Throwable ex) {
            emit("host", "error", "publish: " + ex.getMessage());
        }
    }

    private void advertise() {
        try {
            if (!hosting || ad == null) return;
            try { if (adv != null && advCb != null) adv.stopAdvertising(advCb); } catch (Throwable e) { }
            byte[] sd = new byte[8];
            System.arraycopy(hostTag, 0, sd, 0, 4);
            sd[4] = (byte) (version >> 8); sd[5] = (byte) version;
            sd[6] = (byte) (psm >> 8); sd[7] = (byte) psm;
            AdvertiseData d = new AdvertiseData.Builder().setIncludeDeviceName(false).setIncludeTxPowerLevel(false).addServiceData(SVC, sd).build();
            AdvertiseSettings st = new AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_POWER)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
                .setConnectable(true).setTimeout(0).build();
            adv = ad.getBluetoothLeAdvertiser();
            if (adv == null) { emit("host", "error", "This phone cannot advertise over Bluetooth LE."); return; }
            advCb = new AdvertiseCallback() {
                @Override public void onStartSuccess(AdvertiseSettings s) { emit("host", "advertising", String.valueOf(version)); }
                @Override public void onStartFailure(int code) { emit("host", "error", "advertise failed (" + code + ")"); }
            };
            adv.startAdvertising(st, d, advCb);
        } catch (Throwable ex) {
            emit("host", "error", "advertise: " + ex.getMessage());
        }
    }

    private void acceptLoop(BluetoothServerSocket srv) {
        while (hosting) {
            try {
                final BluetoothSocket s = srv.accept();
                Thread t = new Thread(new Runnable() { public void run() { serve(s); } });
                t.setDaemon(true); t.start();
            } catch (Throwable ex) {
                if (hosting) emit("host", "error", "accept: " + ex.getMessage());
                return;
            }
        }
    }

    private void serve(final BluetoothSocket s) {
        try {
            byte[] p = payload;
            DataOutputStream o = new DataOutputStream(s.getOutputStream());
            o.writeInt(p.length);
            o.write(p);
            o.flush();
            served++;
            emit("host", "served", String.valueOf(served));
            // let the viewer read everything and close first; never hang around
            new Thread(new Runnable() { public void run() {
                try { Thread.sleep(6000); } catch (Throwable e) { }
                try { s.close(); } catch (Throwable e) { }
            } }).start();
            try { s.getInputStream().read(); } catch (Throwable e) { }
        } catch (Throwable ex) {
            // viewer went away: fine
        } finally {
            try { s.close(); } catch (Throwable e) { }
        }
    }

    /* ---------------- viewer ---------------- */

    void sync(String code, final int lastVersion, final boolean force) {
        if (!syncing.compareAndSet(false, true)) { emit("sync", "busy", ""); return; }
        final String cc = norm(code);
        Thread t = new Thread(new Runnable() { public void run() {
            try { doSync(cc, lastVersion, force); }
            catch (Throwable ex) { emit("sync", "error", String.valueOf(ex.getMessage())); }
            finally { syncing.set(false); }
        } });
        t.setDaemon(true); t.start();
    }

    private void doSync(String code, int lastVersion, boolean force) throws Exception {
        if (ad == null) { emit("sync", "error", "This phone has no Bluetooth."); return; }
        if (!ad.isEnabled()) { emit("sync", "error", "Turn Bluetooth on."); return; }
        if (code.length() < 12) { emit("sync", "error", "Bad code."); return; }
        byte[] h = sha("swt1|" + code);
        SecretKeySpec key = new SecretKeySpec(h, 0, 16, "AES");
        byte[] data = new byte[8], mask = new byte[8];
        for (int i = 0; i < 4; i++) { data[i] = h[16 + i]; mask[i] = (byte) 0xFF; }
        BluetoothLeScanner sc = ad.getBluetoothLeScanner();
        if (sc == null) { emit("sync", "error", "Bluetooth scanner unavailable."); return; }
        final CountDownLatch got = new CountDownLatch(1);
        final BluetoothDevice[] dev = new BluetoothDevice[1];
        final int[] meta = new int[2]; // version, psm
        ScanCallback cb = new ScanCallback() {
            @Override public void onScanResult(int type, ScanResult r) {
                if (r.getScanRecord() == null) return;
                byte[] sd = r.getScanRecord().getServiceData(SVC);
                if (sd == null || sd.length < 8 || dev[0] != null) return;
                dev[0] = r.getDevice();
                meta[0] = ((sd[4] & 0xFF) << 8) | (sd[5] & 0xFF);
                meta[1] = ((sd[6] & 0xFF) << 8) | (sd[7] & 0xFF);
                got.countDown();
            }
            @Override public void onScanFailed(int code) { emit("sync", "error", "scan failed (" + code + ")"); got.countDown(); }
        };
        List<ScanFilter> fl = new ArrayList<ScanFilter>();
        fl.add(new ScanFilter.Builder().setServiceData(SVC, data, mask).build());
        ScanSettings ss = new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build();
        emit("sync", "scanning", "");
        sc.startScan(fl, ss, cb);
        got.await(8, TimeUnit.SECONDS);
        try { sc.stopScan(cb); } catch (Throwable e) { }
        if (dev[0] == null) { emit("sync", "notfound", ""); return; }
        if (!force && meta[0] == lastVersion) { emit("sync", "same", String.valueOf(meta[0])); return; }
        emit("sync", "connecting", "");
        final BluetoothSocket s = dev[0].createInsecureL2capChannel(meta[1]);
        final AtomicBoolean done = new AtomicBoolean(false);
        Thread guard = new Thread(new Runnable() { public void run() {
            try { Thread.sleep(12000); } catch (Throwable e) { }
            if (!done.get()) { try { s.close(); } catch (Throwable e) { } }
        } });
        guard.setDaemon(true); guard.start();
        byte[] p;
        try {
            s.connect();
            DataInputStream in = new DataInputStream(s.getInputStream());
            int n = in.readInt();
            if (n < 0 || n > MAX_PAYLOAD) throw new Exception("bad size");
            p = new byte[n];
            in.readFully(p);
        } finally {
            done.set(true);
            try { s.close(); } catch (Throwable e) { }
        }
        if (p.length < 13) { emit("sync", "error", "empty snapshot (host has not published yet)"); return; }
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, p, 0, 12));
        byte[] gz = c.doFinal(p, 12, p.length - 12);
        GZIPInputStream gi = new GZIPInputStream(new ByteArrayInputStream(gz));
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int k;
        while ((k = gi.read(buf)) > 0) bo.write(buf, 0, k);
        emit("data", String.valueOf(meta[0]), bo.toString("UTF-8"));
    }
}
