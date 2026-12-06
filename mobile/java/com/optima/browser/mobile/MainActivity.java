package com.optima.browser.mobile;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final String START_URL = "file:///android_asset/start.html";
    private static final String KEY_ADBLOCK = "adblock";
    private static final String KEY_HTTPS = "forced_https";
    private static final String KEY_FORCE_DARK = "force_dark";
    private static final String KEY_ENGINE = "engine";
    private static final String KEY_HISTORY = "history";
    private static final String KEY_BOOKMARKS = "bookmarks";

    private LinearLayout topBar;
    private EditText urlBar;
    private ProgressBar progress;
    private FrameLayout container;
    private LinearLayout bottomBar;
    private TextView btnTabs;

    private final List<Tab> tabs = new ArrayList<>();
    private int current = -1;
    private long lastBlockSnapshot = 0;

    private static class Tab {
        WebView view;
        String title = "Нова вкладка";
        boolean atStart = true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        buildUi();
        if (savedInstanceState == null) {
            onNewIntent(getIntent());
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String url = null;
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())) {
            Uri data = intent.getData();
            if (data != null) url = data.toString();
        }
        if (url != null) {
            newTab();
            navigate(current().view, upgrade(url));
            current().atStart = false;
        } else if (!restoreSession()) {
            newTab();
        }
    }

    private boolean restoreSession() {
        List<Store.Item> session = Store.loadList(this, "session_tabs");
        if (session.isEmpty()) return false;
        int count = Math.min(session.size(), 10);
        for (int i = 0; i < count; i++) {
            newTab();
            String u = upgrade(session.get(i).url);
            current().atStart = false;
            current().view.loadUrl(u);
        }
        return true;
    }

    private Tab current() {
        return tabs.get(current);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private WebView createWebView() {
        WebView web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setGeolocationEnabled(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        applyForceDark(s);
        web.setBackgroundColor(0xFF0E1220);
        web.setWebViewClient(new OptimaClient());
        web.setWebChromeClient(new OptimaChrome());
        web.setDownloadListener((url, ua, cd, mime, len) -> enqueueDownload(url, cd));
        web.addJavascriptInterface(new OptimaBridge(), "Optima");
        CookieManager.getInstance().setAcceptCookie(true);
        return web;
    }

    private void applyForceDark(WebSettings s) {
        try {
            if (Store.getBool(this, KEY_FORCE_DARK, true)) {
                if (Build.VERSION.SDK_INT >= 33) {
                    s.setAlgorithmicDarkeningAllowed(true);
                } else if (Build.VERSION.SDK_INT >= 29) {
                    s.setForceDark(WebSettings.FORCE_DARK_ON);
                }
            } else if (Build.VERSION.SDK_INT >= 33) {
                s.setAlgorithmicDarkeningAllowed(false);
            } else if (Build.VERSION.SDK_INT >= 29) {
                s.setForceDark(WebSettings.FORCE_DARK_OFF);
            }
        } catch (Exception ignored) {
        }
    }

    private void buildUi() {
        int pad = dp(10);

        urlBar = new EditText(this);
        urlBar.setSingleLine(true);
        urlBar.setHint("Пошук або адреса");
        urlBar.setTextColor(0xFFE8ECF6);
        urlBar.setHintTextColor(0xFF8A93A8);
        urlBar.setBackgroundDrawable(rounded(0xFF1B2136, dp(22)));
        urlBar.setPadding(pad * 2, pad, pad * 2, pad);
        urlBar.setTextSize(15);
        urlBar.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        urlBar.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlBar.setOnEditorActionListener((v, actionId, ev) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || (ev != null && ev.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                goFromBar();
                return true;
            }
            return false;
        });

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.getProgressDrawable().setColorFilter(0xFF35E2D0, android.graphics.PorterDuff.Mode.SRC_IN);
        progress.setVisibility(View.GONE);

        container = new FrameLayout(this);

        TextView btnBack = barButton("◀");
        TextView btnFwd = barButton("▶");
        TextView btnHome = barButton("⌂");
        btnTabs = barButton("1");
        TextView btnMenu = barButton("☰");

        btnBack.setOnClickListener(v -> {
            if (current() != null && current().view.canGoBack()) current().view.goBack();
        });
        btnFwd.setOnClickListener(v -> {
            if (current() != null && current().view.canGoForward()) current().view.goForward();
        });
        btnHome.setOnClickListener(v -> loadStart(current()));
        btnTabs.setOnClickListener(v -> showTabSwitcher());
        btnMenu.setOnClickListener(v -> showMenu(v));

        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(0xFF151A2C);
        topBar.setPadding(dp(8), dp(6), dp(8), dp(6));
        topBar.addView(urlBar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3));
        progressLp.topMargin = dp(0);
        progressLp.bottomMargin = dp(0);

        bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setBackgroundColor(0xFF151A2C);
        bottomBar.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        bottomBar.addView(btnBack, bp);
        bottomBar.addView(btnFwd, bp);
        bottomBar.addView(btnHome, bp);
        bottomBar.addView(btnTabs, bp);
        bottomBar.addView(btnMenu, bp);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(progress, progressLp);
        root.addView(container, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(bottomBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        setContentView(root);
    }

    private TextView barButton(String glyph) {
        TextView t = new TextView(this);
        t.setText(glyph);
        t.setGravity(android.view.Gravity.CENTER);
        t.setTextSize(20);
        t.setTextColor(0xFFE8ECF6);
        return t;
    }

    private android.graphics.drawable.Drawable rounded(int color, float radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void newTab() {
        Tab tab = new Tab();
        tab.view = createWebView();
        tabs.add(tab);
        switchTo(tabs.size() - 1);
        loadStart(tab);
    }

    private void switchTo(int index) {
        if (index < 0 || index >= tabs.size()) return;
        current = index;
        container.removeAllViews();
        Tab tab = tabs.get(index);
        container.addView(tab.view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        btnTabs.setText(String.valueOf(tabs.size()));
        urlBar.setText(tab.atStart ? "" : tab.view.getUrl());
        progress.setVisibility(View.GONE);
    }

    private void closeTab(int index) {
        if (index < 0 || index >= tabs.size()) return;
        Tab tab = tabs.remove(index);
        container.removeAllViews();
        tab.view.stopLoading();
        tab.view.destroy();
        if (tabs.isEmpty()) {
            moveTaskToBack(true);
            newTab();
            return;
        }
        switchTo(Math.max(0, Math.min(current, tabs.size() - 1)));
    }

    private void loadStart(Tab tab) {
        tab.atStart = true;
        tab.title = "Optima";
        urlBar.setText("");
        tab.view.loadUrl(START_URL);
    }

    private void goFromBar() {
        String text = urlBar.getText().toString().trim();
        if (text.isEmpty()) return;
        urlBar.clearFocus();
        String url = resolve(text);
        current().atStart = false;
        navigate(current().view, url);
    }

    private String resolve(String text) {
        if (text.startsWith("http://") || text.startsWith("https://")) {
            return upgrade(text);
        }
        if (text.matches("[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
            return text;
        }
        String first = text.contains(" ") ? text.substring(0, text.indexOf(' ')).toLowerCase() : "";
        Engines.Engine byPrefix = Engines.byPrefix(first);
        if (byPrefix != null) {
            String q = text.substring(first.length()).trim();
            return byPrefix.queryUrl + Uri.encode(q);
        }
        boolean looksLikeUrl = text.contains(".") && !text.contains(" ")
                && text.matches("[^\\s]+\\.[a-zA-Z]{2,}.*");
        if (looksLikeUrl) {
            return upgrade("https://" + text);
        }
        return Engines.byName(Store.getStr(this, KEY_ENGINE, "Bing")).queryUrl + Uri.encode(text);
    }

    private String upgrade(String url) {
        if (!Store.getBool(this, KEY_HTTPS, true)) return url;
        if (!url.startsWith("http://")) return url;
        String lower = url.toLowerCase();
        if (lower.startsWith("http://localhost") || lower.startsWith("http://127.0.0.1")
                || lower.matches("http://(10|192\\.168|172\\.(1[6-9]|2\\d|3[01]))\\..*")
                || lower.startsWith("http://[::1]")) {
            return url;
        }
        return "https://" + url.substring(7);
    }

    private void navigate(WebView web, String url) {
        if (url == null || url.startsWith("intent:") || url.startsWith("mailto:")
                || url.startsWith("tel:") || url.startsWith("market:")) {
            openExternal(url);
            return;
        }
        web.loadUrl(url);
    }

    private void openExternal(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Немає застосунку для цього посилання", Toast.LENGTH_SHORT).show();
        }
    }

    private void enqueueDownload(String url, String contentDisposition) {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            String name = android.webkit.URLUtil.guessFileName(url, contentDisposition, null);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm != null) {
                dm.enqueue(req);
                Toast.makeText(this, "Завантаження: " + name, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            openExternal(url);
        }
    }

    @Override
    public void onBackPressed() {
        Tab tab = current();
        if (tab != null && tab.view.canGoBack()) {
            tab.view.goBack();
        } else {
            moveTaskToBack(true);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveSession();
    }

    @Override
    protected void onDestroy() {
        for (Tab t : tabs) {
            if (t.view != null) t.view.destroy();
        }
        tabs.clear();
        super.onDestroy();
    }

    private void saveSession() {
        List<Store.Item> session = new ArrayList<>();
        for (Tab t : tabs) {
            String u = t.atStart ? START_URL : t.view.getUrl();
            if (u != null && !u.equals(START_URL)) {
                session.add(new Store.Item(t.title, u, System.currentTimeMillis()));
            }
        }
        Store.saveList(this, "session_tabs", session);
        Store.putStr(this, "session_index", String.valueOf(current));
    }

    private class OptimaClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            String url = request.getUrl().toString();
            if (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("file:")) {
                openExternal(url);
                return true;
            }
            if (url.startsWith("http://")) {
                String up = upgrade(url);
                if (!up.equals(url)) {
                    view.loadUrl(up);
                    return true;
                }
            }
            return false;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            if (Store.getBool(MainActivity.this, KEY_ADBLOCK, true)
                    && AdBlocker.isBlocked(request.getUrl().toString())) {
                return new WebResourceResponse("text/plain", "utf-8",
                        new ByteArrayInputStream(new byte[0]));
            }
            return null;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            if (!START_URL.equals(url)) {
                String title = view.getTitle();
                if (title != null && !title.isEmpty()) {
                    Store.addItem(MainActivity.this, KEY_HISTORY, new Store.Item(title, url, System.currentTimeMillis()));
                }
                long delta = AdBlocker.getBlockedCount() - lastBlockSnapshot;
                if (delta > 0) Store.bumpBlockedTotal(MainActivity.this, delta);
                lastBlockSnapshot = AdBlocker.getBlockedCount();
            }
            syncBar(view);
        }
    }

    private class OptimaChrome extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            if (view == current().view) {
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
                progress.setProgress(newProgress);
            }
        }

        @Override
        public void onReceivedTitle(WebView view, String title) {
            for (Tab t : tabs) {
                if (t.view == view) {
                    t.title = title != null && !title.isEmpty() ? title : view.getUrl();
                }
            }
            syncBar(view);
        }
    }

    private void syncBar(WebView view) {
        if (current() != null && view == current().view && !current().atStart) {
            String u = view.getUrl();
            if (u != null) urlBar.setText(u);
        }
    }

    private void showMenu(View anchor) {
        PopupMenu m = new PopupMenu(this, anchor);
        boolean adblock = Store.getBool(this, KEY_ADBLOCK, true);
        boolean https = Store.getBool(this, KEY_HTTPS, true);
        boolean dark = Store.getBool(this, KEY_FORCE_DARK, true);
        m.getMenu().add(0, 1, 0, "✦ Нова вкладка");
        m.getMenu().add(0, 2, 0, "✕ Закрити вкладку");
        m.getMenu().add(0, 3, 0, "★ Додати в закладки");
        m.getMenu().add(0, 4, 0, "≡ Закладки");
        m.getMenu().add(0, 5, 0, "≡ Історія");
        m.getMenu().add(0, 6, 0, "⌕ Пошукова система: " + Store.getStr(this, KEY_ENGINE, "Bing"));
        m.getMenu().add(0, 7, 0, "⛔ Блокування реклами: " + (adblock ? "увімк." : "вимк.")
                + " (заблоковано " + Store.getBlockedTotal(this) + ")");
        m.getMenu().add(0, 8, 0, "🔒 Примусовий HTTPS: " + (https ? "увімк." : "вимк."));
        m.getMenu().add(0, 9, 0, "🌙 Темний режим сторінок: " + (dark ? "увімк." : "вимк."));
        m.getMenu().add(0, 10, 0, "⟳ Очистити дані");
        m.getMenu().add(0, 11, 0, "Ω Про Optima Mobile");
        m.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: newTab(); return true;
                case 2: closeTab(current); return true;
                case 3: addBookmark(); return true;
                case 4: showListDialog(KEY_BOOKMARKS, "Закладки"); return true;
                case 5: showListDialog(KEY_HISTORY, "Історія"); return true;
                case 6: pickEngine(); return true;
                case 7:
                    Store.putBool(this, KEY_ADBLOCK, !adblock);
                    recreateViews();
                    return true;
                case 8:
                    Store.putBool(this, KEY_HTTPS, !https);
                    return true;
                case 9:
                    Store.putBool(this, KEY_FORCE_DARK, !dark);
                    recreateViews();
                    return true;
                case 10: confirmClear(); return true;
                case 11: about(); return true;
            }
            return false;
        });
        m.show();
    }

    private void recreateViews() {
        for (Tab t : tabs) {
            String u = t.atStart ? null : t.view.getUrl();
            container.removeAllViews();
            t.view.destroy();
            t.view = createWebView();
            t.atStart = u == null;
            if (u == null) loadStart(t);
            else t.view.loadUrl(u);
        }
        switchTo(current);
    }

    private void addBookmark() {
        Tab tab = current();
        if (tab.atStart) {
            Toast.makeText(this, "Спочатку відкрийте сторінку", Toast.LENGTH_SHORT).show();
            return;
        }
        String url = tab.view.getUrl();
        String title = tab.view.getTitle();
        Store.addItem(this, KEY_BOOKMARKS, new Store.Item(title, url, System.currentTimeMillis()));
        Toast.makeText(this, "★ " + title, Toast.LENGTH_SHORT).show();
    }

    private void showListDialog(String key, String caption) {
        List<Store.Item> items = Store.loadList(this, key);
        if (items.isEmpty()) {
            Toast.makeText(this, caption + ": порожньо", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            Store.Item it = items.get(i);
            labels[i] = (it.title == null || it.title.isEmpty() ? it.url : it.title)
                    + (key.equals(KEY_HISTORY) && it.time > 0
                    ? "\n" + android.text.format.DateUtils.getRelativeTimeSpanString(it.time) : "");
        }
        new AlertDialog.Builder(this)
                .setTitle(caption)
                .setItems(labels, (d, w) -> {
                    current().atStart = false;
                    navigate(current().view, upgrade(items.get(w).url));
                })
                .setNeutralButton("Очистити", (d, w) -> {
                    Store.clear(this, key);
                    Toast.makeText(this, caption + " очищено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Закрити", null)
                .show();
    }

    private void pickEngine() {
        String[] names = Engines.ALL.keySet().toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Пошукова система за замовчуванням")
                .setItems(names, (d, w) -> {
                    Store.putStr(this, KEY_ENGINE, names[w]);
                    Toast.makeText(this, names[w], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Очистити дані?")
                .setMessage("Історія, закладки, cookies та кеш будуть видалені.")
                .setPositiveButton("Очистити", (d, w) -> {
                    WebView currentView = current() != null ? current().view : null;
                    if (currentView != null) {
                        currentView.clearHistory();
                        currentView.clearCache(true);
                    }
                    CookieManager.getInstance().removeAllCookies(null);
                    android.webkit.WebStorage.getInstance().deleteAllData();
                    Store.clear(this, KEY_HISTORY);
                    Store.clear(this, KEY_BOOKMARKS);
                    Store.clear(this, "session_tabs");
                    Store.resetBlockCounter(this);
                    Toast.makeText(this, "Дані очищено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }

    private void showTabSwitcher() {
        String[] labels = new String[tabs.size()];
        for (int i = 0; i < tabs.size(); i++) {
            labels[i] = (i + 1) + ". " + tabs.get(i).title;
        }
        new AlertDialog.Builder(this)
                .setTitle("Вкладки")
                .setItems(labels, (d, w) -> switchTo(w))
                .setPositiveButton("＋ Нова", (d, w) -> newTab())
                .setNegativeButton("✕ Закрити поточну", (d, w) -> closeTab(current))
                .show();
    }

    private void about() {
        new AlertDialog.Builder(this)
                .setTitle("Ω Optima Browser Mobile")
                .setMessage("Мобільний порт Optima Browser (WPF/WebView2 → Android WebView).\n\n"
                        + "• Блокування реклами й трекерів\n"
                        + "• Примусовий HTTPS\n"
                        + "• 12 пошукових систем і префікси (g, ddg, w, gh, y…)\n"
                        + "• Вкладки, закладки, історія\n"
                        + "• Темний режим\n\n"
                        + "Заблоковано в цій сесії: " + AdBlocker.getBlockedCount()
                        + "\nВсього: " + Store.getBlockedTotal(this))
                .setPositiveButton("OK", null)
                .show();
    }

    private class OptimaBridge {
        @JavascriptInterface
        public void open(String url) {
            runOnUiThread(() -> {
                current().atStart = false;
                navigate(current().view, upgrade(url));
            });
        }

        @JavascriptInterface
        public void search(String query) {
            runOnUiThread(() -> {
                urlBar.setText(query);
                goFromBar();
            });
        }

        @JavascriptInterface
        public String recent() {
            List<Store.Item> items = Store.loadList(MainActivity.this, KEY_HISTORY);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < items.size() && i < 8; i++) {
                if (i > 0) sb.append(",");
                Store.Item it = items.get(i);
                sb.append("{\"t\":").append(json(it.title)).append(",\"u\":").append(json(it.url)).append("}");
            }
            sb.append("]");
            return sb.toString();
        }

        @JavascriptInterface
        public String defaultEngine() {
            return Store.getStr(MainActivity.this, KEY_ENGINE, "Bing");
        }

        @JavascriptInterface
        public String blockStats() {
            return String.valueOf(Store.getBlockedTotal(MainActivity.this));
        }

        private String json(String s) {
            if (s == null) return "\"\"";
            StringBuilder sb = new StringBuilder("\"");
            for (char c : s.toCharArray()) {
                switch (c) {
                    case '"': sb.append("\\\""); break;
                    case '\\': sb.append("\\\\"); break;
                    case '\n': sb.append("\\n"); break;
                    case '\r': break;
                    case '\t': sb.append("\\t"); break;
                    default:
                        if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                        else sb.append(c);
                }
            }
            return sb.append("\"").toString();
        }
    }
}
