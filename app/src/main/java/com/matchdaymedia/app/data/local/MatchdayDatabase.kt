package com.matchdaymedia.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.matchdaymedia.app.data.fixtures.FixtureDao
import com.matchdaymedia.app.data.fixtures.FixtureEntity
import com.matchdaymedia.app.data.local.dao.GraphicDao
import com.matchdaymedia.app.data.local.dao.MatchDao
import com.matchdaymedia.app.data.local.dao.MatchEventDao
import com.matchdaymedia.app.data.local.dao.MatchSquadDao
import com.matchdaymedia.app.data.local.dao.PlayerDao
import com.matchdaymedia.app.data.local.dao.ResultOverrideDao
import com.matchdaymedia.app.data.local.dao.SyncedFixtureDao
import com.matchdaymedia.app.data.local.dao.SyncedLeagueRowDao
import com.matchdaymedia.app.data.local.dao.SyncedResultDao
import com.matchdaymedia.app.data.local.entity.GraphicEntity
import com.matchdaymedia.app.data.local.entity.MatchEntity
import com.matchdaymedia.app.data.local.entity.MatchEventEntity
import com.matchdaymedia.app.data.local.entity.MatchSquadEntity
import com.matchdaymedia.app.data.local.entity.PlayerEntity
import com.matchdaymedia.app.data.local.entity.ResultOverrideEntity
import com.matchdaymedia.app.data.local.entity.SyncedFixtureEntity
import com.matchdaymedia.app.data.local.entity.SyncedLeagueRowEntity
import com.matchdaymedia.app.data.local.entity.SyncedResultEntity
import com.matchdaymedia.app.data.opponents.OpponentDao
import com.matchdaymedia.app.data.opponents.OpponentEntity

@Database(
    entities = [
        MatchEntity::class,
        PlayerEntity::class,
        MatchSquadEntity::class,
        MatchEventEntity::class,
        GraphicEntity::class,
        ResultOverrideEntity::class,
        SyncedFixtureEntity::class,
        SyncedResultEntity::class,
        SyncedLeagueRowEntity::class,
        FixtureEntity::class,
        OpponentEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class MatchdayDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun playerDao(): PlayerDao
    abstract fun matchSquadDao(): MatchSquadDao
    abstract fun matchEventDao(): MatchEventDao
    abstract fun graphicDao(): GraphicDao
    abstract fun resultOverrideDao(): ResultOverrideDao
    abstract fun syncedFixtureDao(): SyncedFixtureDao
    abstract fun syncedResultDao(): SyncedResultDao
    abstract fun syncedLeagueRowDao(): SyncedLeagueRowDao
    abstract fun fixtureDao(): FixtureDao
    abstract fun opponentDao(): OpponentDao
}
