package com.ismartcoding.plain.ui.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ismartcoding.plain.ui.markdown.model.DefaultMarkdownColors
import com.ismartcoding.plain.ui.markdown.model.DefaultMarkdownTypography
import com.ismartcoding.plain.ui.markdown.model.MarkdownDimens
import com.ismartcoding.plain.ui.markdown.model.MarkdownPadding
import com.ismartcoding.plain.ui.markdown.model.markdownDimens
import com.ismartcoding.plain.ui.markdown.model.markdownPadding

/**
 * Unified Markdown reading theme for App and Web.
 *
 * Design references: GitBook 70% (typography/spacing), GitHub 20% (code/table/quote),
 * Notion 10% (lightweight borders/soft UI). Optimized for News, Notes, and Code content.
 *
 * The same visual tokens are replicated in plain-web's MarkdownPreviewView.vue.
 */
object MarkdownTheme {

    @Composable
    fun colors(): DefaultMarkdownColors {
        val onSurface = MaterialTheme.colorScheme.onSurface
        val outlineVariant = MaterialTheme.colorScheme.outlineVariant
        return DefaultMarkdownColors(
            text = onSurface,
            codeBackground = MaterialTheme.colorScheme.surfaceContainerHigh,
            inlineCodeBackground = MaterialTheme.colorScheme.surfaceContainerHighest,
            dividerColor = outlineVariant,
            tableBackground = MaterialTheme.colorScheme.surfaceContainerLow,
            tableHeaderBackground = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    }

    @Composable
    fun typography(baseStyle: TextStyle): DefaultMarkdownTypography {
        val onSurface = MaterialTheme.colorScheme.onSurface
        val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
        val primary = MaterialTheme.colorScheme.primary

        val textStyle = TextStyle(
            color = baseStyle.color,
            fontSize = baseStyle.fontSize,
            lineHeight = baseStyle.lineHeight,
            textAlign = baseStyle.textAlign,
            fontStyle = baseStyle.fontStyle ?: FontStyle.Normal,
            fontWeight = baseStyle.fontWeight ?: FontWeight.Normal,
            textDecoration = baseStyle.textDecoration ?: TextDecoration.None,
        )

        // Body: 16px, line-height 1.75 (28sp)
        val body = textStyle.copy(fontSize = 16.sp, lineHeight = 28.sp)

        // Code: 14px monospace, line-height 1.5 (21sp)
        val mono = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            color = onSurfaceVariant,
            lineHeight = 21.sp,
        )
        val inlineCodeBg = MaterialTheme.colorScheme.surfaceContainerHighest

        return DefaultMarkdownTypography(
            // H1: 32px / 1.25 / 700
            h1 = body.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp),
            // H2: 24px / 1.35 / 650
            h2 = body.copy(fontSize = 23.sp, fontWeight = FontWeight.SemiBold, lineHeight = 31.sp),
            // H3: 20px / 1.4 / 600
            h3 = body.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 28.sp),
            // H4: 17px / 1.5 / 600
            h4 = body.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
            h5 = body.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
            h6 = body.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp, color = onSurfaceVariant),
            text = body,
            code = mono,
            inlineCode = mono.copy(background = inlineCodeBg),
            // Blockquote: GitHub-style, muted text
            quote = body.copy(color = onSurfaceVariant),
            paragraph = body,
            ordered = body,
            bullet = body,
            list = body,
            // Links: accent color, no underline by default
            textLink = TextLinkStyles(style = SpanStyle(color = primary)),
            table = body,
        )
    }

    @Composable
    fun padding(): MarkdownPadding = markdownPadding(
        block = 10.dp,
        codeBlock = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    )

    @Composable
    fun dimens(): MarkdownDimens = markdownDimens(
        codeBackgroundCornerSize = 8.dp,
        tableCellWidth = 120.dp,
        tableCellPadding = 8.dp,
        tableCornerSize = 8.dp,
    )
}
