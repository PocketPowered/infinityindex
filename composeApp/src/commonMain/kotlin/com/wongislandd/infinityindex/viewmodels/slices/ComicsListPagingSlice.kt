package com.wongislandd.infinityindex.viewmodels.slices

import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.viewmodels.BaseListPagingSlice
import com.wongislandd.infinityindex.infra.viewmodels.PagedListUseCase
import com.wongislandd.infinityindex.models.local.Comic
import com.wongislandd.infinityindex.models.network.NetworkComic
import com.wongislandd.infinityindex.repositories.ComicsEntityRepository

abstract class ComicsListPagingSlice(
    repository: ComicsEntityRepository,
    useCase: PagedListUseCase,
) : BaseListPagingSlice<NetworkComic, Comic>(
    repository, EntityType.COMICS, useCase
)
