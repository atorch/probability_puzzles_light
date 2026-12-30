package atorch.statspuzzles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import atorch.statspuzzles.light.R
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.designVerticalPxToDp
import com.thelightphone.sdk.ui.designVerticalPxToSp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin

/**
 * [illustration], drawn in the theme's colors: white on black, or black on white. Like LightOS's
 * icons it's one color, with the theme's secondary color for what's in the background.
 */
@Composable
fun PuzzleIllustration(illustration: Illustration, modifier: Modifier = Modifier) {
    val colors = LightThemeTokens.colors
    val typography = LightThemeTokens.typography
    val density = LocalDensity.current
    @Composable fun px(designPx: Float) = with(density) { designPx.designVerticalPxToDp().toPx() }

    @Composable
    fun TextStyle.scaled() =
        copy(
            fontSize = fontSize.value.designVerticalPxToSp(),
            lineHeight = lineHeight.value.designVerticalPxToSp(),
        )
    val ink =
        Ink(
            content = colors.content,
            faint = colors.contentSecondary,
            background = colors.background,
            line = px(2f),
            thick = px(3.5f),
            thin = px(1f),
            measurer = rememberTextMeasurer(),
            labelStyle = typography.detail.scaled(),
            tickStyle = typography.superfine.scaled(),
            wordDirection = LocalLayoutDirection.current,
        )
    val words =
        Words(
            numberOfGirls = stringResource(R.string.illustration_number_of_girls),
            red = stringResource(R.string.illustration_red),
            green = stringResource(R.string.illustration_green),
            blue = stringResource(R.string.illustration_blue),
            host = stringResource(R.string.illustration_host),
            you = stringResource(R.string.illustration_you),
            // As a string, so that it's the digit the puzzle uses, even in Arabic.
            voter3 = stringResource(R.string.illustration_voter, "3"),
            voter4 = stringResource(R.string.illustration_voter, "4"),
            writingAbility = stringResource(R.string.illustration_writing_ability),
            mathAbility = stringResource(R.string.illustration_math_ability),
        )
    val (widthFraction, aspectRatio) = layout(illustration)
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(
            modifier =
                Modifier.fillMaxWidth(widthFraction)
                    .aspectRatio(aspectRatio)
                    .describedBy(description(illustration, words))
        ) {
            when (illustration) {
                Illustration.TWO_GIRLS -> girls(ink, words, children = 2, top = 0.55f)
                Illustration.ONE_GIRL_OUT_OF_THREE -> girls(ink, words, children = 3, top = 0.4f)
                Illustration.EIGHT_CHILDREN -> girls(ink, words, children = 8, top = 0.3f)
                Illustration.ROLL_7 -> roll7(ink)
                Illustration.INTRANSITIVE_DICE -> intransitiveDice(ink, words)
                Illustration.BACKGAMMON -> backgammon(ink)
                Illustration.VOTE_TABLE -> voteTable(ink, words)
                Illustration.SEVEN_LINES -> sevenLines(ink)
                Illustration.DOMINOS -> dominos(ink)
                Illustration.CIRCLE_AND_TRIANGLE -> circleAndTriangle(ink)
                Illustration.CONDITIONAL_CORRELATION -> conditionalCorrelation(ink, words)
                Illustration.VOTE_COUNTING_EASY -> voteCounting(ink, forC = 7, forT = 3)
                Illustration.MOUSE_GRID -> mouseGrid(ink, trap = false)
                Illustration.MOUSE_GRID_WITH_TRAP -> mouseGrid(ink, trap = true)
                Illustration.PARTICLE -> particle(ink)
                Illustration.TABLE -> table(ink, words)
                Illustration.ANT_AND_SPIDER -> antAndSpider(ink)
                Illustration.GAMBLER_BROKE -> gamblerBroke(ink)
                Illustration.VOTE_COUNTING -> voteCounting(ink, forC = 70, forT = 30)
            }
        }
    }
}

/**
 * What a screen reader says for [illustration], if it shows something that the puzzle needs and
 * its text doesn't say. That's only the numbers on the dice.
 */
private fun description(illustration: Illustration, words: Words): String? =
    if (illustration != Illustration.INTRANSITIVE_DICE) null
    else {
        INTRANSITIVE_DICE.zip(words.dice).joinToString("; ") { (faces, color) ->
            "$color: ${faces.joinToString()}"
        }
    }

private fun Modifier.describedBy(description: String?) =
    if (description == null) this else semantics { contentDescription = description }

