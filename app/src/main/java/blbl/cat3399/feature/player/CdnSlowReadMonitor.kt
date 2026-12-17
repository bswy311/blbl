package blbl.cat3399.feature.player

/**
 * Detects sustained slow reads from a single CDN connection.
 *
 * Only reports slowness after a full window has elapsed (so bursty but healthy downloads are
 * unaffected). [requiredBytesPerSecond] is derived from the selected track bandwidth.
 */
internal class CdnSlowReadMonitor(
    private val requiredBytesPerSecond: Long,
    private val windowMs: Long = DEFAULT_WINDOW_MS,
    private val ratio: Double = DEFAULT_RATIO,
) {
    private var windowStartAtMs: Long = 0L
    private var windowBytes: Long = 0L

    fun reset() {
        windowStartAtMs = 0L
        windowBytes = 0L
    }

    /** Feed bytes just read at [nowMs]; returns true when the finished window was too slow. */
    fun onBytes(bytes: Int, nowMs: Long): Boolean {
        if (requiredBytesPerSecond <= 0L || bytes <= 0) return false
        if (windowStartAtMs <= 0L) windowStartAtMs = nowMs
        windowBytes += bytes
        val elapsedMs = nowMs - windowStartAtMs
        if (elapsedMs < windowMs) return false
        val threshold = (requiredBytesPerSecond * ratio).toLong().coerceAtLeast(1L)
        val bytesPerSecond = windowBytes * 1000L / elapsedMs.coerceAtLeast(1L)
        windowStartAtMs = nowMs
        windowBytes = 0L
        return bytesPerSecond < threshold
    }

    companion object {
        const val DEFAULT_WINDOW_MS = 5_000L
        const val DEFAULT_RATIO = 0.5
    }
}
