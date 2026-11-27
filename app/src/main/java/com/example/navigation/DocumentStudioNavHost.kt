package com.example.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.design_system.theme.StudioMotion
import com.example.features.editor.PdfEditorScreen
import com.example.features.editor.PdfEditorViewModel
import com.example.features.favorites.FavoritesScreen
import com.example.features.favorites.FavoritesViewModel
import com.example.features.home.HomeScreen
import com.example.features.home.HomeViewModel
import com.example.features.library.LibraryScreen
import com.example.features.library.LibraryViewModel
import com.example.features.recent.RecentScreen
import com.example.features.recent.RecentViewModel
import com.example.features.scanner.ScannerStudioScreen
import com.example.features.scanner.ScannerStudioViewModel
import com.example.features.settings.SettingsScreen
import com.example.features.settings.SettingsViewModel
import com.example.ui.AppContainer

@Composable
fun DocumentStudioNavHost(
  navController: NavHostController,
  appContainer: AppContainer,
  onNavigateTopLevel: (TopLevelDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavHost(
    navController = navController,
    startDestination = StudioRoutes.HOME,
    modifier = modifier,
    enterTransition = { fadeIn(StudioMotion.navFadeSpec()) },
    exitTransition = { fadeOut(StudioMotion.navFadeSpec()) },
    popEnterTransition = { fadeIn(StudioMotion.navFadeSpec()) },
    popExitTransition = { fadeOut(StudioMotion.navFadeSpec()) },
  ) {
    composable(route = StudioRoutes.HOME) {
      val vm: HomeViewModel = viewModel(factory = appContainer.viewModelFactory)
      HomeScreen(
        viewModel = vm,
        onOpenSearch = {
          navController.navigate(StudioRoutes.library(focusSearch = true)) {
            launchSingleTop = true
          }
        },
        onOpenSettings = {
          navController.navigate(StudioRoutes.SETTINGS) { launchSingleTop = true }
        },
        onOpenScanner = {
          navController.navigate(StudioRoutes.SCANNER_STUDIO) { launchSingleTop = true }
        },
        onOpenEditor = { docId ->
          navController.navigate(StudioRoutes.pdfEditor(docId)) { launchSingleTop = true }
        },
        onSeeAllRecent = { onNavigateTopLevel(TopLevelDestination.RECENT) },
        onSeeAllFavorites = { onNavigateTopLevel(TopLevelDestination.FAVORITES) },
      )
    }

    composable(
      route = StudioRoutes.LIBRARY_WITH_SEARCH,
      arguments = listOf(
        navArgument("focusSearch") {
          type = NavType.BoolType
          defaultValue = false
        },
        navArgument("folderId") {
          type = NavType.StringType
          defaultValue = ""
        },
      ),
    ) { entry ->
      val focusSearch = entry.arguments?.getBoolean("focusSearch") ?: false
      val folderId = entry.arguments?.getString("folderId")?.takeIf { it.isNotBlank() }
      val vm: LibraryViewModel = viewModel(factory = appContainer.viewModelFactory)
      LibraryScreen(
        viewModel = vm,
        focusSearch = focusSearch,
        initialFolderId = folderId,
        onOpenEditor = { docId ->
          navController.navigate(StudioRoutes.pdfEditor(docId)) { launchSingleTop = true }
        },
        onOpenSettings = {
          navController.navigate(StudioRoutes.SETTINGS) { launchSingleTop = true }
        },
      )
    }

    composable(route = StudioRoutes.RECENT) {
      val vm: RecentViewModel = viewModel(factory = appContainer.viewModelFactory)
      RecentScreen(
        viewModel = vm,
        onOpenEditor = { docId ->
          navController.navigate(StudioRoutes.pdfEditor(docId)) { launchSingleTop = true }
        },
        onOpenSettings = {
          navController.navigate(StudioRoutes.SETTINGS) { launchSingleTop = true }
        },
        onOpenScanner = {
          navController.navigate(StudioRoutes.SCANNER_STUDIO) { launchSingleTop = true }
        },
      )
    }

    composable(route = StudioRoutes.FAVORITES) {
      val vm: FavoritesViewModel = viewModel(factory = appContainer.viewModelFactory)
      FavoritesScreen(
        viewModel = vm,
        onOpenEditor = { docId ->
          navController.navigate(StudioRoutes.pdfEditor(docId)) { launchSingleTop = true }
        },
        onBrowseLibrary = { onNavigateTopLevel(TopLevelDestination.LIBRARY) },
        onOpenSettings = {
          navController.navigate(StudioRoutes.SETTINGS) { launchSingleTop = true }
        },
      )
    }

    composable(
      route = StudioRoutes.SCANNER_STUDIO,
      enterTransition = {
        slideInHorizontally(StudioMotion.navSlideSpec()) { it / 4 } + fadeIn(StudioMotion.navFadeSpec())
      },
      exitTransition = {
        slideOutHorizontally(StudioMotion.navSlideSpec()) { it / 4 } + fadeOut(StudioMotion.navFadeSpec())
      },
    ) {
      val vm: ScannerStudioViewModel = viewModel(factory = appContainer.viewModelFactory)
      ScannerStudioScreen(
        viewModel = vm,
        onClose = { navController.popBackStack() },
      )
    }

    composable(
      route = StudioRoutes.PDF_EDITOR,
      arguments = listOf(
        navArgument("documentId") {
          type = NavType.StringType
          defaultValue = ""
        },
      ),
      enterTransition = {
        slideInHorizontally(StudioMotion.navSlideSpec()) { it / 4 } + fadeIn(StudioMotion.navFadeSpec())
      },
      exitTransition = {
        slideOutHorizontally(StudioMotion.navSlideSpec()) { it / 4 } + fadeOut(StudioMotion.navFadeSpec())
      },
    ) { entry ->
      val docId = entry.arguments?.getString("documentId")?.takeIf { it.isNotBlank() }
      val vm: PdfEditorViewModel = viewModel(factory = appContainer.viewModelFactory)
      PdfEditorScreen(
        documentId = docId,
        viewModel = vm,
        onNavigateBack = { navController.popBackStack() },
      )
    }

    composable(
      route = StudioRoutes.SETTINGS,
      enterTransition = {
        slideInHorizontally(StudioMotion.navSlideSpec()) { it / 4 } + fadeIn(StudioMotion.navFadeSpec())
      },
      exitTransition = {
        slideOutHorizontally(StudioMotion.navSlideSpec()) { it / 4 } + fadeOut(StudioMotion.navFadeSpec())
      },
    ) {
      val vm: SettingsViewModel = viewModel(factory = appContainer.viewModelFactory)
      SettingsScreen(
        viewModel = vm,
        onNavigateBack = { navController.popBackStack() },
      )
    }
  }
}
