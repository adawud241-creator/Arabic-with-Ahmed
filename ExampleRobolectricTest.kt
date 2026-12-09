package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.DictionaryRepository
import com.example.data.SearchDirection
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Arabic with Ahmed", appName)
  }

  @Test
  fun `batches 1 to 9 load 4500 unique entries and support bidirectional search`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = DictionaryRepository(context, db)
      repo.ensureBundledBatchesLoaded()

      val totalCount = repo.totalEntriesCount.first()
      assertEquals(4500, totalCount)
      assertEquals(9, repo.batchRecords.first().size)

      val arResults = repo.search(
        query = "كتاب",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(arResults.any { it.arabicPlain == "كتاب" && it.amharic == "መጽሐፍ" })

      val batch2Results = repo.search(
        query = "لؤلؤ",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch2Results.any { it.arabicPlain == "لؤلؤ" && it.batchNumber == 2 })

      val batch3Results = repo.search(
        query = "فيزياء",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch3Results.any { it.arabicPlain == "فيزياء" && it.amharic == "ፊዚክስ" && it.batchNumber == 3 })

      val batch4Results = repo.search(
        query = "ميناء",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch4Results.any { it.arabicPlain == "ميناء" && it.amharic == "ወደብ" && it.batchNumber == 4 })

      val batch5Results = repo.search(
        query = "عدالة",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch5Results.any { it.arabicPlain == "عدالة" && it.amharic == "ፍትሕ" && it.batchNumber == 5 })

      val batch6Results = repo.search(
        query = "كاكاو",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch6Results.any { it.arabicPlain == "كاكاو" && it.amharic == "ካካዎ" && it.batchNumber == 6 })

      val batch7Results = repo.search(
        query = "تضاريس",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch7Results.any { it.arabicPlain == "تضاريس" && it.amharic == "የመሬት አቀማመጥ" && it.batchNumber == 7 })

      val batch8Results = repo.search(
        query = "مرساة",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch8Results.any { it.arabicPlain == "مرساة" && it.amharic == "የመርከብ መልሕቅ" && it.batchNumber == 8 })

      val batch9Results = repo.search(
        query = "ماراثون",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(batch9Results.any { it.arabicPlain == "ماراثون" && it.amharic == "የማራቶን ረጅም ሩጫ" && it.batchNumber == 9 })

      val hamzaNormalizedResults = repo.search(
        query = "اسرة",
        direction = SearchDirection.ARABIC_TO_AMHARIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(hamzaNormalizedResults.any { it.arabicPlain == "اسرة" && it.amharic == "ቤተሰብ" })

      val amResults = repo.search(
        query = "ቡና",
        direction = SearchDirection.AMHARIC_TO_ARABIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(amResults.any { it.arabicPlain == "قهوة" && it.amharic == "ቡና" })

      val amBatch5Results = repo.search(
        query = "ፍትሕ",
        direction = SearchDirection.AMHARIC_TO_ARABIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(amBatch5Results.any { it.arabicPlain == "عدالة" && it.batchNumber == 5 })

      val amBatch7Results = repo.search(
        query = "አውራሪስ",
        direction = SearchDirection.AMHARIC_TO_ARABIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(amBatch7Results.any { it.arabicPlain == "وحيد القرن" && it.batchNumber == 7 })

      val amBatch8Results = repo.search(
        query = "መርከበኛ",
        direction = SearchDirection.AMHARIC_TO_ARABIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(amBatch8Results.any { it.arabicPlain == "ملاح" && it.batchNumber == 8 })

      val amBatch9Results = repo.search(
        query = "ከበሮ",
        direction = SearchDirection.AMHARIC_TO_ARABIC,
        posFilter = null,
        categoryFilter = null,
      ).first()
      assertTrue(amBatch9Results.any { it.arabicPlain == "طبلة" && it.batchNumber == 9 })
    } finally {
      db.close()
    }
  }
}
