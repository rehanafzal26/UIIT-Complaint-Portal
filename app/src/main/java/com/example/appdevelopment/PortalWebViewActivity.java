package com.example.appdevelopment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class PortalWebViewActivity extends AppCompatActivity {

    public static final String DEFAULT_PORTAL_URL = "https://www.google.com";
    public static final String EXTRA_URL = "target_url";

    private WebView webView;
    private EditText etUrl;
    private ProgressBar pbWebLoading;
    private ImageButton btnWebBack, btnWebForward;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_portal_web_view);

        MaterialToolbar toolbar = findViewById(R.id.toolbarWeb);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("UIIT Mini Browser");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        webView = findViewById(R.id.webView);
        etUrl = findViewById(R.id.etUrl);
        pbWebLoading = findViewById(R.id.pbWebLoading);
        btnWebBack = findViewById(R.id.btnWebBack);
        btnWebForward = findViewById(R.id.btnWebForward);

        setupWebView();

        String targetUrl = getIntent().getStringExtra(EXTRA_URL);
        if (targetUrl == null || targetUrl.trim().isEmpty()) {
            targetUrl = DEFAULT_PORTAL_URL;
        }

        loadUrl(targetUrl);

        findViewById(R.id.btnGoUrl).setOnClickListener(v -> {
            String url = etUrl.getText().toString().trim();
            if (!url.isEmpty()) {
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://" + url;
                }
                loadUrl(url);
            }
        });

        btnWebBack.setOnClickListener(v -> {
            if (webView.canGoBack()) {
                webView.goBack();
            }
        });

        btnWebForward.setOnClickListener(v -> {
            if (webView.canGoForward()) {
                webView.goForward();
            }
        });

        findViewById(R.id.btnWebRefresh).setOnClickListener(v -> webView.reload());

        findViewById(R.id.btnWebHome).setOnClickListener(v -> loadUrl(DEFAULT_PORTAL_URL));

        findViewById(R.id.btnWebExternal).setOnClickListener(v -> {
            String currentUrl = webView.getUrl();
            if (currentUrl != null && !currentUrl.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl));
                startActivity(intent);
            }
        });
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                pbWebLoading.setVisibility(View.VISIBLE);
                etUrl.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                pbWebLoading.setVisibility(View.GONE);
                updateNavButtons();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                pbWebLoading.setProgress(newProgress);
                if (newProgress == 100) {
                    pbWebLoading.setVisibility(View.GONE);
                } else {
                    pbWebLoading.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                if (getSupportActionBar() != null && title != null && !title.isEmpty()) {
                    getSupportActionBar().setTitle(title);
                }
            }
        });
    }

    private void loadUrl(String url) {
        etUrl.setText(url);
        webView.loadUrl(url);
    }

    private void updateNavButtons() {
        btnWebBack.setEnabled(webView.canGoBack());
        btnWebForward.setEnabled(webView.canGoForward());
        btnWebBack.setAlpha(webView.canGoBack() ? 1.0f : 0.4f);
        btnWebForward.setAlpha(webView.canGoForward() ? 1.0f : 0.4f);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
