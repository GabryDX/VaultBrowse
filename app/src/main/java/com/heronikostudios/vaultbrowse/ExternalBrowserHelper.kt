package com.heronikostudios.vaultbrowse

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ExternalBrowserHelper {

    // Chromium & Chrome incognito intent extras
    const val EXTRA_CHROME_INCOGNITO = "com.google.android.apps.chrome.EXTRA_OPEN_NEW_INCOGNITO_TAB"
    const val EXTRA_CHROMIUM_INCOGNITO = "org.chromium.chrome.browser.incognito_mode"
    const val EXTRA_CHROMIUM_INVOKER = "org.chromium.chrome.browser.incognito.invoker"

    // Mozilla Firefox / Fenix / GeckoView private browsing extras
    const val EXTRA_FIREFOX_PRIVATE = "private_browsing_mode"
    const val EXTRA_FIREFOX_PRIVATE_GECKO = "org.mozilla.firefox.PRIVATE_BROWSING_MODE"
    const val EXTRA_GECKOVIEW_PRIVATE = "org.mozilla.geckoview.EXTRA_PRIVATE_BROWSING_MODE"

    // Samsung Internet secret mode extras
    const val EXTRA_SAMSUNG_SECRET_MODE = "com.sec.android.app.sbrowser.secret_mode"
    const val EXTRA_SECRET_MODE = "secret_mode"

    // Dedicated always-private / ephemeral browsers (do NOT include regular Chromium browsers
    // like Brave/Chrome/Vanadium here, since Chromium ignores third-party incognito extras).
    val KNOWN_PRIVACY_BROWSERS = listOf(
        "org.mozilla.focus",               // Firefox Focus
        "org.mozilla.klar",                // Firefox Klar
        "org.torproject.torbrowser",       // Tor Browser
        "com.duckduckgo.mobile.android"    // DuckDuckGo Privacy Browser
    )

    // Firefox / GeckoView browsers that honor third-party private_browsing_mode intents
    val FIREFOX_PRIVATE_INTENT_BROWSERS = listOf(
        "org.mozilla.firefox",
        "org.mozilla.firefox_beta",
        "org.mozilla.fenix",
        "org.ironfoxoss.ironfox",
        "io.github.forkmaintainers.iceraven",
        "us.spotco.fennec_dos"
    )

    fun createStandardBrowserIntent(url: String): Intent {
        val uri = Uri.parse(url)
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            component = null
            selector = null
        }
    }

    fun createIncognitoBrowserIntent(url: String): Intent {
        val uri = Uri.parse(url)
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            component = null
            selector = null

            // Pass Chromium incognito extras
            putExtra(EXTRA_CHROME_INCOGNITO, true)
            putExtra(EXTRA_CHROMIUM_INCOGNITO, true)
            putExtra(EXTRA_CHROMIUM_INVOKER, 1)
            putExtra("com.android.chrome.invoked_from_app", false)

            // Pass Firefox private browsing extras
            putExtra(EXTRA_FIREFOX_PRIVATE, true)
            putExtra(EXTRA_FIREFOX_PRIVATE_GECKO, true)
            putExtra(EXTRA_GECKOVIEW_PRIVATE, true)

            // Pass Samsung secret mode extras
            putExtra(EXTRA_SAMSUNG_SECRET_MODE, true)
            putExtra(EXTRA_SECRET_MODE, true)
        }
    }

    private fun getInstalledBrowserPackages(context: Context): Set<String> {
        val pm = context.packageManager ?: return emptySet()
        val probe = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        return try {
            pm.queryIntentActivities(probe, 0)
                .mapNotNull { it.activityInfo?.packageName }
                .toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun findInstalledPrivacyBrowser(context: Context): String? {
        val installed = getInstalledBrowserPackages(context)
        for (pkg in KNOWN_PRIVACY_BROWSERS) {
            if (installed.contains(pkg)) return pkg
        }
        val pm = context.packageManager ?: return null
        for (pkg in KNOWN_PRIVACY_BROWSERS) {
            try {
                pm.getPackageInfo(pkg, 0)
                return pkg
            } catch (_: Exception) {}
        }
        return null
    }

    fun findInstalledFirefoxPrivateBrowser(context: Context): String? {
        val installed = getInstalledBrowserPackages(context)
        for (pkg in FIREFOX_PRIVATE_INTENT_BROWSERS) {
            if (installed.contains(pkg)) return pkg
        }
        return null
    }

    fun openInStandardBrowser(context: Context, url: String): Boolean {
        return try {
            val intent = createStandardBrowserIntent(url)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val intent = createStandardBrowserIntent(url)
                val chooser = Intent.createChooser(intent, context.getString(R.string.title_open_external_link))
                context.startActivity(chooser)
                true
            } catch (_: Exception) {
                Toast.makeText(context, R.string.toast_no_browser_found, Toast.LENGTH_SHORT).show()
                false
            }
        }
    }

    fun openInIncognitoBrowser(context: Context, url: String): Boolean {
        return try {
            val privacyPkg = findInstalledPrivacyBrowser(context)
            if (privacyPkg != null) {
                val intent = createStandardBrowserIntent(url).apply {
                    setPackage(privacyPkg)
                }
                context.startActivity(intent)
                return true
            }

            val firefoxPkg = findInstalledFirefoxPrivateBrowser(context)
            if (firefoxPkg != null) {
                val intent = createIncognitoBrowserIntent(url).apply {
                    setPackage(firefoxPkg)
                }
                context.startActivity(intent)
                return true
            }

            // Chromium browsers (Chrome, Vanadium, Brave) ignore third-party incognito extras
            // and silently open a normal tab. Return false so callers can fall back to a Burner Tab.
            Toast.makeText(
                context,
                R.string.toast_incognito_fallback_burner,
                Toast.LENGTH_LONG
            ).show()
            false
        } catch (_: Exception) {
            Toast.makeText(
                context,
                R.string.toast_incognito_fallback_burner,
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }
}
