package com.webview.livewallpaper

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class WebLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return WebWallpaperEngine()
    }

    inner class WebWallpaperEngine : Engine() {

        private var webView: WebView? = null
        private val mainHandler = Handler(Looper.getMainLooper())
        private var isVisible = false
        private var surfaceWidth = 1080
        private var surfaceHeight = 1920
        private var lastLoadedMode: String? = null
        private var lastLoadedContent: String? = null

        private val frameDelayMs = 33L // ~30 FPS

        private val renderRunnable = object : Runnable {
            override fun run() {
                if (!isVisible) return
                drawWebViewToSurface()
                mainHandler.postDelayed(this, frameDelayMs)
            }
        }

        @SuppressLint("SetJavaScriptEnabled")
        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)

            mainHandler.post {
                val wv = WebView(applicationContext).apply {
                    setBackgroundColor(Color.BLACK)
                    webViewClient = WebViewClient()
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        mediaPlaybackRequiresUserGesture = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }
                }
                webView = wv
                loadContentIfChanged()
                layoutWebView(surfaceWidth, surfaceHeight)
            }
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder?,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width
            surfaceHeight = height
            mainHandler.post {
                layoutWebView(width, height)
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            isVisible = visible
            if (visible) {
                mainHandler.post {
                    loadContentIfChanged()
                    webView?.onResume()
                }
                mainHandler.removeCallbacks(renderRunnable)
                mainHandler.post(renderRunnable)
            } else {
                mainHandler.removeCallbacks(renderRunnable)
                mainHandler.post {
                    webView?.onPause()
                }
            }
        }

        override fun onTouchEvent(event: MotionEvent?) {
            super.onTouchEvent(event)
            if (event != null) {
                val copy = MotionEvent.obtain(event)
                mainHandler.post {
                    webView?.dispatchTouchEvent(copy)
                    copy.recycle()
                }
            }
        }

        override fun onDestroy() {
            isVisible = false
            mainHandler.removeCallbacks(renderRunnable)
            mainHandler.post {
                webView?.destroy()
                webView = null
            }
            super.onDestroy()
        }

        private fun layoutWebView(width: Int, height: Int) {
            val wv = webView ?: return
            if (width <= 0 || height <= 0) return
            val widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY)
            val heightSpec = View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            wv.measure(widthSpec, heightSpec)
            wv.layout(0, 0, width, height)
        }

        private fun loadContentIfChanged() {
            val wv = webView ?: return
            val mode = WallpaperPrefs.getMode(applicationContext)
            val content = when (mode) {
                WallpaperPrefs.MODE_URL -> WallpaperPrefs.getUrl(applicationContext)
                WallpaperPrefs.MODE_CUSTOM_HTML -> WallpaperPrefs.getCustomHtml(applicationContext)
                else -> WallpaperPrefs.DEFAULT_ASSET_URL
            }

            if (mode == lastLoadedMode && content == lastLoadedContent) return
            lastLoadedMode = mode
            lastLoadedContent = content

            when (mode) {
                WallpaperPrefs.MODE_URL -> {
                    wv.loadUrl(content ?: WallpaperPrefs.DEFAULT_ASSET_URL)
                }
                WallpaperPrefs.MODE_CUSTOM_HTML -> {
                    if (!content.isNullOrEmpty()) {
                        wv.loadDataWithBaseURL(
                            "file:///android_asset/",
                            content,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    } else {
                        wv.loadUrl(WallpaperPrefs.DEFAULT_ASSET_URL)
                    }
                }
                else -> {
                    wv.loadUrl(WallpaperPrefs.DEFAULT_ASSET_URL)
                }
            }
        }

        private fun drawWebViewToSurface() {
            val wv = webView ?: return
            val holder = surfaceHolder ?: return
            if (!holder.surface.isValid) return

            val canvas = try {
                holder.lockCanvas()
            } catch (_: Exception) {
                null
            }

            if (canvas != null) {
                try {
                    canvas.drawColor(Color.BLACK)
                    wv.draw(canvas)
                } finally {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }
}
