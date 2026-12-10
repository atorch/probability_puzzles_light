package atorch.statspuzzles

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewModelScope
import atorch.statspuzzles.light.R
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LevelsViewModel(progress: PuzzleProgress) : LightViewModel<Unit>() {
    /** The solved puzzles in each level, or null until they've been read. */
    val solved: StateFlow<Map<Level, Set<Int>>?> =
        progress.solved.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

/** The main menu: the levels, with how many puzzles in each are solved, as in the Android app. */
@InitialScreen
class LevelsScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, LevelsViewModel>(sealedActivity) {

    override val viewModelClass: Class<LevelsViewModel>
        get() = LevelsViewModel::class.java

    override fun createViewModel() = LevelsViewModel(PuzzleProgress(lightContext.dataStore))

    @Composable
    override fun Content() {
        val solved = viewModel.solved.collectAsState().value

        PuzzlesPage {
            PuzzlesTopBar(title = stringResource(R.string.app_name))
            // A level opens at its first unsolved puzzle, so the levels wait for the saved
            // progress. Reading it takes milliseconds, behind the SDK's splash screen.
            if (solved == null) return@PuzzlesPage
            PuzzlesScrollView(modifier = Modifier.weight(1f)) {
                for (level in Level.entries) {
                    val puzzleCount = stringArrayResource(level.puzzlesId).size
                    val solvedInLevel = solved[level].orEmpty().filter { it < puzzleCount }.toSet()
                    val start = PuzzleProgress.firstUnsolved(solvedInLevel, puzzleCount)
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .lightClickable {
                                    navigateTo(screenFactory = { PuzzleScreen(it, level, start) })
                                }
                                .padding(vertical = 0.75f.gridUnitsAsDp())
                    ) {
                        LightText(text = stringResource(level.nameId), variant = LightTextVariant.Copy)
                        // Like the Android app, only once a puzzle in the level is solved.
                        if (solvedInLevel.isNotEmpty()) {
                            LightText(
                                text = stringResource(R.string.solved, solvedInLevel.size, puzzleCount),
                                variant = LightTextVariant.Detail,
                                lighten = true,
                            )
                        }
                    }
                }
            }
        }
    }
}
