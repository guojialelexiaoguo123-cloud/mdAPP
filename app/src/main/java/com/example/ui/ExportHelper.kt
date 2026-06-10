package com.example.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberMarkdownExporter(
    onExportSuccess: () -> Unit = {},
    onExportFailure: (Exception) -> Unit = {}
): (String, String) -> Unit {
    val context = LocalContext.current
    var pendingContent by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        val content = pendingContent
        if (uri != null && content != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(content.toByteArray(Charsets.UTF_8))
                    outputStream.flush()
                }
                Toast.makeText(context, "导出成功！", Toast.LENGTH_SHORT).show()
                onExportSuccess()
            } catch (e: Exception) {
                Toast.makeText(context, "导出失败: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                onExportFailure(e)
            }
        }
        pendingContent = null
    }

    return { title, content ->
        pendingContent = content
        val safeTitle = if (title.endsWith(".md", ignoreCase = true)) title else "$title.md"
        launcher.launch(safeTitle)
    }
}
