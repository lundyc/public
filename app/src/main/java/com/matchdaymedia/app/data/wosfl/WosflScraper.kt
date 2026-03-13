package com.matchdaymedia.app.data.wosfl

import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.HttpStatusException

data class Fixture(
    val date: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
    val kickoff: String,
    val competition: String,
)

data class ScrapedResult(
    val date: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int,
    val awayScore: Int,
    val status: String,
)

data class StandingRow(
    val position: Int,
    val team: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int,
)

@Singleton
class WosflScraper @Inject constructor() {
    suspend fun fetchFixtures(teamUrl: String): List<Fixture> = withContext(Dispatchers.IO) {
        val url = teamUrl.trim()
        require(url.startsWith("http://") || url.startsWith("https://")) {
            "Invalid WOSFL URL. Include http:// or https://"
        }

        val document = fetchDocument(url)

        val fixtures = document.select("table tr")
            .mapNotNull(::parseFixtureRow)
            .distinctBy { "${it.date}|${it.homeTeam}|${it.awayTeam}|${it.kickoff}" }

        if (fixtures.isEmpty()) {
            throw IllegalStateException("No fixtures found. The page format may have changed.")
        }

        fixtures
    }

    suspend fun fetchResults(resultsUrl: String): List<ScrapedResult> = withContext(Dispatchers.IO) {
        val url = resultsUrl.trim()
        require(url.startsWith("http://") || url.startsWith("https://")) {
            "Invalid results URL. Include http:// or https://"
        }

        val startUrl = canonicalizeUrl(url)
        val queue = ArrayDeque<String>().apply { add(startUrl) }
        val visited = linkedSetOf<String>()
        val allResults = mutableListOf<ScrapedResult>()

        while (queue.isNotEmpty() && visited.size < MAX_RESULTS_PAGES) {
            val pageUrl = canonicalizeUrl(queue.removeFirst())
            if (!visited.add(pageUrl)) continue

            val document = fetchDocument(pageUrl)
            allResults += document.select("table tr").mapNotNull(::parseResultRow)

            extractPaginationUrls(document, pageUrl).forEach { candidate ->
                val normalizedCandidate = canonicalizeUrl(candidate)
                if (!shouldFollowResultsPagination(startUrl, normalizedCandidate)) return@forEach
                if (normalizedCandidate in visited || normalizedCandidate in queue) return@forEach
                queue.addLast(normalizedCandidate)
            }
        }

        val results = allResults
            .distinctBy { "${it.date}|${it.homeTeam}|${it.awayTeam}|${it.homeScore}|${it.awayScore}" }

        if (results.isEmpty()) {
            throw IllegalStateException("No results found. The results page format may have changed.")
        }

        results
    }

    suspend fun fetchStandings(standingsUrl: String): List<StandingRow> = withContext(Dispatchers.IO) {
        val url = standingsUrl.trim()
        require(url.startsWith("http://") || url.startsWith("https://")) {
            "Invalid standings URL. Include http:// or https://"
        }

        val document = fetchDocument(url)

        val rows = document.select("table tr")
            .mapNotNull(::parseStandingRow)
            .sortedBy { it.position }

        if (rows.isEmpty()) {
            throw IllegalStateException("No standings found. The standings page format may have changed.")
        }
        rows
    }

    private fun parseFixtureRow(row: Element): Fixture? {
        val cells = row.select("td")
        if (cells.isEmpty()) return null

        parseFixtureRowFromStructuredCells(cells)?.let { return it }

        val values = cells.map { cell ->
            normalizeWhitespace(cell.text())
        }.filter { it.isNotBlank() }

        if (values.size < 3) return null
        if (values.first().equals("date", ignoreCase = true)) return null

        val date = values.firstOrNull { DATE_REGEX.containsMatchIn(it) } ?: values.firstOrNull().orEmpty()
        val kickoff = values.firstOrNull { TIME_REGEX.containsMatchIn(it) }
            ?.let { TIME_REGEX.find(it)?.value ?: it }
            .orEmpty()
        val fixturePair = extractHomeAway(values)
        val competition = values.firstOrNull { COMPETITION_HINT_REGEX.containsMatchIn(it) }
            ?: values.getOrNull(values.lastIndex - 1).orEmpty()
        val venue = values.firstOrNull { VENUE_HINT_REGEX.containsMatchIn(it) && it !in fixturePair }
            ?: values.lastOrNull().orEmpty()

        val home = fixturePair.firstOrNull().orEmpty()
        val away = fixturePair.getOrNull(1).orEmpty()
        if (date.isBlank() || home.isBlank() || away.isBlank()) return null

        return Fixture(
            date = date,
            homeTeam = home,
            awayTeam = away,
            venue = venue,
            kickoff = kickoff,
            competition = competition,
        )
    }

