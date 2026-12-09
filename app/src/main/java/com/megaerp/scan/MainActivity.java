package com.megaerp.scan;

import android.Manifest;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * MEGA Scan: shows the MEGA ERP mobile scanner page (served by the MEGA ERP computer on the same Wi-Fi)
 * inside a WebView, with the camera allowed. It only talks to computers on the local network (192.168.x.x, 10.x.x.x, 172.16-31.x.x).
 */
public class MainActivity extends Activity {

    private static final String ASSET_START = "file:///android_asset/start.html";
    /** The screen files are downloaded from here (GitHub Pages) and kept on the phone, so they work without internet too. */
    private static final String UI_BASE = "https://rehmantime201921-debug.github.io/ERP-Scanner/";
    private static final String[] UI_FILES = {"start.html", "zxing.min.js"};

    private File uiDir() {
        return new File(getFilesDir(), "ui");
    }

    /** Downloaded screen if present, else the one built into the app. */
    private String startUrl() {
        File f = new File(uiDir(), "start.html"), z = new File(uiDir(), "zxing.min.js");
        return (f.exists() && z.exists()) ? Uri.fromFile(f).toString() : ASSET_START;
    }

    private boolean isLocalUi(String u) {
        return u != null && (u.startsWith("file:///android_asset/") || u.startsWith(Uri.fromFile(uiDir()).toString()));
    }

