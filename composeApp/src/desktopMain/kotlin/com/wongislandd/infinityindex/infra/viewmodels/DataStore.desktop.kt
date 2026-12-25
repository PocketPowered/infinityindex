package com.wongislandd.infinityindex.infra.viewmodels

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.wongislandd.infinityindex.settings.NumberSetting
import com.wongislandd.infinityindex.settings.ToggleSetting
import io.ktor.utils.io.InternalAPI
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

@OptIn(InternalAPI::class)
object DatastoreProvider {
    private lateinit var dataStore: DataStore<Preferences>
    private val lock = SynchronizedObject()

    fun getDatastore(producePath: () -> String): DataStore<Preferences> {
        return io.ktor.utils.io.locks.synchronized(lock) {
            if (::dataStore.isInitialized) {
                dataStore
            } else {
                PreferenceDataStoreFactory.createWithPath {
                    producePath().toPath()
                }.also { dataStore = it }
            }
        }
    }
}


actual class DataStoreRepositoryImpl actual constructor(context: Any?): DataStoreRepository {

    private val dataStore = DatastoreProvider.getDatastore { DATA_STORE_FILE_NAME }

    private val libraryKey = stringPreferencesKey("infinity.library.v1")

    override fun libraryData(): Flow<String?> = dataStore.data.map { it[libraryKey] }

    override suspend fun editLibrary(change: (String?) -> String) {
        dataStore.edit { it[libraryKey] = change(it[libraryKey]) }
    }

    override suspend fun saveBooleanPreference(setting: ToggleSetting, value: Boolean) {
        dataStore.edit { preferences ->
            preferences[booleanPreferencesKey(setting.key)] = value
        }
    }

    override fun readBooleanPreference(setting: ToggleSetting): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[booleanPreferencesKey(setting.key)] ?: setting.defaultValue
        }
    }

    override suspend fun saveIntPreference(setting: NumberSetting, value: Int) {
        dataStore.edit { preferences ->
            preferences[intPreferencesKey(setting.key)] = value
        }
    }

    override fun readIntPreference(setting: NumberSetting): Flow<Int> {
        return dataStore.data.map { preferences ->
            preferences[intPreferencesKey(setting.key)] ?: setting.defaultValue
        }
    }

    override fun isSupported(): Boolean = true
}