package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Note
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FilesScreen(
    notes: List<Note>,
    searchQuery: String,
    currentSection: String,
    onSearchQueryChanged: (String) -> Unit,
    onSelectNote: (Int) -> Unit,
    onCreateNote: () -> Unit,
    onToggleStar: (Int) -> Unit,
    onMoveToTrash: (Int) -> Unit,
    onToggleDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val exportMarkdown = rememberMarkdownExporter()

    // Grouping notes into "本周" (Modified within 7 days) and "更早" (Older)
    val now = System.currentTimeMillis()
    val sevenDaysMs = 7 * 24 * 60 * 60 * 1000L

    val thisWeekNotes = notes.filter { now - it.lastModified < sevenDaysMs }
    val olderNotes = notes.filter { now - it.lastModified >= sevenDaysMs }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentSection == "最近使用") "最近使用" else "我的文档",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onToggleDrawer) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Drawer",
                            tint = colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Open Settings",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surfaceContainer)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNote,
                shape = RoundedCornerShape(16.dp),
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Document",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        containerColor = colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Search Pill
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = {
                    Text(
                        text = "搜索文档...",
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = colorScheme.surfaceContainerHigh,
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface
                ),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (notes.isEmpty()) {
                // Empty state illustration placeholder
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NoteAdd,
                                contentDescription = "Empty documentation",
                                tint = colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "这里是您的所有灵感归宿",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "点击右下方 \"+\" 开始创建您的第一篇 MD 文档",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    // 1. This Week section
                    if (thisWeekNotes.isNotEmpty()) {
                        item {
                            Text(
                                text = "本周",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 4.dp)
                            )
                        }
                        items(thisWeekNotes, key = { it.id }) { note ->
                            NoteListItem(
                                note = note,
                                onClick = { onSelectNote(note.id) },
                                onToggleStar = { onToggleStar(note.id) },
                                onMoveToTrash = { onMoveToTrash(note.id) },
                                onExportClick = { exportMarkdown(it.title, it.content) }
                            )
                        }
                    }

                    // 2. Older section
                    if (olderNotes.isNotEmpty()) {
                        item {
                            Text(
                                text = "更早",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = colorScheme.primary,
                                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp, start = 4.dp)
                            )
                        }
                        items(olderNotes, key = { it.id }) { note ->
                            NoteListItem(
                                note = note,
                                onClick = { onSelectNote(note.id) },
                                onToggleStar = { onToggleStar(note.id) },
                                onMoveToTrash = { onMoveToTrash(note.id) },
                                onExportClick = { exportMarkdown(it.title, it.content) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteListItem(
    note: Note,
    onClick: () -> Unit,
    onToggleStar: () -> Unit,
    onMoveToTrash: () -> Unit,
    onExportClick: (Note) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.surfaceContainerLow)
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMenu = true }
            )
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Document Icon Box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (note.isStarred) colorScheme.tertiaryContainer else colorScheme.secondaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (note.isStarred) Icons.Default.Star else Icons.Default.Description,
                    contentDescription = "Document Icon",
                    tint = if (note.isStarred) colorScheme.onTertiaryContainer else colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Metadata Detail
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (note.category.isNotEmpty()) {
                        Text(
                            text = note.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = colorScheme.primary,
                            modifier = Modifier
                                .background(colorScheme.primaryContainer.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatNoteDateTime(note.lastModified),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(colorScheme.outlineVariant.copy(alpha = 0.5f))
                    )
                    Text(
                        text = formatNoteSize(note.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            // More Options Trigger
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options Menu",
                        tint = colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(colorScheme.surfaceContainerHigh)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (note.isStarred) "取消收藏" else "设为收藏",
                                color = colorScheme.onSurface
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (note.isStarred) Icons.Default.StarOutline else Icons.Default.Star,
                                contentDescription = "Star option",
                                tint = colorScheme.primary
                            )
                        },
                        onClick = {
                            onToggleStar()
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("导出为 Markdown", color = colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = "Export option",
                                tint = colorScheme.primary
                            )
                        },
                        onClick = {
                            onExportClick(note)
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("移至垃圾桶", color = colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Trash option",
                                tint = colorScheme.error
                            )
                        },
                        onClick = {
                            onMoveToTrash()
                            showMenu = false
                        }
                    )
                }
            }
        }
    }
}

fun formatNoteSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

fun formatNoteDateTime(timestamp: Long): String {
    val date = Date(timestamp)
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { time = date }

    return if (now.get(Calendar.YEAR) == target.get(Calendar.YEAR)) {
        if (now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)) {
            SimpleDateFormat("ah:mm", Locale.CHINA).format(date) // 10:45 AM / 下午6:30
        } else if (now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR) == 1) {
            "昨天"
        } else {
            SimpleDateFormat("MM月dd日", Locale.CHINA).format(date)
        }
    } else {
        SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(date)
    }
}
