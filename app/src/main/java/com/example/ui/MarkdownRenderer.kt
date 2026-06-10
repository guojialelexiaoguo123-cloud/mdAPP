package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownRender(
    markdown: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 16,
    lineSpacing: Float = 1.5f
) {
    val lines = markdown.split("\n")
    val colorScheme = MaterialTheme.colorScheme

    val primaryColor = colorScheme.primary
    val tertiaryColor = colorScheme.tertiary
    val surfaceVariantColor = colorScheme.surfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy((6 * lineSpacing).dp)
    ) {
        var inCodeBlock = false
        var codeBlockBuffer = StringBuilder()
        var codeLanguage = ""

        for (line in lines) {
            val trimmed = line.trim()

            // 1. Code Block Bounding
            if (trimmed.startsWith("```")) {
                if (inCodeBlock) {
                    // Render accumulated code
                    CodeBlock(
                        code = codeBlockBuffer.toString().trimEnd(),
                        language = codeLanguage,
                        fontSize = fontSize
                    )
                    codeBlockBuffer = StringBuilder()
                    inCodeBlock = false
                } else {
                    codeLanguage = trimmed.substring(3).trim()
                    inCodeBlock = true
                }
                continue
            }

            if (inCodeBlock) {
                codeBlockBuffer.append(line).append("\n")
                continue
            }

            // 2. Blockquotes
            if (trimmed.startsWith(">")) {
                val quoteText = line.substring(line.indexOf(">") + 1).trim()
                Blockquote(
                    text = parseInlineText(quoteText, primaryColor, tertiaryColor, surfaceVariantColor),
                    fontSize = fontSize,
                    lineSpacing = lineSpacing,
                    borderColor = colorScheme.primary,
                    bgColor = colorScheme.surfaceVariant.copy(alpha = 0.2f)
                )
                continue
            }

            // 3. Headers
            if (trimmed.startsWith("# ")) {
                val headingText = trimmed.substring(2)
                Text(
                    text = parseInlineText(headingText, primaryColor, tertiaryColor, surfaceVariantColor),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSize + 12).sp,
                        lineHeight = (fontSize + 18).sp
                    ),
                    color = colorScheme.onSurface,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
                continue
            }

            if (trimmed.startsWith("## ")) {
                val headingText = trimmed.substring(3)
                Column(modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)) {
                    Text(
                        text = parseInlineText(headingText, primaryColor, tertiaryColor, surfaceVariantColor),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (fontSize + 6).sp,
                            lineHeight = (fontSize + 12).sp
                        ),
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Divider(color = colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 1.dp)
                }
                continue
            }

            if (trimmed.startsWith("### ")) {
                val headingText = trimmed.substring(4)
                Text(
                    text = parseInlineText(headingText, primaryColor, tertiaryColor, surfaceVariantColor),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSize + 2).sp,
                        lineHeight = (fontSize + 6).sp
                    ),
                    color = colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )
                continue
            }

            // 4. List Items
            if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                val listText = trimmed.substring(2)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = TextStyle(
                            fontSize = (fontSize + 2).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = parseInlineText(listText, primaryColor, tertiaryColor, surfaceVariantColor),
                        style = TextStyle(
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * lineSpacing).sp
                        ),
                        color = colorScheme.onSurfaceVariant
                    )
                }
                continue
            }

            // 5. Standard Empty Lines
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height((4 * lineSpacing).dp))
                continue
            }

            // 6. Normal Paragraph text
            Text(
                text = parseInlineText(line, primaryColor, tertiaryColor, surfaceVariantColor),
                style = TextStyle(
                    fontSize = fontSize.sp,
                    lineHeight = (fontSize * lineSpacing).sp,
                    fontWeight = FontWeight.Normal
                ),
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Catch unclosed blockquote or block
        if (inCodeBlock && codeBlockBuffer.isNotEmpty()) {
            CodeBlock(
                code = codeBlockBuffer.toString().trimEnd(),
                language = codeLanguage,
                fontSize = fontSize
            )
        }
    }
}

@Composable
fun CodeBlock(
    code: String,
    language: String,
    fontSize: Int
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column {
            if (language.isNotEmpty()) {
                Text(
                    text = language.uppercase(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = (fontSize - 4).sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Text(
                text = code,
                fontFamily = FontFamily.Monospace,
                fontSize = (fontSize - 1).sp,
                lineHeight = (fontSize * 1.3).sp,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun Blockquote(
    text: AnnotatedString,
    fontSize: Int,
    lineSpacing: Float,
    borderColor: Color,
    bgColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
            .background(bgColor)
            .padding(vertical = 10.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Thick Accent bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(48.dp) // matches text size dynamically or stays centered
                .clip(RoundedCornerShape(2.dp))
                .background(borderColor)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = TextStyle(
                fontStyle = FontStyle.Italic,
                fontSize = fontSize.sp,
                lineHeight = (fontSize * lineSpacing).sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
        )
    }
}

fun parseInlineText(
    text: String,
    primaryColor: Color,
    tertiaryColor: Color,
    surfaceVariantColor: Color
): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var i = 0
    while (i < text.length) {
        // 1. Bold "**"
        if (text.startsWith("**", i)) {
            val end = text.indexOf("**", i + 2)
            if (end != -1) {
                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor))
                builder.append(text.substring(i + 2, end))
                builder.pop()
                i = end + 2
                continue
            }
        }
        // 2. Strikethrough "~~"
        if (text.startsWith("~~", i)) {
            val end = text.indexOf("~~", i + 2)
            if (end != -1) {
                builder.pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                builder.append(text.substring(i + 2, end))
                builder.pop()
                i = end + 2
                continue
            }
        }
        // 3. Italic "*"
        if (text[i] == '*') {
            val end = text.indexOf('*', i + 1)
            if (end != -1) {
                builder.pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                builder.append(text.substring(i + 1, end))
                builder.pop()
                i = end + 1
                continue
            }
        }
        // 4. Inline Code "`"
        if (text[i] == '`') {
            val end = text.indexOf('`', i + 1)
            if (end != -1) {
                builder.pushStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = surfaceVariantColor,
                        color = tertiaryColor,
                        fontWeight = FontWeight.Medium
                    )
                )
                builder.append(text.substring(i + 1, end))
                builder.pop()
                i = end + 1
                continue
            }
        }
        builder.append(text[i])
        i++
    }
    return builder.toAnnotatedString()
}
