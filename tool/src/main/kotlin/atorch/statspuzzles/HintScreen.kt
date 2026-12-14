package atorch.statspuzzles

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import atorch.statspuzzles.light.R
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant

/** A puzzle's hint, which the Android app shows in a dialog. Back returns to the puzzle. */
class HintScreen(
    sealedActivity: SealedLightActivity,
    private val level: Level,
    private val index: Int,
) : SimpleLightScreen<Unit>(sealedActivity) {

    @Composable
    override fun Content() {
        PuzzlesPage {
            PuzzlesTopBar(title = stringResource(R.string.puzzle, index + 1), onBack = { goBack() })
            PuzzlesScrollView(modifier = Modifier.weight(1f)) {
                LightText(
                    text = stringArrayResource(level.hintsId)[index],
                    variant = LightTextVariant.Paragraph,
                )
            }
        }
    }
}
