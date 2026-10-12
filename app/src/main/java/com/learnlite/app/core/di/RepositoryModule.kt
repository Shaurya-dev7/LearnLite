package com.learnlite.app.core.di

import android.content.Context
import com.learnlite.app.data.local.preferences.LanguageRepositoryImpl
import com.learnlite.app.data.repository.MockTutorRepositoryImpl
import com.learnlite.app.data.repository.MockVoiceAssistantRepositoryImpl
import com.learnlite.app.data.repository.MockPackManagerRepositoryImpl
import com.learnlite.app.data.repository.MockNearbySharingRepositoryImpl
import com.learnlite.app.data.repository.MockLectureProcessingRepositoryImpl
import com.learnlite.app.data.repository.MockNotesGeneratorRepositoryImpl
import com.learnlite.app.data.repository.MockQuizGeneratorRepositoryImpl
import com.learnlite.app.data.repository.MockScanSolveRepositoryImpl
import com.learnlite.app.data.repository.OfflineLearnRepositoryImpl
import com.learnlite.app.domain.repository.LanguageRepository
import com.learnlite.app.domain.repository.LearnRepository
import com.learnlite.app.domain.repository.TutorRepository
import com.learnlite.app.domain.repository.VoiceAssistantRepository
import com.learnlite.app.domain.repository.PackManagerRepository
import com.learnlite.app.domain.repository.NearbySharingRepository
import com.learnlite.app.domain.repository.LectureProcessingRepository
import com.learnlite.app.domain.repository.NotesGeneratorRepository
import com.learnlite.app.domain.repository.QuizGeneratorRepository
import com.learnlite.app.domain.repository.ScanSolveRepository
import com.learnlite.app.data.repository.LearningProgressRepositoryImpl
import com.learnlite.app.data.repository.RevisionRepositoryImpl
import com.learnlite.app.data.repository.StudyPlannerRepositoryImpl
import com.learnlite.app.data.repository.WeaknessAnalysisRepositoryImpl
import com.learnlite.app.domain.repository.LearningProgressRepository
import com.learnlite.app.domain.repository.RevisionRepository
import com.learnlite.app.domain.repository.StudyPlannerRepository
import com.learnlite.app.domain.repository.WeaknessAnalysisRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLearnRepository(
        offlineLearnRepositoryImpl: OfflineLearnRepositoryImpl
    ): LearnRepository

    @Binds
    @Singleton
    abstract fun bindLanguageRepository(
        languageRepositoryImpl: LanguageRepositoryImpl
    ): LanguageRepository
    
    @Binds
    @Singleton
    abstract fun bindTutorRepository(
        mockTutorRepositoryImpl: MockTutorRepositoryImpl
    ): TutorRepository

    @Binds
    @Singleton
    abstract fun bindVoiceAssistantRepository(
        mockVoiceAssistantRepositoryImpl: MockVoiceAssistantRepositoryImpl
    ): VoiceAssistantRepository

    @Binds
    @Singleton
    abstract fun bindPackManagerRepository(
        mockPackManagerRepositoryImpl: MockPackManagerRepositoryImpl
    ): PackManagerRepository

    @Binds
    @Singleton
    abstract fun bindNearbySharingRepository(
        mockNearbySharingRepositoryImpl: MockNearbySharingRepositoryImpl
    ): NearbySharingRepository

    @Binds
    @Singleton
    abstract fun bindLectureProcessingRepository(
        mockLectureProcessingRepositoryImpl: MockLectureProcessingRepositoryImpl
    ): LectureProcessingRepository

    @Binds
    @Singleton
    abstract fun bindNotesGeneratorRepository(
        mockNotesGeneratorRepositoryImpl: MockNotesGeneratorRepositoryImpl
    ): NotesGeneratorRepository

    @Binds
    @Singleton
    abstract fun bindQuizGeneratorRepository(
        mockQuizGeneratorRepositoryImpl: MockQuizGeneratorRepositoryImpl
    ): QuizGeneratorRepository

    @Binds
    @Singleton
    abstract fun bindScanSolveRepository(
        mockScanSolveRepositoryImpl: MockScanSolveRepositoryImpl
    ): ScanSolveRepository

    @Binds
    @Singleton
    abstract fun bindWeaknessAnalysisRepository(
        impl: WeaknessAnalysisRepositoryImpl
    ): WeaknessAnalysisRepository

    @Binds
    @Singleton
    abstract fun bindRevisionRepository(
        impl: RevisionRepositoryImpl
    ): RevisionRepository

    @Binds
    @Singleton
    abstract fun bindStudyPlannerRepository(
        impl: StudyPlannerRepositoryImpl
    ): StudyPlannerRepository

    @Binds
    @Singleton
    abstract fun bindLearningProgressRepository(
        impl: LearningProgressRepositoryImpl
    ): LearningProgressRepository
}

@Module
@InstallIn(SingletonComponent::class)
object ContextModule {
    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }
}
