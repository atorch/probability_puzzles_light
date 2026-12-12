package atorch.statspuzzles

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Which puzzles the player has solved. Like the Android app, this saves `true` under
 * "<level number>_<puzzle index>", so solving the third easy peasy puzzle saves "0_2".
 *
 * [dataStore] is the tool's DataStore, which the SDK shares with the rest of the tool: keys that
 * don't look like a puzzle's, such as the SDK's own, are left alone.
 */
class PuzzleProgress(private val dataStore: DataStore<Preferences>) {

    /** The indices of the solved puzzles in each level that has any. */
    val solved: Flow<Map<Level, Set<Int>>> = dataStore.data.map(::solvedPuzzles)

    /** Saves the puzzle as solved, and returns which puzzles in its level had been solved before. */
    suspend fun markSolved(level: Level, index: Int): Set<Int> {
        var before = emptySet<Int>()
        dataStore.edit { preferences ->
            before = solvedPuzzles(preferences)[level].orEmpty()
            preferences[booleanPreferencesKey(key(level, index))] = true
        }
        return before
    }

    companion object {
        fun key(level: Level, index: Int) = "${level.number}_$index"

        /**
         * The puzzle a level opens at, as in the Android app: the first unsolved one, or the last
         * one if they're all solved.
         */
        fun firstUnsolved(solved: Set<Int>, puzzleCount: Int): Int =
            (0 until puzzleCount).firstOrNull { it !in solved } ?: (puzzleCount - 1)

        private val KEY = Regex("""(-?\d+)_(\d+)""")

        private fun solvedPuzzles(preferences: Preferences): Map<Level, Set<Int>> =
            preferences
                .asMap()
                .filterValues { it == true }
                .keys
                .mapNotNull { key -> KEY.matchEntire(key.name) }
                .mapNotNull { match ->
                    val (number, index) = match.destructured
                    val level = number.toIntOrNull()?.let(Level::ofNumber)
                    if (level == null) null else index.toIntOrNull()?.let { level to it }
                }
                .groupBy({ it.first }, { it.second })
                .mapValues { it.value.toSet() }
    }
}
