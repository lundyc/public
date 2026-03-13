package com.matchdaymedia.app.domain.model

data class Match(
    val id: Long = 0L,
    val date: String,
    val kickoffTime: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
    val isHome: Boolean,
    val status: MatchStatus = MatchStatus.UPCOMING,
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val notes: String = "",
    val opponentBadgeUri: String? = null,
    val competitionBadgeUri: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

data class Player(
    val id: Long = 0L,
    val name: String,
    val squadNumber: Int? = null,
    val position: String? = null,
    val active: Boolean = true,
)

data class MatchSquadEntry(
    val id: Long = 0L,
    val matchId: Long,
    val playerId: Long,
    val isStarting: Boolean,
    val benchOrder: Int? = null,
)

data class MatchEvent(
    val id: Long = 0L,
    val matchId: Long,
    val minute: Int?,
    val type: EventType,
    val primaryPlayerName: String? = null,
    val secondaryPlayerName: String? = null,
    val teamSide: TeamSide,
    val homeScoreAfter: Int? = null,
    val awayScoreAfter: Int? = null,
    val notes: String = "",
    val createdAt: Long,
)

data class Graphic(
    val id: Long = 0L,
    val matchId: Long,
    val graphicType: GraphicType,
    val aspectRatio: AspectRatioType,
    val filePath: String? = null,
    val createdAt: Long,
    val exportedAt: Long? = null,
)

data class ResultOverride(
    val id: Long = 0L,
    val matchId: Long,
    val homeScoreOverride: Int,
    val awayScoreOverride: Int,
    val overrideStatus: String? = null,
    val note: String? = null,
    val updatedAt: Long,
)

data class BrandingConfig(
    val clubId: String = "primary",
    val clubName: String = "St Peter's",
    val primaryColor: Long = 0xFF144A86,
    val secondaryColor: Long = 0xFFE5E9F0,
    val accentColor: Long = 0xFFE43F5A,
    val clubBadgeUri: String? = null,
    val defaultSponsorName: String = "Matchday Sponsor",
    val defaultExportAspect: AspectRatioType = AspectRatioType.SQUARE,
    val defaultStorageFolderUri: String? = null,
    val socialHandle: String? = "@stpetersfc",
)

data class SyncedFixture(
    val id: String,
    val date: String,
    val kickoffTime: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
)

data class SyncedResult(
    val id: String,
    val date: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int,
    val awayScore: Int,
    val status: String,
)

data class SyncedLeagueRow(
    val id: String,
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

data class DisplayedResult(
    val homeScore: Int,
    val awayScore: Int,
    val status: String?,
    val note: String?,
    val source: ResultSource,
)

enum class ResultSource {
    OVERRIDE,
    SYNCED,
    LOCAL,
}

data class ParsedTeamSheet(
    val starters: List<String>,
    val substitutes: List<String>,
    val warnings: List<String> = emptyList(),
)

