package com.example.presucompra.core.di

import android.content.Context
import androidx.room.Room
import com.example.presucompra.data.local.PresuCompraDao
import com.example.presucompra.data.local.PresuCompraDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): PresuCompraDatabase {
        return Room.databaseBuilder(
            context,
            PresuCompraDatabase::class.java,
            "presucompra.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun providePresuCompraDao(db: PresuCompraDatabase): PresuCompraDao {
        return db.dao()
    }
}
