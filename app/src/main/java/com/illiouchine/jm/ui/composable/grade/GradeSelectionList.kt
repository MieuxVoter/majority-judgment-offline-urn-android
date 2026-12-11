package com.illiouchine.jm.ui.composable.grade

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illiouchine.jm.R
import com.illiouchine.jm.model.Grading
import com.illiouchine.jm.model.PollConfig
import com.illiouchine.jm.ui.preview.PreviewDataFaker
import com.illiouchine.jm.ui.theme.JmTheme
import com.illiouchine.jm.ui.theme.Theme
import com.illiouchine.jm.ui.theme.spacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun GradeSelectionList(
    pollConfig: PollConfig,
    forProposalIndex: Int,
    gradeHeight: Dp = Dp.Unspecified,
    onGradeSelected: (Int) -> Unit = {},
) {
    val forProposalName = pollConfig.proposals[forProposalIndex]

    // This Column's purpose is to merge its descendants for TTS accessibility.
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.all_things_considered_i_think),
                fontStyle = FontStyle.Italic,
            )
        }

        // Using Row here instead won't center the text on the phone, even though it does in the preview
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = forProposalName,
                textAlign = TextAlign.Center,
                fontSize = 24.sp,
                lineHeight = 24.sp,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.verb_is),
                fontStyle = FontStyle.Italic,
            )
        }
    }

    var selectedGradeIndex: Int? by remember { mutableStateOf(null) }

    for ((gradeIndex, grade) in pollConfig.grading.grades.withIndex()) {
        // val interactionSource = remember { MutableInteractionSource() }
        // val interactionSourceIsPressed by interactionSource.collectIsFocusedAsState()
        val coroutine = rememberCoroutineScope()

        val gradeName = stringResource(grade.name)
        val onClickSemanticsLabel = stringResource(
            R.string.tts_judge_proposal_as_grade,
            forProposalName,
            gradeName,
        )

        GradeSelectionButton(
            modifier = Modifier
                .testTag("grade_selection_$gradeIndex")
                .fillMaxWidth()
                .height(gradeHeight)
                .padding(vertical = Theme.spacing.extraSmall + Theme.spacing.tiny)
                .semantics {
                    onClick(
                        label = onClickSemanticsLabel,
                        action = null,
                    )
                },
            enabled = ((selectedGradeIndex == null) || (selectedGradeIndex == gradeIndex)),
            text = gradeName.uppercase(),
            bgColor = pollConfig.grading.getGradeColor(gradeIndex),
            fgColor = pollConfig.grading.getGradeTextColor(gradeIndex),
        ) {
            if (selectedGradeIndex == null) {
                selectedGradeIndex = gradeIndex
                coroutine.launch {
                    delay(duration = 150.milliseconds)
                    onGradeSelected(gradeIndex)
                    selectedGradeIndex = null
                }
            }
        }
    }
}

@Preview(
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    fontScale = 1.0f,
)
@Composable
private fun PreviewBiasedGradeList() {
    JmTheme {
        Column {
            GradeSelectionList(
                pollConfig = PreviewDataFaker.pollConfig(),
                forProposalIndex = 2,
                onGradeSelected = {},
            )
        }
    }
}

@Preview(
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    fontScale = 1.0f,
)
@Composable
private fun Preview5GradeList() {
    JmTheme {
        Column {
            GradeSelectionList(
                pollConfig = PreviewDataFaker.pollConfig(),
                forProposalIndex = 2,
                onGradeSelected = {},
                gradeHeight = 110.dp,
            )
        }
    }
}

@Preview(
    name = "Small Device",
    showSystemUi = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    fontScale = 2.0f,
)
@Composable
private fun Preview7GradeList() {
    JmTheme {
        Column {
            GradeSelectionList(
                pollConfig = PreviewDataFaker.pollConfig(grading = Grading.Quality7Grading),
                forProposalIndex = 2,
                onGradeSelected = {},
                gradeHeight = 85.dp,
            )
        }
    }
}
