package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "dictionary_entries",
  indices = [
    Index(value = ["arabicPlain"], unique = true),
    Index(value = ["arabicSearchKey"]),
    Index(value = ["amharic"]),
    Index(value = ["posAr"]),
    Index(value = ["categoryAr"]),
  ],
)
data class DictionaryEntry(
  @PrimaryKey val id: Int,
  val batchNumber: Int,
  val arabic: String,
  val arabicPlain: String,
  val arabicSearchKey: String,
  val amharic: String,
  val posAr: String,
  val posAm: String,
  val categoryAr: String,
  val categoryAm: String,
  val exampleAr: String,
  val exampleAm: String,
  val isBookmarked: Boolean = false,
)

@Entity(tableName = "batch_records")
data class BatchRecord(
  @PrimaryKey val batchNumber: Int,
  val batchId: String,
  val fileName: String,
  val entryCount: Int,
  val targetTotal: Int,
  val loadedAtEpochMs: Long,
)

data class CategoryPair(
  val categoryAr: String,
  val categoryAm: String,
)
