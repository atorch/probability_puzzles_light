package atorch.statspuzzles

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PuzzleProgressTest {

    private val directory = createTempDirectory("PuzzleProgressTest").toFile()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val dataStore =
        PreferenceDataStoreFactory.create(scope = scope) { File(directory, "test.preferences_pb") }
    private val progress = PuzzleProgress(dataStore)

    @AfterTest
    fun cleanUp() {
        scope.cancel()
        directory.deleteRecursively()
    }

    @Test
    fun `nothing is solved at first`() = runBlocking {
        assertEquals(emptyMap(), progress.solved.first())
    }

    @Test
    fun `marking a puzzle solved returns the puzzles in its level solved before`() = runBlocking {
        assertEquals(emptySet(), progress.markSolved(Level.EASY_PEASY, 2))
        assertEquals(setOf(2), progress.markSolved(Level.EASY_PEASY, 5))
        // Solving a puzzle again changes nothing.
        assertEquals(setOf(2, 5), progress.markSolved(Level.EASY_PEASY, 2))
        assertEquals(emptySet(), progress.markSolved(Level.INTRO, 0))
        assertEquals(
            mapOf(Level.EASY_PEASY to setOf(2, 5), Level.INTRO to setOf(0)),
            progress.solved.first(),
        )
    }

    @Test
    fun `progress is saved under the Android app's keys`() = runBlocking {
        progress.markSolved(Level.INTRO, 0)
        progress.markSolved(Level.OUTRAGEOUS, 17)
        assertEquals(
            mapOf("-1_0" to true, "2_17" to true),
            dataStore.data.first().asMap().mapKeys { it.key.name },
        )
    }

    @Test
    fun `other keys in the tool's DataStore are ignored`() = runBlocking {
        dataStore.edit {
            it[stringPreferencesKey("PUSH_ENDPOINT")] = "https://example.com" // the SDK's
            it[booleanPreferencesKey("1_3")] = false
            it[stringPreferencesKey("1_4")] = "true"
            it[booleanPreferencesKey("3_0")] = true // there's no level 3
            it[booleanPreferencesKey("1_99999999999")] = true // too big for an Int
            it[booleanPreferencesKey("1_5")] = true
        }
        assertEquals(mapOf(Level.GETTING_SERIOUS to setOf(5)), progress.solved.first())
        assertEquals(setOf(5), progress.markSolved(Level.GETTING_SERIOUS, 6))
    }

    @Test
    fun `a level opens at its first unsolved puzzle, or its last if they're all solved`() {
        assertEquals(0, PuzzleProgress.firstUnsolved(emptySet(), 5))
        assertEquals(2, PuzzleProgress.firstUnsolved(setOf(0, 1, 3), 5))
        assertEquals(4, PuzzleProgress.firstUnsolved(setOf(0, 1, 2, 3, 4), 5))
    }
}