    /** True when the file on the server has the same size as ours (cheap check, so the big zxing file is not downloaded every launch). */
    private static boolean sameSize(String u, long len) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setRequestMethod("HEAD");
            c.setRequestProperty("Accept-Encoding", "identity");
            c.setConnectTimeout(6000);
            c.setReadTimeout(8000);
            c.setUseCaches(false);
            return c.getResponseCode() == 200 && c.getContentLengthLong() == len;
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] fetch(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(6000);
        c.setReadTimeout(15000);
        c.setUseCaches(false);
        if (c.getResponseCode() != 200) throw new Exception("http " + c.getResponseCode());
        InputStream in = c.getInputStream();
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = in.read(b)) > 0) o.write(b, 0, n);
        in.close();
        return o.toByteArray();
    }

    /** Checks GitHub for newer screen files. Silent when there is no internet. Applies the new screen when it is shown next. */
    private void updateUi() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    boolean changed = false;
                    File dir = uiDir();
                    dir.mkdirs();
                    long t = System.currentTimeMillis();
                    byte[][] got = new byte[UI_FILES.length][];
                    for (int i = 0; i < UI_FILES.length; i++) {
                        File lf = new File(dir, UI_FILES[i]);
                        if (i == 1 && lf.exists() && lf.length() > 10000 && sameSize(UI_BASE + UI_FILES[i], lf.length())) {
                            continue; // zxing unchanged: keep the saved copy
                        }
                        got[i] = fetch(UI_BASE + UI_FILES[i] + "?t=" + t);
                        int min = i == 0 ? 1000 : 10000;
                        if (got[i].length < min) return; // broken upload: keep what we have
                        if (i == 0 && !new String(got[i], "UTF-8").contains("MEGA Scan")) return;
                    }
                    for (int i = 0; i < UI_FILES.length; i++) {
                        if (got[i] == null) continue;
                        File f = new File(dir, UI_FILES[i]);
                        boolean same = false;
                        if (f.exists() && f.length() == got[i].length) {
                            byte[] old = new byte[(int) f.length()];
                            java.io.FileInputStream fi = new java.io.FileInputStream(f);
                            int off = 0, r;
                            while (off < old.length && (r = fi.read(old, off, old.length - off)) > 0) off += r;
                            fi.close();
                            same = java.util.Arrays.equals(old, got[i]);
                        }
                        if (same) continue;
                        File tmp = new File(dir, UI_FILES[i] + ".tmp");
                        FileOutputStream fo = new FileOutputStream(tmp);
                        fo.write(got[i]);
                        fo.close();
                        if (!tmp.renameTo(f)) {
                            f.delete();
                            tmp.renameTo(f);
                        }
                        changed = true;
                    }
                    if (changed) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                String u = wv.getUrl();
                                if (u != null && u.startsWith("file:")) wv.loadUrl(startUrl());
                            }
                        });
                    }
                } catch (Exception e) {
                    // no internet or GitHub not reachable: ignore
                }
            }
        }).start();
    }
    private static final Pattern LAN = Pattern.compile(
            "^(10\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}"
                    + "|192\\.168\\.\\d{1,3}\\.\\d{1,3}"
                    + "|172\\.(1[6-9]|2\\d|3[01])\\.\\d{1,3}\\.\\d{1,3}"
                    + "|169\\.254\\.\\d{1,3}\\.\\d{1,3})$");

    private WebView wv;
    private SharedPreferences sp;
    private PermissionRequest pending;

    private volatile String scanState = "";

    private static String join(List<String> l) {
        StringBuilder b = new StringBuilder();
        for (String x : l) {
            if (b.length() > 0) b.append(',');
            b.append(x);
        }
        return b.toString();
    }

    /** Looks for an open MEGA ERP scanner port on the /24 of each private address of this phone. */
    private static List<String> findComputers(int port) {
        final List<String> found = Collections.synchronizedList(new ArrayList<String>());
        final int pt = port;
        try {
            List<String> own = new ArrayList<String>();
            List<String> prefixes = new ArrayList<String>();
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en != null && en.hasMoreElements()) {
                NetworkInterface ni = en.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                Enumeration<InetAddress> ad = ni.getInetAddresses();
                while (ad.hasMoreElements()) {
                    InetAddress a = ad.nextElement();
                    if (!(a instanceof Inet4Address)) continue;
                    String h = a.getHostAddress();
                    if (!lanHost(h) || h.startsWith("169.254.")) continue;
                    own.add(h);
                    String pre = h.substring(0, h.lastIndexOf('.') + 1);
                    if (!prefixes.contains(pre)) prefixes.add(pre);
                }
            }
            ExecutorService ex = Executors.newFixedThreadPool(120);
            for (String pre : prefixes) {
                for (int i = 1; i < 255; i++) {
                    final String h = pre + i;
                    if (own.contains(h)) continue;
                    ex.execute(new Runnable() {
                        @Override
                        public void run() {
                            Socket so = new Socket();
                            try {
                                so.connect(new InetSocketAddress(h, pt), 400);
                                found.add(h);
                            } catch (Exception e) {
                                // not here
                            } finally {
                                try { so.close(); } catch (Exception e) { }
                            }
                        }
                    });
                }
            }
            ex.shutdown();
            ex.awaitTermination(12, TimeUnit.SECONDS);
        } catch (Exception e) {
            // ignore
        }
        List<String> r = new ArrayList<String>(found);
        Collections.sort(r);
        return r;
    }

    private static boolean lanHost(String h) {
        return h != null && LAN.matcher(h).matches();
    }

    /** Only https pages of computers on the local network are allowed. */
    private static boolean okUrl(String u) {
        try {
            Uri x = Uri.parse(u);
            return "https".equals(x.getScheme()) && lanHost(x.getHost());
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        sp = getSharedPreferences("mega_scan", MODE_PRIVATE);

        wv = new WebView(this);
        wv.setBackgroundColor(Color.parseColor("#eef1f6"));
        getWindow().setStatusBarColor(Color.parseColor("#14264d"));
        setContentView(wv);

        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);

        wv.addJavascriptInterface(new Bridge(), "MegaApp");

        wv.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedSslError(WebView v, SslErrorHandler h, SslError e) {
                // The MEGA ERP computer makes its own certificate: accept it, but only for local network addresses.
                if (okUrl(e.getUrl())) h.proceed();
                else h.cancel();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                return !(isLocalUi(u) || okUrl(u));
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame() && !r.getUrl().toString().startsWith("file:")) {
                    CharSequence d = e.getDescription();
                    v.loadUrl(startUrl() + "?err=" + Uri.encode(d == null ? "" : d.toString()));
                }
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (Build.VERSION.SDK_INT < 23
                                || checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            r.grant(r.getResources());
                        } else {
                            pending = r;
                            requestPermissions(new String[]{Manifest.permission.CAMERA}, 7);
                        }
                    }
                });
            }
        });

        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 7);
        }

        String last = sp.getString("url", "");
        if (okUrl(last)) openWhenReachable(last);
        else wv.loadUrl(startUrl());
        updateUi();
    }

    /**
     * The saved computer is opened only if it answers within 1.5 seconds. If the computer is off or on another network,
     * the connect screen opens at once (before, the WebView waited for a long time-out and the app looked stuck).
     */
    private void openWhenReachable(final String u) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                Socket so = new Socket();
                try {
                    Uri x = Uri.parse(u);
                    int port = x.getPort() > 0 ? x.getPort() : 443;
                    so.connect(new InetSocketAddress(x.getHost(), port), 1500);
                    ok = true;
                } catch (Exception e) {
                    ok = false;
                } finally {
                    try { so.close(); } catch (Exception e) { }
                }
                final boolean reach = ok;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || wv == null) return;
                        wv.loadUrl(reach ? u : startUrl());
                    }
                });
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        boolean ok = res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED;
        if (pending != null) {
            if (ok) pending.grant(pending.getResources());
            else pending.deny();
            pending = null;
        }
    }

    @Override
    public void onBackPressed() {
        String u = wv.getUrl();
        if (u != null && !u.startsWith("file:")) {
            wv.loadUrl(startUrl()); // from the scanner page, Back goes to the connect screen
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (wv != null) wv.destroy();
        super.onDestroy();
    }

    /** Used by start.html to remember the computer address. */
    private class Bridge {
        @JavascriptInterface
        public String last() {
            return sp.getString("url", "");
        }

        @JavascriptInterface
        public void save(String u) {
            if (okUrl(u)) sp.edit().putString("url", u).apply();
        }

        /** Starts a background search for MEGA ERP computers on every local network of the phone (Wi-Fi, USB cable, hotspot). */
        @JavascriptInterface
        public void startScan(final int port) {
            scanState = "";
            new Thread(new Runnable() {
                @Override
                public void run() {
                    scanState = "done:" + join(findComputers(port <= 0 ? 8780 : port));
                }
            }).start();
        }

        /** "" while searching, "done:ip,ip" when finished. */
        @JavascriptInterface
        public String scanResult() {
            return scanState;
        }

        @JavascriptInterface
        public void forget() {
            sp.edit().remove("url").apply();
        }
    }
}
