package com.wongislandd.infinityindex.infra.transformers

import com.wongislandd.infinityindex.infra.networking.models.DataContainer
import com.wongislandd.infinityindex.infra.networking.models.DataWrapper
import com.wongislandd.infinityindex.infra.networking.models.NetworkDataWrapper
import com.wongislandd.infinityindex.infra.util.Transformer
import com.wongislandd.infinityindex.infra.util.safeLet

abstract class DataWrapperTransformer<T, U : Any> :
    Transformer<NetworkDataWrapper<T>, DataWrapper<U>> {

    abstract fun itemTransformer(input: T): U?

    override fun transform(input: NetworkDataWrapper<T>): DataWrapper<U>? {
        val transformedResults: List<U> = input.results.orEmpty().mapNotNull(::itemTransformer)
        val dataContainer = DataContainer(
            offset = input.offset ?: 0,
            limit = input.limit ?: transformedResults.size,
            total = input.total ?: transformedResults.size,
            count = input.count ?: transformedResults.size,
            results = transformedResults
        )

        return safeLet(input.code, input.status) { code, status ->
            DataWrapper(
                code = code,
                status = status,
                data = dataContainer
            )
        }
    }
}
