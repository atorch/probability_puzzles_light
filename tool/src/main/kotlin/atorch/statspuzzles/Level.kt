package atorch.statspuzzles

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import atorch.statspuzzles.light.R

/**
 * The four sets of puzzles, in the order the main menu lists them. Their text is in
 * res/values/puzzles.xml, which tool/scripts/import_puzzles.py imports from the Android app.
 *
 * [number] is the level's number in the Android app: -1 for the intro, then 0 to 2. Progress is
 * saved under it (see [PuzzleProgress]), and it indexes R.array.levelDescriptions.
 *
 * [imagesId] names the image the Android app shows under each puzzle, if any (see [Illustration]).
 * It can have fewer items than there are puzzles: the rest have none.
 */
enum class Level(
    val number: Int,
    @StringRes val nameId: Int,
    @ArrayRes val puzzlesId: Int,
    @ArrayRes val hintsId: Int,
    @ArrayRes val answersId: Int,
    @ArrayRes val imagesId: Int,
    @StringRes val firstCongratulationId: Int,
) {
    INTRO(
        -1,
        R.string.button_intro,
        R.array.puzzles_intro,
        R.array.hints_intro,
        R.array.answers_intro,
        R.array.images_intro,
        R.string.congratulations_first_intro,
    ),
    EASY_PEASY(
        0,
        R.string.button_level_0,
        R.array.puzzles_0,
        R.array.hints_0,
        R.array.answers_0,
        R.array.images_0,
        R.string.congratulations_first_0,
    ),
    GETTING_SERIOUS(
        1,
        R.string.button_level_1,
        R.array.puzzles_1,
        R.array.hints_1,
        R.array.answers_1,
        R.array.images_1,
        R.string.congratulations_first_1,
    ),
    OUTRAGEOUS(
        2,
        R.string.button_level_2,
        R.array.puzzles_2,
        R.array.hints_2,
        R.array.answers_2,
        R.array.images_2,
        R.string.congratulations_first_2,
    );

    companion object {
        fun ofNumber(number: Int): Level? = entries.firstOrNull { it.number == number }
    }
}
