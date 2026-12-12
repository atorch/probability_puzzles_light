package atorch.statspuzzles

import kotlin.math.pow
import kotlin.random.Random

/**
 * The pictures shown under some puzzles, redrawn as line art (see IllustrationDrawings.kt).
 *
 * The Android app shows one of 35 PNGs under 41 of its puzzles, named in R.array.images_0 and the
 * other images_* arrays, which tool/scripts/import_puzzles.py imports. Each of these replaces one
 * of them, named by [imageName]. The rest are in [LEFT_OUT]: no puzzle needs them.
 */
enum class Illustration(val imageName: String) {
    TWO_GIRLS("two_girls_small"),
    ONE_GIRL_OUT_OF_THREE("one_girl_out_of_three_small"),
    EIGHT_CHILDREN("eight_children_small"),
    ROLL_7("roll_7_small"),
    INTRANSITIVE_DICE("intransitive_dice"),
    SEVEN_LINES("seven_lines"),
    DOMINOS("dominos"),
    CIRCLE_AND_TRIANGLE("circle_and_triangle_alpha"),
    CONDITIONAL_CORRELATION("conditional_correlation"),
    VOTE_COUNTING_EASY("vote_counting_easy_small"),
    MOUSE_GRID("mouse_grid_horizontal"),
    MOUSE_GRID_WITH_TRAP("mouse_grid_horizontal_with_trap"),
    PARTICLE("particle_v2"),
    TABLE("table_small"),
    ANT_AND_SPIDER("ant_and_spider"),
    GAMBLER_BROKE("gambler_broke_11_bets_small"),
    VOTE_COUNTING("vote_counting_small");

    companion object {
        /** The illustration for the Android app's image called [imageName], if there is one. */
        fun of(imageName: String): Illustration? = entries.firstOrNull { it.imageName == imageName }

        /**
         * The Android app's other images, and why they're left out. None of them is mentioned by
         * its puzzle or hint, and none has something the puzzle needs that its text doesn't say.
         */
        val LEFT_OUT: Map<String, String> =
            mapOf(
                "two_heads_caesar" to "decoration: a photo of two coins",
                "socks" to "decoration: clip art",
                "dice_small" to "decoration: six die faces",
                "dice_two_six_small" to "decoration: clip art",
                "berries" to "decoration: clip art",
                "monty" to "decoration: clip art",
                "gay_straight" to "decoration: clip art",
                "life_expectancy_small" to "a chart that needs words on its axes",
                "backgammon_small" to "the puzzle lists every roll that captures",
                "ct_vote_table_small" to "a table that needs words and two colors",
                "random_breakpoint_small" to "restates the puzzle, with words",
                "clock_noon" to "decoration: a clock at noon",
                "birthday_alpha" to "decoration: clip art",
                "proba_join_small" to "two curves that need words to tell apart",
                "income_small" to "a chart that needs words on its axes, and gives away the slope",
                "hound" to "decoration: clip art",
                "hats" to "decoration: clip art",
                "gambling_small" to "decoration: simulated paths the puzzle doesn't mention",
            )

        /** The probability of [girls] girls out of [children], when babies are girls w.p. 0.49. */
        fun girlsProbability(girls: Int, children: Int): Double {
            var ways = 1.0
            for (i in 1..girls) ways = ways * (children - girls + i) / i
            return ways * 0.49.pow(girls) * 0.51.pow(children - girls)
        }

        /**
         * Two orders in which votes for C (true) and T (false) might be counted, with [forC]
         * votes for C and [forT] for T, as in the Android app's images. The first starts with
         * [headStart] votes for C, and the second with [tieAt] / 2 for C then as many for T, so
         * it's tied after [tieAt] votes. The rest are shuffled, with a fixed seed: the same
         * paths every time. (The test checks that C leads all the way in the first.)
         */
        fun votePaths(
            forC: Int,
            forT: Int,
            headStart: Int,
            tieAt: Int,
            seed: Int,
        ): List<List<Boolean>> {
            val random = Random(seed)
            fun shuffled(c: Int, t: Int) = (List(c) { true } + List(t) { false }).shuffled(random)
            val leading = List(headStart) { true } + shuffled(forC - headStart, forT)
            val tied = List(tieAt / 2) { true } + List(tieAt / 2) { false }
            return listOf(leading, tied + shuffled(forC - tieAt / 2, forT - tieAt / 2))
        }

        /** The net votes for C after each vote counted in [votes], starting with 0. */
        fun netVotes(votes: List<Boolean>): List<Int> =
            votes.runningFold(0) { net, forC -> if (forC) net + 1 else net - 1 }

        /** [count] simulated people's (writing, math) abilities, uniform on [0, 1]. */
        fun abilities(count: Int, seed: Int): List<Pair<Float, Float>> {
            val random = Random(seed)
            return List(count) { random.nextFloat() to random.nextFloat() }
        }
    }
}
