package com.wongislandd.infinityindex.infra.paging

import com.wongislandd.infinityindex.infra.networking.NetworkClient
import com.wongislandd.infinityindex.infra.networking.models.DataWrapper
import com.wongislandd.infinityindex.infra.networking.models.DataContainer
import com.wongislandd.infinityindex.infra.networking.models.NetworkDetailWrapper
import com.wongislandd.infinityindex.infra.networking.models.NetworkDataWrapper
import com.wongislandd.infinityindex.infra.transformers.DataWrapperTransformer
import com.wongislandd.infinityindex.infra.util.EntityModel
import com.wongislandd.infinityindex.infra.util.EntityType
import com.wongislandd.infinityindex.infra.util.Resource
import com.wongislandd.infinityindex.infra.viewmodels.AppLeveled
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import io.ktor.util.reflect.TypeInfo

abstract class BaseRepository<NETWORK_MODEL, LOCAL_MODEL : EntityModel>(
    private val transformer: DataWrapperTransformer<NETWORK_MODEL, LOCAL_MODEL>,
    okHttpClient: HttpClient,
    private val rootEntityType: EntityType,
    private val typeInfo: TypeInfo,
    private val detailTypeInfo: TypeInfo
) : NetworkClient(okHttpClient) {

    suspend fun getAll(
        start: Int,
        count: Int,
        searchParam: String?,
        sortKey: String?,
        additionalParams: Map<String, Any> = emptyMap(),
    ): Resource<DataWrapper<LOCAL_MODEL>> {
        val isSearching = !searchParam.isNullOrBlank()
        val response: Resource<NetworkDataWrapper<NETWORK_MODEL>> =
            makeRequest(if (isSearching) "search" else rootEntityType.key, typeInfo) {
                attachBasicPagingParams(
                    searchParam,
                    sortKey,
                    start,
                    count,
                    additionalParams,
                    isSearching
                )
            }
        return handleResponse(response, start)
    }


    /**
     * If this is the Comics Repository, I can use this to find comics
     * related to another entity. This is designed this way so that this repository
     * only needs to know how to transform one type of entity.
     */
    suspend fun getPagedPrimaryEntityRelatedToOtherEntity(
        relatedEntityType: EntityType,
        relatedEntityId: Int,
        searchParam: String? = null,
        sortKey: String? = null,
        start: Int,
        count: Int,
        additionalParams: Map<String, Any> = emptyMap(),
    ): Resource<DataWrapper<LOCAL_MODEL>> {
        if (rootEntityType != EntityType.COMICS || relatedEntityType != EntityType.SERIES) {
            return emptyPage(start, count)
        }
        val response: Resource<NetworkDataWrapper<NETWORK_MODEL>> =
            makeRequest(rootEntityType.key, typeInfo) {
                attachBasicPagingParams(
                    searchParam,
                    sortKey,
                    start,
                    count,
                    additionalParams + ("filter" to "volume:$relatedEntityId"),
                    false
                )
            }
        return handleResponse(response, start)
    }

    suspend fun get(
        id: Int
    ): Resource<LOCAL_MODEL> {
        val response: Resource<NetworkDetailWrapper<NETWORK_MODEL>> =
            makeRequest(
                "${rootEntityType.detailKey}/${rootEntityType.detailPrefix}-$id",
                detailTypeInfo
            )
        return when (response) {
            is Resource.Success -> {
                if (response.data.code != 1) {
                    Resource.Error(response.data.code.toComicVineError())
                } else {
                    response.data.results?.let(transformer::itemTransformer)?.let { Resource.Success(it) }
                        ?: Resource.Error(com.wongislandd.infinityindex.infra.util.ClientError.TRANSFORMATION_ERROR)
                }
            }
            is Resource.Error -> response
            Resource.Loading -> Resource.Loading
            Resource.NotLoading -> Resource.NotLoading
        }
    }

    private fun handleResponse(
        response: Resource<NetworkDataWrapper<NETWORK_MODEL>>,
        start: Int
    ): Resource<DataWrapper<LOCAL_MODEL>> {
        if (AppLeveled.attributionText.value == null) {
            AppLeveled.updateAttributionText("Data provided by Comic Vine")
        }
        return when (response) {
            is Resource.Success -> {
                if (response.data.code != 1) {
                    Resource.Error(response.data.code.toComicVineError())
                } else {
                    response.map { transformer.transform(it.copy(offset = start)) }
                }
            }
            else -> response.map { transformer.transform(it.copy(offset = start)) }
        }
    }

    private fun Int?.toComicVineError() = when (this) {
        100 -> com.wongislandd.infinityindex.infra.util.NetworkError.UNAUTHORIZED
        101 -> com.wongislandd.infinityindex.infra.util.NetworkError.NOT_FOUND
        104 -> com.wongislandd.infinityindex.infra.util.NetworkError.CONFLICT
        else -> com.wongislandd.infinityindex.infra.util.NetworkError.UNKNOWN
    }

    private fun emptyPage(start: Int, count: Int): Resource<DataWrapper<LOCAL_MODEL>> =
        Resource.Success(
            DataWrapper(
                code = 1,
                status = "OK",
                data = DataContainer(start, count, 0, 0, emptyList())
            )
        )

    private fun HttpRequestBuilder.attachBasicPagingParams(
        searchParam: String? = null,
        sortKey: String? = null,
        start: Int,
        count: Int,
        additionalParams: Map<String, Any> = emptyMap(),
        isSearching: Boolean,
    ) {
        parameter("limit", count)
        parameter("field_list", rootEntityType.listFields)
        if (isSearching) {
            parameter("page", start / count + 1)
            parameter("query", searchParam)
            parameter("resources", rootEntityType.searchResource)
        } else {
            parameter("offset", start)
            parameter("sort", sortKey)
        }
        additionalParams.forEach {
            parameter(it.key, it.value)
        }
    }
}
