package com.wongislandd.infinityindex.browse

import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val browseModule = module {
    factoryOf(::BrowseScreenStateSlice)
    viewModelOf(::BrowseViewModel)
}
