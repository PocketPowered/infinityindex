package com.wongislandd.infinityindex.infra.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CancellationException
import com.wongislandd.infinityindex.infra.networking.models.DataWrapper
import com.wongislandd.infinityindex.infra.util.NetworkError
import com.wongislandd.infinityindex.infra.util.Resource

interface PagingSourceCallbacks {
    fun onResponse(response: Resource<DataWrapper<*>>)

    fun onSuccess(paginationContextWrapper: PaginationContextWrapper<*>)

    fun onFailure(error: Resource.Error? = null)
}

abstract class BasePagingSource<Value : Any> : PagingSource<Int, Value>() {

    private var pagingSourceCallbacks: PagingSourceCallbacks? = null
    private var maxNumberOfPages: Int = Int.MAX_VALUE

    fun registerCallbacks(callbacks: PagingSourceCallbacks) {
        this.pagingSourceCallbacks = callbacks
    }

    fun setMaxNumberOfPages(size: Int) {
        this.maxNumberOfPages = size
    }

    protected abstract suspend fun fetchData(start: Int, count: Int): Resource<DataWrapper<Value>>

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Value> {
        val start = params.key ?: 0
        val limit = params.loadSize
        return try {
            val response = fetchData(start, limit)
            pagingSourceCallbacks?.onResponse(response)
            when (val page = paginateResponse(response)) {
                is Resource.Success -> {
                    Logger.d("[BasePagingSource] onSuccess ${page.data}")
                    pagingSourceCallbacks?.onSuccess(page.data)
                    val nextOffset = page.data.start + page.data.count
                    val nextKey = if (page.data.count > 0 && nextOffset < page.data.total && getPageNumber(
                            nextOffset,
                            limit
                        ) < maxNumberOfPages
                    ) {
                        nextOffset
                    } else {
                        null
                    }
                    return LoadResult.Page(
                        data = page.data.items,
                        prevKey = null,
                        nextKey = nextKey
                    )
                }
                is Resource.Error -> {
                    Logger.d("[BasePagingSource] Error loading page: ${page.error}")
                    pagingSourceCallbacks?.onFailure(page)
                    return LoadResult.Error(Exception(page.error?.displayMessage))
                }

                else -> {
                    Logger.d("[BasePagingSource] Failure loading page: ${page}")
                    pagingSourceCallbacks?.onFailure()
                    return LoadResult.Error(Exception(NetworkError.UNKNOWN.displayMessage))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            pagingSourceCallbacks?.onFailure()
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Value>): Int? = null

    private fun getPageNumber(itemIndex: Int, pageSize: Int): Int {
        return itemIndex / pageSize
    }

    private fun paginateResponse(response: Resource<DataWrapper<Value>>): Resource<PaginationContextWrapper<Value>> {
        return response.map { data ->
            PaginationContextWrapper(
                items = data.data.results,
                start = data.data.offset,
                count = data.data.count,
                total = data.data.total.toLong()
            )
        }
    }
}