package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.DictionaryViewModel
import com.example.ui.screens.BatchesScreen
import com.example.ui.screens.DictionaryHomeScreen
import com.example.ui.screens.SavedWordsScreen
import com.example.ui.screens.WordDetailScreen
import com.example.ui.theme.ArabicWithAhmedTheme
import com.example.ui.theme.NotoEthiopicFontFamily
import kotlinx.coroutines.launch

private const val ROUTE_DICTIONARY = "dictionary"
private const val ROUTE_SAVED = "saved"
private const val ROUTE_BATCHES = "batches"
private const val ROUTE_DETAIL = "detail/{entryId}"

private data class TopDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TOP_DESTINATIONS = listOf(
  TopDestination(
    route = ROUTE_DICTIONARY,
    labelRes = R.string.nav_dictionary,
    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
    testTag = "nav_dictionary",
  ),
  TopDestination(
    route = ROUTE_SAVED,
    labelRes = R.string.nav_saved,
    selectedIcon = Icons.Filled.Bookmarks,
    unselectedIcon = Icons.Outlined.Bookmarks,
    testTag = "nav_saved",
  ),
  TopDestination(
    route = ROUTE_BATCHES,
    labelRes = R.string.nav_batches,
    selectedIcon = Icons.Filled.Storage,
    unselectedIcon = Icons.Outlined.Storage,
    testTag = "nav_batches",
  ),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ArabicWithAhmedTheme {
        ArabicWithAhmedApp()
      }
    }
  }
}

@Composable
fun ArabicWithAhmedApp(
  viewModel: DictionaryViewModel = viewModel(),
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val isDetailRoute = currentRoute?.startsWith("detail/") == true

  val isInitializing by viewModel.isInitializing.collectAsStateWithLifecycle()
  val totalEntries by viewModel.totalEntriesCount.collectAsStateWithLifecycle()
  val batchRecords by viewModel.batchRecords.collectAsStateWithLifecycle()
  val categories by viewModel.categories.collectAsStateWithLifecycle()
  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val entries by viewModel.searchResults.collectAsStateWithLifecycle()
  val bookmarkedEntries by viewModel.bookmarkedEntries.collectAsStateWithLifecycle()
  val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LaunchedEffect(statusMessage) {
    val msg = statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearStatusMessage()
  }

  var pendingExportBatchFile by remember { mutableStateOf("batch_001.json") }
  val exportBatchLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      viewModel.exportBatchFile(pendingExportBatchFile, uri)
    }
  }

  val exportMasterIndexLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      viewModel.exportMasterIndex(uri)
    }
  }

  val importBatchLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      viewModel.importBatchFile(uri)
    }
  }

  val navigateTop: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpandedWidth = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!isExpandedWidth && !isDetailRoute) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            TOP_DESTINATIONS.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTop(dest.route) },
                modifier = Modifier.testTag(dest.testTag),
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoEthiopicFontFamily),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isExpandedWidth && !isDetailRoute) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            TOP_DESTINATIONS.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTop(dest.route) },
                modifier = Modifier.testTag(dest.testTag),
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NotoEthiopicFontFamily),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f)) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_DICTIONARY,
          ) {
            composable(ROUTE_DICTIONARY) {
              DictionaryHomeScreen(
                isInitializing = isInitializing,
                isExpandedWidth = isExpandedWidth,
                totalEntries = totalEntries,
                batchCount = batchRecords.size,
                filterState = filterState,
                categories = categories,
                entries = entries,
                onQueryChange = viewModel::updateQuery,
                onDirectionChange = viewModel::updateDirection,
                onTogglePos = viewModel::togglePosFilter,
                onToggleCategory = viewModel::toggleCategoryFilter,
                onEntrySelected = { entry ->
                  navController.navigate("detail/${entry.id}")
                },
                onToggleBookmark = viewModel::toggleBookmark,
                onCopiedFeedback = {
                  scope.launch {
                    snackbarHostState.showSnackbar("تم النسخ • ተቀድቷል")
                  }
                },
              )
            }

            composable(ROUTE_SAVED) {
              SavedWordsScreen(
                bookmarkedEntries = bookmarkedEntries,
                onEntryClick = { entry ->
                  navController.navigate("detail/${entry.id}")
                },
                onToggleBookmark = viewModel::toggleBookmark,
              )
            }

            composable(ROUTE_BATCHES) {
              BatchesScreen(
                totalEntries = totalEntries,
                batchRecords = batchRecords,
                onExportBatch = { fileName ->
                  pendingExportBatchFile = fileName
                  exportBatchLauncher.launch(fileName)
                },
                onExportMasterIndex = {
                  exportMasterIndexLauncher.launch("master_index.json")
                },
                onImportBatch = {
                  importBatchLauncher.launch(arrayOf("application/json", "text/plain"))
                },
              )
            }

            composable(
              route = ROUTE_DETAIL,
              arguments = listOf(navArgument("entryId") { type = NavType.IntType }),
            ) { backStackEntry ->
              val entryId = backStackEntry.arguments?.getInt("entryId") ?: 0
              val entry by viewModel.observeEntry(entryId).collectAsStateWithLifecycle(initialValue = null)
              WordDetailScreen(
                entry = entry,
                onBack = { navController.popBackStack() },
                onToggleBookmark = viewModel::toggleBookmark,
                onCopiedFeedback = {
                  scope.launch {
                    snackbarHostState.showSnackbar("تم النسخ • ተቀድቷል")
                  }
                },
              )
            }
          }
        }
      }
    }
  }
}
