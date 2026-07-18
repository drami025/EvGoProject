package com.example.evgoproject.di

import com.example.evgoproject.repository.CharacterRepository
import com.example.evgoproject.repository.CharacterRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindsCharacterRepository(
        implementation: CharacterRepositoryImpl
    ): CharacterRepository
}