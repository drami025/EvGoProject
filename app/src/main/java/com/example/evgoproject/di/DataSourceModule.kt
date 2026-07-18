package com.example.evgoproject.di

import com.example.evgoproject.datasource.ApolloCharactersDataSource
import com.example.evgoproject.datasource.CharacterDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindCharacterDataSource(
        implementation: ApolloCharactersDataSource,
    ): CharacterDataSource
}