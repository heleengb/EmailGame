package com.ulpgc.EmailGame.view.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ulpgc.EmailGame.R
import com.ulpgc.EmailGame.model.repository.AppLanguage
import com.ulpgc.EmailGame.view.components.AppBottomSheet
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.SpaceGrotesk
import com.ulpgc.EmailGame.view.theme.TextPrimary

private val CardShape = RoundedCornerShape(18.dp)

/** Panel de idioma: una tarjeta por idioma. Al tocar una, se aplica al momento. */
@Composable
fun LanguageSheet(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        title = stringResource(R.string.settings_language),
        subtitle = stringResource(R.string.language_subtitle),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppLanguage.entries.forEach { language ->
                LanguageCard(
                    language = language,
                    isSelected = language == selected,
                    onClick = { onSelect(language) },
                )
            }
        }
    }
}

@Composable
private fun LanguageCard(language: AppLanguage, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(if (isSelected) SelectedTab else Night)
            .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Lavender else NightBorder, CardShape)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        // A la izquierda: el código del idioma ("EN", "ES")
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NightBorder),
        ) {
            Text(
                language.tag.uppercase(),
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Lavender,
            )
        }
        Spacer(Modifier.width(14.dp))

        Text(
            languageName(language),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )

        if (isSelected) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Lavender, modifier = Modifier.size(24.dp))
        }
    }
}

/** Nombre de cada idioma para mostrarlo en pantalla (también lo usa la fila de Ajustes). */
@Composable
internal fun languageName(language: AppLanguage): String = stringResource(
    when (language) {
        AppLanguage.SPANISH -> R.string.language_spanish
        AppLanguage.ENGLISH -> R.string.language_english
    }
)
