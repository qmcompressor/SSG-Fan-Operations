
package com.ssg.fanoperations;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebStorage;
import android.webkit.SslErrorHandler;
import android.net.http.SslError;
import android.app.AlertDialog;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;


public class MainActivity extends Activity {

    private static final String HOME = NavigationPolicy.HOME;
    private NavigationPolicy navigation;
    private volatile boolean moduleActive;
    private boolean clearing;
    private String currentModuleUrl;
    private WebViewAssetLoader assetLoader;

    // APK-only layout changes; no platform disclosure suppression.
    private static final String MOBILE_CSS =
        "@media(max-width:760px){" +
        "html,body{max-width:100%!important;overflow-x:hidden!important}" +
        "main{padding:8px 8px 55px!important}" +
        ".mobilehead{padding:7px 11px!important;min-height:48px!important}" +
        ".mobilehead button{min-width:42px!important;min-height:42px!important}" +
        ".toolbar{padding:8px!important;gap:7px!important;margin-bottom:8px!important}" +
        ".toolbar select,.toolbar input{min-width:0!important;max-width:100%!important}" +
        ".hero,.eff-hero{padding:11px 13px!important;margin-bottom:8px!important}" +
        ".hero h1,.eff-hero h1{font-size:17px!important;line-height:1.25!important}" +
        ".hero p,.eff-hero p{font-size:11px!important;line-height:1.35!important}" +
        ".cards,.eff-kpis{gap:8px!important;margin-top:8px!important}" +
        ".kpi,.eff-kpi{min-height:88px!important;padding:10px!important;border-radius:12px!important}" +
        ".kpi strong,.eff-kpi b{font-size:clamp(18px,5.2vw,25px)!important;overflow-wrap:anywhere!important}" +
        ".stats,.insights,.twocol,.eff-grid{gap:8px!important;margin-top:8px!important}" +
        ".stat,.panel{padding:10px!important}" +
        ".sectiontitle{margin:10px 0 7px!important;font-size:15px!important}" +
        ".imm-extra .imm-head{margin:10px 0 7px!important;padding:10px!important}" +
        ".imm-extra .imm-panel,.imm-extra .imm-card{padding:10px!important}" +
        ".eff-filters{padding:9px!important;gap:7px!important}" +
        ".chartbox,.eff-chart{height:220px!important}" +
        ".tablewrap,.eff-table,.imm-table{max-width:100%!important}" +
        "button{touch-action:manipulation!important;-webkit-tap-highlight-color:transparent}" +
        ".primary,.toolbar button{min-height:42px!important;border-radius:10px!important}" +
        "}";

    // Injection Molding: compact mobile spacing, without removing any filters or data.
    private static final String IMM_CSS =
        "@media(max-width:760px){" +
        "body{overflow-x:hidden!important}" +
        "main{padding:6px 7px 55px!important}" +
        ".mobilehead{padding:5px 9px!important;min-height:45px!important}" +
        ".toolbar{display:grid!important;grid-template-columns:minmax(0,1fr) minmax(0,1fr)!important;padding:7px!important;margin:0 0 7px!important;gap:6px!important}" +
        ".toolbar>div{min-width:0!important;width:100%!important}" +
        ".toolbar select,.toolbar input{width:100%!important;min-width:0!important;height:40px!important;padding:6px!important}" +
        ".toolbar button{min-height:40px!important;padding:7px 9px!important}" +
        ".hero,.eff-hero{padding:9px 11px!important;margin:0 0 7px!important;border-radius:10px!important}" +
        ".hero h1,.eff-hero h1{font-size:16px!important;line-height:1.2!important}" +
        ".hero p,.eff-hero p{font-size:10px!important;margin:3px 0 0!important;line-height:1.25!important}" +
        ".eff-filters{padding:8px!important;gap:6px!important;margin-bottom:7px!important;grid-template-columns:repeat(2,minmax(0,1fr))!important}" +
        ".eff-filters>div{min-width:0!important}" +
        ".eff-filters label{margin-bottom:3px!important;font-size:10px!important}" +
        ".eff-filters select{height:39px!important;min-width:0!important;width:100%!important}" +
        ".eff-kpis,.cards{grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:7px!important;margin:7px 0!important}" +
        ".eff-kpi,.kpi{min-height:77px!important;padding:9px!important}" +
        ".eff-kpi b,.kpi strong{font-size:clamp(18px,5.1vw,24px)!important;margin-top:5px!important}" +
        ".eff-kpi small{margin-top:2px!important}" +
        ".panel{padding:9px!important}" +
        ".eff-grid,.twocol{gap:7px!important;margin:7px 0!important}" +
        ".eff-chart,.chartbox{height:205px!important}" +
        ".imm-extra .imm-head{padding:9px!important;margin:8px 0 6px!important}" +
        ".imm-extra .imm-panel{padding:9px!important}" +
        ".imm-extra .imm-grid{gap:7px!important;margin:7px 0!important}" +
        ".imm-extra .imm-chart{height:200px!important}" +
        ".imm-extra .imm-cards{grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:7px!important}" +
        ".imm-extra .imm-card{padding:9px!important}" +
        ".sectiontitle{margin:8px 0 6px!important}" +
        ".eff-filters.ssg-imm-collapsed{display:none!important}" +
        ".ssg-imm-filter-toggle{display:block!important;width:100%!important;min-height:42px!important;text-align:left!important;background:#e9f2ff!important;color:#103d70!important;border:1px solid #b9d5fa!important;border-radius:10px!important;font-size:13px!important;font-weight:700!important;padding:8px 12px!important;margin:0 0 7px!important}" +
        "}";
    
