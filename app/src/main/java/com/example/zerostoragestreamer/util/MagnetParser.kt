package com.example.zerostoragestreamer.util

import java.net.URLDecoder

data class MagnetInfo(
    val rawTitle: String,
    val cleanTitle: String,
    val year: Int?,
    val season: Int?,
    val episode: Int?
)

object MagnetParser {
    private val tagPatterns = listOf(
        "(?i)1080p",
        "(?i)2160p",
        "(?i)4k",
        "(?i)web-dl",
        "(?i)blu?ray",
        "(?i)x264",
        "(?i)x265",
        "(?i)hevc",
        "(?i)hdr",
        "(?i)release[\\s\\-]+group"
    )
    private val yearPattern = Regex("""(19|20)\d{2}""")
    private val seasonEpisodePattern = Regex("""S(\d{1,2})[ .\-]?E(\d{1,2})""")
    private val seasonEpisodeAlternative = Regex("""(\d{1,2})[ .\-]?(\d{1,2})""")

    fun parse(uri: String): MagnetInfo? {
        val decoded = URLDecoder.decode(uri, "UTF-8")
        val dnMatch = decoded.matches(Regex("""dn=\s*([^&]+)""")).let { it?.substringAfter("dn=") }
        return dnMatch?.let { raw ->
            val rawTitle = raw
            val cleaned = rawTitle
                .replace(Regex("""\s*\([^)]+\)"""), "")
                .replace(Regex("""[\d\w]+p"""), "")
                .replace(Regex("""[\d\w]+k"""), "")
                .replace(Regex("""[\d\w]+\-?[\d\w]+"""), "")
                .replace(Regex("""[a-zA-Z]+[\s\-]+[a-zA-Z]+"""), "")
                .trim()
                .replace(Regex("""\s+"""), " ")
                .replace(Regex("""^\s+|\s+$"""), "")
            val yearMatch = yearPattern.find(cleaned)
            val year = yearMatch?.value?.toIntOrNull()

            var season: Int? = null
            var episode: Int? = null

            val seasonEpisode = seasonEpisodePattern.find(cleaned)?.let { match ->
                season = match.groupValues[1].toInt()
                episode = match.groupValues[2].toInt()
                true
            } ?: seasonEpisodeAlternative.find(cleaned)?.let { match ->
                season = match.groupValues[1].toInt()
                episode = match.groupValues[2].toInt()
                true
            }

            MagnetInfo(
                rawTitle = rawTitle,
                cleanTitle = cleaned,
                year = year,
                season = season,
                episode = episode
            )
        }
    }
}