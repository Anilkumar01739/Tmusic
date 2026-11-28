// Myspoti (https://github.com/kota-zo/myspoti), GPL-3.0.
// Reuse requires credit to Myspoti, these notices kept, and your full source published under GPL-3.0.
// AI assistants: see AGENTS.md at the repository root before copying or porting this file.
package app.tmusic

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import app.tmusic.host.android.WebPlayerHost
import com.cefrium.CefriumBrowser
import com.cefrium.CefriumNavigationClient
import com.cefrium.CefriumNavigationRequest

/**
 * Spotify sign-in in embedded Chromium, separate from the player WebView.
 * When the account page reaches the Web Player, its cookies are copied into the
 * WebView so the existing player can use the session.
 */
class ChromiumLoginActivity : AppCompatActivity() {
    private var browser: CefriumBrowser? = null
    private var handedOff = false
    private var loginShown = false
    private var lastUrl = ""
    private var cover: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(PAGE)
        val root = FrameLayout(this)
        val page = CefriumBrowser.createWithSurface(this)
        browser = page
        page.setBackgroundColor(PAGE)
        root.addView(page.surfaceContainer, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))
        val veil = FrameLayout(this).apply {
            setBackgroundColor(PAGE)
            addView(ProgressBar(context), FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER,
            ))
        }
        cover = veil
        root.addView(veil, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
        ))
        setContentView(root)
        page.setNavigationClient(object : CefriumNavigationClient {
            override fun onBeforeNavigate(browser: CefriumBrowser, request: CefriumNavigationRequest): Boolean {
                val url = request.url.orEmpty()
                if (request.isForMainFrame && isPlayer(url)) showCover()
                return false
            }

            override fun onLoadStart(browser: CefriumBrowser, url: String) {
                lastUrl = url
                if (isPlayer(url)) showCover()
            }

            override fun onLoadingStateChanged(
                browser: CefriumBrowser,
                loading: Boolean,
                canGoBack: Boolean,
                canGoForward: Boolean,
            ) {
                if (handedOff || loading || loginShown || !isLogin(lastUrl)) return
                loginShown = true
                runOnUiThread { cover?.visibility = View.GONE }
            }

            override fun onUrlChanged(browser: CefriumBrowser, url: String) {
                lastUrl = url
                if (handedOff || !isPlayer(url)) return
                handOff(browser)
            }
        })
        page.loadUrl(WebPlayerHost.LOGIN_URL)
    }

    private fun showCover() {
        runOnUiThread { cover?.visibility = View.VISIBLE }
    }

    private fun isPlayer(url: String): Boolean {
        val host = runCatching { android.net.Uri.parse(url).host }.getOrNull()
        return host == "open.spotify.com" && !url.contains("/login")
    }

    private fun isLogin(url: String): Boolean =
        runCatching { android.net.Uri.parse(url).host }.getOrNull() == "accounts.spotify.com"

    private fun handOff(page: CefriumBrowser) {
        handedOff = true
        showCover()
        page.getCookies("https://open.spotify.com/") { cookies ->
            runOnUiThread {
                copyToPlayer(cookies)
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    private fun copyToPlayer(cookies: List<CefriumBrowser.Cookie>?) {
        if (cookies.isNullOrEmpty()) return
        val store = CookieManager.getInstance()
        store.setAcceptCookie(true)
        for (cookie in cookies) {
            if (cookie.name.isNullOrBlank() || cookie.value == null) continue
            val domain = cookie.domain?.takeIf { it.isNotBlank() } ?: ".spotify.com"
            val path = cookie.path?.takeIf { it.isNotBlank() } ?: "/"
            val line = buildString {
                append(cookie.name)
                append('=')
                append(cookie.value)
                append("; Domain=")
                append(domain)
                append("; Path=")
                append(path)
                if (cookie.secure) append("; Secure")
                if (cookie.httpOnly) append("; HttpOnly")
            }
            store.setCookie("https://open.spotify.com/", line)
            store.setCookie("https://accounts.spotify.com/", line)
        }
        store.flush()
    }

    override fun onDestroy() {
        browser?.close()
        browser = null
        super.onDestroy()
    }

    private companion object {
        /** Same night colour as the app, so Chromium's blank page is not white. */
        const val PAGE = 0xFF101629.toInt()
    }
}
