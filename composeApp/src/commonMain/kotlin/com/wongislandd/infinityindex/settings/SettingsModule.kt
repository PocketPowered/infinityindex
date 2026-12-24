package com.wongislandd.infinityindex.settings

import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val settingsModule = module {
    viewModelOf(::SettingsViewModel)
    factoryOf(::SettingsScreenStateSlice)
}
