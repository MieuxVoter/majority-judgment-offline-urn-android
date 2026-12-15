package com.illiouchine.jm.ui.composable.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import com.illiouchine.jm.ui.navigator.Screens
import com.illiouchine.jm.ui.theme.JmTheme

@Composable
fun MjuBottomBar(
    modifier: Modifier = Modifier,
    selected: Screens = Screens.Home,
    onItemSelected: (Screens) -> Unit = {},
) {
    NavigationBar(modifier) {
        ScreensMenuItem.entries.forEach {
            NavigationBarItem(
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
    }
}

@Preview
@Composable
fun PreviewBottomBar() {
    JmTheme {
        Scaffold(
            bottomBar = {
                MjuBottomBar()
            },
        ) {
            Box(modifier = Modifier.padding(it))
        }
    }
}

@Preview(
    uiMode = UI_MODE_NIGHT_YES,
)
@Composable
fun PreviewBottomBarNight() {
    JmTheme {
        Scaffold(
            bottomBar = {
                MjuBottomBar()
            },
        ) {
            Box(modifier = Modifier.padding(it))
        }
    }
}

@Preview(
    showSystemUi = true,
    uiMode = UI_MODE_NIGHT_YES,
    device = "spec:width=511dp,height=891dp,orientation=landscape",
)
@Composable
fun PreviewMenuBarVertical() {
    JmTheme {
        Scaffold {
            Box(modifier = Modifier.padding(it)) {
                MjuNavigationRail()
            }
        }
    }
}
