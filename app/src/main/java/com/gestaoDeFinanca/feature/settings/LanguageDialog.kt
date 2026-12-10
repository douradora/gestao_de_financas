package com.gestaoDeFinanca.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.gestaoDeFinanca.core.format.AppLanguage
import com.gestaoDeFinanca.core.ui.Ink
import com.gestaoDeFinanca.core.ui.LeafGreen

@Composable
internal fun LanguageDialog(
    selectedLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
    copy: (String, String) -> String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(copy("Idioma", "Language"), color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                TextButton(onClick = { onSelect(AppLanguage.PORTUGUESE) }) {
                    Text(
                        text = if (selectedLanguage == AppLanguage.PORTUGUESE) "✓ Português" else "Português",
                        color = Ink
                    )
                }
                TextButton(onClick = { onSelect(AppLanguage.ENGLISH) }) {
                    Text(
                        text = if (selectedLanguage == AppLanguage.ENGLISH) "✓ English" else "English",
                        color = Ink
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(copy("Fechar", "Close"), color = LeafGreen) }
        },
        containerColor = Color.White
    )
}