/** How much of the width [illustration] takes, and its width / height. */
private fun layout(illustration: Illustration): Pair<Float, Float> =
    when (illustration) {
        Illustration.TWO_GIRLS,
        Illustration.ONE_GIRL_OUT_OF_THREE -> 0.75f to 1.5f
        Illustration.EIGHT_CHILDREN -> 1f to 2f
        Illustration.ROLL_7 -> 0.7f to 1.1f
        Illustration.INTRANSITIVE_DICE -> 1f to 2.6f
        Illustration.BACKGAMMON -> 1f to 1.9f
        Illustration.VOTE_TABLE -> 0.9f to 1.25f
        Illustration.SEVEN_LINES -> 0.85f to 1.2f
        Illustration.DOMINOS -> 1f to 4.6f
        Illustration.CIRCLE_AND_TRIANGLE -> 0.55f to 1f
        Illustration.CONDITIONAL_CORRELATION -> 0.85f to 1.05f
        Illustration.MOUSE_GRID,
        Illustration.MOUSE_GRID_WITH_TRAP -> 1f to 9f / 5.2f
        Illustration.PARTICLE -> 0.65f to 1f
        Illustration.TABLE -> 0.85f to 1.05f
        Illustration.ANT_AND_SPIDER -> 0.8f to 1.25f
        Illustration.GAMBLER_BROKE,
        Illustration.VOTE_COUNTING_EASY,
        Illustration.VOTE_COUNTING -> 1f to 1.45f
    }

/** The illustrations' words, in the player's language. */
private class Words(
    val numberOfGirls: String,
    val red: String,
    val green: String,
    val blue: String,
    val host: String,
    val you: String,
    val voter3: String,
    val voter4: String,
    val writingAbility: String,
    val mathAbility: String,
) {
    /** What the puzzle calls each of [INTRANSITIVE_DICE]. */
    val dice = listOf(red, green, blue)
}

/** Colors, line widths and text, scaled to the screen like the SDK's own. */
private class Ink(
    val content: Color,
    val faint: Color,
    val background: Color,
    val line: Float,
    val thick: Float,
    val thin: Float,
    private val measurer: TextMeasurer,
    private val labelStyle: TextStyle,
    private val tickStyle: TextStyle,
    private val wordDirection: LayoutDirection,
) {
    /**
     * Numbers are laid out left to right even in Arabic, which writes them that way: otherwise
     * "-1" would come out as "1-". Text with letters is laid out in the player's direction, so
     * that in Arabic the 3 in "voter 3" comes after the word, on its left.
     */
    fun measure(text: String, small: Boolean = false): TextLayoutResult =
        measurer.measure(
            text = text,
            style = if (small) tickStyle else labelStyle,
            layoutDirection =
                if (text.any { it.isLetter() }) wordDirection else LayoutDirection.Ltr,
        )

    /** The height of a line of tick labels, and the gap between them and what they label. */
    val tickHeight: Float by lazy { measure("0", small = true).size.height.toFloat() }
    val gap: Float
        get() = tickHeight * 0.4f

    val labelHeight: Float by lazy { measure("A").size.height.toFloat() }

    fun width(text: String, small: Boolean = false): Float =
        measure(text, small).size.width.toFloat()
}

/**
 * Draws [text] so that the point ([alignX], [alignY]) of it, from 0 to 1 starting at its top
 * left, is at [anchor]. [small] is for numbers on axes.
 */
private fun DrawScope.text(
    ink: Ink,
    text: String,
    anchor: Offset,
    alignX: Float = 0.5f,
    alignY: Float = 0.5f,
    small: Boolean = false,
) {
    val layout = ink.measure(text, small)
    drawText(
        layout,
        color = ink.content,
        topLeft =
            Offset(anchor.x - layout.size.width * alignX, anchor.y - layout.size.height * alignY),
    )
}

private fun DrawScope.line(
    from: Offset,
    to: Offset,
    width: Float,
    color: Color,
    dashed: Boolean = false,
) =
    drawLine(
        color = color,
        start = from,
        end = to,
        strokeWidth = width,
        cap = if (dashed) StrokeCap.Butt else StrokeCap.Round,
        pathEffect =
            if (dashed) PathEffect.dashPathEffect(floatArrayOf(width * 4, width * 3)) else null,
    )

