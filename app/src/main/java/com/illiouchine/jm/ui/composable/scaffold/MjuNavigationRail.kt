package com.illiouchine.jm.ui.composable.scaffold

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.illiouchine.jm.ui.navigator.Screens

@Composable
fun MjuNavigationRail(
    modifier: Modifier = Modifier,
    selected: Screens = Screens.Home,
    onItemSelected: (Screens) -> Unit = {},
) {
    NavigationRail(modifier) {
        Spacer(Modifier.weight(1f))
        ScreensMenuItem.entries.forEach {
            NavigationRailItem(
                modifier = Modifier,
                selected = it == selected.toScreensMenuItem(),
                onClick = {
                    onItemSelected(it.toScreen())
                },
                icon = {
                    Icon(
                        imageVector = it.icon,
                        contentDescription = stringResource(it.resId),
                        modifier = Modifier,
                        tint = LocalContentColor.current,
                    )
                },
                enabled = true,
                label = { Text(stringResource(it.resId)) },
                alwaysShowLabel = true,
            )
        }
        Spacer(Modifier.weight(1f))
    }
}
