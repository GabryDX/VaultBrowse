package com.heronikostudios.vaultbrowse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkHelperTest {

    @Test
    fun extractEmbeddedWebUrl_aliexpressGotoWithUrlParam() {
        val deepLink = "aliexpress://goto?url=https%3A%2F%2Fwww.aliexpress.com%2Fitem%2F100500123.html%3Fsku_id%3D456"
        val expected = "https://www.aliexpress.com/item/100500123.html?sku_id=456"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_targetUrlParam() {
        val deepLink = "myapp://open?target_url=https%3A%2F%2Fexample.com%2Fproduct%2F999"
        val expected = "https://example.com/product/999"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_aliexpressItemPath() {
        val deepLink = "aliexpress://item/100500987654.html?spm=a2g0o.home"
        val expected = "https://www.aliexpress.com/item/100500987654.html?spm=a2g0o.home"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_embeddedHttpsFallback() {
        val deepLink = "intent://path/prefix/https://m.aliexpress.com/item/123.html&extra=123"
        val expected = "https://m.aliexpress.com/item/123.html"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_nonHttpReturnsNull() {
        assertNull(DeepLinkHelper.extractEmbeddedWebUrl("aliexpress://home"))
        assertNull(DeepLinkHelper.extractEmbeddedWebUrl("myapp://action/do_something"))
        assertNull(DeepLinkHelper.extractEmbeddedWebUrl(""))
    }

    @Test
    fun unwrapRedirectShim_instagramAndFacebookAndReddit() {
        assertEquals(
            "https://x.com/example/status/123",
            DeepLinkHelper.unwrapRedirectShim("https://l.instagram.com/?u=https%3A%2F%2Fx.com%2Fexample%2Fstatus%2F123&e=AT123")
        )
        assertEquals(
            "https://example.org/page",
            DeepLinkHelper.unwrapRedirectShim("https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.org%2Fpage&h=xyz")
        )
        assertEquals(
            "https://example.org/article",
            DeepLinkHelper.unwrapRedirectShim("https://lm.facebook.com/l.php?u=https%3A%2F%2Fexample.org%2Farticle")
        )
        assertEquals(
            "https://example.net/news",
            DeepLinkHelper.unwrapRedirectShim("https://out.reddit.com/t3_abc?url=https%3A%2F%2Fexample.net%2Fnews&token=123")
        )
    }

    @Test
    fun unwrapRedirectShim_youtubeAndNormalUrls() {
        assertEquals(
            "https://example.com/docs",
            DeepLinkHelper.unwrapRedirectShim("https://www.youtube.com/redirect?event=video_description&q=https%3A%2F%2Fexample.com%2Fdocs")
        )
        assertNull(DeepLinkHelper.unwrapRedirectShim("https://www.youtube.com/watch?v=abc&q=test"))
        assertNull(DeepLinkHelper.unwrapRedirectShim("https://www.instagram.com/someuser/"))
        assertNull(DeepLinkHelper.unwrapRedirectShim("https://www.reddit.com/r/privacy/"))
    }
}
