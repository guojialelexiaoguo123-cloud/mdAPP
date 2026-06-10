package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Note

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    note: Note?,
    titleText: String,
    contentText: String,
    onTitleChanged: (String) -> Unit,
    onContentChanged: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit,
    onTogglePreview: () -> Unit,
    onToggleSettings: () -> Unit,
    onBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val exportMarkdown = rememberMarkdownExporter()

    // We use a Local TextFieldValue to manage the cursor selection properly
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = contentText,
                selection = TextRange(contentText.length)
            )
        )
    }

    // Synchronize editor buffer is crucial when backing out or changing notes
    LaunchedEffect(contentText) {
        if (textFieldValue.text != contentText) {
            textFieldValue = textFieldValue.copy(
                text = contentText,
                selection = TextRange(contentText.length).coerceSelection(contentText)
            )
        }
    }

    // Helper to insert Markdown tags around current cursor
    fun handleMarkdownInsert(prefix: String, suffix: String) {
        val sel = textFieldValue.selection
        val text = textFieldValue.text
        val selectedText = text.substring(sel.start, sel.end)

        val newText = text.replaceRange(
            sel.start,
            sel.end,
            "$prefix$selectedText$suffix"
        )
        val newSelection = TextRange(
            sel.start + prefix.length,
            sel.start + prefix.length + selectedText.length
        )

        textFieldValue = TextFieldValue(text = newText, selection = newSelection)
        onContentChanged(newText)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = onTitleChanged,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface
                        ),
                        placeholder = {
                            Text(
                                "文件名",
                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Save and go back",
                            tint = colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSave) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Save file",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { exportMarkdown(titleText, contentText) }) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Export file as Markdown",
                            tint = colorScheme.primary
                        )
                    }
                    IconButton(onClick = onTogglePreview) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Preview formatting",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surfaceContainer)
            )
        },
        containerColor = colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Text composing area
            TextField(
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                    onContentChanged(it.text)
                },
                placeholder = {
                    Text(
                        "开始输入您的灵感...",
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = colorScheme.primary
                ),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 16.sp,
                    lineHeight = 24.sp
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp) // Leave spacing for floating bar
            )

            // Formatting bar (Floating horizontal menu)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colorScheme.surfaceContainer.copy(alpha = 0.95f))
                        .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Group 1: Text formats
                    FormatToolbarButton(
                        icon = Icons.Default.FormatBold,
                        label = "加粗",
                        onClick = { handleMarkdownInsert("**", "**") }
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.FormatItalic,
                        label = "斜体",
                        onClick = { handleMarkdownInsert("*", "*") }
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.FormatStrikethrough,
                        label = "删除线",
                        onClick = { handleMarkdownInsert("~~", "~~") }
                    )

                    VerticalDivider(colorScheme = colorScheme)

                    // Group 2: Layout blocks
                    FormatToolbarButton(
                        icon = Icons.Default.FormatSize,
                        label = "标题",
                        onClick = { handleMarkdownInsert("### ", "") }
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.FormatListBulleted,
                        label = "列表",
                        onClick = { handleMarkdownInsert("- ", "") }
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.FormatQuote,
                        label = "引用",
                        onClick = { handleMarkdownInsert("> ", "") }
                    )

                    VerticalDivider(colorScheme = colorScheme)

                    // Group 3: Media
                    FormatToolbarButton(
                        icon = Icons.Default.Code,
                        label = "代码",
                        onClick = { handleMarkdownInsert("```js\n", "\n```") }
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.Link,
                        label = "链接",
                        onClick = { handleMarkdownInsert("[", "](链接地址)") }
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.Image,
                        label = "图片",
                        onClick = { handleMarkdownInsert("![描述](", ")") }
                    )

                    VerticalDivider(colorScheme = colorScheme)

                    // Group 4: History undo/redo
                    FormatToolbarButton(
                        icon = Icons.Default.Undo,
                        label = "撤销",
                        onClick = onUndo
                    )
                    FormatToolbarButton(
                        icon = Icons.Default.Redo,
                        label = "重做",
                        onClick = onRedo
                    )
                }
            }
        }
    }
}

private fun TextRange.coerceSelection(text: String): TextRange {
    val totalLen = text.length
    val safeStart = this.start.coerceIn(0, totalLen)
    val safeEnd = this.end.coerceIn(0, totalLen)
    return TextRange(safeStart, safeEnd)
}

@Composable
fun FormatToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(56.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            maxLines = 1
        )
    }
}

@Composable
fun VerticalDivider(colorScheme: ColorScheme) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(colorScheme.outlineVariant.copy(alpha = 0.4f))
    )
}
