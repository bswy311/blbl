package blbl.cat3399.feature.player

import blbl.cat3399.core.prefs.AppPrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CdnCandidateOrderTest {
    private val pcdn = "https://upos-sz-302ppio.bilivideo.com/upgcxcode/a.m4s?e=1"
    private val mirror = "https://upos-sz-mirrorcos.bilivideo.com/upgcxcode/a.m4s?e=1"
    private val estgoss = "https://upos-sz-estgoss.bilivideo.com/upgcxcode/a.m4s?e=1"
    private val mcdn = "https://xy116x196x134x81xy.mcdn.bilivideo.cn/upgcxcode/a.m4s?e=1"

    @Test
    fun pcdnHost_isDetected() {
        assertTrue(CdnCandidateOrder.isPcdnUrl(pcdn))
        assertFalse(CdnCandidateOrder.isPcdnUrl(mirror))
        assertFalse(CdnCandidateOrder.isPcdnUrl(estgoss))
        assertFalse(CdnCandidateOrder.isPcdnUrl(mcdn))
    }

    @Test
    fun order_demotesPcdnBehindNormalBilivideoHosts() {
        val ordered =
            CdnCandidateOrder.order(
                urls = listOf(pcdn, mirror),
                preference = AppPrefs.PLAYER_CDN_BILIVIDEO,
            )
        assertEquals(listOf(mirror, pcdn), ordered)
    }

    @Test
    fun order_keepsStableOrderForNormalHosts() {
        val ordered =
            CdnCandidateOrder.order(
                urls = listOf(estgoss, mirror, pcdn),
                preference = AppPrefs.PLAYER_CDN_BILIVIDEO,
            )
        assertEquals(listOf(estgoss, mirror, pcdn), ordered)
    }

    @Test
    fun order_mcdnPreferenceStillKeepsPcdnLast() {
        val ordered =
            CdnCandidateOrder.order(
                urls = listOf(pcdn, mirror, mcdn),
                preference = AppPrefs.PLAYER_CDN_MCDN,
            )
        assertEquals(listOf(mcdn, mirror, pcdn), ordered)
    }

    @Test
    fun order_keepsPcdnWhenItIsTheOnlyCandidate() {
        val ordered =
            CdnCandidateOrder.order(
                urls = listOf(pcdn),
                preference = AppPrefs.PLAYER_CDN_BILIVIDEO,
            )
        assertEquals(listOf(pcdn), ordered)
    }

    @Test
    fun order_trimsFiltersAndDeduplicates() {
        val ordered =
            CdnCandidateOrder.order(
                urls = listOf("  $mirror  ", mirror, "", "   ", pcdn, pcdn),
                preference = AppPrefs.PLAYER_CDN_BILIVIDEO,
            )
        assertEquals(listOf(mirror, pcdn), ordered)
    }

    @Test
    fun hostOf_parsesAuthorityWithoutAndroidUri() {
        assertEquals("upos-sz-302ppio.bilivideo.com", CdnCandidateOrder.hostOf(pcdn))
        assertEquals("example.com", CdnCandidateOrder.hostOf("https://user:pass@example.com:8443/a?x=1"))
        assertEquals("", CdnCandidateOrder.hostOf("  "))
    }
}
