package com.wongislandd.infinityindex.browse

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val browseModule = module {
    singleOf(::Discovery)
    singleOf(::Library)
    viewModelOf(::BrowseViewModel)
    viewModelOf(::SearchViewModel)
}
