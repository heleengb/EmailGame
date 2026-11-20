package com.ulpgc.EmailGame.view.components

import androidx.compose.ui.res.stringResource
import com.ulpgc.EmailGame.R
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ulpgc.EmailGame.view.navigation.Routes
import com.ulpgc.EmailGame.view.theme.Lavender
import com.ulpgc.EmailGame.view.theme.Night
import com.ulpgc.EmailGame.view.theme.NightBorder
import com.ulpgc.EmailGame.view.theme.SelectedTab
import com.ulpgc.EmailGame.view.theme.TextSecondary

/** Las pestañas del pie, en el orden en que se muestran. */
enum class MainTab(val route: String, @StringRes val labelRes: Int, val icon: ImageVector) {
    SETTINGS(Routes.SETTINGS, R.string.tab_settings, Icons.Outlined.Settings),
    PLAY(Routes.HOME, R.string.tab_play, Icons.Outlined.SportsEsports),
    FRIENDS(Routes.FRIENDS, R.string.tab_friends, Icons.Outlined.People),
}

/**
 * Pie de navegación compartido por Ajustes, Jugar y Amigos.
 *
 * @param currentRoute ruta de la pantalla actual, para resaltar su pestaña.
 * @param onTabSelected se llama al pulsar una pestaña.
 */
@Composable
fun MainBottomBar(currentRoute: String?, onTabSelected: (MainTab) -> Unit) {
    Column(modifier = Modifier.background(Night)) {
        HorizontalDivider(color = NightBorder)
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
        ) {
            MainTab.entries.forEach { tab ->
                TabItem(
                    tab = tab,
                    selected = tab.route == currentRoute,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TabItem(tab: MainTab, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val color = if (selected) Lavender else TextSecondary
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) SelectedTab else Color.Transparent)
            .clickable(onClick = onClick),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(tab.icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(
                stringResource(tab.labelRes),
                color = color,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
