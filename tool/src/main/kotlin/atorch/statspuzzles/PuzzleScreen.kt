package atorch.statspuzzles

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.viewModelScope
import atorch.statspuzzles.Feedback.Congratulation
import atorch.statspuzzles.light.R
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.textentry.LightTextEditResult
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.designVerticalPxToDp
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PuzzleViewModel(private val level: Level, private val progress: PuzzleProgress) :
    LightViewModel<Unit>() {

    /**
     * The answer last submitted on a page, and what the screen says about it. [submission] counts
     * the answers submitted on any page, so the screen can tell a new one from an old one.
     */
    data class Page(val answer: String, val feedback: Feedback?, val submission: Int)

    val solved: StateFlow<Set<Int>> =
        progress.solved
            .map { it[level].orEmpty() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _pages = MutableStateFlow<Map<Int, Page>>(emptyMap())
    private var submissions = 0

    /** Each page's [Page], by puzzle index, for the pages with an answer submitted. */
    val pages: StateFlow<Map<Int, Page>> = _pages.asStateFlow()

    fun submit(index: Int, answer: String, correctAnswer: String, puzzleCount: Int) {
        val choice = Random.nextInt()
        val submission = ++submissions
        fun show(feedback: Feedback?) =
            _pages.update { it + (index to Page(answer, feedback, submission)) }
        when (AnswerChecker.check(correctAnswer, answer)) {
            AnswerChecker.Result.INVALID -> show(Feedback.Invalid)
            AnswerChecker.Result.INACCURATE -> show(Feedback.Inaccurate)
            AnswerChecker.Result.INCORRECT -> show(Feedback.Incorrect(choice))
            AnswerChecker.Result.CORRECT -> {
                show(null)
                viewModelScope.launch {
                    val before = progress.markSolved(level, index)
                    val congratulation = Feedback.congratulation(before, index, puzzleCount)
                    val page = Page(answer, Feedback.Correct(congratulation, choice), submission)
                    // Unless the player has submitted another answer since.
                    _pages.update {
                        if (it[index]?.submission == submission) it + (index to page) else it
                    }
                }
            }
        }
    }
}

/**
 * A level's puzzles, one per page, opening at [startIndex]. As in the Android app, the player
 * swipes between them, and the hint is a button at the bottom.
 */
class PuzzleScreen(
    sealedActivity: SealedLightActivity,
    private val level: Level,
    private val startIndex: Int,
) : LightScreen<Unit, PuzzleViewModel>(sealedActivity) {

    override val viewModelClass: Class<PuzzleViewModel>
        get() = PuzzleViewModel::class.java

    override fun createViewModel() = PuzzleViewModel(level, PuzzleProgress(lightContext.dataStore))

    // While the keyboard or a hint is open, the SDK takes this screen out of composition, which
    // forgets what it remembered. So the pager, and how far each page is scrolled, are kept here:
    // otherwise the player would come back to the first puzzle they opened, scrolled to the top.
    private var puzzleCount = 0
    private val pagerState = PagerState(currentPage = startIndex) { puzzleCount }
    private val scrollStates = mutableMapOf<Int, ScrollState>()

    /** The last [PuzzleViewModel.Page.submission] scrolled into view. */
    private var lastShownSubmission = 0

    @Composable
    override fun Content() {
        val puzzles = stringArrayResource(level.puzzlesId)
        val answers = stringArrayResource(level.answersId)
        val images = stringArrayResource(level.imagesId)
        val solved by viewModel.solved.collectAsState()
        val pages by viewModel.pages.collectAsState()
        puzzleCount = puzzles.size
        val scope = rememberCoroutineScope()
        val current = pagerState.currentPage

        PuzzlesPage {
            PuzzlesTopBar(
                title = stringResource(R.string.puzzle, current + 1),
                onBack = { goBack() },
                rightButton =
                    if (current in solved) {
                        LightBarButton.LightIcon(
                            icon = LightIcons.ACCEPT,
                            onClick = null,
                            contentDescription = stringResource(R.string.check_mark_description),
                        )
                    } else null,
            )
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) {
                index ->
                PuzzlePage(
                    index = index,
                    puzzle = puzzles[index],
                    correctAnswer = answers[index],
                    illustration = images.getOrNull(index)?.let(Illustration::of),
                    puzzleCount = puzzles.size,
                    isSolved = index in solved,
                    page = pages[index],
                    onNext = {
                        scope.launch { pagerState.animateScrollToPage((index + 1) % puzzles.size) }
                    },
                )
            }
            LightBottomBar(
                items =
                    listOf(
                        LightBarButton.Text(
                            text = stringResource(R.string.button_hint),
                            onClick = {
                                val index = pagerState.currentPage
                                navigateTo(screenFactory = { HintScreen(it, level, index) })
                            },
                        )
                    )
            )
        }
    }

    @Composable
    private fun PuzzlePage(
        index: Int,
        puzzle: String,
        correctAnswer: String,
        illustration: Illustration?,
        puzzleCount: Int,
        isSolved: Boolean,
        page: PuzzleViewModel.Page?,
        onNext: () -> Unit,
    ) {
        // As in the Android app, a solved puzzle shows its answer until the player submits another.
        val answer = page?.answer ?: if (isSolved) correctAnswer else ""
        val title = stringResource(R.string.puzzle, index + 1)
        val submitLabel = stringResource(R.string.button_submit_answer).uppercase()

        val scrollState = scrollStates.getOrPut(index) { ScrollState(initial = 0) }
        // What the screen says about an answer is at the bottom, which on a long puzzle is off
        // screen: so scroll down to it, once, when it's new.
        LaunchedEffect(page) {
            if (page?.feedback != null && page.submission > lastShownSubmission) {
                lastShownSubmission = page.submission
                withFrameNanos {} // until the feedback is laid out, and counts in maxValue
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }

        PuzzlesScrollView(modifier = Modifier.fillMaxSize(), scrollState = scrollState) {
            // Every level but the intro has a description, shown above its first puzzle.
            if (index == 0 && level != Level.INTRO) {
                LightText(
                    text = stringArrayResource(R.array.levelDescriptions)[level.number],
                    variant = LightTextVariant.Detail,
                    lighten = true,
                    modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
                )
            }
            LightText(text = puzzle, variant = LightTextVariant.Paragraph)
            illustration?.let {
                PuzzleIllustration(
                    it,
                    modifier = Modifier.padding(top = 1f.gridUnitsAsDp(), end = 1f.gridUnitsAsDp()),
                )
            }
            AnswerField(
                answer = answer,
                prompt = stringResource(R.string.user_answer_hint),
                onClick = {
                    editText(
                        title = title,
                        text = answer,
                        singleLine = true,
                        autoCapitalize = false,
                        submitLabel = submitLabel,
                    ) { result ->
                        if (result is LightTextEditResult.Submitted) {
                            viewModel.submit(index, result.text.trim(), correctAnswer, puzzleCount)
                        }
                    }
                },
                modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
            )
            AnswerExpression.evaluate(answer)?.let { value ->
                LightText(
                    text = stringResource(R.string.approximate_result, Feedback.approximately(value)),
                    variant = LightTextVariant.Detail,
                    lighten = true,
                    modifier = Modifier.padding(top = 0.5f.gridUnitsAsDp()),
                )
            }
            page?.feedback?.let { FeedbackText(it, onNext) }
            LightText(
                text = stringResource(R.string.swipe_hint),
                variant = LightTextVariant.Detail,
                lighten = true,
                modifier = Modifier.padding(top = 1.5f.gridUnitsAsDp()),
            )
        }
    }

    @Composable
    private fun FeedbackText(feedback: Feedback, onNext: () -> Unit) {
        val message =
            when (feedback) {
                Feedback.Invalid -> stringResource(R.string.trouble_parsing_answer)
                Feedback.Inaccurate -> stringResource(R.string.accuracy)
                is Feedback.Incorrect ->
                    Feedback.pick(
                        stringArrayResource(R.array.toasts_for_incorrect_answers),
                        feedback.choice,
                    )
                is Feedback.Correct ->
                    when (feedback.congratulation) {
                        Congratulation.ANY ->
                            Feedback.pick(stringArrayResource(R.array.congratulations), feedback.choice)
                        Congratulation.FIRST_IN_LEVEL -> stringResource(level.firstCongratulationId)
                        Congratulation.LEVEL_DONE ->
                            stringResource(
                                if (level == Level.INTRO) R.string.solved_all_intro
                                else R.string.solved_all_puzzles
                            )
                    }
            }
        LightText(
            text = message,
            variant = LightTextVariant.Paragraph,
            modifier = Modifier.padding(top = 1f.gridUnitsAsDp()),
        )
        // The Android app's dialog offers the next puzzle, except once the level is done.
        if (feedback is Feedback.Correct && feedback.congratulation != Congratulation.LEVEL_DONE) {
            LightText(
                text = stringResource(R.string.next_puzzle_button),
                variant = LightTextVariant.Copy,
                underline = true,
                modifier =
                    Modifier.lightClickable(onClick = onNext).padding(vertical = 0.75f.gridUnitsAsDp()),
            )
        }
    }
}

/**
 * The player's answer, underlined, which opens the keyboard when tapped. It looks like the SDK's
 * LightTextField, but without its label, which isn't part of what can be tapped. Instead, until
 * there's an answer, it shows [prompt], "Answer here", as the Android app's answer field does.
 * And a long answer wraps rather than being cut off, so the player can see all of it.
 */
@Composable
private fun AnswerField(
    answer: String,
    prompt: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().lightClickable(role = Role.Button, onClick = onClick)
    ) {
        LightText(text = answer.ifBlank { prompt }, variant = LightTextVariant.Copy)
        Spacer(modifier = Modifier.height(0.5f.gridUnitsAsDp()))
        Spacer(
            modifier =
                Modifier.fillMaxWidth(0.8f)
                    .height(3f.designVerticalPxToDp())
                    .background(LightThemeTokens.colors.content)
        )
    }
}
