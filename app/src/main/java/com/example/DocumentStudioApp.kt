package com.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.design_system.components.AppGlassBottomBar
import com.example.design_system.components.StudioBackdropCanvas
import com.example.design_system.theme.LocalStudioBackdrop
import com.example.design_system.theme.LocalStudioGlassConfig
import com.example.design_system.theme.StudioMotion
import com.example.navigation.DocumentStudioNavHost
import com.example.navigation.StudioRoutes
import com.example.navigation.TopLevelDestination
import com.example.ui.AppContainer
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop

@Composable
fun DocumentStudioApp(
  appContainer: AppContainer,
  modifier: Modifier = Modifier,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: StudioRoutes.HOME

  val activeTopLevel = when {
    currentRoute.startsWith(StudioRoutes.HOME) -> TopLevelDestination.HOME
    currentRoute.startsWith(StudioRoutes.LIBRARY) -> TopLevelDestination.LIBRARY
    currentRoute.startsWith(StudioRoutes.RECENT) -> TopLevelDestination.RECENT
    currentRoute.startsWith(StudioRoutes.FAVORITES) -> TopLevelDestination.FAVORITES
    else -> null
  }

  val showFloatingBottomBar = activeTopLevel != null
  val glassConfig = LocalStudioGlassConfig.current

  // Separate non-recursive Vitro backdrops:
  // 1) canvasBackdrop captures only the ambient background for in-screen top bars & sheets
  // 2) bottomBarBackdrop captures background + scrolling screen content for the floating glass bar
  val canvasBackdrop = rememberGlassBackdrop()
  val bottomBarBackdrop = rememberGlassBackdrop()

  val navigateTopLevel: (TopLevelDestination) -> Unit = { destination ->
    navController.navigate(destination.route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .let { if (glassConfig.useLiquidGlass && showFloatingBottomBar) it.glassBackdrop(bottomBarBackdrop) else it },
    ) {
      StudioBackdropCanvas(
        modifier = Modifier
          .fillMaxSize()
          .let { if (glassConfig.useLiquidGlass) it.glassBackdrop(canvasBackdrop) else it },
      )

      CompositionLocalProvider(LocalStudioBackdrop provides canvasBackdrop) {
        DocumentStudioNavHost(
          navController = navController,
          appContainer = appContainer,
          onNavigateTopLevel = navigateTopLevel,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    AnimatedVisibility(
      visible = showFloatingBottomBar,
      enter = slideInVertically(StudioMotion.glassTabSpring()) { it } + fadeIn(StudioMotion.navFadeSpec()),
      exit = slideOutVertically(StudioMotion.glassTabSpring()) { it } + fadeOut(StudioMotion.navFadeSpec()),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      CompositionLocalProvider(LocalStudioBackdrop provides bottomBarBackdrop) {
        AppGlassBottomBar(
          currentDestination = activeTopLevel ?: TopLevelDestination.HOME,
          onSelectDestination = navigateTopLevel,
          onOpenScanner = {
            navController.navigate(StudioRoutes.SCANNER_STUDIO) { launchSingleTop = true }
          },
        )
      }
    }
  }
}
