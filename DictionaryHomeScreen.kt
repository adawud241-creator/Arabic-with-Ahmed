package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryPair
import com.example.data.DictionaryEntry
import com.example.data.SearchDirection
import com.example.ui.SearchFilterState
import com.example.ui.theme.NotoArabicFontFamily
import com.example.ui.theme.NotoEthiopicFontFamily

private val POS_OPTIONS = listOf(
  "اسم" to "ስም",
  "فعل" to "ግስ",
  "صفة" to "ቅጽል",
  "ظرف" to "ተውሳከ ግስ",
)

@Composable
fun DictionaryHomeScreen(
  isInitializing: Boolean,
  isExpandedWidth: Boolean,
  totalEntries: Int,
  batchCount: Int,
  filterState: SearchFilterState,
  categories: List<CategoryPair>,
  entries: List<DictionaryEntry>,
  onQueryChange: (String) -> Unit,
  onDirectionChange: (SearchDirection) -> Unit,
  onTogglePos: (String?) -> Unit,
  onToggleCategory: (String?) -> Unit,
  onEntrySelected: (DictionaryEntry) -> Unit,
  onToggleBookmark: (DictionaryEntry) -> Unit,
  onCopiedFeedback: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTabletEntryId by remember { mutableStateOf<Int?>(null) }
  val selectedEntry = remember(entries, selectedTabletEntryId) {
    entries.firstOrNull { it.id == selectedTabletEntryId } ?: entries.firstOrNull()
  }

  if (isInitializing && entries.isEmpty()) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
          text = "جاري تجهيز المعجم بدون إنترنت…",
          style = MaterialTheme.typography.titleMedium.copy(fontFamily = NotoArabicFontFamily),
        )
      }
    }
    return
  }

  val listContent: @Composable (Modifier) -> Unit = { listModifier ->
    LazyColumn(
      modifier = listModifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "hero") {
        LexiconHeroCard(
          totalEntries = totalEntries,
          batchCount = batchCount,
        )
      }

      item(key = "search_bar") {
        DictionarySearchBar(
          query = filterState.query,
          direction = filterState.direction,
          onQueryChange = onQueryChange,
          onDirectionChange = onDirectionChange,
        )
      }

      item(key = "pos_chips") {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = filterState.posFilter == null,
              onClick = { onTogglePos(null) },
              modifier = Modifier.testTag("pos_chip_all"),
              label = {
                Text(
                  text = "الكل • ሁሉም",
                  style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoEthiopicFontFamily),
                )
              },
            )
          }
          items(POS_OPTIONS) { (posAr, posAm) ->
            FilterChip(
              selected = filterState.posFilter == posAr,
              onClick = { onTogglePos(posAr) },
              modifier = Modifier.testTag("pos_chip_$posAr"),
              label = {
                Text(
                  text = "$posAr • $posAm",
                  style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoEthiopicFontFamily),
                )
              },
            )
          }
        }
      }

      if (categories.isNotEmpty()) {
        item(key = "category_chips") {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(categories, key = { it.categoryAr }) { cat ->
              FilterChip(
                selected = filterState.categoryFilter == cat.categoryAr,
                onClick = { onToggleCategory(cat.categoryAr) },
                modifier = Modifier.testTag("category_chip_${cat.categoryAr}"),
                label = {
                  Text(
                    text = "${cat.categoryAr} • ${cat.categoryAm}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoEthiopicFontFamily),
                  )
                },
              )
            }
          }
        }
      }

      item(key = "result_header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "النتائج: ${entries.size} • ውጤቶች: ${entries.size}",
            style = MaterialTheme.typography.labelLarge.copy(
              fontFamily = NotoEthiopicFontFamily,
              fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (entries.isEmpty()) {
        item(key = "empty") {
          EmptyLexiconState(
            title = stringResource(R.string.empty_search_title),
            subtitle = stringResource(R.string.empty_search_subtitle),
          )
        }
      } else {
        items(entries, key = { it.id }) { entry ->
          DictionaryEntryCard(
            entry = entry,
            isSelected = isExpandedWidth && selectedEntry?.id == entry.id,
            onClick = {
              if (isExpandedWidth) {
                selectedTabletEntryId = entry.id
              } else {
                onEntrySelected(entry)
              }
            },
            onToggleBookmark = { onToggleBookmark(entry) },
          )
        }
      }
    }
  }

  if (isExpandedWidth) {
    Row(modifier = modifier.fillMaxSize()) {
      listContent(Modifier.weight(1.1f))
      VerticalDivider(color = MaterialTheme.colorScheme.outline)
      Box(
        modifier = Modifier
          .weight(0.9f)
          .fillMaxHeight(),
      ) {
        if (selectedEntry != null) {
          WordDetailContent(
            entry = selectedEntry,
            onToggleBookmark = { onToggleBookmark(selectedEntry) },
            onCopiedFeedback = onCopiedFeedback,
          )
        } else {
          EmptyLexiconState(
            title = stringResource(R.string.empty_search_title),
            subtitle = stringResource(R.string.empty_search_subtitle),
            modifier = Modifier.align(Alignment.Center),
          )
        }
      }
    }
  } else {
    Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      listContent(Modifier.widthIn(max = 640.dp))
    }
  }
}
