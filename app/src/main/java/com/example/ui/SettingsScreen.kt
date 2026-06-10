package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Note
import com.example.data.SettingsManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    allNotes: List<Note>,
    onToggleDrawer: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    val fontSize by settingsManager.fontSize.collectAsState()
    val lineSpacing by settingsManager.lineSpacing.collectAsState()
    val darkMode by settingsManager.darkMode.collectAsState()
    val monet by settingsManager.monet.collectAsState()
    val autoSave by settingsManager.autoSave.collectAsState()
    val defaultPage by settingsManager.defaultPage.collectAsState()

    var showAboutDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf<String?>(null) } // "html" or "md"

    // Dialog: Instructions
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Markdown 语法说明", fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("本编辑器支持行业标准的 Markdown 实时解密语法：", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                    MarkdownSyntaxItem(syntax = "# 标题一", desc = "一级大标题字号")
                    MarkdownSyntaxItem(syntax = "## 标题二", desc = "二级标题（带底部微划分行）")
                    MarkdownSyntaxItem(syntax = "### 标题三", desc = "三级强调粗小标题")
                    MarkdownSyntaxItem(syntax = "**文本**", desc = "加粗突出文字表现")
                    MarkdownSyntaxItem(syntax = "*文本*", desc = "倾斜文艺叙述")
                    MarkdownSyntaxItem(syntax = "~~文本~~", desc = "带删除线的行内样式")
                    MarkdownSyntaxItem(syntax = "`代码`", desc = "行内等宽代码背景底")
                    MarkdownSyntaxItem(syntax = "- 列表项", desc = "自动生成缩进小圆点列表")
                    MarkdownSyntaxItem(syntax = "> 引用内容", desc = "带左侧 primary 主色装饰 bar 的引言块")
                    MarkdownSyntaxItem(syntax = "```js\\n代码\\n```", desc = "带行内代码背景底部的全功能高亮单侧盒")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("了解了", color = colorScheme.primary)
                }
            },
            containerColor = colorScheme.surfaceContainerHigh
        )
    }

    // Dialog: Export result
    if (showExportDialog != null) {
        val type = showExportDialog!!
        val titleText = if (type == "html") "导出高保真 HTML" else "导出高保真 MD"

        val generatedText = remember(allNotes) {
            if (type == "html") {
                buildString {
                    append("<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"utf-8\">\n<title>Markdown 导出的文章</title>\n</head>\n<body>\n")
                    if (allNotes.isEmpty()) {
                        append("<p>暂无文档数据。</p>\n")
                    } else {
                        for (note in allNotes) {
                            append("<article>\n")
                            append("  <h1>").append(note.title).append("</h1>\n")
                            append("  <div>").append(note.content.replace("\n", "<br>\n")).append("</div>\n")
                            append("</article>\n<hr>\n")
                        }
                    }
                    append("</body>\n</html>")
                }
            } else {
                buildString {
                    for (note in allNotes) {
                        append("# ").append(note.title).append("\n\n")
                        append(note.content).append("\n\n---\n\n")
                    }
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showExportDialog = null },
            title = { Text(titleText, fontWeight = FontWeight.Bold, color = colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("已成功打包您全部的本地 Markdown 目录内容：", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorScheme.surfaceContainer)
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = generatedText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Exported Markdown", generatedText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "已成功复制到剪贴板！", Toast.LENGTH_SHORT).show()
                        showExportDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary, contentColor = colorScheme.onPrimary)
                ) {
                    Text("复制内容")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = null }) {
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
                        text = "设置",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surfaceContainer)
            )
        },
        containerColor = colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. Display settings group (显示设置)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "显示设置",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Font size
                        val fontOptions = listOf(14, 16, 18, 20, 22)
                        var currentFontIdx = fontOptions.indexOf(fontSize).coerceAtLeast(0)
                        SettingClickableItem(
                            icon = Icons.Default.FormatSize,
                            title = "字体大小",
                            subtitle = "调整编辑器内的文本尺寸",
                            valueString = "${fontSize}px",
                            onClick = {
                                val nextStyleIdx = (currentFontIdx + 1) % fontOptions.size
                                settingsManager.setFontSize(fontOptions[nextStyleIdx])
                            }
                        )

                        Divider(color = colorScheme.outlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Line height spacing
                        val spacingOptions = listOf(1.2f, 1.5f, 1.8f, 2.0f)
                        var currentSpacingIdx = spacingOptions.indexOf(lineSpacing).coerceAtLeast(0)
                        SettingClickableItem(
                            icon = Icons.Default.FormatLineSpacing,
                            title = "行间距",
                            subtitle = "调整段落行高比例",
                            valueString = "${lineSpacing}x",
                            onClick = {
                                val nextSpacingIdx = (currentSpacingIdx + 1) % spacingOptions.size
                                settingsManager.setLineSpacing(spacingOptions[nextSpacingIdx])
                            }
                        )

                        Divider(color = colorScheme.outlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Dark mode toggle
                        SettingToggleItem(
                            icon = Icons.Default.DarkMode,
                            title = "深色模式",
                            subtitle = "深邃夜色护眼写作体验",
                            checked = darkMode,
                            onCheckedChange = { settingsManager.setDarkMode(it) }
                        )

                        Divider(color = colorScheme.outlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Monet dynamic coloring toggle
                        SettingToggleItem(
                            icon = Icons.Default.Palette,
                            title = "莫奈动态取色",
                            subtitle = "跟随壁纸颜色自适应变换主题",
                            checked = monet,
                            onCheckedChange = { settingsManager.setMonet(it) }
                        )
                    }
                }
            }

            // 2. File settings group (文件设置)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "文件设置",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Auto save toggle
                        SettingToggleItem(
                            icon = Icons.Default.Save,
                            title = "自动保存",
                            subtitle = "防止灵感意外流失",
                            checked = autoSave,
                            onCheckedChange = { settingsManager.setAutoSave(it) }
                        )

                        Divider(color = colorScheme.outlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Default open page selection
                        SettingClickableItem(
                            icon = Icons.Default.FirstPage,
                            title = "默认打开页面",
                            subtitle = "启动 App 时展示的页面",
                            valueString = defaultPage,
                            onClick = {
                                val nextPage = if (defaultPage == "最近使用") "所有文件" else "最近使用"
                                settingsManager.setDefaultPage(nextPage)
                            }
                        )
                    }
                }
            }

            // 3. Export settings group (导出功能)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "导出功能",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Export HTML card action
                    ElevatedCard(
                        onClick = { showExportDialog = "html" },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(112.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Html,
                                contentDescription = "HTML icon",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "导出为 HTML",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    // Export MD card action
                    ElevatedCard(
                        onClick = { showExportDialog = "md" },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(112.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "MD icon",
                                tint = colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "导出为 MD 文件",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 4. About settings group (关于应用)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "关于应用",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Version Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("版本号", style = MaterialTheme.typography.bodyLarge, color = colorScheme.onSurface)
                            }
                            Text(
                                "1.0.0",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }

                        Divider(color = colorScheme.outlineVariant.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 16.dp))

                        // Help documentation Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable { showAboutDialog = true }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Help, contentDescription = null, tint = colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("功能说明", style = MaterialTheme.typography.bodyLarge, color = colorScheme.onSurface)
                            }
                            Icon(Icons.Default.OpenInNew, contentDescription = "Manual help", tint = colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Decorative footer credits
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Made with ❤️ for Writers",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SettingToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.onPrimaryContainer,
                checkedTrackColor = colorScheme.primary,
                uncheckedThumbColor = colorScheme.outline,
                uncheckedTrackColor = colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
fun SettingClickableItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    valueString: String,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = valueString,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun MarkdownSyntaxItem(
    syntax: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = syntax,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp))
    }
}
