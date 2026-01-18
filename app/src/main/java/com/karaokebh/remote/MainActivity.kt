
package com.karaokebh.remote

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView

    companion object {
        private const val PREFS = "karaoke"
        private const val KEY_REMOTE_URL = "remoteUrl"
        // Vazio para forçar configurar na 1ª execução.
        private const val DEFAULT_REMOTE_URL = ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        web = findViewById(R.id.web)
        setupWebView()
        loadRemote()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val s: WebSettings = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.databaseEnabled = true
        s.cacheMode = WebSettings.LOAD_DEFAULT
        s.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
            WebSettingsCompat.setForceDark(s, WebSettingsCompat.FORCE_DARK_AUTO)
        }
        web.webViewClient = object : WebViewClient() {}
        web.webChromeClient = WebChromeClient()
    }

    private fun isValidHttpUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return try {
            val u = java.net.URI(url)
            (u.scheme == "http" || u.scheme == "https") && !u.host.isNullOrBlank()
        } catch (_: Exception) { false }
    }

    private fun getSavedUrl(): String {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        return prefs.getString(KEY_REMOTE_URL, DEFAULT_REMOTE_URL) ?: DEFAULT_REMOTE_URL
    }

    private fun saveUrl(url: String) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_REMOTE_URL, url.trim()).apply()
    }

    private fun loadRemote() {
        val url = getSavedUrl()
        if (isValidHttpUrl(url)) {
            web.loadUrl(url)
        } else {
            showSetUrlDialog()
        }
    }

    override fun onBackPressed() {
        if (this::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_reload -> { loadRemote(); true }
        R.id.action_set_url -> { showSetUrlDialog(); true }
        else -> super.onOptionsItemSelected(item)
    }

    private fun showSetUrlDialog() {
        val input = EditText(this).apply {
            hint = "http://<IP_DO_PC>:8787/remote.html"
            setText(getSavedUrl().ifBlank { "http://192.168.0.100:8787/remote.html" })
        }
        AlertDialog.Builder(this)
            .setTitle("Configurar URL do remoto")
            .setMessage("Informe o endereço do host (PC) que roda o server.js:")
            .setView(input)
            .setPositiveButton("Salvar") { d, _ ->
                val url = input.text?.toString()?.trim()
                if (isValidHttpUrl(url)) { saveUrl(url!!); loadRemote() }
                else Toast.makeText(this, "URL inválida. Use http://<IP>:8787/remote.html", Toast.LENGTH_LONG).show()
                d.dismiss()
            }
            .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
            .show()
    }
}
