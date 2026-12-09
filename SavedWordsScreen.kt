package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DictionaryEntry
import com.example.ui.theme.NotoEthiopicFontFamily

@Composable
fun SavedWordsScreen(
  bookmarkedEntries: List<DictionaryEntry>,
  onEntryClick: (DictionaryEntry) -> Unit,
  onToggleBookmark: (DictionaryEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    if (bookmarkedEntries.isEmpty()) {
      EmptyLexiconState(
        title = stringResource(R.string.empty_saved_title),
        subtitle = stringResource(R.string.empty_saved_subtitle),
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 640.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Text(
            text = "المحفوظات (${bookmarkedEntries.size}) • የተቀመጡ ቃላት (${bookmarkedEntries.size})",
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = NotoEthiopicFontFamily,
              fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 4.dp),
          )
        }
        items(bookmarkedEntries, key = { it.id }) { entry ->
          DictionaryEntryCard(
            entry = entry,
            isSelected = false,
            onClick = { onEntryClick(entry) },
            onToggleBookmark = { onToggleBookmark(entry) },
          )
        }
      }
    }
  }
}
