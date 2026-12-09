package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DictionaryEntry
import com.example.data.SearchDirection
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NotoArabicFontFamily
import com.example.ui.theme.NotoEthiopicFontFamily

@Composable
fun LexiconHeroCard(
  totalEntries: Int,
  batchCount: Int,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(152.dp)
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_dictionary_banner_1796647702676),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.94f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.95f),
            shape = RoundedCornerShape(50),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "الفصحى • አማርኛ",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = NotoArabicFontFamily,
                  fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = "$totalEntries / 40,000",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 24.sp),
            color = MaterialTheme.colorScheme.onPrimary,
          )
          Text(
            text = "معجم عربي - أمهرى بدون إنترنت • $batchCount دفعات ($totalEntries كلمة فريدة)",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = NotoArabicFontFamily,
              fontSize = 13.sp,
            ),
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "ከመስመር ውጭ የአረብኛ እና የአማርኛ መዝገበ ቃላት",
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = NotoEthiopicFontFamily,
              fontSize = 12.sp,
            ),
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun DictionarySearchBar(
  query: String,
  direction: SearchDirection,
  onQueryChange: (String) -> Unit,
  onDirectionChange: (SearchDirection) -> Unit,
  modifier: Modifier = Modifier,
) {
  val hintRes = when (direction) {
    SearchDirection.BOTH -> R.string.search_hint_both
    SearchDirection.ARABIC_TO_AMHARIC -> R.string.search_hint_ar_to_am
    SearchDirection.AMHARIC_TO_ARABIC -> R.string.search_hint_am_to_ar
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedTextField(
      value = query,
      onValueChange = onQueryChange,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dictionary_search_input"),
      singleLine = true,
      shape = MaterialTheme.shapes.medium,
      placeholder = {
        Text(
          text = stringResource(hintRes),
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoArabicFontFamily),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(
            onClick = { onQueryChange("") },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.action_clear_search),
            )
          }
        }
      },
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      ),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DirectionPill(
        label = stringResource(R.string.mode_both),
        selected = direction == SearchDirection.BOTH,
        onClick = { onDirectionChange(SearchDirection.BOTH) },
        testTag = "direction_both_button",
        modifier = Modifier.weight(1f),
      )
      DirectionPill(
        label = stringResource(R.string.mode_ar_to_am),
        selected = direction == SearchDirection.ARABIC_TO_AMHARIC,
        onClick = { onDirectionChange(SearchDirection.ARABIC_TO_AMHARIC) },
        testTag = "direction_ar_to_am_button",
        modifier = Modifier.weight(1f),
      )
      DirectionPill(
        label = stringResource(R.string.mode_am_to_ar),
        selected = direction == SearchDirection.AMHARIC_TO_ARABIC,
        onClick = { onDirectionChange(SearchDirection.AMHARIC_TO_ARABIC) },
        testTag = "direction_am_to_ar_button",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun DirectionPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
    label = "pillBg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
    label = "pillFg",
  )

  Surface(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(MaterialTheme.shapes.small)
      .clickable(onClick = onClick)
      .testTag(testTag),
    color = bg,
    shape = MaterialTheme.shapes.small,
    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Default.SwapHoriz,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = NotoEthiopicFontFamily,
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun DictionaryEntryCard(
  entry: DictionaryEntry,
  isSelected: Boolean,
  onClick: () -> Unit,
  onToggleBookmark: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.medium)
      .clickable(onClick = onClick)
      .testTag("entry_card_${entry.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      } else {
        MaterialTheme.colorScheme.surface
      }
    ),
    border = BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
    ),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = entry.arabic,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = AmiriFontFamily,
              fontSize = 26.sp,
              lineHeight = 34.sp,
            ),
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = entry.amharic,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = NotoEthiopicFontFamily,
              fontSize = 18.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        IconButton(
          onClick = onToggleBookmark,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("bookmark_button_${entry.id}"),
        ) {
          Icon(
            imageVector = if (entry.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = stringResource(
              if (entry.isBookmarked) R.string.action_unsave_word else R.string.action_save_word
            ),
            tint = if (entry.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = "${entry.posAr} • ${entry.posAm}",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = NotoEthiopicFontFamily,
              fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = entry.categoryAr,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoArabicFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      if (entry.exampleAr.isNotBlank()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        Text(
          text = entry.exampleAr,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = NotoArabicFontFamily,
            fontSize = 14.sp,
          ),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = entry.exampleAm,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = NotoEthiopicFontFamily,
            fontSize = 13.sp,
          ),
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.88f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordDetailContent(
  entry: DictionaryEntry,
  onToggleBookmark: () -> Unit,
  onCopiedFeedback: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = "#${entry.id} • ${stringResource(R.string.label_batch)} ${entry.batchNumber}",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoEthiopicFontFamily),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
              onClick = {
                clipboardManager.setText(
                  AnnotatedString("${entry.arabic} — ${entry.amharic}\n${entry.exampleAr}\n${entry.exampleAm}")
                )
                onCopiedFeedback()
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("copy_entry_button"),
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "نسخ • ቅዳ",
                tint = MaterialTheme.colorScheme.primary,
              )
            }

            IconButton(
              onClick = onToggleBookmark,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("detail_bookmark_button"),
            ) {
              Icon(
                imageVector = if (entry.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = stringResource(
                  if (entry.isBookmarked) R.string.action_unsave_word else R.string.action_save_word
                ),
                tint = if (entry.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Text(
          text = entry.arabic,
          style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = AmiriFontFamily,
            fontSize = 38.sp,
            lineHeight = 50.sp,
          ),
          color = MaterialTheme.colorScheme.primary,
        )

        Text(
          text = "بدون تشكيل: ${entry.arabicPlain}",
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoArabicFontFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Text(
          text = entry.amharic,
          style = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = NotoEthiopicFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = true,
            onClick = {},
            label = {
              Text(
                text = "${stringResource(R.string.label_pos)}: ${entry.posAr} • ${entry.posAm}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoEthiopicFontFamily),
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
          )
          FilterChip(
            selected = true,
            onClick = {},
            label = {
              Text(
                text = "${entry.categoryAr} • ${entry.categoryAm}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoEthiopicFontFamily),
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
              selectedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
          )
        }
      }
    }

    Card(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
      ),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.FormatQuote,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = stringResource(R.string.label_example),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = NotoEthiopicFontFamily),
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Text(
          text = entry.exampleAr,
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = AmiriFontFamily,
            fontSize = 22.sp,
            lineHeight = 32.sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        Text(
          text = entry.exampleAm,
          style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = NotoEthiopicFontFamily,
            fontSize = 17.sp,
            lineHeight = 26.sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
fun EmptyLexiconState(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(64.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.MenuBook,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(30.dp),
        )
      }
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontFamily = NotoArabicFontFamily),
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoEthiopicFontFamily),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
