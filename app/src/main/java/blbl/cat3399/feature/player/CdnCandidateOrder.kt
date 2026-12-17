package blbl.cat3399.feature.player

import blbl.cat3399.core.prefs.AppPrefs
import java.util.Locale

/**
 * Orders CDN candidate URLs for media playback and segment probing.
 *
 * Keeps the existing "CDN线路" preference semantics (mcdn / bilivideo first), then moves known
 * slow PCDN hosts (e.g. `upos-sz-302ppio.bilivideo.com`, which B站 App 接口 frequently puts
 * first) to the end while keeping relative order stable.
 */
internal object CdnCandidateOrder {
    fun order(urls: List<String>, preference: String): List<String> {
        val candidates = urls.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (candidates.isEmpty()) return emptyList()

        val preferred =
            when (preference) {
                AppPrefs.PLAYER_CDN_MCDN -> candidates.filter(::isMcdnUrl)
                AppPrefs.PLAYER_CDN_BILIVIDEO -> candidates.filter(::isBilivideoUrl)
                else -> emptyList()
            }
        val ordered =
            if (preferred.isEmpty()) {
                candidates
            } else {
                preferred + candidates.filterNot { preferred.contains(it) }
            }
        val (normal, pcdn) = ordered.partition { !isPcdnUrl(it) }
        return normal + pcdn
    }

    internal fun hostOf(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return ""
        val schemeEnd = trimmed.indexOf("://")
        val start = if (schemeEnd >= 0) schemeEnd + 3 else 0
        var end = trimmed.length
        for (i in start until trimmed.length) {
            val c = trimmed[i]
            if (c == '/' || c == '?' || c == '#') {
                end = i
                break
            }
        }
        var authority = trimmed.substring(start, end)
        val at = authority.lastIndexOf('@')
        if (at >= 0) authority = authority.substring(at + 1)
        val colon = authority.lastIndexOf(':')
        if (colon >= 0 && authority.lastIndexOf(']') < colon) {
            authority = authority.substring(0, colon)
        }
        return authority.trim().lowercase(Locale.US)
    }

    internal fun isMcdnUrl(url: String): Boolean {
        val host = hostOf(url)
        return host.contains("mcdn") && host.contains("bilivideo")
    }

    internal fun isBilivideoUrl(url: String): Boolean {
        val host = hostOf(url)
        return host.contains("bilivideo") && !isMcdnUrl(url)
    }

    internal fun isPcdnUrl(url: String): Boolean {
        val host = hostOf(url)
        if (host.isEmpty()) return false
        if (host.contains("302ppio") || host.contains("pcdn")) return true
        val label = host.substringBefore('.')
        return label.startsWith("upos-") && label.contains("-302")
    }
}
