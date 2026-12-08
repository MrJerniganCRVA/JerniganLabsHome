package com.jerniganlabs.site

import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Duration
import java.util.ArrayDeque
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory, per-key rolling-window limiter. Good enough for one small instance;
 * counts reset on restart, which is fine for a contact form.
 */
@Component
class RateLimiter(
    private val properties: ContactProperties,
    private val clock: Clock,
) {
    private val window = Duration.ofHours(1)
    private val hits = ConcurrentHashMap<String, ArrayDeque<Long>>()

    /** Records an attempt for [key] and returns false if it is over the limit. */
    fun tryAcquire(key: String): Boolean {
        val now = clock.millis()
        val cutoff = now - window.toMillis()
        val queue = hits.computeIfAbsent(key) { ArrayDeque() }
        synchronized(queue) {
            while (queue.isNotEmpty() && queue.peekFirst() <= cutoff) queue.pollFirst()
            if (queue.size >= properties.maxPerHour) return false
            queue.addLast(now)
            return true
        }
    }
}