    private void applyAndroidLayout(WebView view, String url) {
        if (url == null) return;
        android.net.Uri uri = android.net.Uri.parse(url);
        String host = uri.getHost();
        if (host == null || !(host.equalsIgnoreCase("script.google.com") ||
                host.equalsIgnoreCase("script.googleusercontent.com"))) return;
        String js = "(function(){try{" +
            "var d=document;" +
            "if(!d.head)return;" +
            "var imm=!!(d.querySelector('.eff-kpis,.eff-hero,.imm-extra,.machine-table')||" +
            "/injection molding/i.test(d.title||''));" +
            "var known=imm||!!d.querySelector('.cards,.kpi,.toolbar,.hero');" +
            "if(!known)return;" +
            "var id='ssg-android-compact-style';" +
            "var st=d.getElementById(id);" +
            "if(!st){st=d.createElement('style');st.id=id;d.head.appendChild(st);}" +
            "st.textContent=" + org.json.JSONObject.quote(MOBILE_CSS) +
                "+(imm?" + org.json.JSONObject.quote(IMM_CSS) + ":'');" +
            "if(imm){" +
            "var filters=d.querySelector('.eff-filters');" +
            "if(filters&&!d.getElementById('ssg-imm-filter-toggle')){" +
            "var toggle=d.createElement('button');toggle.type='button';" +
            "toggle.id='ssg-imm-filter-toggle';toggle.className='ssg-imm-filter-toggle';" +
            "toggle.textContent='More Filters ▾';toggle.setAttribute('aria-expanded','false');" +
            "filters.parentNode.insertBefore(toggle,filters);" +
            "filters.classList.add('ssg-imm-collapsed');" +
            "toggle.addEventListener('click',function(){" +
            "var closed=filters.classList.toggle('ssg-imm-collapsed');" +
            "toggle.textContent=closed?'More Filters ▾':'Hide Filters ▴';" +
            "toggle.setAttribute('aria-expanded',String(!closed));});" +
            "}}" +
            "}catch(e){}})();";
        view.evaluateJavascript(js, null);
    }

    private WebView web;
    private android.widget.ProgressBar loadingBar;
    private android.widget.LinearLayout errorPanel;
    private String failedUrl;

    private ValueCallback<Uri[]> uploadCallback;
    private static final int PICK_FILE = 101;


