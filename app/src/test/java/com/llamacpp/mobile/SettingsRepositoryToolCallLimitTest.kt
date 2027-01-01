package com.llamacpp.mobile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.llamacpp.mobile.data.repo.SettingsRepository
import com.llamacpp.mobile.domain.model.ToolCallLimit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsRepositoryToolCallLimitTest {

    private class FakeDataStore(initial: Preferences = emptyPreferences()) : DataStore<Preferences> {
        private val state = MutableStateFlow(initial)
        override val data: Flow<Preferences> = state
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            val updated = transform(state.value)
            state.value = updated
            return updated
        }
    }

    @Test
    fun defaultsToTwelveFiniteRounds() = runBlocking {
        val repo = SettingsRepository(FakeDataStore(), Json)
        assertEquals(ToolCallLimit(unlimited = false, maxRounds = 12), repo.toolCallLimit.first())
    }

    @Test
    fun persistsFiniteRoundsAndPreservesThemWhileUnlimited() = runBlocking {
        val repo = SettingsRepository(FakeDataStore(), Json)

        repo.setToolCallRounds(40)
        assertEquals(ToolCallLimit(unlimited = false, maxRounds = 40), repo.toolCallLimit.first())

        repo.setToolCallUnlimited(true)
        assertEquals(ToolCallLimit(unlimited = true, maxRounds = 40), repo.toolCallLimit.first())

        repo.setToolCallUnlimited(false)
        assertEquals(ToolCallLimit(unlimited = false, maxRounds = 40), repo.toolCallLimit.first())
    }

    @Test
    fun ignoresOutOfRangeRounds() = runBlocking {
        val repo = SettingsRepository(FakeDataStore(), Json)

        repo.setToolCallRounds(0)
        repo.setToolCallRounds(1000)

        assertEquals(12, repo.toolCallLimit.first().maxRounds)
    }
}
