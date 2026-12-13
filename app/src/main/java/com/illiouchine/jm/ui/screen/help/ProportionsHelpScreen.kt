package com.illiouchine.jm.ui.screen.help

import android.content.res.Configuration
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.illiouchine.jm.R
import com.illiouchine.jm.config.ProportionalAlgorithms
import com.illiouchine.jm.ui.composable.spacer.SmallVerticalSpacer
import com.illiouchine.jm.ui.theme.JmTheme
import com.illiouchine.jm.ui.theme.Theme
import com.illiouchine.jm.ui.theme.spacing

@Composable
fun ProportionsHelpScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
) {

    GenericHelpScreen(
        modifier = modifier,
        title = stringResource(R.string.title_proportional_representation),
        testTag = "screen_proportions_help",
        onNavigateBack = onNavigateBack,
    ) {
        val uriHandler = LocalUriHandler.current

        Text(
            text = stringResource(R.string.proportions_help_paragraph_1),
            textAlign = TextAlign.Justify,
        )

        SmallVerticalSpacer()

        Text(
            text = stringResource(R.string.proportions_help_paragraph_2),
            textAlign = TextAlign.Justify,
        )

        SmallVerticalSpacer()

        Text(
            text = stringResource(R.string.proportions_help_paragraph_3),
            textAlign = TextAlign.Justify,
        )

        for (algo in ProportionalAlgorithms.entries) {
            if (algo == ProportionalAlgorithms.NONE) continue
            if (!algo.isAvailable()) continue

            Text(
                modifier = Modifier.padding(
                    top = Theme.spacing.large,
                    bottom = Theme.spacing.medium,
                ),
                text = algo.getName(LocalContext.current),
                fontSize = 24.sp,
            )

            Text(
                modifier = Modifier,
                text = algo.getDescription(LocalContext.current),
                textAlign = TextAlign.Justify,
            )
            Text(
                modifier = Modifier.padding(top = Theme.spacing.medium),
                text = algo.getFeatures(LocalContext.current),
            )
        }

        Spacer(Modifier.padding(vertical = Theme.spacing.large))

        TextButton(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = {
                uriHandler.openUri(
                    uri = "https://" +
                        "github.com" +
                        "/MieuxVoter" +
                        "/majority-judgment-offline-urn-android" +
                        "/wiki" +
                        "/Judgments-&-Proportional-Representation"
                )
            },
        ) {
            Text("\uD83D\uDCDA " + stringResource(R.string.button_learn_more_on_the_wiki))
        }
    }
}

@Preview(
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun PreviewProportionsHelpScreen(modifier: Modifier = Modifier) {
    JmTheme {
        ProportionsHelpScreen(
            modifier = modifier,
        )
    }
}
