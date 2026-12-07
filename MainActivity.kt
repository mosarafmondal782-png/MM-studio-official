package com.webview.livewallpaper

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var previewWebView: WebView
    private lateinit var urlInput: EditText

    private val pickHtmlLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            loadHtmlFromUri(uri)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewWebView = findViewById(R.id.previewWebView)
        urlInput = findViewById(R.id.urlInput)
        val btnLoadUrl = findViewById<Button>(R.id.btnLoadUrl)
        val btnPickHtml = findViewById<Button>(R.id.btnPickHtml)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnSetWallpaper = findViewById<Button>(R.id.btnSetWallpaper)

        setupWebView()
        loadCurrentWallpaperIntoPreview()

        btnLoadUrl.setOnClickListener {
            var url = urlInput.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "Please enter a valid URL", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://$url"
            }
            WallpaperPrefs.saveUrl(this, url)
            loadCurrentWallpaperIntoPreview()
            Toast.makeText(this, "URL saved for wallpaper", Toast.LENGTH_SHORT).show()
        }

        btnPickHtml.setOnClickListener {
            pickHtmlLauncher.launch(arrayOf("text/html", "text/plain", "*/*"))
        }

        btnReset.setOnClickListener {
            WallpaperPrefs.resetToDefault(this)
            urlInput.setText("")
            loadCurrentWallpaperIntoPreview()
            Toast.makeText(this, "Reset to default wallpaper", Toast.LENGTH_SHORT).show()
        }

        btnSetWallpaper.setOnClickListener {
            openLiveWallpaperChooser()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        previewWebView.setBackgroundColor(Color.BLACK)
        previewWebView.webViewClient = WebViewClient()
        previewWebView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
        }
    }

    private fun loadCurrentWallpaperIntoPreview() {
        when (WallpaperPrefs.getMode(this)) {
            WallpaperPrefs.MODE_URL -> {
                val url = WallpaperPrefs.getUrl(this)
                urlInput.setText(url)
                previewWebView.loadUrl(url)
            }
            WallpaperPrefs.MODE_CUSTOM_HTML -> {
                val html = WallpaperPrefs.getCustomHtml(this)
                if (!html.isNullOrEmpty()) {
                    previewWebView.loadDataWithBaseURL(
                        "file:///android_asset/",
                        html,
                        "text/html",
                        "UTF-8",
                        null
                    )
                } else {
                    previewWebView.loadUrl(WallpaperPrefs.DEFAULT_ASSET_URL)
                }
            }
            else -> {
                previewWebView.loadUrl(WallpaperPrefs.DEFAULT_ASSET_URL)
            }
        }
    }

    private fun loadHtmlFromUri(uri: Uri) {
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val reader = BufferedReader(InputStreamReader(inputStream))
                val htmlContent = reader.readText()
                WallpaperPrefs.saveCustomHtml(this, htmlContent)
                loadCurrentWallpaperIntoPreview()
                Toast.makeText(this, "Custom HTML loaded!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to read HTML file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openLiveWallpaperChooser() {
        try {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(this@MainActivity, WebLiveWallpaperService::class.java)
                )
            }
            startActivity(intent)
        } catch (e: Exception) {
            val fallbackIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)
            startActivity(fallbackIntent)
        }
    }

    override fun onDestroy() {
        previewWebView.destroy()
        super.onDestroy()
    }
}
