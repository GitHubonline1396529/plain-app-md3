package com.ismartcoding.plain.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.ismartcoding.plain.ui.theme.onSuccessContainer
import com.ismartcoding.plain.ui.theme.successContainer


enum class BadgeType {
    NEUTRAL,
    ON,
    WARN,
    DANGER,
    INFO,
    SUCCESS;

    @Composable
    @ReadOnlyComposable
    fun container(): Color = when (this) {
        NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
        ON -> MaterialTheme.colorScheme.secondaryContainer
        WARN -> MaterialTheme.colorScheme.tertiaryContainer
        DANGER -> MaterialTheme.colorScheme.errorContainer
        INFO -> MaterialTheme.colorScheme.primaryContainer
        SUCCESS -> MaterialTheme.colorScheme.successContainer
    }

    @Composable
    @ReadOnlyComposable
    fun onContainer(): Color = when (this) {
        NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
        ON -> MaterialTheme.colorScheme.primary
        WARN -> MaterialTheme.colorScheme.onTertiaryContainer
        DANGER -> MaterialTheme.colorScheme.onErrorContainer
        INFO -> MaterialTheme.colorScheme.onPrimaryContainer
        SUCCESS -> MaterialTheme.colorScheme.onSuccessContainer
    }
}