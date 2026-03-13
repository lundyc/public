package com.matchdaymedia.app.domain.usecase

import com.matchdaymedia.app.domain.model.DisplayedResult
import com.matchdaymedia.app.domain.model.Match
import com.matchdaymedia.app.domain.model.ResultOverride
import com.matchdaymedia.app.domain.model.ResultSource
import com.matchdaymedia.app.domain.model.SyncedResult
import javax.inject.Inject

class ResolveDisplayedResultUseCase @Inject constructor() {
    operator fun invoke(
        match: Match,
        override: ResultOverride?,
        syncedResult: SyncedResult?,
    ): DisplayedResult {
        if (override != null) {
            return DisplayedResult(
                homeScore = override.homeScoreOverride,
                awayScore = override.awayScoreOverride,
                status = override.overrideStatus,
                note = override.note,
                source = ResultSource.OVERRIDE,
            )
        }

        if (syncedResult != null) {
            return DisplayedResult(
                homeScore = syncedResult.homeScore,
                awayScore = syncedResult.awayScore,
                status = syncedResult.status,
                note = null,
                source = ResultSource.SYNCED,
            )
        }

        return DisplayedResult(
            homeScore = match.homeScore,
            awayScore = match.awayScore,
            status = match.status.name,
            note = match.notes.ifBlank { null },
            source = ResultSource.LOCAL,
        )
    }
}

