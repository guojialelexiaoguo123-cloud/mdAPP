package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.Note
import com.example.data.SettingsManager
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settingsManager = SettingsManager(applicationContext)
        val repository = (application as MarkdownApplication).repository
        val viewModel: MainViewModel = ViewModelProvider(
            this,
            MainViewModelFactory(repository, settingsManager)
        )[MainViewModel::class.java]

        setContent {
            val darkMode by settingsManager.darkMode.collectAsState()
            val monetEnabled by settingsManager.monet.collectAsState()

            MyApplicationTheme(
                darkTheme = darkMode,
                dynamicColor = monetEnabled
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel)
                }
            }
        }
    }
}

sealed class AppScreen {
    object Splash : AppScreen()
    object Main : AppScreen()
    object Editor : AppScreen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Splash) }
    val currentSection by viewModel.currentSection.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val notes by viewModel.notes.collectAsState()
    val currentNote by viewModel.currentNote.collectAsState()
    val editorTitle by viewModel.editorTitle.collectAsState()
    val editorContent by viewModel.editorContent.collectAsState()

    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    // Main bottom navigation tab index
    // 0 = Files, 1 = Preview, 2 = Favorites, 3 = Settings
    var activeBottomTab by remember { mutableStateOf(0) }

    // Drawer state to control side drawer navigation
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    // Handle system back gesture elegantly
    BackHandler(enabled = true) {
        when {
            drawerState.isOpen -> {
                scope.launch { drawerState.close() }
            }
            currentScreen == AppScreen.Editor -> {
                // Save and go back to Main container
                viewModel.saveCurrentChanges()
                currentScreen = AppScreen.Main
            }
            currentScreen == AppScreen.Main && activeBottomTab != 0 -> {
                activeBottomTab = 0
            }
            currentScreen == AppScreen.Main && currentSection != "最近使用" -> {
                viewModel.selectSection("最近使用")
            }
            else -> {
                // Exit normally
                (context as? ComponentActivity)?.finish()
            }
        }
    }

    when (currentScreen) {
        is AppScreen.Splash -> {
            SplashScreen(
                onEnterApp = {
                    currentScreen = AppScreen.Main
                }
            )
        }

        is AppScreen.Main -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = true,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = colorScheme.surfaceContainerLow,
                        modifier = Modifier.width(300.dp)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Markdown 编辑器",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Sidebar: All Files
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Folder, contentDescription = null) },
                            label = { Text("所有文件", fontWeight = FontWeight.Bold) },
                            selected = currentSection == "所有文件",
                            onClick = {
                                viewModel.selectSection("所有文件")
                                activeBottomTab = 0 // jump to Files list
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = colorScheme.secondaryContainer,
                                selectedTextColor = colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Sidebar: Recent
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.History, contentDescription = null) },
                            label = { Text("最近使用", fontWeight = FontWeight.Bold) },
                            selected = currentSection == "最近使用",
                            onClick = {
                                viewModel.selectSection("最近使用")
                                activeBottomTab = 0
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = colorScheme.secondaryContainer,
                                selectedTextColor = colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Sidebar: Favorites
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Star, contentDescription = null) },
                            label = { Text("收藏", fontWeight = FontWeight.Bold) },
                            selected = currentSection == "收藏",
                            onClick = {
                                viewModel.selectSection("收藏")
                                activeBottomTab = 2 // jump to Favorites tab
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = colorScheme.secondaryContainer,
                                selectedTextColor = colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(
                            color = colorScheme.outlineVariant.copy(alpha = 0.4f),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Sidebar: Trash can Folder
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            label = { Text("垃圾桶", fontWeight = FontWeight.Bold) },
                            selected = currentSection == "垃圾桶",
                            onClick = {
                                viewModel.selectSection("垃圾桶")
                                activeBottomTab = 0 // Displays Trashed notes on tab 0 instead
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = colorScheme.secondaryContainer,
                                selectedTextColor = colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            ) {
                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = colorScheme.surfaceContainer,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            // Tab 0: Files (文件)
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (activeBottomTab == 0) Icons.Default.Description else Icons.Outlined.Description,
                                        contentDescription = "Files list"
                                    )
                                },
                                label = { Text("文件", style = MaterialTheme.typography.labelMedium) },
                                selected = activeBottomTab == 0,
                                onClick = { activeBottomTab = 0 }
                            )

                            // Tab 1: Preview (预览)
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (activeBottomTab == 1) Icons.Default.Visibility else Icons.Outlined.Visibility,
                                        contentDescription = "Read Preview"
                                    )
                                },
                                label = { Text("预览", style = MaterialTheme.typography.labelMedium) },
                                selected = activeBottomTab == 1,
                                onClick = { activeBottomTab = 1 }
                            )

                            // Tab 2: Favorites (收藏)
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (activeBottomTab == 2) Icons.Default.Star else Icons.Outlined.Star,
                                        contentDescription = "Favorites list"
                                    )
                                },
                                label = { Text("收藏", style = MaterialTheme.typography.labelMedium) },
                                selected = activeBottomTab == 2,
                                onClick = { activeBottomTab = 2 }
                            )

                            // Tab 3: Settings (设置)
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (activeBottomTab == 3) Icons.Default.Settings else Icons.Outlined.Settings,
                                        contentDescription = "App Settings"
                                    )
                                },
                                label = { Text("设置", style = MaterialTheme.typography.labelMedium) },
                                selected = activeBottomTab == 3,
                                onClick = { activeBottomTab = 3 }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (activeBottomTab) {
                            0 -> {
                                if (currentSection == "垃圾桶") {
                                    val trashedNotes by viewModel.notes.collectAsState()
                                    TrashScreen(
                                        trashedNotes = trashedNotes,
                                        onRestore = { viewModel.restoreNote(it) },
                                        onDeleteForever = { viewModel.deleteNoteForever(it) },
                                        onClearTrash = { viewModel.clearTrash() },
                                        onToggleDrawer = {
                                            scope.launch { drawerState.open() }
                                        }
                                    )
                                } else {
                                    FilesScreen(
                                        notes = notes,
                                        searchQuery = searchQuery,
                                        currentSection = currentSection,
                                        onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                                        onSelectNote = { id ->
                                            viewModel.openNote(id)
                                            currentScreen = AppScreen.Editor
                                        },
                                        onCreateNote = {
                                            viewModel.createAndOpenNote { newId ->
                                                currentScreen = AppScreen.Editor
                                            }
                                        },
                                        onToggleStar = { viewModel.toggleStarred(it) },
                                        onMoveToTrash = {
                                            viewModel.trashNote(it)
                                            Toast.makeText(context, "已移至垃圾桶", Toast.LENGTH_SHORT).show()
                                        },
                                        onToggleDrawer = {
                                            scope.launch { drawerState.open() }
                                        },
                                        onOpenSettings = { activeBottomTab = 3 }
                                    )
                                }
                            }

                            1 -> {
                                PreviewScreen(
                                    note = currentNote,
                                    settingsManager = viewModel.settingsManager,
                                    onBackToEditor = {
                                        if (currentNote != null) {
                                            viewModel.openNote(currentNote!!.id)
                                            currentScreen = AppScreen.Editor
                                        } else {
                                            activeBottomTab = 0
                                        }
                                    },
                                    onToggleSettings = { activeBottomTab = 3 },
                                    onBack = { activeBottomTab = 0 }
                                )
                            }

                            2 -> {
                                val starredNotes by viewModel.notes.collectAsState()
                                FavoritesScreen(
                                    starredNotes = starredNotes,
                                    searchQuery = searchQuery,
                                    onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                                    onSelectNote = { id ->
                                        viewModel.openNote(id)
                                        currentScreen = AppScreen.Editor
                                    },
                                    onCreateNote = {
                                        viewModel.createAndOpenNote { newId ->
                                            currentScreen = AppScreen.Editor
                                        }
                                    },
                                    onToggleStar = { viewModel.toggleStarred(it) },
                                    onMoveToTrash = {
                                        viewModel.trashNote(it)
                                        Toast.makeText(context, "已移至垃圾桶", Toast.LENGTH_SHORT).show()
                                    },
                                    onToggleDrawer = {
                                        scope.launch { drawerState.open() }
                                    },
                                    onOpenSettings = { activeBottomTab = 3 }
                                )
                            }

                            3 -> {
                                val allNotes by viewModel.notes.collectAsState()
                                SettingsScreen(
                                    settingsManager = viewModel.settingsManager,
                                    allNotes = allNotes,
                                    onToggleDrawer = {
                                        scope.launch { drawerState.open() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        is AppScreen.Editor -> {
            EditorScreen(
                note = currentNote,
                titleText = editorTitle,
                contentText = editorContent,
                onTitleChanged = { viewModel.updateEditorTitle(it) },
                onContentChanged = { viewModel.updateEditorContent(it) },
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onSave = {
                    viewModel.saveCurrentChanges()
                    Toast.makeText(context, "已成功保存！", Toast.LENGTH_SHORT).show()
                },
                onTogglePreview = {
                    viewModel.saveCurrentChanges()
                    activeBottomTab = 1 // Switch to pre-loaded preview page
                    currentScreen = AppScreen.Main
                },
                onToggleSettings = {
                    viewModel.saveCurrentChanges()
                    activeBottomTab = 3
                    currentScreen = AppScreen.Main
                },
                onBack = {
                    viewModel.saveCurrentChanges()
                    currentScreen = AppScreen.Main
                }
            )
        }
    }
}