    private fun parseFixtureRowFromStructuredCells(cells: List<Element>): Fixture? {
        if (cells.size < 5) return null

        val dateCell = normalizeWhitespace(cells[0].text())
        if (dateCell.equals("date time", ignoreCase = true)) return null

        val date = DATE_REGEX.find(dateCell)?.value ?: return null
        val kickoff = TIME_REGEX.find(dateCell)?.value.orEmpty()

        val homeTeam = extractTeamName(cells[1])
        val awayTeam = extractTeamName(cells[3])
        if (homeTeam.isBlank() || awayTeam.isBlank()) return null

        val details = normalizeWhitespace(cells[4].text())
        val competitionAndVenue = parseCompetitionAndVenue(details)

        return Fixture(
            date = date,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            venue = competitionAndVenue.second,
            kickoff = kickoff,
            competition = competitionAndVenue.first,
        )
    }

    private fun parseResultRow(row: Element): ScrapedResult? {
        val cells = row.select("td")
        if (cells.isEmpty()) return null

        parseResultRowFromStructuredCells(cells)?.let { return it }

        val values = cells.map { cell ->
            normalizeWhitespace(cell.text())
        }.filter { it.isNotBlank() }

        if (values.size < 3) return null
        if (values.first().equals("date", ignoreCase = true) || values.first().equals("result", ignoreCase = true)) {
            return null
        }

        val date = values.firstOrNull { DATE_REGEX.containsMatchIn(it) } ?: values.firstOrNull().orEmpty()
        val kickoff = values.firstOrNull { TIME_REGEX.containsMatchIn(it) }
            ?.let { TIME_REGEX.find(it)?.value ?: it }
            .orEmpty()
        val competition = values.firstOrNull { COMPETITION_HINT_REGEX.containsMatchIn(it) }
            ?: values.lastOrNull().orEmpty()
        val status = values.firstOrNull { RESULT_STATUS_REGEX.containsMatchIn(it) } ?: "FT"

        val scoredFixture = values.firstNotNullOfOrNull(::extractScoredFixture)
        val scored = scoredFixture ?: run {
            val scoreCell = values.firstOrNull { SCORE_REGEX.containsMatchIn(it) } ?: return null
            val score = parseScore(scoreCell) ?: return null
            val teams = extractHomeAway(values)
            if (teams.size < 2) return null
            ScoredFixture(teams[0], teams[1], score.first, score.second)
        }

        if (date.isBlank() || scored.homeTeam.isBlank() || scored.awayTeam.isBlank()) return null
        val dateWithTime = if (kickoff.isNotBlank()) "$date $kickoff" else date

        return ScrapedResult(
            date = dateWithTime,
            competition = competition,
            homeTeam = scored.homeTeam,
            awayTeam = scored.awayTeam,
            homeScore = scored.homeScore,
            awayScore = scored.awayScore,
            status = status,
        )
    }

    private fun parseResultRowFromStructuredCells(cells: List<Element>): ScrapedResult? {
        if (cells.size < 5) return null

        val dateCell = normalizeWhitespace(cells[0].text())
        if (dateCell.equals("date time", ignoreCase = true)) return null

        val date = DATE_REGEX.find(dateCell)?.value ?: return null
        val kickoff = TIME_REGEX.find(dateCell)?.value.orEmpty()

        val homeTeam = extractTeamName(cells[1])
        val awayTeam = extractTeamName(cells[3])
        if (homeTeam.isBlank() || awayTeam.isBlank()) return null

        val scorePair = parseScore(cells[2].text()) ?: return null
        val competition = normalizeWhitespace(cells[4].text())
        val status = detectStatus(cells[2].text(), cells[4].text())
        val dateWithTime = if (kickoff.isNotBlank()) "$date $kickoff" else date

        return ScrapedResult(
            date = dateWithTime,
            competition = competition,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            homeScore = scorePair.first,
            awayScore = scorePair.second,
            status = status,
        )
    }

