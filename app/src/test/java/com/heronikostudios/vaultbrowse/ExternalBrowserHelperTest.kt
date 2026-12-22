package com.heronikostudios.vaultbrowse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExternalBrowserHelperTest {

    @Test
    fun knownPrivacyBrowsers_containsOnlyAlwaysPrivateBrowsers() {
        val browsers = ExternalBrowserHelper.KNOWN_PRIVACY_BROWSERS
        assertTrue(browsers.contains("org.mozilla.focus"))
        assertTrue(browsers.contains("org.mozilla.klar"))
        assertTrue(browsers.contains("com.duckduckgo.mobile.android"))
        assertTrue(browsers.contains("org.torproject.torbrowser"))
        // Regular Chromium browsers ignore third-party incognito extras
        assertFalse(browsers.contains("com.brave.browser"))
        assertFalse(browsers.contains("org.bromite.bromite"))
        assertFalse(browsers.contains("org.ungoogled.chromium"))
    }

    @Test
    fun firefoxPrivateIntentBrowsers_containsMajorGeckoBrowsers() {
        val firefoxBrowsers = ExternalBrowserHelper.FIREFOX_PRIVATE_INTENT_BROWSERS
        assertTrue(firefoxBrowsers.contains("org.mozilla.firefox"))
        assertTrue(firefoxBrowsers.contains("org.mozilla.fenix"))
        assertTrue(firefoxBrowsers.contains("us.spotco.fennec_dos"))
    }

    @Test
    fun incognitoConstants_matchIndustryStandards() {
        assertEquals("com.google.android.apps.chrome.EXTRA_OPEN_NEW_INCOGNITO_TAB", ExternalBrowserHelper.EXTRA_CHROME_INCOGNITO)
        assertEquals("org.chromium.chrome.browser.incognito_mode", ExternalBrowserHelper.EXTRA_CHROMIUM_INCOGNITO)
        assertEquals("private_browsing_mode", ExternalBrowserHelper.EXTRA_FIREFOX_PRIVATE)
        assertEquals("org.mozilla.firefox.PRIVATE_BROWSING_MODE", ExternalBrowserHelper.EXTRA_FIREFOX_PRIVATE_GECKO)
        assertEquals("com.sec.android.app.sbrowser.secret_mode", ExternalBrowserHelper.EXTRA_SAMSUNG_SECRET_MODE)
    }

    @Test
    fun createStandardBrowserIntent_createsValidIntent() {
        val url = "https://example.com/article"
        val intent = ExternalBrowserHelper.createStandardBrowserIntent(url)
        assertNotNull(intent)
    }

    @Test
    fun createIncognitoBrowserIntent_createsValidIntentWithExtras() {
        val url = "https://example.com/search?q=private"
        val intent = ExternalBrowserHelper.createIncognitoBrowserIntent(url)
        assertNotNull(intent)
    }
}
