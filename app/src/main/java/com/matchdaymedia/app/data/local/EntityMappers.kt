package com.matchdaymedia.app.data.local

import com.matchdaymedia.app.data.local.entity.GraphicEntity
import com.matchdaymedia.app.data.local.entity.MatchEntity
import com.matchdaymedia.app.data.local.entity.MatchEventEntity
import com.matchdaymedia.app.data.local.entity.MatchSquadEntity
import com.matchdaymedia.app.data.local.entity.PlayerEntity
import com.matchdaymedia.app.data.local.entity.ResultOverrideEntity
import com.matchdaymedia.app.data.local.entity.SyncedFixtureEntity
import com.matchdaymedia.app.data.local.entity.SyncedLeagueRowEntity
import com.matchdaymedia.app.data.local.entity.SyncedResultEntity
import com.matchdaymedia.app.domain.model.AspectRatioType
import com.matchdaymedia.app.domain.model.EventType
import com.matchdaymedia.app.domain.model.Graphic
import com.matchdaymedia.app.domain.model.GraphicType
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.MatchEvent
import com.matchdaymedia.app.domain.model.MatchSquadEntry
import com.matchdaymedia.app.domain.model.MatchStatus
import com.matchdaymedia.app.domain.model.Player
import com.matchdaymedia.app.domain.model.ResultOverride
import com.matchdaymedia.app.domain.model.SyncedFixture
import com.matchdaymedia.app.domain.model.SyncedLeagueRow
import com.matchdaymedia.app.domain.model.SyncedResult
import com.matchdaymedia.app.domain.model.TeamSide

fun MatchEntity.toDomain(): Match = Match(
    id = id,
    date = date,
    kickoffTime = kickoffTime,
    competition = competition,
    homeTeam = homeTeam,
    awayTeam = awayTeam,
    venue = venue,
    isHome = isHome,
    status = enumValueOrDefault(status, MatchStatus.UPCOMING),
    homeScore = homeScore,
    awayScore = awayScore,
    notes = notes,
    opponentBadgeUri = opponentBadgeUri,
    competitionBadgeUri = competitionBadgeUri,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Match.toEntity(): MatchEntity = MatchEntity(
    id = id,
    date = date,
    kickoffTime = kickoffTime,
    competition = competition,
    homeTeam = homeTeam,
    awayTeam = awayTeam,
    venue = venue,
    isHome = isHome,
    status = status.name,
    homeScore = homeScore,
    awayScore = awayScore,
    notes = notes,
    opponentBadgeUri = opponentBadgeUri,
    competitionBadgeUri = competitionBadgeUri,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun PlayerEntity.toDomain(): Player = Player(
    id = id,
    name = name,
    squadNumber = squadNumber,
    position = position,
    active = active,
)

fun Player.toEntity(): PlayerEntity = PlayerEntity(
    id = id,
    name = name,
    squadNumber = squadNumber,
    position = position,
    active = active,
)

fun MatchSquadEntity.toDomain(): MatchSquadEntry = MatchSquadEntry(
    id = id,
    matchId = matchId,
    playerId = playerId,
    isStarting = isStarting,
    benchOrder = benchOrder,
)

fun MatchSquadEntry.toEntity(): MatchSquadEntity = MatchSquadEntity(
    id = id,
    matchId = matchId,
    playerId = playerId,
    isStarting = isStarting,
    benchOrder = benchOrder,
)

fun MatchEventEntity.toDomain(): MatchEvent = MatchEvent(
    id = id,
    matchId = matchId,
    minute = minute,
    type = enumValueOrDefault(type, EventType.CUSTOM),
    primaryPlayerName = primaryPlayerName,
    secondaryPlayerName = secondaryPlayerName,
    teamSide = enumValueOrDefault(teamSide, TeamSide.HOME),
    homeScoreAfter = homeScoreAfter,
    awayScoreAfter = awayScoreAfter,
    notes = notes,
    createdAt = createdAt,
)

fun MatchEvent.toEntity(): MatchEventEntity = MatchEventEntity(
    id = id,
    matchId = matchId,
    minute = minute,
    type = type.name,
    primaryPlayerName = primaryPlayerName,
    secondaryPlayerName = secondaryPlayerName,
    teamSide = teamSide.name,
    homeScoreAfter = homeScoreAfter,
    awayScoreAfter = awayScoreAfter,
    notes = notes,
    createdAt = createdAt,
)

fun GraphicEntity.toDomain(): Graphic = Graphic(
    id = id,
    matchId = matchId,
    graphicType = enumValueOrDefault(graphicType, GraphicType.RESULT_UPDATE),
    aspectRatio = enumValueOrDefault(aspectRatio, AspectRatioType.SQUARE),
    filePath = filePath,
    createdAt = createdAt,
    exportedAt = exportedAt,
)

fun Graphic.toEntity(): GraphicEntity = GraphicEntity(
    id = id,
    matchId = matchId,
    graphicType = graphicType.name,
    aspectRatio = aspectRatio.name,
    filePath = filePath,
    createdAt = createdAt,
    exportedAt = exportedAt,
)

fun ResultOverrideEntity.toDomain(): ResultOverride = ResultOverride(
    id = id,
    matchId = matchId,
    homeScoreOverride = homeScoreOverride,
    awayScoreOverride = awayScoreOverride,
    overrideStatus = overrideStatus,
    note = note,
    updatedAt = updatedAt,
)

fun ResultOverride.toEntity(): ResultOverrideEntity = ResultOverrideEntity(
    id = id,
    matchId = matchId,
    homeScoreOverride = homeScoreOverride,
    awayScoreOverride = awayScoreOverride,
    overrideStatus = overrideStatus,
    note = note,
    updatedAt = updatedAt,
)

fun SyncedFixtureEntity.toDomain(): SyncedFixture = SyncedFixture(
    id = id,
    date = date,
    kickoffTime = kickoffTime,
    competition = competition,
    homeTeam = homeTeam,
    awayTeam = awayTeam,
    venue = venue,
)

fun SyncedFixture.toEntity(): SyncedFixtureEntity = SyncedFixtureEntity(
    id = id,
    date = date,
    kickoffTime = kickoffTime,
    competition = competition,
    homeTeam = homeTeam,
    awayTeam = awayTeam,
    venue = venue,
)

fun SyncedResultEntity.toDomain(): SyncedResult = SyncedResult(
    id = id,
    date = date,
    competition = competition,
    homeTeam = homeTeam,
    awayTeam = awayTeam,
    homeScore = homeScore,
    awayScore = awayScore,
    status = status,
)

fun SyncedResult.toEntity(): SyncedResultEntity = SyncedResultEntity(
    id = id,
    date = date,
    competition = competition,
    homeTeam = homeTeam,
    awayTeam = awayTeam,
    homeScore = homeScore,
    awayScore = awayScore,
    status = status,
)

fun SyncedLeagueRowEntity.toDomain(): SyncedLeagueRow = SyncedLeagueRow(
    id = id,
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

fun SyncedLeagueRow.toEntity(): SyncedLeagueRowEntity = SyncedLeagueRowEntity(
    id = id,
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

private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, default: T): T {
    return runCatching { enumValueOf<T>(value) }.getOrDefault(default)
}

