package com.eightbp.offline

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.webkit.*
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.eightbp.offline.developer.DeveloperOverlay
import com.eightbp.offline.storage.LocalStorageManager
import com.eightbp.offline.storage.OfflineCacheManager
import com.eightbp.offline.util.WebViewUtils

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var root: FrameLayout
    private lateinit var cacheManager: OfflineCacheManager
    private lateinit var storageManager: LocalStorageManager
    private var developerOverlay: DeveloperOverlay? = null

    private val GAME_URL = "https://webeng-prod-pool-web-static.pool.miniclippt.com/dist/v1.0.0/index.html"

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        root = FrameLayout(this)
        setContentView(root)

        cacheManager = OfflineCacheManager(this)
        storageManager = LocalStorageManager(this)

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        root.addView(webView)

        setupWebView()
        setupLongPress()

        webView.loadUrl(GAME_URL)
    }

    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.userAgentString = WebViewUtils.USER_AGENT
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val validRequest = request ?: return super.shouldInterceptRequest(view, null as WebResourceRequest?)

                val url = validRequest.url.toString()

                // 1. Intentar servir desde caché offline
                val cached = cacheManager.getCachedResponse(validRequest)
                if (cached != null) {
                    return cached
                }

                // 2. Si no está en caché → dejar que baje y guardarlo
                if (url.startsWith("http")) {
                    cacheManager.downloadAndCache(url)
                }

                return super.shouldInterceptRequest(view, validRequest)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // Inyectar LocalStorage guardado
                val profile = storageManager.getProfile()
                storageManager.injectIntoWebView(webView, profile)

                // Guardar avatar actual si cambió
                storageManager.readFromWebView(webView) { current ->
                    current?.let {
                        if (it.PHOTO_URL.isNotBlank()) {
                            storageManager.saveAvatar(it.PHOTO_URL, it.CURRENT_AVATAR)
                        }
                    }
                }
            }
        }

        webView.webChromeClient = WebChromeClient()
    }

    private fun setupLongPress() {
        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onLongPress(e: MotionEvent) {
                openDeveloper()
            }
        })

        webView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }
    }

    private fun openDeveloper() {
        if (developerOverlay != null) return

        developerOverlay = DeveloperOverlay(
            context = this,
            storageManager = storageManager,
            cacheManager = cacheManager,
            webView = webView,
            onClose = {
                root.removeView(developerOverlay)
                developerOverlay = null
            }
        )
        root.addView(developerOverlay)
    }

    override fun onBackPressed() {
        if (developerOverlay != null) {
            root.removeView(developerOverlay)
            developerOverlay = null
        } else if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