    private NavigationPolicy readRegistry() throws Exception {
        try (InputStream input = getAssets().open("modules.json");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = input.read(buffer)) != -1) out.write(buffer, 0, n);
            JSONArray items = new JSONArray(out.toString("UTF-8"));
            Set<String> urls = new HashSet<>();
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);
                if (!ids.add(item.getString("id")) || !urls.add(item.getString("url")))
                    throw new SecurityException("Duplicate registry entry");
            }
            return new NavigationPolicy(urls);
        }
    }

    private void goHome() {
        moduleActive = false;
        currentModuleUrl = null;
        failedUrl = null;
        errorPanel.setVisibility(View.GONE);
        web.loadUrl(HOME);
    }

    private void clearLocalSessions() {
        new AlertDialog.Builder(this)
            .setTitle("Clear local sessions?")
            .setMessage("Sign out inside your individual modules first. This removes this app's cookies, local web storage, cache and history; it cannot revoke sessions on the module servers.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Clear", (d, w) -> {
                clearing = true;
                web.stopLoading();
                if (uploadCallback != null) {
                    uploadCallback.onReceiveValue(null);
                    uploadCallback = null;
                }
                web.loadUrl("about:blank");
                WebStorage.getInstance().deleteAllData();
                web.clearCache(true);
                web.clearHistory();
                web.clearFormData();
                android.webkit.WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword();
                CookieManager.getInstance().removeAllCookies(removed -> {
                    CookieManager.getInstance().flush();
                    Toast.makeText(this, "Local session data cleared", Toast.LENGTH_SHORT).show();
                    recreate();
                });
            }).show();
    }

    private void openExternal(String url, boolean account) {
        if (NavigationPolicy.https(url) == null || isFinishing()) return;
        new AlertDialog.Builder(this)
            .setTitle(account ? "Google sign-in" : "Open in browser?")
            .setMessage(account
                ? "Google sign-in must use a supported browser. Open the original module there; browser sessions are separate from this app."
                : "This link is outside the approved in-app destinations. It will open in your browser.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Open browser", (d, w) -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
                catch (Exception e) { Toast.makeText(this, "No compatible browser found", Toast.LENGTH_SHORT).show(); }
            }).show();
    }

    private void showBlocked() {
        loadingBar.setVisibility(View.GONE);
        failedUrl = null;
        errorPanel.setVisibility(View.VISIBLE);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        try {
            navigation = readRegistry();
        } catch (Exception e) {
            android.widget.TextView error = new android.widget.TextView(this);
            error.setText("Module configuration is invalid. Contact your administrator.");
            error.setGravity(android.view.Gravity.CENTER);
            setContentView(error);
            return;
        }

        WebView.setWebContentsDebuggingEnabled(false);
        assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        web = new WebView(this);
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(android.graphics.Color.rgb(6, 27, 67));
        shell.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        for (String label : new String[]{"Home", "Refresh", "Browser", "Clear sessions"}) {
            Button button = new Button(this);
            button.setText(label);
            button.setAllCaps(false);
            toolbar.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
            button.setOnClickListener(v -> {
                if (clearing) return;
                if (label.equals("Home")) goHome();
                else if (label.equals("Refresh")) {
                    if (navigation.allowedTop(web.getUrl(), moduleActive)) web.reload();
                    else goHome();
                } else if (label.equals("Browser")) {
                    if (currentModuleUrl != null) openExternal(currentModuleUrl, false);
                    else Toast.makeText(this, "Open a module first", Toast.LENGTH_SHORT).show();
                } else clearLocalSessions();
            });
        }
        shell.addView(toolbar, new LinearLayout.LayoutParams(-1, -2));
        android.widget.FrameLayout root = new android.widget.FrameLayout(this);
        shell.addView(root, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(web, new android.widget.FrameLayout.LayoutParams(-1, -1));
        loadingBar = new android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        loadingBar.setMax(100);
        android.widget.FrameLayout.LayoutParams barParams = new android.widget.FrameLayout.LayoutParams(-1, (int)(4 * getResources().getDisplayMetrics().density));
        barParams.gravity = android.view.Gravity.TOP;
        root.addView(loadingBar, barParams);
        errorPanel = new android.widget.LinearLayout(this);
        errorPanel.setOrientation(android.widget.LinearLayout.VERTICAL);
        errorPanel.setGravity(android.view.Gravity.CENTER);
        errorPanel.setPadding(32, 32, 32, 32);
        errorPanel.setBackgroundColor(android.graphics.Color.WHITE);
        android.widget.TextView errorText = new android.widget.TextView(this);
        errorText.setText("Unable to load this module. Check your connection and try again.");
        errorText.setTextColor(android.graphics.Color.DKGRAY);
        errorText.setGravity(android.view.Gravity.CENTER);
        errorPanel.addView(errorText);
        android.widget.Button retry = new android.widget.Button(this);
        retry.setText("Retry");
        retry.setOnClickListener(v -> { errorPanel.setVisibility(android.view.View.GONE); if (navigation.allowedTop(failedUrl, moduleActive)) web.loadUrl(failedUrl); else goHome(); });
        errorPanel.addView(retry);
        android.widget.Button home = new android.widget.Button(this);
        home.setText("OM Home");
        home.setOnClickListener(v -> goHome());
        errorPanel.addView(home);
        root.addView(errorPanel, new android.widget.FrameLayout.LayoutParams(-1, -1));
        errorPanel.setVisibility(android.view.View.GONE);
        setContentView(shell);

        WebSettings s = web.getSettings();

        // Identify this Android wrapper without changing desktop browser layouts.
        // Keep standard user agent for Google authentication compatibility.

        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setDatabaseEnabled(false);
        s.setAllowFileAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if (android.os.Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false);
        s.setBuiltInZoomControls(false);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance()
            .setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (clearing) return;
                if (!navigation.allowedTop(url, moduleActive)) {
                    view.stopLoading();
                    showBlocked();
                    if (NavigationPolicy.isGoogleAccount(url) && currentModuleUrl != null) openExternal(currentModuleUrl, true);
                    return;
                }
                if (navigation.isModule(url)) { moduleActive = true; currentModuleUrl = url; }
                if (HOME.equals(url)) { moduleActive = false; currentModuleUrl = null; }
                errorPanel.setVisibility(android.view.View.GONE);
                loadingBar.setProgress(0);
                loadingBar.setVisibility(android.view.View.VISIBLE);
            }

            @Override
            public void onReceivedError(WebView view, android.webkit.WebResourceRequest request, android.webkit.WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) {
                    failedUrl = request.getUrl().toString();
                    loadingBar.setVisibility(android.view.View.GONE);
                    errorPanel.setVisibility(android.view.View.VISIBLE);
                }
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (HOME.equals(url) || NavigationPolicy.REGISTRY.equals(url)) {
                    return assetLoader.shouldInterceptRequest(request.getUrl());
                }
                if ("appassets.androidplatform.net".equalsIgnoreCase(request.getUrl().getHost())
                        || (request.isForMainFrame() && !navigation.allowedTop(url, moduleActive))) {
                    return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden",
                        Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                showBlocked();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                applyAndroidLayout(view, url);
                // Persist cookies that the server marks as persistent.
                CookieManager.getInstance().flush();
            }


            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                android.webkit.WebResourceRequest request
            ) {
                String url = request.getUrl().toString();
                if (clearing) return true;
                if (!request.isForMainFrame()) return !navigation.allowedFrame(url, moduleActive);
                if (navigation.isModule(url)) {
                    moduleActive = true;
                    currentModuleUrl = url;
                    return false;
                }
                if (navigation.allowedTop(url, moduleActive)) return false;
                if (NavigationPolicy.isGoogleAccount(url) && currentModuleUrl != null) {
                    openExternal(currentModuleUrl, true);
                } else if (request.hasGesture() && NavigationPolicy.https(url) != null) {
                    openExternal(url, false);
                } else {
                    showBlocked();
                }
                return true;
            }
        });

        web.setDownloadListener((url, userAgent, disposition, mimeType, length) -> {
            if (moduleActive && currentModuleUrl != null) {
                new AlertDialog.Builder(this).setTitle("Download report")
                    .setMessage("For a protected download, open the original module in your browser and sign in there. The app will not forward session cookies or download links.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Open browser", (d,w) -> openExternal(currentModuleUrl, false)).show();
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                loadingBar.setProgress(newProgress);
                loadingBar.setVisibility(newProgress >= 100 || errorPanel.getVisibility() == android.view.View.VISIBLE ? android.view.View.GONE : android.view.View.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(
                WebView view,
                ValueCallback<Uri[]> callback,
                FileChooserParams params
            ) {

                if (uploadCallback != null) {
                    uploadCallback.onReceiveValue(null);
                    uploadCallback = null;
                }

                if (clearing || !moduleActive || !navigation.allowedTop(view.getUrl(), true)) return false;
                uploadCallback = callback;

                try {
                    startActivityForResult(
                        params.createIntent(),
                        PICK_FILE
                    );
                    return true;

                } catch (Exception e) {
                    uploadCallback = null;
                    return false;
                }
            }
        });

        goHome();
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE && uploadCallback != null) {

            Uri[] selected = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            if (selected != null) {
                for (Uri item : selected) {
                    if (item == null || !"content".equals(item.getScheme()) || item.getAuthority() == null
                            || item.getAuthority().startsWith(getPackageName())) {
                        selected = null;
                        break;
                    }
                }
            }
            uploadCallback.onReceiveValue(selected);

            uploadCallback = null;
        }
    }

    @Override
    protected void onPause() {
        CookieManager.getInstance().flush();
        super.onPause();
    }

    @Override
    protected void onStop() {
        CookieManager.getInstance().flush();
        super.onStop();
    }

    @Override
    public void onBackPressed() {

        if (web == null) { super.onBackPressed(); return; }
        if (clearing) return;
        if (errorPanel.getVisibility() == View.VISIBLE) goHome();
        else if (web.canGoBack()) web.goBack();
        else if (moduleActive) goHome();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (uploadCallback != null) {
            uploadCallback.onReceiveValue(null);
            uploadCallback = null;
        }
        if (web != null) {
            web.stopLoading();
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
