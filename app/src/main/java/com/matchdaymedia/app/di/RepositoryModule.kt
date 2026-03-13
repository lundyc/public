package com.matchdaymedia.app.di

import com.matchdaymedia.app.data.config.ClubConfigRepository
import com.matchdaymedia.app.data.config.CompetitionConfigRepository
import com.matchdaymedia.app.data.config.DataStoreClubConfigRepository
import com.matchdaymedia.app.data.config.DataStoreCompetitionConfigRepository
import com.matchdaymedia.app.data.fixtures.FixtureRepository
import com.matchdaymedia.app.data.fixtures.FixtureRepositoryImpl
import com.matchdaymedia.app.data.opponents.OpponentRepository
import com.matchdaymedia.app.data.opponents.OpponentRepositoryImpl
import com.matchdaymedia.app.data.remote.FakeWosflApiService
import com.matchdaymedia.app.data.remote.WosflApiService
import com.matchdaymedia.app.data.repository.BrandingRepositoryImpl
import com.matchdaymedia.app.data.repository.GraphicRepositoryImpl
import com.matchdaymedia.app.data.repository.MatchRepositoryImpl
import com.matchdaymedia.app.data.repository.PlayerRepositoryImpl
import com.matchdaymedia.app.data.repository.WosflRepositoryImpl
import com.matchdaymedia.app.domain.repository.BrandingRepository
import com.matchdaymedia.app.domain.repository.GraphicRepository
import com.matchdaymedia.app.domain.repository.MatchRepository
import com.matchdaymedia.app.domain.repository.PlayerRepository
import com.matchdaymedia.app.domain.repository.WosflRepository
import com.matchdaymedia.app.util.pdf.CometPdfParser
import com.matchdaymedia.app.util.pdf.PdfBoxCometPdfParser
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindMatchRepository(impl: MatchRepositoryImpl): MatchRepository

    @Binds
    abstract fun bindPlayerRepository(impl: PlayerRepositoryImpl): PlayerRepository

    @Binds
    abstract fun bindGraphicRepository(impl: GraphicRepositoryImpl): GraphicRepository

    @Binds
    abstract fun bindWosflRepository(impl: WosflRepositoryImpl): WosflRepository

    @Binds
    abstract fun bindBrandingRepository(impl: BrandingRepositoryImpl): BrandingRepository

    @Binds
    abstract fun bindWosflApiService(impl: FakeWosflApiService): WosflApiService

    @Binds
    abstract fun bindCometPdfParser(impl: PdfBoxCometPdfParser): CometPdfParser

    @Binds
    abstract fun bindClubConfigRepository(impl: DataStoreClubConfigRepository): ClubConfigRepository

    @Binds
    abstract fun bindFixtureRepository(impl: FixtureRepositoryImpl): FixtureRepository

    @Binds
    abstract fun bindCompetitionConfigRepository(
        impl: DataStoreCompetitionConfigRepository,
    ): CompetitionConfigRepository

    @Binds
    abstract fun bindOpponentRepository(impl: OpponentRepositoryImpl): OpponentRepository
}