    private fun extractHomeAway(values: List<String>): List<String> {
        val fixtureCell = values.firstOrNull { value ->
            value.contains(" v ", ignoreCase = true) || value.contains(" vs ", ignoreCase = true)
        }
        if (fixtureCell != null) {
            val normalized = fixtureCell
                .replace(" vs. ", " v ", ignoreCase = true)
                .replace(" vs ", " v ", ignoreCase = true)
            val split = normalized.split(Regex("\\s+v\\s+", RegexOption.IGNORE_CASE))
                .map { it.trim() }
                .filter { it.isNotBlank() }
            if (split.size >= 2) return split.take(2)
        }

        val maybeHome = values.getOrNull(1).orEmpty()
        val maybeAway = values.getOrNull(2).orEmpty()
        if (maybeHome.isNotBlank() && maybeAway.isNotBlank()) {
            return listOf(maybeHome, maybeAway)
        }

        return emptyList()
    }

    private fun extractScoredFixture(value: String): ScoredFixture? {
        val normalized = value.replace(Regex("\\s+"), " ").trim()
        val match = SCORED_FIXTURE_REGEX.find(normalized) ?: return null
        val home = match.groupValues.getOrNull(1)?.trim().orEmpty()
        val homeScore = match.groupValues.getOrNull(2)?.toIntOrNull() ?: return null
        val awayScore = match.groupValues.getOrNull(3)?.toIntOrNull() ?: return null
        val away = match.groupValues.getOrNull(4)?.trim().orEmpty()
        if (home.isBlank() || away.isBlank()) return null
        return ScoredFixture(
            homeTeam = home,
            awayTeam = away,
            homeScore = homeScore,
            awayScore = awayScore,
        )
    }

    private fun parseScore(value: String): Pair<Int, Int>? {
        val match = SCORE_REGEX.find(value) ?: return null
        val home = match.groupValues.getOrNull(1)?.toIntOrNull() ?: return null
        val away = match.groupValues.getOrNull(2)?.toIntOrNull() ?: return null
        return home to away
    }

    private fun parseCompetitionAndVenue(details: String): Pair<String, String> {
        if (details.isBlank()) return "" to ""
        val clean = details.replace(" @", "@").replace("@ ", "@")
        if (clean.contains("@")) {
            val parts = clean.split("@", limit = 2)
            val competition = parts.getOrNull(0).orEmpty().trim().ifBlank { details.trim() }
            val venue = parts.getOrNull(1).orEmpty().trim()
            return competition to venue
        }
        return details.trim() to ""
    }

    private fun extractPaginationUrls(
        document: org.jsoup.nodes.Document,
        currentUrl: String,
    ): List<String> {
        return document.select("ul.pagination a[href], .pagination a[href]")
            .mapNotNull { anchor ->
                val absolute = anchor.absUrl("href").takeIf { it.isNotBlank() }
                    ?: resolveUrl(currentUrl, anchor.attr("href"))
                absolute?.takeIf { it.isNotBlank() }
            }
            .distinct()
    }

    private fun resolveUrl(baseUrl: String, href: String): String? {
        val cleanHref = href.trim()
        if (cleanHref.isBlank()) return null
        return runCatching {
            URI(baseUrl).resolve(cleanHref).toString()
        }.getOrNull()
    }

    private fun shouldFollowResultsPagination(startUrl: String, candidateUrl: String): Boolean {
        val startUri = runCatching { URI(startUrl) }.getOrNull() ?: return false
        val candidateUri = runCatching { URI(candidateUrl) }.getOrNull() ?: return false
        if (!startUri.host.equals(candidateUri.host, ignoreCase = true)) return false

        val scopePrefix = paginationScopePath(startUri.path ?: "")
        val candidatePath = candidateUri.path ?: return false
        return candidatePath.startsWith(scopePrefix)
    }

    private fun paginationScopePath(path: String): String {
        val withoutPageNumber = path.replace(PAGE_PATH_SUFFIX_REGEX, "")
        return withoutPageNumber.removeSuffix(".html")
    }

    private fun canonicalizeUrl(url: String): String {
        return runCatching {
            val uri = URI(url.trim())
            URI(
                uri.scheme?.lowercase(),
                uri.userInfo,
                uri.host?.lowercase(),
                normalizePort(uri.scheme, uri.port),
                uri.path,
                uri.query,
                null,
            ).toString()
        }.getOrDefault(url.trim())
    }

    private fun normalizePort(scheme: String?, port: Int): Int {
        return when {
            scheme.equals("http", ignoreCase = true) && port == 80 -> -1
            scheme.equals("https", ignoreCase = true) && port == 443 -> -1
            else -> port
        }
    }

    private fun normalizeWhitespace(value: String): String {
        return value.replace(Regex("\\s+"), " ").trim()
    }

    private fun extractTeamName(cell: Element): String {
        return normalizeWhitespace(cell.text())
            .replace("  ", " ")
    }

