package com.mzarmehi1390.darsyar.di

import android.content.Context
import androidx.room.Room
import com.mzarmehi1390.darsyar.core.database.ALL_MIGRATIONS
import com.mzarmehi1390.darsyar.core.database.DarsYarDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): DarsYarDatabase = Room.databaseBuilder(
        context,
        DarsYarDatabase::class.java,
        DarsYarDatabase.DATABASE_NAME,
    )
        .addMigrations(*ALL_MIGRATIONS)
        .build()
}
