package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<CachedAyahEntity>>

    @Query("SELECT COUNT(*) FROM cached_ayahs WHERE surahNumber = :surahNumber")
    suspend fun countAyahsInSurah(surahNumber: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT * FROM saved_analyses ORDER BY createdAt DESC")
    fun observeSavedAnalyses(): Flow<List<SavedAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedAnalysis(entity: SavedAnalysisEntity)

    @Query("DELETE FROM saved_analyses WHERE id = :id")
    suspend fun deleteSavedAnalysis(id: Long)
}
