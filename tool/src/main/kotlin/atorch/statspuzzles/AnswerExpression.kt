package atorch.statspuzzles

import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Evaluates the math that puzzle answers are written in, and that players type as their answers,
 * such as `0.49^2 / (1 - 0.51^2)`, `12!/(4!*4!*4!)`, `1 - C(7,2)*C(4,2)/C(11,7)` or `1 - e^(-1)`.
 *
 * This replaces mXparser, which the Android app uses but a LightOS tool can't: the Light SDK's
 * build plugin rejects it as a dependency (it isn't on the allowlist), as a jar (file dependencies
 * aren't allowed) and as source (tools can't have Java source). It understands:
 * - numbers like `3`, `0.25`, `.25` and `2.5e-3`
 * - `+`, `-`, `*`, `/` and `^`, with the usual precedence: `^` groups to the right (`2^3^2` is
 *   `2^9`), and binds more tightly than a minus sign in front of it (`-2^2` is -4)
 * - parentheses
 * - `!` for factorials and `%` for percent (`20%` is 0.2), after a number or parentheses
 * - the constants `e` and `pi`
 * - `C(n, k)` for "n choose k", `sqrt(x)` and `exp(x)`
 *
 * And nothing else: no other functions, and no implicit multiplication (`2pi` is invalid).
 * MxparserReferenceTest checks that this agrees with mXparser on every puzzle answer, and on what
 * the puzzles suggest typing; AnswerExpressionTest lists where it deliberately doesn't.
 */
object AnswerExpression {

    /**
     * Returns the value of [expression], or null if it isn't valid math, or if it, or any part of
     * it, has no finite value (such as `1/0`, `(-1)!` or `171!`, which is too big for a Double).
     */
    fun evaluate(expression: String): Double? =
        try {
            Parser(expression).parse()
        } catch (_: InvalidExpressionException) {
            null
        }
}

private class InvalidExpressionException(message: String) : Exception(message)

private fun fail(message: String): Nothing = throw InvalidExpressionException(message)

private fun finite(value: Double): Double = if (value.isFinite()) value else fail("not finite")

/** Above this, a Double can't represent every whole number. */
private const val MAX_WHOLE_NUMBER = 9007199254740992.0 // 2^53

/** Returns [value] as a whole number, allowing for rounding error, e.g. in `(0.1*30)!`. */
private fun wholeNumber(value: Double): Long {
    val rounded = round(value)
    if (abs(value - rounded) > 1e-9) fail("$value is not a whole number")
    if (abs(rounded) > MAX_WHOLE_NUMBER) fail("$value is too big")
    return rounded.toLong()
}

private fun factorial(value: Double): Double {
    val n = wholeNumber(value)
    if (n < 0) fail("factorial of a negative number")
    var result = 1.0
    // Stops at 171!, which overflows.
    for (i in 2..n) result = finite(result * i)
    return result
}

private fun choose(nValue: Double, kValue: Double): Double {
    val n = wholeNumber(nValue)
    val k = wholeNumber(kValue)
    if (n < 0 || k < 0) fail("C(n, k) of a negative number")
    if (k > n) return 0.0
    var result = 1.0
    // After step i, result is C(n, i), and for i <= n/2 that's at least 2^i: so this either
    // finishes or overflows within about 1000 steps. Multiplying before dividing keeps whole
    // numbers exact, but near the top of a Double's range the product can overflow when C(n, i)
    // doesn't, as in C(1029, 514): then it divides first.
    for (i in 1..min(k, n - k)) {
        val product = result * (n - i + 1)
        result = finite(if (product.isFinite()) product / i else result / i * (n - i + 1))
    }
    return result
}

private class MathFunction(val arity: Int, val apply: (List<Double>) -> Double)

private val FUNCTIONS =
    mapOf(
        "C" to MathFunction(2) { (n, k) -> choose(n, k) },
        "sqrt" to MathFunction(1) { (x) -> sqrt(x) },
        "exp" to MathFunction(1) { (x) -> exp(x) },
    )

