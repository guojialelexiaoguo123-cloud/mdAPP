package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.Note
import com.example.data.SettingsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    note: Note?,
    settingsManager: SettingsManager,
    onBackToEditor: () -> Unit,
    onToggleSettings: () -> Unit,
    onBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val exportMarkdown = rememberMarkdownExporter()

    val fontSize by settingsManager.fontSize.collectAsState()
    val lineSpacing by settingsManager.lineSpacing.collectAsState()

    var showShareDialog by remember { mutableStateOf(false) }

    if (showShareDialog && note != null) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = { Text("分享或直接导出", color = colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Text("您可以直接将当前文档保存/导出为本地的 .md 文件，或者复制其 Markdown 纯文本内容：")
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 1. Export as MD Document
                    Button(
                        onClick = {
                            exportMarkdown(note.title, note.content)
                            showShareDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("导出为 .md 文件", fontWeight = FontWeight.Bold)
                    }

                    // 2. Copy markdown text
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Share note", "# ${note.title}\n\n${note.content}")
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Markdown 文本已复制到剪贴板！", Toast.LENGTH_SHORT).show()
                            showShareDialog = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("复制 Markdown 文本", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text("关闭", color = colorScheme.onSurfaceVariant)
                }
            },
            containerColor = colorScheme.surfaceContainerHigh
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Markdown 预览",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back",
                            tint = colorScheme.primary
                        )
                    }
                },
                actions = {
                    // Back to editor action button
                    Button(
                        onClick = onBackToEditor,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Back to Edit",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("返回编辑", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    IconButton(onClick = onToggleSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Preview settings",
                            tint = colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surfaceContainer)
            )
        },
        floatingActionButton = {
            if (note != null) {
                FloatingActionButton(
                    onClick = { showShareDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = colorScheme.primaryContainer,
                    contentColor = colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.IosShare,
                        contentDescription = "Share or export content",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        containerColor = colorScheme.surfaceDim
    ) { innerPadding ->
        if (note == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("没有正在编辑的文件", style = MaterialTheme.typography.titleMedium, color = colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("请先返回文件列表，创建一个文档进行预览", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Main Content container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    // Category Chips (Mock values matching Note category tags)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val categoryText = if (note.category.isNotBlank()) note.category else "# 个人记录"
                        SuggestionChip(
                            onClick = {},
                            label = { Text(categoryText, fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = colorScheme.secondaryContainer,
                                labelColor = colorScheme.onSecondaryContainer
                            )
                        )
                        SuggestionChip(
                            onClick = {},
                            label = { Text("# Material Design", fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = colorScheme.tertiaryContainer,
                                labelColor = colorScheme.onTertiaryContainer
                            )
                        )
                    }

                    // Large Immersive Title
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            lineHeight = 38.sp
                        ),
                        color = colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    // Description / top summary leading block matching Screen 5
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
                            .background(colorScheme.surfaceContainerLow)
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(44.dp)
                                    .background(colorScheme.outlineVariant)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "正在浏览《${note.title}》的实时渲染结果。本端编辑器提供极佳的排版，特别对中文排版布局及字体比例进行了精心设计。",
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Main Markdown parsed text!
                    MarkdownRender(
                        markdown = note.content,
                        fontSize = fontSize,
                        lineSpacing = lineSpacing
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Immersive styled cover card as visual placeholder matching html
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colorScheme.surfaceContainerHigh)
                            .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data("https://lh3.googleusercontent.com/aida-public/AB6AXuBCfUzCtniVLuRBm7w2WmhE08cl_yuWKLc12_7adNB6Y900Z7WUxSxoJbaHa3j8zYpqa5aPY_ciqUlTse3P3ogfhbApVZMHDYKEgds-C3HNXj7J2vCiSmVgBPxQxcSdhsLH0LDo4ct4Z8J7eww7FVQS8dhzsjl_kLrDewlIvyfsXvSLMtAh_b8zVuNH8VAREo8hiKDTK4AACEjNwRskq0BU5N2a8DyBIwG3gRiDJ3ZvZLf3c71Zx9MQVE4kG-5Cxok3TivYcmjE-e4a")
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Cover preview picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 0.7f
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, colorScheme.background.copy(alpha = 0.8f))
                                        )
                                    )
                            )
                        }
                        Text(
                            text = "图：沉浸式创作环境示意",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}

private fun Modifier.size(size: Int): Modifier {
    return this.size(size.dp)
}
