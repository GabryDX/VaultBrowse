package com.heronikostudios.vaultbrowse

import android.net.Uri
import java.net.URLDecoder

/**
 * Helper to intercept and extract embedded HTTP/HTTPS web URLs from custom app deep links
 * (e.g. aliexpress://goto?url=https%3A%2F%2F... or intent://...#Intent;S.browser_fallback_url=...;end).
 * Prevents net::ERR_UNKNOWN_URL_SCHEME errors in WebViews and enables seamless in-sandbox navigation.
 */
object DeepLinkHelper {

    private val TARGET_PARAM_KEYS = setOf(
        "url",
        "target_url",
        "target",
        "dest",
        "destination",
        "redirect",
        "redirect_url",
        "link",
        "return_url",
        "back_url"
    )

    private val REDIRECT_SHIM_PARAM_KEYS = mapOf(
        "l.instagram.com" to setOf("u"),
        "l.facebook.com" to setOf("u"),
        "lm.facebook.com" to setOf("u"),
        "l.messenger.com" to setOf("u"),
        "l.threads.net" to setOf("u"),
        "out.reddit.com" to setOf("url"),
        "www.youtube.com" to setOf("q"),
        "youtube.com" to setOf("q"),
        "www.linkedin.com" to setOf("url"),
        "linkedin.com" to setOf("url"),
        "www.tiktok.com" to setOf("target"),
        "tiktok.com" to setOf("target"),
        "www.pinterest.com" to setOf("url"),
        "pinterest.com" to setOf("url"),
        "www.google.com" to setOf("q", "url"),
        "google.com" to setOf("q", "url")
    )

    private val PATH_RESTRICTED_SHIMS = mapOf(
        "www.youtube.com" to "/redirect",
        "youtube.com" to "/redirect",
        "www.linkedin.com" to "/redir/redirect",
        "linkedin.com" to "/redir/redirect",
        "www.tiktok.com" to "/link/",
        "tiktok.com" to "/link/",
        "www.pinterest.com" to "/offsite",
        "pinterest.com" to "/offsite",
        "www.google.com" to "/url",
        "google.com" to "/url"
    )

    /**
     * Unwraps known platform outbound redirect shims (e.g. l.instagram.com/?u=...,
     * l.facebook.com/l.php?u=..., out.reddit.com/...?url=..., youtube.com/redirect?q=...)
     * so the WebView never navigates onto a blank/stuck tracking shim before opening
     * an external link or showing the External Link chooser.
     */
    fun unwrapRedirectShim(rawUrl: String): String? {
        if (!isValidHttpUrl(rawUrl)) return null
        val uri = try {
            java.net.URI(rawUrl)
        } catch (_: Exception) {
            return null
        }
        val host = uri.host?.lowercase() ?: return null
        val paramKeys = REDIRECT_SHIM_PARAM_KEYS[host] ?: return null
        val requiredPath = PATH_RESTRICTED_SHIMS[host]
        if (requiredPath != null) {
            val path = uri.rawPath?.lowercase() ?: return null
            if (!path.startsWith(requiredPath)) return null
        }
        val query = uri.rawQuery ?: return null
        for (pair in query.split('&')) {
            val idx = pair.indexOf('=')
            if (idx == -1) continue
            val key = pair.substring(0, idx).trim().lowercase()
            if (key in paramKeys) {
                val encoded = pair.substring(idx + 1).trim()
                val decoded = try {
                    URLDecoder.decode(encoded, "UTF-8")
                } catch (_: Exception) {
                    encoded
                }
                if (isValidHttpUrl(decoded)) {
                    return decoded
                }
            }
        }
        return null
    }

    fun extractEmbeddedWebUrl(uri: Uri): String? {
        return extractEmbeddedWebUrl(uri.toString())
    }

    /**
     * Extracts an embedded web (HTTP/HTTPS) URL from a custom app URI string.
     * Examples:
     * - aliexpress://goto?url=https%3A%2F%2Fwww.aliexpress.com%2Fitem%2F123.html -> https://www.aliexpress.com/item/123.html
     * - aliexpress://item/100500123.html -> https://www.aliexpress.com/item/100500123.html
     */
    fun extractEmbeddedWebUrl(rawUrl: String): String? {
        if (rawUrl.isBlank()) return null

        // 1. Check known query parameters
        val query = rawUrl.substringAfter('?', "")
        if (query.isNotEmpty()) {
            val pairs = query.split('&')
            for (pair in pairs) {
                val idx = pair.indexOf('=')
                if (idx != -1) {
                    val key = pair.substring(0, idx).trim().lowercase()
                    if (key in TARGET_PARAM_KEYS) {
                        val encodedValue = pair.substring(idx + 1).trim()
                        val decoded = try {
                            URLDecoder.decode(encodedValue, "UTF-8")
                        } catch (_: Exception) {
                            encodedValue
                        }
                        if (isValidHttpUrl(decoded)) {
                            return decoded
                        }
                    }
                }
            }
        }

        // 2. Platform-specific conversion (e.g. aliexpress://item/123 -> https://www.aliexpress.com/item/123)
        if (rawUrl.startsWith("aliexpress://", ignoreCase = true)) {
            val pathAndQuery = rawUrl.substring(13)
            val hostOrPath = pathAndQuery.substringBefore('?')
            if (hostOrPath.startsWith("item/", ignoreCase = true) || hostOrPath.startsWith("product/", ignoreCase = true)) {
                val queryPart = if (pathAndQuery.contains('?')) "?" + pathAndQuery.substringAfter('?') else ""
                return "https://www.aliexpress.com/$hostOrPath$queryPart"
            }
        }

        // 3. Fallback scan for embedded http:// or https:// anywhere in raw URI
        val httpIdx = rawUrl.indexOf("http://", ignoreCase = true)
        val httpsIdx = rawUrl.indexOf("https://", ignoreCase = true)
        val startIdx = when {
            httpIdx != -1 && httpsIdx != -1 -> minOf(httpIdx, httpsIdx)
            httpIdx != -1 -> httpIdx
            httpsIdx != -1 -> httpsIdx
            else -> -1
        }
        if (startIdx != -1) {
            val sub = rawUrl.substring(startIdx)
            val decoded = try {
                URLDecoder.decode(sub, "UTF-8")
            } catch (_: Exception) {
                sub
            }
            val clean = decoded.takeWhile { it != '&' && it != '#' && !it.isWhitespace() }
            if (isValidHttpUrl(clean)) {
                return clean
            }
        }

        return null
    }

    private fun isValidHttpUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase()
        return lower.startsWith("http://") || lower.startsWith("https://")
    }
}
