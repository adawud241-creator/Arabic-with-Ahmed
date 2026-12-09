package com.example.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets

enum class SearchDirection {
  BOTH,
  ARABIC_TO_AMHARIC,
  AMHARIC_TO_ARABIC,
}

data class BatchImportResult(
  val batchNumber: Int,
  val insertedCount: Int,
  val skippedDuplicates: Int,
  val totalUniqueInDb: Int,
)

class DictionaryRepository(
  private val context: Context,
  private val database: AppDatabase,
) {
  private val dao = database.dictionaryDao()

  val totalEntriesCount: Flow<Int> = dao.observeTotalCount()
  val batchRecords: Flow<List<BatchRecord>> = dao.observeBatchRecords()
  val categories: Flow<List<CategoryPair>> = dao.observeCategories()
  val bookmarkedEntries: Flow<List<DictionaryEntry>> = dao.observeBookmarkedEntries()

  fun observeEntryById(id: Int): Flow<DictionaryEntry?> = dao.observeEntryById(id)

  fun search(
    query: String,
    direction: SearchDirection,
    posFilter: String?,
    categoryFilter: String?,
  ): Flow<List<DictionaryEntry>> {
    val trimmed = query.trim()
    val plain = ArabicNormalizer.stripDiacriticsOnly(trimmed)
    val normalized = ArabicNormalizer.normalizeForSearch(trimmed)
    return when (direction) {
      SearchDirection.BOTH -> dao.searchBoth(trimmed, plain, normalized, posFilter, categoryFilter)
      SearchDirection.ARABIC_TO_AMHARIC ->
        dao.searchArabicToAmharic(trimmed, plain, normalized, posFilter, categoryFilter)
      SearchDirection.AMHARIC_TO_ARABIC ->
        dao.searchAmharicToArabic(trimmed, posFilter, categoryFilter)
    }
  }

  suspend fun toggleBookmark(id: Int, currentlyBookmarked: Boolean) {
    dao.setBookmarked(id, !currentlyBookmarked)
  }

  suspend fun ensureBundledBatchesLoaded() = withContext(Dispatchers.IO) {
    val assetFiles = context.assets.list("dictionary")
      ?.filter { it.startsWith("batch_") && it.endsWith(".json") }
      ?.sorted()
      .orEmpty()

    for (fileName in assetFiles) {
      val jsonText = context.assets.open("dictionary/$fileName").bufferedReader(StandardCharsets.UTF_8).use {
        it.readText()
      }
      val root = JSONObject(jsonText)
      val meta = root.optJSONObject("metadata")
      val batchNum = meta?.optInt("batch_number", 1) ?: 1
      val existingRecord = dao.getBatchRecord(batchNum)
      if (existingRecord != null && existingRecord.entryCount > 0) {
        continue
      }
      importBatchJsonInternal(jsonText, fileName)
    }
  }

  suspend fun importBatchFromUri(uri: Uri): BatchImportResult = withContext(Dispatchers.IO) {
    val jsonText = context.contentResolver.openInputStream(uri)
      ?.bufferedReader(StandardCharsets.UTF_8)
      ?.use { it.readText() }
      ?: error("تعذر قراءة الملف المحدد")

    importBatchJsonInternal(jsonText, "imported_batch.json")
  }

  private suspend fun importBatchJsonInternal(
    jsonText: String,
    fallbackFileName: String,
  ): BatchImportResult {
    val root = JSONObject(jsonText)
    val meta = root.optJSONObject("metadata")
    val batchNumber = meta?.optInt("batch_number", 1) ?: 1
    val batchId = meta?.optString("batch_id", "batch_%03d".format(batchNumber))
      ?: "batch_%03d".format(batchNumber)
    val targetTotal = meta?.optInt("target_total_entries", TARGET_TOTAL_ENTRIES)
      ?: TARGET_TOTAL_ENTRIES
    val entriesArray = root.getJSONArray("entries")

    return database.withTransaction {
      val existingPlain = dao.getAllPlainHeadwords().toHashSet()
      var nextId = dao.getMaxId() + 1
      val toInsert = ArrayList<DictionaryEntry>(entriesArray.length())
      var skipped = 0

      for (i in 0 until entriesArray.length()) {
        val item = entriesArray.getJSONObject(i)
        val arabic = item.optString("arabic").trim()
        val rawPlain = item.optString("arabic_plain").trim()
          .ifEmpty { ArabicNormalizer.stripDiacriticsOnly(arabic) }
        val amharic = item.optString("amharic").trim()
        val exampleAr = item.optString("example_ar").trim()
        val exampleAm = item.optString("example_am").trim()

        if (arabic.isEmpty() || rawPlain.isEmpty() || amharic.isEmpty()) {
          skipped++
          continue
        }
        if (!existingPlain.add(rawPlain)) {
          skipped++
          continue
        }

        val entryId = item.optInt("id", 0).let { idFromJson ->
          if (idFromJson > 0 && idFromJson >= nextId) idFromJson else nextId++
        }
        if (entryId >= nextId) nextId = entryId + 1

        toInsert.add(
          DictionaryEntry(
            id = entryId,
            batchNumber = item.optInt("batch", batchNumber),
            arabic = arabic,
            arabicPlain = rawPlain,
            arabicSearchKey = ArabicNormalizer.normalizeForSearch(rawPlain),
            amharic = amharic,
            posAr = item.optString("pos_ar", "اسم").trim(),
            posAm = item.optString("pos_am", "ስም").trim(),
            categoryAr = item.optString("category_ar", "عام").trim(),
            categoryAm = item.optString("category_am", "አጠቃላይ").trim(),
            exampleAr = exampleAr,
            exampleAm = exampleAm,
            isBookmarked = false,
          )
        )
      }

      if (toInsert.isNotEmpty()) {
        dao.insertEntries(toInsert)
      }
      val totalInDb = dao.getTotalCountSync()
      dao.insertBatchRecord(
        BatchRecord(
          batchNumber = batchNumber,
          batchId = batchId,
          fileName = if (fallbackFileName == "imported_batch.json") "$batchId.json" else fallbackFileName,
          entryCount = toInsert.size,
          targetTotal = targetTotal,
          loadedAtEpochMs = System.currentTimeMillis(),
        )
      )

      BatchImportResult(
        batchNumber = batchNumber,
        insertedCount = toInsert.size,
        skippedDuplicates = skipped,
        totalUniqueInDb = totalInDb,
      )
    }
  }

  suspend fun exportBundledBatchToUri(fileName: String, destinationUri: Uri) =
    withContext(Dispatchers.IO) {
      val assetList = context.assets.list("dictionary")?.toSet().orEmpty()
      val content = if (fileName in assetList) {
        context.assets.open("dictionary/$fileName")
          .bufferedReader(StandardCharsets.UTF_8)
          .use { it.readText() }
      } else {
        val batchNum = Regex("(\\d+)").find(fileName)?.groupValues?.get(1)?.toIntOrNull() ?: 1
        val entries = dao.getEntriesByBatchSync(batchNum)
        val arr = JSONArray()
        for (e in entries) {
          arr.put(
            JSONObject().apply {
              put("id", e.id)
              put("batch", e.batchNumber)
              put("arabic", e.arabic)
              put("arabic_plain", e.arabicPlain)
              put("amharic", e.amharic)
              put("pos_ar", e.posAr)
              put("pos_am", e.posAm)
              put("category_ar", e.categoryAr)
              put("category_am", e.categoryAm)
              put("example_ar", e.exampleAr)
              put("example_am", e.exampleAm)
            }
          )
        }
        JSONObject().apply {
          put(
            "metadata",
            JSONObject().apply {
              put("project", "Arabic with Ahmed")
              put("batch_number", batchNum)
              put("batch_id", "batch_%03d".format(batchNum))
              put("target_total_entries", TARGET_TOTAL_ENTRIES)
              put("batch_size", BATCH_SIZE)
              put("actual_unique_entries", entries.size)
              put("source_language", "ar-MSA")
              put("target_language", "am")
              put("encoding", "UTF-8")
            }
          )
          put("entries", arr)
        }.toString(2)
      }
      context.contentResolver.openOutputStream(destinationUri)?.use { out ->
        out.write(content.toByteArray(StandardCharsets.UTF_8))
      } ?: error("تعذر فتح مسار الحفظ")
    }

  suspend fun exportMasterIndexToUri(destinationUri: Uri) = withContext(Dispatchers.IO) {
    val headwords = dao.getAllPlainHeadwords()
    val root = JSONObject().apply {
      put("project", "Arabic with Ahmed")
      put("target_total_entries", TARGET_TOTAL_ENTRIES)
      put("batch_size", BATCH_SIZE)
      put("total_unique_entries", headwords.size)
      val arr = JSONArray()
      headwords.forEach { arr.put(it) }
      put("headwords_plain", arr)
    }
    context.contentResolver.openOutputStream(destinationUri)?.use { out ->
      out.write(root.toString(2).toByteArray(StandardCharsets.UTF_8))
    } ?: error("تعذر حفظ الفهرس")
  }

  companion object {
    const val TARGET_TOTAL_ENTRIES = 40_000
    const val BATCH_SIZE = 500
  }
}
