package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BatchRecord
import com.example.data.CategoryPair
import com.example.data.DictionaryEntry
import com.example.data.DictionaryRepository
import com.example.data.SearchDirection
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchFilterState(
  val query: String = "",
  val direction: SearchDirection = SearchDirection.BOTH,
  val posFilter: String? = null,
  val categoryFilter: String? = null,
)

class DictionaryViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = DictionaryRepository(
    context = application,
    database = AppDatabase.getInstance(application),
  )

  private val _filterState = MutableStateFlow(SearchFilterState())
  val filterState: StateFlow<SearchFilterState> = _filterState.asStateFlow()

  private val _isInitializing = MutableStateFlow(true)
  val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  val totalEntriesCount: StateFlow<Int> = repository.totalEntriesCount
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

  val batchRecords: StateFlow<List<BatchRecord>> = repository.batchRecords
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val categories: StateFlow<List<CategoryPair>> = repository.categories
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val bookmarkedEntries: StateFlow<List<DictionaryEntry>> = repository.bookmarkedEntries
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  @OptIn(ExperimentalCoroutinesApi::class)
  val searchResults: StateFlow<List<DictionaryEntry>> = _filterState
    .flatMapLatest { state ->
      repository.search(
        query = state.query,
        direction = state.direction,
        posFilter = state.posFilter,
        categoryFilter = state.categoryFilter,
      )
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val activeFilterSummary: StateFlow<Int> = _filterState
    .combine(searchResults) { filter, results ->
      var count = results.size
      if (filter.query.isNotEmpty() && count < 0) count = 0
      count
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

  init {
    viewModelScope.launch {
      try {
        repository.ensureBundledBatchesLoaded()
      } finally {
        _isInitializing.value = false
      }
    }
  }

  fun observeEntry(entryId: Int): Flow<DictionaryEntry?> = repository.observeEntryById(entryId)

  fun updateQuery(query: String) {
    _filterState.value = _filterState.value.copy(query = query)
  }

  fun updateDirection(direction: SearchDirection) {
    _filterState.value = _filterState.value.copy(direction = direction)
  }

  fun togglePosFilter(posAr: String?) {
    val current = _filterState.value.posFilter
    _filterState.value = _filterState.value.copy(posFilter = if (current == posAr) null else posAr)
  }

  fun toggleCategoryFilter(categoryAr: String?) {
    val current = _filterState.value.categoryFilter
    _filterState.value = _filterState.value.copy(
      categoryFilter = if (current == categoryAr) null else categoryAr
    )
  }

  fun clearAllFilters() {
    _filterState.value = SearchFilterState(direction = _filterState.value.direction)
  }

  fun toggleBookmark(entry: DictionaryEntry) {
    viewModelScope.launch {
      repository.toggleBookmark(entry.id, entry.isBookmarked)
    }
  }

  fun exportBatchFile(fileName: String, destinationUri: Uri) {
    viewModelScope.launch {
      runCatching {
        repository.exportBundledBatchToUri(fileName, destinationUri)
      }.onSuccess {
        _statusMessage.value = "تم تصدير $fileName بنجاح • $fileName በተሳካ ሁኔታ ተቀምጧል"
      }.onFailure { err ->
        _statusMessage.value = err.localizedMessage ?: "فشل التصدير"
      }
    }
  }

  fun exportMasterIndex(destinationUri: Uri) {
    viewModelScope.launch {
      runCatching {
        repository.exportMasterIndexToUri(destinationUri)
      }.onSuccess {
        _statusMessage.value = "تم تصدير الفهرس الموحد • የቃላት መረጃ ጠቋሚ ተቀምጧል"
      }.onFailure { err ->
        _statusMessage.value = err.localizedMessage ?: "فشل تصدير الفهرس"
      }
    }
  }

  fun importBatchFile(sourceUri: Uri) {
    viewModelScope.launch {
      runCatching {
        repository.importBatchFromUri(sourceUri)
      }.onSuccess { res ->
        _statusMessage.value =
          "الدفعة ${res.batchNumber}: أضيف ${res.insertedCount} كلمة (تخطي ${res.skippedDuplicates} مكرر) • الإجمالي: ${res.totalUniqueInDb}"
      }.onFailure { err ->
        _statusMessage.value = err.localizedMessage ?: "تعذر استيراد ملف الدفعة"
      }
    }
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }
}
