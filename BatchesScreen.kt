package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatchRecord
import com.example.data.DictionaryRepository
import com.example.ui.theme.NotoArabicFontFamily
import com.example.ui.theme.NotoEthiopicFontFamily

@Composable
fun BatchesScreen(
  totalEntries: Int,
  batchRecords: List<BatchRecord>,
  onExportBatch: (String) -> Unit,
  onExportMasterIndex: () -> Unit,
  onImportBatch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val targetEntries = DictionaryRepository.TARGET_TOTAL_ENTRIES
  val targetBatches = targetEntries / DictionaryRepository.BATCH_SIZE
  val progress = (totalEntries.toFloat() / targetEntries.toFloat()).coerceIn(0f, 1f)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "progress_summary") {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Storage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "تقدّم قاعدة البيانات • የመዝገበ ቃላት ሂደት",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = NotoEthiopicFontFamily,
                  fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }

            Text(
              text = "$totalEntries / $targetEntries كلمة فريدة (${batchRecords.size} / $targetBatches دفعة)",
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoArabicFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )

            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surface,
            )

            Text(
              text = "الفصحى فقط • አማርኛ ብቻ • 500 كلمة لكل دفعة UTF-8 JSON",
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoEthiopicFontFamily),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      item(key = "master_index_card") {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.FactCheck,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
              Text(
                text = "الفهرس الموحد لمنع التكرار • master_index.json",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = NotoArabicFontFamily,
                  fontWeight = FontWeight.SemiBold,
                ),
              )
            }
            Text(
              text = "يحتفظ بسجل جميع المداخل العربية الفريدة ($totalEntries مدخل) لمنع أي تكرار بين الدفعات.",
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoArabicFontFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onExportMasterIndex,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("export_master_index_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Download,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.action_export_index),
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoEthiopicFontFamily),
                )
              }

              Button(
                onClick = onImportBatch,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("import_batch_button"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.secondary,
                  contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
              ) {
                Icon(
                  imageVector = Icons.Default.FileUpload,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "استيراد دفعة",
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoArabicFontFamily),
                )
              }
            }
          }
        }
      }

      item(key = "batches_header") {
        Text(
          text = "الدفعات المحمّلة (${batchRecords.size}) • የተጫኑ ጥቅሎች",
          style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = NotoEthiopicFontFamily,
            fontWeight = FontWeight.Bold,
          ),
          color = MaterialTheme.colorScheme.primary,
        )
      }

      items(batchRecords, key = { it.batchNumber }) { record ->
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "الدفعة ${record.batchNumber} (${record.fileName})",
                  style = MaterialTheme.typography.titleMedium.copy(fontFamily = NotoArabicFontFamily),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${record.entryCount} مدخل فريد مع أمثلة • ${record.entryCount} ልዩ ቃላት",
                  style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoEthiopicFontFamily),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "مكتمل",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoArabicFontFamily),
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }

            Button(
              onClick = { onExportBatch(record.fileName) },
              modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("export_batch_${record.batchNumber}_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.action_export_batch),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = NotoEthiopicFontFamily),
              )
            }
          }
        }
      }
    }
  }
}
