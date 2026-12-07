package com.webview.livewallpaper

import android.content.Context

object WallpaperPrefs {
    private const val PREF_NAME = "web_live_wallpaper_prefs"
    private const val KEY_MODE = "mode" // "asset", "url", "custom_html"
    private const val KEY_URL = "url"
    private const val KEY_HTML = "custom_html"

    const val MODE_ASSET = "asset"
    const val MODE_URL = "url"
    const val MODE_CUSTOM_HTML = "custom_html"
    const val DEFAULT_ASSET_URL = "file:///android_asset/wallpaper.html"

    fun saveUrl(context: Context, url: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_MODE, MODE_URL)
            .putString(KEY_URL, url)
            .apply()
    }

    fun saveCustomHtml(context: Context, htmlContent: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_MODE, MODE_CUSTOM_HTML)
            .putString(KEY_HTML, htmlContent)
            .apply()
    }

    fun resetToDefault(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_MODE, MODE_ASSET)
            .remove(KEY_URL)
            .remove(KEY_HTML)
            .apply()
    }

    fun getMode(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MODE, MODE_ASSET) ?: MODE_ASSET
    }

    fun getUrl(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_URL, DEFAULT_ASSET_URL) ?: DEFAULT_ASSET_URL
    }

    fun getCustomHtml(context: Context): String? {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HTML, null)
    }
}