private val CONSTANTS = mapOf("e" to E, "pi" to PI)

// [0-9] rather than \d: on Android, \d matches any script's digits, such as the Arabic-Indic ٥,
// and toDouble() would throw on them.
private val NUMBER = Regex("""(?:[0-9]+(?:\.[0-9]+)?|\.[0-9]+)(?:[eE][+-]?[0-9]+)?""")

/** Deep enough for any answer, and shallow enough not to overflow the stack. */
private const val MAX_NESTING = 100

/**
 * A recursive descent parser that evaluates as it parses. From lowest precedence to highest:
 * ```
 * expression := term (("+" | "-") term)*
 * term       := signed (("*" | "/") signed)*
 * signed     := ("+" | "-") signed | power
 * power      := postfix ("^" signed)?
 * postfix    := primary ("!" | "%")?
 * primary    := number | "(" expression ")" | constant | function "(" expression ("," expression)* ")"
 * ```
 */
private class Parser(private val text: String) {
    private var position = 0
    private var nesting = 0

    fun parse(): Double {
        val value = expression()
        skipWhitespace()
        if (position < text.length) fail("unexpected '${text[position]}' at $position")
        return value
    }

    private fun expression(): Double {
        var value = term()
        while (true) {
            value =
                when {
                    accept('+') -> finite(value + term())
                    accept('-') -> finite(value - term())
                    else -> return value
                }
        }
    }

    private fun term(): Double {
        var value = signed()
        while (true) {
            value =
                when {
                    accept('*') -> finite(value * signed())
                    // finite() rejects division by zero, which gives Infinity or NaN.
                    accept('/') -> finite(value / signed())
                    else -> return value
                }
        }
    }

    // Every way of nesting (parentheses, function arguments, signs, exponents) recurses through
    // here, so this is where the nesting is limited.
    private fun signed(): Double {
        if (++nesting > MAX_NESTING) fail("nested too deeply")
        val value =
            when {
                accept('-') -> -signed()
                accept('+') -> signed()
                else -> power()
            }
        nesting--
        return value
    }

    private fun power(): Double {
        val base = postfix()
        return if (accept('^')) finite(base.pow(signed())) else base
    }

    private fun postfix(): Double {
        val value = primary()
        return when {
            accept('!') -> factorial(value)
            accept('%') -> value / 100
            else -> value
        }
    }

    private fun primary(): Double {
        skipWhitespace()
        val char = text.getOrNull(position) ?: fail("expected a number at the end")
        return when {
            char in '0'..'9' || char == '.' -> number()
            char in 'a'..'z' || char in 'A'..'Z' -> name()
            accept('(') -> expression().also { expect(')') }
            else -> fail("unexpected '$char' at $position")
        }
    }

    private fun number(): Double {
        val match = NUMBER.matchAt(text, position) ?: fail("expected a number at $position")
        position = match.range.last + 1
        return finite(match.value.toDouble())
    }

    private fun name(): Double {
        val start = position
        while (text.getOrNull(position)?.let { it in 'a'..'z' || it in 'A'..'Z' } == true) {
            position++
        }
        val name = text.substring(start, position)
        CONSTANTS[name]?.let {
            return it
        }
        val function = FUNCTIONS[name] ?: fail("unknown name '$name'")
        expect('(')
        val arguments = mutableListOf(expression())
        while (accept(',')) arguments += expression()
        expect(')')
        if (arguments.size != function.arity) {
            fail("$name takes ${function.arity} arguments, not ${arguments.size}")
        }
        return finite(function.apply(arguments))
    }

    private fun skipWhitespace() {
        while (text.getOrNull(position)?.isWhitespace() == true) position++
    }

    private fun accept(char: Char): Boolean {
        skipWhitespace()
        if (text.getOrNull(position) != char) return false
        position++
        return true
    }

    private fun expect(char: Char) {
        if (!accept(char)) fail("expected '$char' at $position")
    }
}
