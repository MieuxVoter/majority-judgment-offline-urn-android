package com.illiouchine.jm.ui.composable.spacer

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.illiouchine.jm.ui.theme.Theme
import com.illiouchine.jm.ui.theme.spacing

/**
 * Leave some vertical room (at the bottom of the screen) for the Floating Action Button.
 * This ensures that the FAB does not always overlap/hide centent at the bottom of the screen.
 * The default Scaffold does not (cannot) handle this, so we have to do it ourselves.
 * Note: this needs to be put _inside_ the scrolling composable for optimal UX.
 */
@Composable
fun FabVerticalSpacer(
    modifier: Modifier = Modifier,
    fabSize: IntSize,
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
) {
    Spacer(
        modifier = modifier.height(
            with(LocalDensity.current) {
                fabSize.height.toDp()
                    // The fabSize does not include the padding of the FAB, so we add some.
                    .plus(Theme.spacing.small)
                    // The bottom inset is not even padding, it's in the layout, so we add it too.
                    .plus(contentWindowInsets.getBottom(this).toDp())
            }
        ),
    )
}
