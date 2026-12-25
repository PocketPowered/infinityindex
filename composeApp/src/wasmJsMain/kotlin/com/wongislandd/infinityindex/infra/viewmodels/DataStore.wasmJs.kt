package com.wongislandd.infinityindex.infra.viewmodels

import com.wongislandd.infinityindex.settings.NumberSetting
import com.wongislandd.infinityindex.settings.ToggleSetting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.browser.window
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

actual class DataStoreRepositoryImpl actual constructor(context: Any?) : DataStoreRepository {
    private val key = "infinity.library.v1"
    private val library = MutableStateFlow(runCatching { window.localStorage.getItem(key) }.getOrNull())

    override fun libraryData(): Flow<String?> = library

    override suspend fun editLibrary(change: (String?) -> String) {
        val next = change(window.localStorage.getItem(key))
        window.localStorage.setItem(key, next)
        library.value = next
    }

    override suspend fun saveBooleanPreference(setting: ToggleSetting, value: Boolean) {

    }

    override fun readBooleanPreference(setting: ToggleSetting): Flow<Boolean> {
        return flowOf(true)
    }

    override suspend fun saveIntPreference(setting: NumberSetting, value: Int) {
    }

    override fun readIntPreference(setting: NumberSetting): Flow<Int> {
        return flowOf(30)
    }

    override fun isSupported(): Boolean = false
}