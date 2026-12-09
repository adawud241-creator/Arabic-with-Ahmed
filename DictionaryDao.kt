package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {
  @Query("SELECT COUNT(*) FROM dictionary_entries")
  fun observeTotalCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM dictionary_entries")
  suspend fun getTotalCountSync(): Int

  @Query("SELECT arabicPlain FROM dictionary_entries")
  suspend fun getAllPlainHeadwords(): List<String>

  @Query("SELECT COALESCE(MAX(id), 0) FROM dictionary_entries")
  suspend fun getMaxId(): Int

  @Query("SELECT * FROM batch_records ORDER BY batchNumber ASC")
  fun observeBatchRecords(): Flow<List<BatchRecord>>

  @Query("SELECT * FROM batch_records WHERE batchNumber = :batchNumber LIMIT 1")
  suspend fun getBatchRecord(batchNumber: Int): BatchRecord?

  @Query("SELECT * FROM dictionary_entries WHERE batchNumber = :batchNumber ORDER BY id ASC")
  suspend fun getEntriesByBatchSync(batchNumber: Int): List<DictionaryEntry>

  @Query("SELECT DISTINCT categoryAr, categoryAm FROM dictionary_entries ORDER BY categoryAr ASC")
  fun observeCategories(): Flow<List<CategoryPair>>

  @Query("SELECT * FROM dictionary_entries WHERE id = :id LIMIT 1")
  fun observeEntryById(id: Int): Flow<DictionaryEntry?>

  @Query("SELECT * FROM dictionary_entries WHERE isBookmarked = 1 ORDER BY id ASC")
  fun observeBookmarkedEntries(): Flow<List<DictionaryEntry>>

  @Query("UPDATE dictionary_entries SET isBookmarked = :bookmarked WHERE id = :id")
  suspend fun setBookmarked(id: Int, bookmarked: Boolean)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertEntries(entries: List<DictionaryEntry>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBatchRecord(record: BatchRecord)

  @Query(
    """
    SELECT * FROM dictionary_entries
    WHERE (:posFilter IS NULL OR posAr = :posFilter)
      AND (:categoryFilter IS NULL OR categoryAr = :categoryFilter)
      AND (
        :query = ''
        OR arabic LIKE '%' || :query || '%'
        OR arabicPlain LIKE '%' || :plainQuery || '%'
        OR arabicSearchKey LIKE '%' || :normalizedQuery || '%'
        OR amharic LIKE '%' || :query || '%'
        OR exampleAr LIKE '%' || :query || '%'
        OR exampleAm LIKE '%' || :query || '%'
      )
    ORDER BY
      CASE
        WHEN :query = '' THEN 2
        WHEN arabicPlain = :plainQuery OR arabicSearchKey = :normalizedQuery OR amharic = :query THEN 0
        WHEN arabicSearchKey LIKE :normalizedQuery || '%' OR amharic LIKE :query || '%' THEN 1
        ELSE 2
      END,
      id ASC
    """
  )
  fun searchBoth(
    query: String,
    plainQuery: String,
    normalizedQuery: String,
    posFilter: String?,
    categoryFilter: String?,
  ): Flow<List<DictionaryEntry>>

  @Query(
    """
    SELECT * FROM dictionary_entries
    WHERE (:posFilter IS NULL OR posAr = :posFilter)
      AND (:categoryFilter IS NULL OR categoryAr = :categoryFilter)
      AND (
        :query = ''
        OR arabic LIKE '%' || :query || '%'
        OR arabicPlain LIKE '%' || :plainQuery || '%'
        OR arabicSearchKey LIKE '%' || :normalizedQuery || '%'
        OR exampleAr LIKE '%' || :query || '%'
      )
    ORDER BY
      CASE
        WHEN :query = '' THEN 2
        WHEN arabicPlain = :plainQuery OR arabicSearchKey = :normalizedQuery THEN 0
        WHEN arabicSearchKey LIKE :normalizedQuery || '%' THEN 1
        ELSE 2
      END,
      id ASC
    """
  )
  fun searchArabicToAmharic(
    query: String,
    plainQuery: String,
    normalizedQuery: String,
    posFilter: String?,
    categoryFilter: String?,
  ): Flow<List<DictionaryEntry>>

  @Query(
    """
    SELECT * FROM dictionary_entries
    WHERE (:posFilter IS NULL OR posAr = :posFilter)
      AND (:categoryFilter IS NULL OR categoryAr = :categoryFilter)
      AND (
        :query = ''
        OR amharic LIKE '%' || :query || '%'
        OR exampleAm LIKE '%' || :query || '%'
      )
    ORDER BY
      CASE
        WHEN :query = '' THEN 2
        WHEN amharic = :query THEN 0
        WHEN amharic LIKE :query || '%' THEN 1
        ELSE 2
      END,
      id ASC
    """
  )
  fun searchAmharicToArabic(
    query: String,
    posFilter: String?,
    categoryFilter: String?,
  ): Flow<List<DictionaryEntry>>
}
