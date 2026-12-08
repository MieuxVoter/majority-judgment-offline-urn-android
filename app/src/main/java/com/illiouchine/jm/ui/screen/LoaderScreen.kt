package com.illiouchine.jm.ui.screen

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutExpo
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.illiouchine.jm.R
import com.illiouchine.jm.ui.composable.loading.Compass
import com.illiouchine.jm.ui.composable.loading.Epicycloid
import com.illiouchine.jm.ui.composable.loading.Loader
import com.illiouchine.jm.ui.composable.loading.Spirograph
import com.illiouchine.jm.ui.composable.scaffold.MjuScaffold
import com.illiouchine.jm.ui.theme.JmTheme
import kotlinx.collections.immutable.toPersistentList

@Composable
fun LoaderScreen(
    modifier: Modifier = Modifier,
    title: String = "",
    subtitle: String = "",
    onCancel: () -> Unit = {},
) {
    val spirograph by remember {
        mutableStateOf(
            Spirograph(
                Epicycloid(
                    name = "Loading",
                    compasses = listOf(
                        Compass(
                            radius = 0.52,
                            speed = -8.0,
                        ),
                        Compass(
                            radius = 0.05,
                            speed = -2.0,
                        ),
                        Compass(
                            radius = 0.15,
                            speed = 2.0,
                        ),
                    ).toPersistentList(),
                )
            )
        )
    }

    val scaleAnimation = remember { Animatable(initialValue = 0f) }
    LaunchedEffect("apparition") {
        scaleAnimation.animateTo(
            targetValue = 1f,
            animationSpec = TweenSpec(
                durationMillis = 3000,
                easing = EaseOutExpo,
            ),
        )
    }

    MjuScaffold(
        floatingActionButton = {
            IconButton(
                modifier = Modifier.graphicsLayer { alpha = 0.8f },
                onClick = onCancel,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_cancel),
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Loader(
                modifier = modifier.fillMaxSize(),
                spirograph = spirograph,
                scale = scaleAnimation.value,
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center),
            ) {
                if (title.isNotEmpty()) {
                    Text(title)
                }
                if (subtitle.isNotEmpty()) {
                    Text(subtitle)
                }
            }
        }
    }
}

@Preview(
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun LoaderScreenPreview() {
    JmTheme {
        LoaderScreen(
            title = "Loading…",
//            subtitle = "please be patient",
        )
    }
}
