package com.matchdaymedia.app.data.remote

import retrofit2.http.GET

// TODO: Replace mock layer with real backend endpoints.
interface WosflBackendService {
    @GET("fixtures")
    suspend fun fixtures(): List<WosflFixtureDto>

    @GET("results")
    suspend fun results(): List<WosflResultDto>

    @GET("table")
    suspend fun leagueTable(): List<WosflLeagueRowDto>
}

data class WosflFixtureDto(
    val id: String,
    val date: String,
    val kickoffTime: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val venue: String,
)

data class WosflResultDto(
    val id: String,
    val date: String,
    val competition: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int,
    val awayScore: Int,
    val status: String,
)

data class WosflLeagueRowDto(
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

