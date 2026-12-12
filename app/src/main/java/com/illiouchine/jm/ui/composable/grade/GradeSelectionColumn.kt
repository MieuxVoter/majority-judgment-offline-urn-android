package com.illiouchine.jm.ui.composable.grade

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.illiouchine.jm.extensions.reversedIf
import com.illiouchine.jm.model.Grading
import com.illiouchine.jm.ui.theme.JmTheme
import com.illiouchine.jm.ui.theme.Theme
import com.illiouchine.jm.ui.theme.spacing

@Composable
fun GradeSelectionColumn(
    modifier: Modifier = Modifier,
    gradeModifier: Modifier = Modifier,
    grading: Grading,
    gradeSemanticsLabels: List<String>? = null,
    gradeEnabledStates: List<Boolean>? = null,
    gradeTestTagPrefix: String = "grade_selection_button_",
    highestGradeUpTop: Boolean = false,
    onGradeSelected: (gradeIndex: Int) -> Unit = {},
) {
    if (gradeSemanticsLabels != null) {
        require(gradeSemanticsLabels.size == grading.grades.size)
    }
    if (gradeEnabledStates != null) {
        require(gradeEnabledStates.size == grading.grades.size)
    }

    Column(
        modifier = modifier,
    ) {
        for (gradeIndex in (0..<grading.grades.size).reversedIf(highestGradeUpTop)) {
            val gradeName = stringResource(id = grading.getGradeName(gradeIndex))

            GradeSelectionButton(
                modifier = gradeModifier
                    .testTag("${gradeTestTagPrefix}$gradeIndex")
                    .fillMaxWidth()
                    .semantics {
                        onClick(
                            label = if (gradeSemanticsLabels != null) {
                                gradeSemanticsLabels[gradeIndex]
                            } else {
                                gradeName
                            },
                            action = null,
                        )
                    },
                enabled = if (gradeEnabledStates == null) {
                    true
                } else {
                    gradeEnabledStates[gradeIndex]
                },
                text = gradeName.uppercase(),
                bgColor = grading.getGradeColor(gradeIndex),
                fgColor = grading.getGradeTextColor(gradeIndex),
                onClick = {
                    onGradeSelected(gradeIndex)
                },
            )
        }
    }
}

@Preview
@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    fontScale = 2.0f,
)
@Composable
private fun PreviewGradeSelectionColumn7() {
    JmTheme {
        Column {
            GradeSelectionColumn(
                modifier = Modifier.padding(all = Theme.spacing.large),
                gradeModifier = Modifier.height(64.dp),
                grading = Grading.Quality7Grading,
                onGradeSelected = {},
            )
        }
    }
}