private fun DrawScope.polyline(points: List<Offset>, width: Float, color: Color) {
    val path = Path()
    path.moveTo(points[0].x, points[0].y)
    for (point in points.drop(1)) path.lineTo(point.x, point.y)
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.ring(center: Offset, radius: Float, width: Float, color: Color) =
    drawCircle(color, radius, center, style = Stroke(width))

/** Two strokes meeting at [tip], pointing along [direction]. */
private fun DrawScope.arrowHead(tip: Offset, direction: Offset, length: Float, ink: Ink) {
    val angle = atan2(direction.y, direction.x)
    for (side in listOf(-1, 1)) {
        val barb = angle + PI.toFloat() + side * 0.45f
        line(tip, tip + Offset(cos(barb), sin(barb)) * length, ink.line, ink.content)
    }
}

private fun DrawScope.arrow(from: Offset, to: Offset, ink: Ink) {
    line(from, to, ink.line, ink.content)
    arrowHead(to, to - from, ink.line * 6, ink)
}

/** A curved arrow from [from] to [to], bending toward [control]. */
private fun DrawScope.curvedArrow(from: Offset, control: Offset, to: Offset, ink: Ink) {
    val path = Path()
    path.moveTo(from.x, from.y)
    path.quadraticTo(control.x, control.y, to.x, to.y)
    drawPath(path, ink.content, style = Stroke(ink.line, cap = StrokeCap.Round))
    arrowHead(to, to - control, ink.line * 5, ink)
}

/** A point on the circle around [center] with [radius], at [degrees] counterclockwise from 3. */
private fun onCircle(center: Offset, radius: Float, degrees: Double): Offset {
    val radians = degrees * PI / 180
    return center + Offset(cos(radians).toFloat(), -sin(radians).toFloat()) * radius
}

/** Maps x, and y going up unlike the canvas's, onto [area]. */
private class Plot(
    val area: Rect,
    val xMin: Float,
    val xMax: Float,
    val yMin: Float,
    val yMax: Float,
) {
    fun x(value: Number) = area.left + (value.toFloat() - xMin) / (xMax - xMin) * area.width

    fun y(value: Number) = area.bottom - (value.toFloat() - yMin) / (yMax - yMin) * area.height

    fun at(xValue: Number, yValue: Number) = Offset(x(xValue), y(yValue))
}

/**
 * A chart's area, leaving room for [yLabels] on the left, a row of tick labels below, and a
 * title below that if [title].
 */
private fun DrawScope.chartArea(ink: Ink, yLabels: List<String>, title: Boolean = false): Rect {
    val left = yLabels.maxOf { ink.width(it, small = true) } + ink.gap * 1.5f
    var bottom = size.height - ink.tickHeight - ink.gap
    if (title) bottom -= ink.labelHeight + ink.gap
    return Rect(left, ink.tickHeight / 2, size.width - ink.thick * 2, bottom)
}

/** A square area as big as fits in [area], at its bottom left. */
private fun square(area: Rect): Rect {
    val side = minOf(area.width, area.height)
    return Rect(area.left, area.bottom - side, area.left + side, area.bottom)
}

/** Tick labels under [plot]'s area, at [xTicks], and to its left, at [yTicks]. */
private fun DrawScope.ticks(ink: Ink, plot: Plot, xTicks: List<Number>, yTicks: List<Number>) {
    for (x in xTicks) {
        val anchor = Offset(plot.x(x), plot.area.bottom + ink.gap)
        text(ink, x.label(), anchor, alignY = 0f, small = true)
    }
    for (y in yTicks) {
        text(ink, y.label(), Offset(plot.area.left - ink.gap, plot.y(y)), alignX = 1f, small = true)
    }
}

/** Axes on the left and bottom of [plot]'s area, with tick labels. */
private fun DrawScope.axes(ink: Ink, plot: Plot, xTicks: List<Number>, yTicks: List<Number>) {
    line(plot.area.bottomLeft, plot.area.topLeft, ink.thin, ink.faint)
    line(plot.area.bottomLeft, plot.area.bottomRight, ink.thin, ink.faint)
    ticks(ink, plot, xTicks, yTicks)
}

/** Whole numbers as they are, and others with one decimal, in the digits the puzzles use. */
private fun Number.label() =
    if (this is Float || this is Double) String.format(Locale.ROOT, "%.1f", toDouble())
    else toString()

/** The probability of each number of girls out of [children], as a bar chart up to [top]. */
private fun DrawScope.girls(ink: Ink, words: Words, children: Int, top: Float) {
    val step = if (top > 0.45f) 0.2f else 0.1f
    val yTicks = (0..(top / step + 0.01f).toInt()).map { it * step }
    val area = chartArea(ink, yTicks.map { it.label() }, title = true)
    val plot = Plot(area, -0.6f, children + 0.6f, 0f, top)
    axes(ink, plot, xTicks = (0..children).toList(), yTicks = yTicks)
    val halfWidth = (plot.x(1) - plot.x(0)) * if (children > 3) 0.3f else 0.22f
    for (girls in 0..children) {
        val top = plot.y(Illustration.girlsProbability(girls, children))
        val bar = Rect(plot.x(girls) - halfWidth, top, plot.x(girls) + halfWidth, plot.y(0))
        // The outline goes inside the bar, so that the bar is as high as its probability. One
        // that's too short to have an inside, like 0 girls out of 8, is filled.
        if (bar.height > ink.line * 2) {
            val outline = bar.deflate(ink.line / 2)
            drawRect(ink.content, outline.topLeft, outline.size, style = Stroke(ink.line))
        } else {
            drawRect(ink.content, bar.topLeft, bar.size)
        }
    }
    text(ink, words.numberOfGirls, Offset(area.center.x, size.height), alignY = 1f)
}

/** The 36 rolls of two dice: the closer their sum is to 7, the brighter the dot. */
private fun DrawScope.roll7(ink: Ink) {
    val plot = Plot(square(chartArea(ink, listOf("6"))), 0.4f, 6.6f, 0.4f, 6.6f)
    ticks(ink, plot, xTicks = (1..6).toList(), yTicks = (1..6).toList())
    val radius = (plot.x(1) - plot.x(0)) * 0.3f
    for (first in 1..6) {
        for (second in 1..6) {
            val alpha = 1f - abs(first + second - 7) * 0.17f
            drawCircle(ink.content.copy(alpha = alpha), radius, plot.at(first, second))
        }
    }
}

/**
 * The numbers on the front, top and right faces of the red, green and blue dice. The faces that
 * are hidden are the same.
 */
internal val INTRANSITIVE_DICE = listOf(listOf(9, 2, 4), listOf(8, 1, 6), listOf(7, 3, 5))

/**
 * Three dice, seen from above and to the right, with the numbers on their faces. The Android
 * app's are red, green and blue, and the puzzle calls them that, so those words are under them.
 */
private fun DrawScope.intransitiveDice(ink: Ink, words: Words) {
    val slot = size.width / 3
    val side = minOf(slot * 0.6f, (size.height - ink.labelHeight * 1.3f - ink.line * 2) / 1.32f)
    val depth = side * 0.32f
    val back = Offset(depth, -depth)
    INTRANSITIVE_DICE.zip(words.dice).forEachIndexed { index, (faces, color) ->
        val (front, top, right) = faces
        val left = slot * index + (slot - side - depth) / 2
        val face = Rect(left, depth + ink.line, left + side, depth + ink.line + side)
        polyline(
            listOf(
                face.bottomLeft,
                face.topLeft,
                face.topLeft + back,
                face.topRight + back,
                face.bottomRight + back,
                face.bottomRight,
                face.bottomLeft,
            ),
            ink.line,
            ink.content,
        )
        polyline(listOf(face.topLeft, face.topRight, face.bottomRight), ink.line, ink.content)
        line(face.topRight, face.topRight + back, ink.line, ink.content)
        text(ink, "$front", face.center)
        text(ink, "$top", Offset(face.center.x + depth / 2, face.top - depth / 2), small = true)
        text(ink, "$right", Offset(face.right + depth / 2, face.center.y - depth / 2), small = true)
        text(ink, color, Offset(face.center.x + depth / 2, size.height), alignY = 1f)
    }
}

/**
 * Seen from the side, as in the Android app: black's two pieces at 0, white's piece six steps
 * ahead, and two of the moves that capture it, a 6, or a 4 then a 2.
 */
private fun DrawScope.backgammon(ink: Ink) {
    val step = size.width / 7.4f
    fun x(point: Int) = step * (point + 0.7f)
    val ground = size.height - ink.tickHeight - ink.gap - ink.thick / 2
    line(Offset(0f, ground), Offset(size.width, ground), ink.thick, ink.content)
    for (point in 0..6) {
        val anchor = Offset(x(point), ground + ink.thick / 2 + ink.gap)
        text(ink, "$point", anchor, alignY = 0f, small = true)
    }
    // Whichever color is the theme's is filled with it: in the dark theme, white's piece.
    val whiteIsFilled = ink.content.luminance() > ink.background.luminance()
    val piece = Size(step * 0.8f, step * 0.42f)
    fun piece(point: Int, level: Int, filled: Boolean): Rect {
        val bottom = ground - ink.thick / 2 - ink.line - level * (piece.height + ink.line * 2)
        val outline = Rect(Offset(x(point) - piece.width / 2, bottom - piece.height), piece)
        val corner = CornerRadius(piece.height * 0.2f)
        if (filled) {
            drawRoundRect(ink.content, outline.topLeft, outline.size, corner)
        } else {
            val inside = outline.deflate(ink.line / 2)
            val stroke = Stroke(ink.line)
            drawRoundRect(ink.content, inside.topLeft, inside.size, corner, style = stroke)
        }
        return outline
    }
    val black = (0..1).map { piece(point = 0, level = it, filled = !whiteIsFilled) }
    val white = piece(point = 6, level = 0, filled = whiteIsFilled)
    val start = black.last().topCenter - Offset(0f, ink.line * 2)
    val target = white.topCenter - Offset(0f, ink.line * 2)
    val four = Offset(x(4), ground - ink.thick)
    /** A control point for an arc from [from] to [to] whose highest point is at [top]. */
    fun arc(from: Offset, to: Offset, top: Float) =
        Offset((from.x + to.x) / 2, 2 * top - (from.y + to.y) / 2)
    curvedArrow(start, arc(start, target, top = ink.line * 3), target, ink)
    curvedArrow(start, arc(start, four, top = start.y * 0.55f), four, ink)
    val fourThenTwo = four + Offset(ink.line * 3, 0f)
    curvedArrow(fourThenTwo, arc(fourThenTwo, target, top = target.y - step * 0.6f), target, ink)
}

/**
 * The 2-by-2 table of voters 3 and 4's votes that the hint asks the player to fill out, with
 * the one probability the puzzle gives, and C's row and column, which each add up to 0.6.
 */
private fun DrawScope.voteTable(ink: Ink, words: Words) {
    val gap = ink.gap * 2
    val left = ink.labelHeight + gap + maxOf(ink.width("T"), ink.width("C")) + gap
    val right = size.width - gap - ink.width("0.6")
    val top = ink.labelHeight + gap
    val bottom = size.height - (ink.labelHeight + gap) * 2
    val cell = Size((right - left - gap) / 2, (bottom - top - gap) / 2)
    val cells = Rect(left, top + gap / 2, left + cell.width * 2, top + gap / 2 + cell.height * 2)
    fun cell(row: Int, column: Int) =
        Rect(Offset(cells.left + column * cell.width, cells.top + row * cell.height), cell)
    for (i in 0..2) {
        val x = cells.left + i * cell.width
        val y = cells.top + i * cell.height
        line(Offset(x, cells.top), Offset(x, cells.bottom), ink.thin, ink.faint)
        line(Offset(cells.left, y), Offset(cells.right, y), ink.thin, ink.faint)
    }
    // As in the Android app, T's row and column come first, then C's.
    val votes = listOf("T", "C")
    for ((index, vote) in votes.withIndex()) {
        text(ink, vote, Offset(cells.left - gap, cell(index, 0).center.y), alignX = 1f)
        text(ink, vote, Offset(cell(0, index).center.x, cells.bottom + gap / 2), alignY = 0f)
    }
    for (row in 0..1) for (column in 0..1) {
        text(ink, if (row == 1 && column == 1) "0.6*2/3" else "?", cell(row, column).center)
    }
    val voter3 = Offset(ink.labelHeight / 2, cells.center.y)
    rotate(-90f, pivot = voter3) { text(ink, words.voter3, voter3) }
    text(ink, words.voter4, Offset(cells.center.x, size.height), alignY = 1f)
    // C's row, solid, and its column, dashed. Each is inset where they'd overlap.
    val inset = ink.thick * 2
    val row = Rect(cells.left, cell(1, 0).top + inset, cells.right, cells.bottom - inset)
    drawRect(ink.content, row.topLeft, row.size, style = Stroke(ink.thick))
    text(ink, "0.6", Offset(row.right + gap, row.center.y), alignX = 0f)
    val column = Rect(cell(0, 1).left + inset, cells.top, cells.right - inset, cells.bottom)
    val dashes = PathEffect.dashPathEffect(floatArrayOf(ink.thick * 3, ink.thick * 2))
    drawRect(
        ink.content,
        column.topLeft,
        column.size,
        style = Stroke(ink.thick, pathEffect = dashes),
    )
    text(ink, "0.6", Offset(column.center.x, column.top - gap / 2), alignY = 1f)
}

/**
 * Seven lines: none parallel, and no three through one point. Each runs between two points on
 * the edges, given as fractions of the width and height.
 */
internal val SEVEN_LINES =
    listOf(
        Offset(0.48f, 0f) to Offset(0.43f, 1f),
        Offset(0.63f, 0f) to Offset(0.78f, 1f),
        Offset(1f, 0.01f) to Offset(0.63f, 1f),
        Offset(0.09f, 1f) to Offset(0.77f, 0f),
        Offset(1f, 0.42f) to Offset(0f, 0.01f),
        Offset(0.15f, 0f) to Offset(1f, 0.8f),
        Offset(0f, 0.94f) to Offset(1f, 0.16f),
    )

private fun DrawScope.sevenLines(ink: Ink) {
    val scale = Size(size.width, size.height)
    clipRect {
        for ((from, to) in SEVEN_LINES) {
            line(
                Offset(from.x * scale.width, from.y * scale.height),
                Offset(to.x * scale.width, to.y * scale.height),
                ink.line,
                ink.content,
            )
        }
    }
}

/** A 2-by-10 board tiled with dominoes, as in the Android app. */
private fun DrawScope.dominos(ink: Ink) {
    val cell = minOf((size.width - ink.thick) / 10, (size.height - ink.thick) / 2)
    val origin = Offset((size.width - cell * 10) / 2, (size.height - cell * 2) / 2)
    drawRect(ink.content, origin, Size(cell * 10, cell * 2), style = Stroke(ink.thick))
    val inset = cell * 0.14f
    fun domino(column: Int, row: Int, width: Int, height: Int) =
        drawRoundRect(
            ink.content,
            origin + Offset(cell * column + inset, cell * row + inset),
            Size(cell * width - inset * 2, cell * height - inset * 2),
            CornerRadius(inset),
            style = Stroke(ink.line),
        )
    // From left to right, each domino is upright, or a pair lying on top of each other.
    var column = 0
    for (upright in listOf(true, true, false, true, false, true, true, true)) {
        if (upright) {
            domino(column, row = 0, width = 1, height = 2)
            column += 1
        } else {
            for (row in 0..1) domino(column, row, width = 2, height = 1)
            column += 2
        }
    }
}

/**
 * The corners of the triangle in the circle, in degrees counterclockwise from 3 o'clock. The test
 * checks that the center is outside it, by more than the cross that marks the center.
 */
internal val TRIANGLE_CORNERS = listOf(100.0, 215.0, 262.0)

/** A triangle from three points on a circle, which doesn't contain its center. */
private fun DrawScope.circleAndTriangle(ink: Ink) {
    val radius = size.minDimension / 2 - ink.line
    ring(center, radius, ink.line, ink.content)
    val corners = TRIANGLE_CORNERS.map { onCircle(center, radius, it) }
    polyline(corners + corners.first(), ink.line, ink.content)
    val arm = ink.line * 4
    line(center - Offset(arm, 0f), center + Offset(arm, 0f), ink.line, ink.content)
    line(center - Offset(0f, arm), center + Offset(0f, arm), ink.line, ink.content)
}

/** Simulated people's writing and math abilities: the ones who go to college are brighter. */
private fun DrawScope.conditionalCorrelation(ink: Ink, words: Words) {
    val ticks = listOf(0f, 0.5f, 1f)
    val area = chartArea(ink, ticks.map { it.label() }, title = true)
    // Leaving room on the left for the vertical axis's title, which reads upward.
    val plot =
        Plot(square(area.copy(left = area.left + ink.labelHeight + ink.gap)), 0f, 1f, 0f, 1f)
    axes(ink, plot, ticks, ticks)
    val radius = ink.thin * 1.5f
    val others = ink.faint.copy(alpha = 0.45f)
    for ((writing, math) in ABILITIES) {
        drawCircle(if (writing + math > 1) ink.content else others, radius, plot.at(writing, math))
    }
    text(ink, words.writingAbility, Offset(plot.area.center.x, size.height), alignY = 1f)
    val mathTitle = Offset(ink.labelHeight / 2, plot.area.center.y)
    rotate(-90f, pivot = mathTitle) { text(ink, words.mathAbility, mathTitle) }
}

private val ABILITIES = Illustration.abilities(count = 1500, seed = 2026)

/**
 * C's net votes as they're counted. The thick lines are the bounds, where all of C's votes are
 * counted first, or all of T's. Between them are two example counts, and a circle where one is
 * tied, as in the Android app.
 */
private fun DrawScope.voteCounting(ink: Ink, forC: Int, forT: Int) {
    val easy = forC + forT <= 10
    val total = forC + forT
    val yTicks = if (easy) listOf(0, 2, 4, 6) else listOf(0, 25, 50, 75)
    val margin = total * 0.04f
    val area = chartArea(ink, yTicks.map { "$it" })
    val plot = Plot(area, 0f, total.toFloat(), -forT - margin, forC + margin)
    axes(ink, plot, xTicks = (0..total step if (easy) 2 else 25).toList(), yTicks = yTicks)
    line(plot.at(0, 0), plot.at(2 * forT, 0), ink.line, ink.faint, dashed = true)
    fun path(votes: List<Boolean>) =
        Illustration.netVotes(votes).mapIndexed { counted, net -> plot.at(counted, net) }
    polyline(path(List(forC) { true } + List(forT) { false }), ink.thick, ink.content)
    polyline(path(List(forT) { false } + List(forC) { true }), ink.thick, ink.content)
    val tieAt = if (easy) VotePaths.EASY_TIE_AT else VotePaths.TIE_AT
    val examples =
        with(VotePaths) {
            if (easy) Illustration.votePaths(forC, forT, EASY_HEAD_START, tieAt, EASY_SEED)
            else Illustration.votePaths(forC, forT, HEAD_START, tieAt, SEED)
        }
    for (votes in examples) polyline(path(votes), ink.line, ink.content)
    drawCircle(ink.content, ink.thick * 1.6f, plot.at(0, 0))
    drawCircle(ink.content, ink.thick * 1.6f, plot.at(total, forC - forT))
    ring(plot.at(tieAt, 0), ink.thick * 3, ink.line, ink.content)
}

/**
 * The example counts' head start for C, when the other is tied, and the seeds for shuffling the
 * rest, as for the Android app's images. The test checks that C leads all the way in the first.
 */
internal object VotePaths {
    const val EASY_HEAD_START = 2
    const val EASY_TIE_AT = 4
    const val EASY_SEED = 7
    const val HEAD_START = 8
    const val TIE_AT = 10
    const val SEED = 100
}

/** A 7-by-4 grid, with a mouse at the bottom left, cheese at the top right, and maybe a trap. */
private fun DrawScope.mouseGrid(ink: Ink, trap: Boolean) {
    val cell = minOf(size.width / 9, size.height / 5.2f)
    val origin = Offset((size.width - cell * 7) / 2, (size.height + cell * 4) / 2)
    fun at(x: Number, y: Number) = origin + Offset(x.toFloat() * cell, -y.toFloat() * cell)
    for (x in 0..7) line(at(x, 0), at(x, 4), ink.thick, ink.content)
    for (y in 0..4) line(at(0, y), at(7, y), ink.thick, ink.content)
    if (trap) drawCircle(ink.content, cell * 0.32f, at(5, 2))
    mouse(ink, at(0, 0), cell * 0.66f)
    cheese(ink, at(7, 4), cell * 0.66f)
}

/** A mouse facing right, sitting on [corner]. */
private fun DrawScope.mouse(ink: Ink, corner: Offset, size: Float) {
    val body =
        Rect(
            corner.x - size * 0.95f,
            corner.y - size * 0.45f,
            corner.x + size * 0.25f,
            corner.y + size * 0.25f,
        )
    drawOval(ink.background, body.topLeft, body.size)
    drawOval(ink.content, body.topLeft, body.size, style = Stroke(ink.line))
    val ear = Offset(body.right - size * 0.35f, body.top + size * 0.05f)
    drawCircle(ink.background, size * 0.18f, ear)
    ring(ear, size * 0.18f, ink.line, ink.content)
    val eye = Offset(body.right - size * 0.18f, body.center.y - size * 0.06f)
    drawCircle(ink.content, ink.line * 0.9f, eye)
    val tail = Path()
    tail.moveTo(body.left, body.center.y)
    tail.quadraticTo(
        body.left - size * 0.45f,
        body.center.y - size * 0.05f,
        body.left - size * 0.35f,
        body.top - size * 0.2f,
    )
    drawPath(tail, ink.content, style = Stroke(ink.line, cap = StrokeCap.Round))
}

/** A wedge of cheese on [corner]. */
private fun DrawScope.cheese(ink: Ink, corner: Offset, size: Float) {
    val wedge = Path()
    wedge.moveTo(corner.x - size * 0.5f, corner.y + size * 0.25f)
    wedge.lineTo(corner.x + size * 0.75f, corner.y + size * 0.25f)
    wedge.lineTo(corner.x + size * 0.75f, corner.y - size * 0.55f)
    wedge.close()
    drawPath(wedge, ink.background)
    drawPath(wedge, ink.content, style = Stroke(ink.line, join = StrokeJoin.Round))
    ring(corner + Offset(size * 0.45f, size * 0.02f), size * 0.1f, ink.thin * 1.5f, ink.content)
}

/** The particle at (0, 0), and the four places it can jump to. */
private fun DrawScope.particle(ink: Ink) {
    val ticks = listOf(-1, 0, 1)
    val plot = Plot(square(chartArea(ink, ticks.map { "$it" })), -1.6f, 1.6f, -1.6f, 1.6f)
    for (t in ticks) {
        line(plot.at(t, -1.6f), plot.at(t, 1.6f), ink.thin, ink.faint)
        line(plot.at(-1.6f, t), plot.at(1.6f, t), ink.thin, ink.faint)
    }
    ticks(ink, plot, ticks, ticks)
    val radius = ink.thick * 2.2f
    drawCircle(ink.content, radius, plot.at(0, 0))
    for (x in listOf(-1, 1)) {
        for (y in listOf(-1, 1)) {
            drawCircle(ink.content, radius, plot.at(x, y))
            arrow(plot.at(x * 0.18f, y * 0.18f), plot.at(x * 0.8f, y * 0.8f), ink)
        }
    }
}

/**
 * The host and 9 guests around the table, and the puzzle's example: the coin goes from the host
 * to A to B, back and forth between A and B, then to C. The hint mentions D, the next after C.
 */
private fun DrawScope.table(ink: Ink, words: Words) {
    // Room outside the circle for the arrows.
    val radius = size.minDimension / 2 / 1.34f
    // The seats go clockwise from the host's, at the top right: yours is on the host's right.
    fun degrees(seat: Int) = 72.0 - 36.0 * seat
    fun at(seat: Int, distance: Float = radius) = onCircle(center, distance, degrees(seat))
    val dot = ink.thick * 1.8f
    for (seat in 0 until 10) drawCircle(ink.content, dot, at(seat))
    // The names are inside the circle, reading toward its center.
    val names = mapOf(0 to words.host, 1 to "A", 2 to "B", 3 to "C", 4 to "D", 9 to words.you)
    var hostLeft = 0f
    for ((seat, name) in names) {
        val outward = at(seat, 1f) - center
        val align = Offset((1 + outward.x) / 2, (1 + outward.y) / 2)
        val anchor = at(seat, radius - dot * 2.5f)
        val left = anchor.x - ink.width(name) * align.x
        if (seat == 0) hostLeft = left
        // A long word for the host, like the German "Gastgeberin", would run into yours, which is
        // beside it: so yours moves over.
        val overlap = if (seat == 9) left + ink.width(name) + ink.gap * 2 - hostLeft else 0f
        text(ink, name, anchor - Offset(overlap.coerceAtLeast(0f), 0f), align.x, align.y)
    }
    fun pass(from: Int, to: Int, out: Float) {
        val gap = (dot * 2.5f / radius) * 180 / PI * sign(degrees(to) - degrees(from))
        val start = degrees(from) + gap
        val end = degrees(to) - gap
        curvedArrow(
            onCircle(center, radius * 1.05f, start),
            onCircle(center, radius * out, (start + end) / 2),
            onCircle(center, radius * 1.05f, end),
            ink,
        )
    }
    pass(0, 1, out = 1.3f)
    pass(1, 2, out = 1.3f)
    pass(2, 1, out = 1.55f)
    pass(2, 3, out = 1.3f)
}

/** A cube, with the spider at the top back right corner and the ant at the bottom front left. */
private fun DrawScope.antAndSpider(ink: Ink) {
    // The cube, with room above it for the spider's legs, and on the sides for both creatures.
    val side = minOf(size.width / 1.95f, size.height / 1.7f)
    val depth = side * 0.42f
    val top = (size.height - side * 1.62f) / 2 + side * 0.2f
    val frontBottomLeft = Offset((size.width - side - depth) / 2, top + depth + side)
    fun corner(right: Int, top: Int, rear: Int) =
        frontBottomLeft + Offset(right * side + rear * depth, -top * side - rear * depth)
    // Each edge joins corners that differ in one coordinate. The three that meet at the hidden
    // corner, at the bottom back left, are dashed.
    for (right in 0..1) for (top in 0..1) for (rear in 0..1) {
        val from = corner(right, top, rear)
        val hidden = right == 0 && top == 0 && rear == 1
        if (right == 0) line(from, corner(1, top, rear), ink.line, ink.content, dashed = hidden)
        if (top == 0) line(from, corner(right, 1, rear), ink.line, ink.content, dashed = hidden)
        if (rear == 1) line(corner(right, top, 0), from, ink.line, ink.content, dashed = hidden)
    }
    spider(ink, corner(1, 1, 1), side * 0.12f)
    ant(ink, corner(0, 0, 0), side * 0.13f)
}

/** A spider, its body on [at]: four legs a side, each bent at the knee. */
private fun DrawScope.spider(ink: Ink, at: Offset, size: Float) {
    for (side in listOf(-1f, 1f)) {
        for (leg in 0..3) {
            val angle = (-50f + leg * 32f) * PI.toFloat() / 180
            val knee = at + Offset(side * cos(angle), sin(angle) - 0.35f) * (size * 1.5f)
            val foot = knee + Offset(side * size * 0.35f, size * (0.8f + leg * 0.15f))
            polyline(listOf(at, knee, foot), ink.thin * 2, ink.content)
        }
    }
    drawCircle(ink.content, size * 0.62f, at + Offset(0f, size * 0.2f))
    drawCircle(ink.content, size * 0.38f, at - Offset(0f, size * 0.62f))
}

/** An ant facing left, standing on [at]: head, thorax and abdomen, six legs and two antennae. */
private fun DrawScope.ant(ink: Ink, at: Offset, size: Float) {
    val width = ink.thin * 2
    val thorax = at + Offset(-size * 0.25f, -size * 0.75f)
    val head = thorax + Offset(-size * 0.85f, -size * 0.15f)
    for (x in listOf(-0.35f, 0f, 0.35f)) {
        val knee = thorax + Offset(x * size * 1.6f, -size * 0.45f)
        val foot = knee + Offset(x * size * 1.2f, size * 1.15f)
        polyline(listOf(thorax, knee, foot), width, ink.content)
    }
    for (x in listOf(-0.15f, 0.25f)) {
        val bend = head + Offset((x - 0.35f) * size, -size * 0.75f)
        polyline(listOf(head, bend, bend + Offset(-size * 0.45f, -size * 0.1f)), width, ink.content)
    }
    drawCircle(ink.content, size * 0.36f, head)
    val thoraxSize = Size(size * 0.76f, size * 0.48f)
    drawOval(ink.content, thorax - Offset(thoraxSize.width, thoraxSize.height) / 2f, thoraxSize)
    val abdomenSize = Size(size * 1.3f, size * 0.8f)
    drawOval(ink.content, thorax + Offset(size * 0.3f, -size * 0.38f), abdomenSize)
}

/**
 * The gambler's fortune over 11 bets that leave him broke: straight up to $6 and straight down,
 * which the puzzle asks about, and one of the other ways.
 */
private fun DrawScope.gamblerBroke(ink: Ink) {
    val yTicks = listOf(0, 2, 4, 6)
    val plot = Plot(chartArea(ink, yTicks.map { "$it" }), 0f, 11f, -0.3f, 6.3f)
    axes(ink, plot, xTicks = listOf(0, 5, 10), yTicks = yTicks)
    line(plot.at(0, 0), plot.at(11, 0), ink.line, ink.faint, dashed = true)
    val straight = listOf(1, 2, 3, 4, 5, 6, 5, 4, 3, 2, 1, 0)
    val other = listOf(1, 2, 3, 2, 1, 2, 1, 2, 1, 2, 1, 0)
    for (fortunes in listOf(straight, other)) {
        val points = fortunes.mapIndexed { bet, fortune -> plot.at(bet, fortune) }
        polyline(points, ink.thick, ink.content)
    }
    drawCircle(ink.content, ink.thick * 1.6f, plot.at(0, 1))
    ring(plot.at(11, 0), ink.thick * 2f, ink.line, ink.content)
}
