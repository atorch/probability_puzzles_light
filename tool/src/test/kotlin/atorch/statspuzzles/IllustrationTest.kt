package atorch.statspuzzles

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sign
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Checks what the illustrations show, where it's computed rather than drawn by hand. */
class IllustrationTest {

    @Test
    fun `the bar charts are the binomial distribution`() {
        for (children in listOf(2, 3, 8)) {
            val total = (0..children).sumOf { Illustration.girlsProbability(it, children) }
            assertEquals(1.0, total, 1e-12, "$children children")
        }
        assertEquals(0.49 * 0.49, Illustration.girlsProbability(2, 2), 1e-12)
        assertEquals(3 * 0.51 * 0.51 * 0.49, Illustration.girlsProbability(1, 3), 1e-12)
        assertEquals(Math.pow(0.51, 8.0), Illustration.girlsProbability(0, 8), 1e-12)
    }

    @Test
    fun `in the example vote counts, C leads all the way in one, and the other is tied`() {
        fun check(forC: Int, forT: Int, headStart: Int, tieAt: Int, seed: Int) {
            val (leading, tied) = Illustration.votePaths(forC, forT, headStart, tieAt, seed)
            for (votes in listOf(leading, tied)) {
                assertEquals(forC, votes.count { it }, "votes for C")
                assertEquals(forT, votes.count { !it }, "votes for T")
            }
            val leadingNet = Illustration.netVotes(leading)
            assertEquals(0, leadingNet.first())
            assertTrue(leadingNet.drop(1).all { it > 0 }, "C doesn't always lead: $leadingNet")
            // The circle is where the second is first tied.
            val tiedNet = Illustration.netVotes(tied)
            assertEquals(tieAt, tiedNet.drop(1).indexOf(0) + 1, "First tie isn't at $tieAt")
        }
        with(VotePaths) {
            check(7, 3, EASY_HEAD_START, EASY_TIE_AT, EASY_SEED)
            check(70, 30, HEAD_START, TIE_AT, SEED)
        }
    }

    @Test
    fun `the dice beat each other as often as the puzzle says`() {
        /** In how many of the 9 pairs of faces [die]'s is higher than [other]'s. */
        fun wins(die: List<Int>, other: List<Int>) = die.sumOf { face -> other.count { face > it } }
        val (red, green, blue) = INTRANSITIVE_DICE
        assertEquals(5, wins(red, green))
        assertEquals(5, wins(green, blue))
        // The puzzle's answer, 4/9.
        assertEquals(4, wins(red, blue))
    }

    @Test
    fun `the simulated abilities are in the unit square, and about half go to college`() {
        val abilities = Illustration.abilities(count = 1500, seed = 2026)
        assertTrue(abilities.all { (w, m) -> w in 0f..1f && m in 0f..1f })
        val college = abilities.count { (w, m) -> w + m > 1 }
        assertTrue(college in 650..850, "$college of 1500 go to college")
    }

    @Test
    fun `no two of the seven lines are parallel, and no three meet`() {
        // In the illustration's proportions, 1.2 wide by 1 high.
        fun point(fraction: Offset) = Point(fraction.x * 1.2, fraction.y.toDouble())
        val lines = SEVEN_LINES.map { (a, b) -> point(a) to point(b) }
        assertEquals(7, lines.size)
        for (i in lines.indices) for (j in i + 1 until lines.size) {
            val (p, q) = lines[i]
            val (r, s) = lines[j]
            val cross = (q - p) cross (s - r)
            assertTrue(abs(cross) > 0.05, "Lines $i and $j are nearly parallel")
            val meet = p + (q - p) * (((r - p) cross (s - r)) / cross)
            for (k in lines.indices - setOf(i, j)) {
                val (u, v) = lines[k]
                val distance = abs((v - u) cross (meet - u)) / (v - u).length
                assertTrue(distance > 0.05, "Line $k nearly passes where $i and $j meet")
            }
        }
    }

    @Test
    fun `the triangle in the circle clearly doesn't contain the center`() {
        val corners =
            TRIANGLE_CORNERS.map { Point(cos(Math.toRadians(it)), sin(Math.toRadians(it))) }
        val center = Point(0.0, 0.0)
        // For each side, how far the center is from it, on the same side as the third corner.
        val distances =
            corners.indices.map { i ->
                val (a, b, c) = List(3) { corners[(i + it) % 3] }
                val side = b - a
                (side cross (center - a)) / side.length * sign(side cross (c - a))
            }
        // On a 1080-pixel-wide screen the radius is about 240 pixels, and the cross is 20 wide.
        assertTrue(distances.min() < -0.1, "The center is too close to the triangle: $distances")
    }

    private data class Point(val x: Double, val y: Double) {
        operator fun plus(other: Point) = Point(x + other.x, y + other.y)

        operator fun minus(other: Point) = Point(x - other.x, y - other.y)

        operator fun times(factor: Double) = Point(x * factor, y * factor)

        infix fun cross(other: Point) = x * other.y - y * other.x

        val length: Double
            get() = hypot(x, y)
    }
}
