package com.axeshbede.app.core.navigation

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.axeshbede.app.R
import com.axeshbede.app.core.storage.AppPreferences
import com.axeshbede.app.core.storage.ThemeMode
import com.axeshbede.app.core.storage.mergeSelectedImageUris
import com.axeshbede.app.core.storage.removeSelectedImageUri
import com.axeshbede.app.core.ui.theme.AxeshBedeTheme
import com.axeshbede.app.feature.about.AboutScreen
import com.axeshbede.app.feature.gallery.SelectedImagesScreen
import com.axeshbede.app.feature.home.HomeScreen
import com.axeshbede.app.feature.selection.ImageSelectionScreen
import com.axeshbede.app.feature.settings.SettingsScreen
import kotlinx.coroutines.launch

private const val TAG = "AxeshBede"

private object Route {
    const val HOME = "home"
    const val SELECT = "select"
    const val GALLERY = "gallery"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

private data class Tab(
    val route: String,
    val label: String,
    val symbol: String,
)

@Composable
fun AxeshBedeApp() {
    val context = LocalContext.current
    val preferences = remember(context) { AppPreferences(context) }
    val selectedImages = remember {
        mutableStateListOf<String>().apply { addAll(preferences.loadSelectedImages()) }
    }
    var themeMode by remember { mutableStateOf(preferences.loadThemeMode()) }
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    AxeshBedeTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            AppContent(
                preferences = preferences,
                selectedImages = selectedImages,
                themeMode = themeMode,
                onThemeModeChanged = { newMode ->
                    themeMode = newMode
                    preferences.saveThemeMode(newMode)
                },
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun AppContent(
    preferences: AppPreferences,
    selectedImages: MutableList<String>,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Route.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val tabs = listOf(
        Tab(Route.HOME, stringResource(R.string.tab_home), "⌂"),
        Tab(Route.GALLERY, stringResource(R.string.tab_gallery), "▣"),
        Tab(Route.SETTINGS, stringResource(R.string.tab_settings), "⚙"),
        Tab(Route.ABOUT, stringResource(R.string.tab_about), "ⓘ"),
    )
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30),
    ) { pickedUris ->
        if (pickedUris.isNotEmpty()) {
            val existing = selectedImages.toList()
            val incoming = pickedUris.map(Uri::toString).distinct()
            val merged = mergeSelectedImageUris(existing, incoming)
            var permissionFailure = false
            selectedImages.clear()
            selectedImages.addAll(merged)
            incoming.forEach { uri ->
                try {
                    preferences.addSelectedImage(uri)
                } catch (exception: SecurityException) {
                    permissionFailure = true
                    Log.w(TAG, "Could not persist access to a picked image.", exception)
                }
            }
            if (permissionFailure) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.selection_permission_warning),
                    )
                }
            }
            navController.navigate(Route.GALLERY) {
                popUpTo(Route.HOME) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    val title = when (currentRoute) {
        Route.SELECT -> stringResource(R.string.selection_title)
        Route.GALLERY -> stringResource(R.string.gallery_title)
        Route.SETTINGS -> stringResource(R.string.settings_title)
        Route.ABOUT -> stringResource(R.string.about_title)
        else -> stringResource(R.string.home_title)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (currentRoute != Route.HOME) {
                        TextButton(
                            onClick = {
                                navController.navigate(Route.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        ) {
                            Text(stringResource(R.string.back_to_home))
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected =
                        backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(tab.symbol) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { contentPadding ->
        AppNavHost(
            contentPadding = contentPadding,
            navController = navController,
            selectedImages = selectedImages,
            themeMode = themeMode,
            onThemeModeChanged = onThemeModeChanged,
            onPickImages = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onRemoveImage = { uri ->
                val remainingImages = removeSelectedImageUri(selectedImages, uri)
                selectedImages.clear()
                selectedImages.addAll(remainingImages)
                try {
                    preferences.removeSelectedImage(uri)
                } catch (exception: SecurityException) {
                    Log.w(TAG, "Could not release access to a removed image.", exception)
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.remove_permission_warning),
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun AppNavHost(
    contentPadding: PaddingValues,
    navController: androidx.navigation.NavHostController,
    selectedImages: List<String>,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onPickImages: () -> Unit,
    onRemoveImage: (String) -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Route.HOME,
        modifier = Modifier.padding(contentPadding),
    ) {
        composable(Route.HOME) {
            HomeScreen(
                selectedImageCount = selectedImages.size,
                onSelectImages = { navController.navigate(Route.SELECT) },
                onOpenGallery = { navController.navigate(Route.GALLERY) },
            )
        }
        composable(Route.SELECT) {
            ImageSelectionScreen(
                onOpenPhotoPicker = onPickImages,
                selectedImageCount = selectedImages.size,
            )
        }
        composable(Route.GALLERY) {
            SelectedImagesScreen(
                imageUris = selectedImages,
                onAddImages = onPickImages,
                onRemoveImage = onRemoveImage,
            )
        }
        composable(Route.SETTINGS) {
            SettingsScreen(
                themeMode = themeMode,
                onThemeModeChanged = onThemeModeChanged,
            )
        }
        composable(Route.ABOUT) {
            AboutScreen()
        }
    }
}
