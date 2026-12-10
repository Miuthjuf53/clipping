package com.metrolist.music.clip.model

import com.metrolist.music.lyrics.LyricsEntry
import com.metrolist.music.lyrics.LyricsUtils
import kotlin.math.max

object ClipLyricsProcessor {

    fun processRawLyrics(
        rawLyrics: String?,
        songDurationMs: Long,
    ): List<ClipLyricLine> {
        if (rawLyrics.isNullOrBlank() ||
            rawLyrics == com.metrolist.music.db.entities.LyricsEntity.LYRICS_NOT_FOUND
        ) {
            return emptyList()
        }
        val parsed = LyricsUtils.parseLyrics(rawLyrics)
        if (parsed.isNotEmpty()) {
            return processEntries(parsed, songDurationMs)
        }
        val plainEntries = rawLyrics.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { line -> LyricsEntry(0L, line) }
        return processEntries(plainEntries, songDurationMs)
    }

    fun processEntries(
        entries: List<LyricsEntry>,
        songDurationMs: Long,
    ): List<ClipLyricLine> {
        val cleaned = entries
            .filter { it.text.isNotBlank() && !it.isBackground }
            .sortedBy { it.time }

        if (cleaned.isEmpty()) return emptyList()

        val safeSongDuration = songDurationMs.coerceAtLeast(15_000L)
        val hasTimestamps = cleaned.any { it.time > 0L }

        val timedEntries: List<Pair<LyricsEntry, Pair<Long, Long>>> =
            if (hasTimestamps) {
                cleaned.mapIndexed { index, entry ->
                    val startMs = entry.time.coerceAtLeast(0L)
                    val nextStart = cleaned.getOrNull(index + 1)?.time
                    val rawEnd = when {
                        nextStart != null && nextStart > startMs -> nextStart
                        else -> minOf(startMs + 5_000L, safeSongDuration)
                    }
                    val endMs = max(rawEnd, startMs + 450L)
                    entry to (startMs to endMs)
                }
            } else {
                // Plain unsynced lyrics: distribute lines evenly across song duration
                val slice = (safeSongDuration.toDouble() / cleaned.size.coerceAtLeast(1)).toLong().coerceAtLeast(1_500L)
                cleaned.mapIndexed { index, entry ->
                    val startMs = index * slice
                    val endMs = minOf(startMs + slice, safeSongDuration)
                    entry to (startMs to max(endMs, startMs + 800L))
                }
            }

        return timedEntries.mapIndexed { index, (entry, range) ->
            val (startMs, endMs) = range
            val words = buildWordTimings(entry, startMs, endMs)
            ClipLyricLine(
                index = index,
                startMs = startMs,
                endMs = endMs,
                text = entry.text.trim(),
                words = words,
            )
        }
    }

    private fun buildWordTimings(
        entry: LyricsEntry,
        lineStartMs: Long,
        lineEndMs: Long,
    ): List<ClipWordTiming> {
        val existingWords = entry.words
        if (!existingWords.isNullOrEmpty()) {
            val mapped = existingWords.mapNotNull { w ->
                val cleaned = w.text.trim()
                if (cleaned.isEmpty()) return@mapNotNull null
                val start = (w.startTime * 1000.0).toLong().coerceAtLeast(lineStartMs)
                val end = max((w.endTime * 1000.0).toLong(), start + 80L)
                ClipWordTiming(
                    text = cleaned,
                    startMs = start,
                    endMs = end,
                    hasTrailingSpace = w.hasTrailingSpace,
                )
            }
            if (mapped.isNotEmpty()) return mapped
        }

        // Estimate word timing by splitting the line duration evenly across its words
        val tokens = entry.text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()

        val totalDuration = (lineEndMs - lineStartMs).coerceAtLeast(tokens.size * 120L)
        val perWordMs = totalDuration.toDouble() / tokens.size

        return tokens.mapIndexed { i, token ->
            val wStart = lineStartMs + (i * perWordMs).toLong()
            val wEnd = if (i == tokens.lastIndex) lineEndMs else lineStartMs + ((i + 1) * perWordMs).toLong()
            ClipWordTiming(
                text = token,
                startMs = wStart,
                endMs = max(wEnd, wStart + 80L),
                hasTrailingSpace = i != tokens.lastIndex,
            )
        }
    }

    fun findActiveLine(
        lines: List<ClipLyricLine>,
        timeMs: Long,
    ): ClipLyricLine? {
        if (lines.isEmpty()) return null
        return lines.lastOrNull { timeMs >= it.startMs && timeMs < it.endMs }
            ?: lines.lastOrNull { timeMs >= it.startMs }
            ?: lines.firstOrNull()
    }
}