    private fun detectStatus(scoreCellText: String, detailsCellText: String): String {
        val joined = "$scoreCellText $detailsCellText"
        return RESULT_STATUS_REGEX.find(joined)?.value?.uppercase() ?: "FT"
    }

    private fun parseStandingRow(row: Element): StandingRow? {
        val cells = row.select("td")
        if (cells.size < 8) return null
        val values = cells.map { it.text().replace(Regex("\\s+"), " ").trim() }
        if (values.firstOrNull()?.equals("pos", true) == true) return null

        val numbers = values.map { value -> value.toIntOrNull() }
        val position = numbers.firstOrNull() ?: return null
        val team = values.getOrNull(1).orEmpty()
        if (team.isBlank()) return null

        val played = numbers.getOrNull(2) ?: 0
        val won = numbers.getOrNull(3) ?: 0
        val drawn = numbers.getOrNull(4) ?: 0
        val lost = numbers.getOrNull(5) ?: 0
        val goalsFor = numbers.getOrNull(6) ?: 0
        val goalsAgainst = numbers.getOrNull(7) ?: 0
        val goalDifference = numbers.getOrNull(8) ?: (goalsFor - goalsAgainst)
        val points = numbers.getOrNull(9) ?: numbers.lastOrNull() ?: 0

        return StandingRow(
            position = position,
            team = team,
            played = played,
            won = won,
            drawn = drawn,
            lost = lost,
            goalsFor = goalsFor,
            goalsAgainst = goalsAgainst,
            goalDifference = goalDifference,
            points = points,
        )
    }

    private fun fetchDocument(url: String): org.jsoup.nodes.Document {
        return try {
            connection(url).get()
        } catch (status: HttpStatusException) {
            if (status.statusCode == 403) {
                // WOSFL blocks bot-like requests. Prime a session then retry with browser-style headers.
                runCatching {
                    val session = Jsoup.newSession()
                    session.newRequest(BASE_URL).get()
                    session.newRequest(url)
                        .userAgent(BROWSER_USER_AGENT)
                        .referrer(BASE_URL)
                        .header("Accept", HTML_ACCEPT_HEADER)
                        .header("Accept-Language", "en-GB,en;q=0.9")
                        .timeout(20_000)
                        .get()
                }.getOrElse {
                    throw IllegalStateException(
                        "WOSFL rejected the request (403). Please retry in a minute, then re-check URL.",
                        it,
                    )
                }
            } else {
                throw IllegalStateException("WOSFL returned HTTP ${status.statusCode}.", status)
            }
        }
    }

    private fun connection(url: String): Connection {
        return Jsoup.connect(url)
            .timeout(20_000)
            .followRedirects(true)
            .userAgent(BROWSER_USER_AGENT)
            .referrer(BASE_URL)
            .header("Accept", HTML_ACCEPT_HEADER)
            .header("Accept-Language", "en-GB,en;q=0.9")
            .header("Cache-Control", "no-cache")
    }

    private companion object {
        const val MAX_RESULTS_PAGES = 20
        const val BASE_URL = "https://www.wosfl.co.uk/"
        const val BROWSER_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36"
        const val HTML_ACCEPT_HEADER =
            "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif," +
                "image/webp,image/apng,*/*;q=0.8"
        val DATE_REGEX = Regex("""\b\d{1,2}[/-]\d{1,2}[/-]\d{2,4}\b|\b\d{1,2}\s+[A-Za-z]{3,9}\s+\d{2,4}\b""")
        val TIME_REGEX = Regex("""\b\d{1,2}:\d{2}\b""")
        val SCORE_REGEX = Regex("""\b(\d{1,2})\s*[-:]\s*(\d{1,2})\b""")
        val SCORED_FIXTURE_REGEX = Regex("""^(.+?)\s+(\d{1,2})\s*[-:]\s*(\d{1,2})\s+(.+)$""")
        val RESULT_STATUS_REGEX = Regex("""\b(ft|aet|pens|postponed|abandoned|cancelled)\b""", RegexOption.IGNORE_CASE)
        val VENUE_HINT_REGEX = Regex("""park|stadium|ground|arena|complex""", RegexOption.IGNORE_CASE)
        val COMPETITION_HINT_REGEX = Regex("""wosfl|league|division|cup""", RegexOption.IGNORE_CASE)
        val PAGE_PATH_SUFFIX_REGEX = Regex("""/\d+\.html$""")
    }

    private data class ScoredFixture(
        val homeTeam: String,
        val awayTeam: String,
        val homeScore: Int,
        val awayScore: Int,
    )
}
