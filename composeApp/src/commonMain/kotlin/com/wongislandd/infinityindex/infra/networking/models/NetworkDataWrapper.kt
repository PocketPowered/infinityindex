package com.wongislandd.infinityindex.infra.networking.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkDataWrapper<T>(
    @SerialName("status_code") val code: Int?,
    @SerialName("error") val status: String?,
    @SerialName("number_of_total_results") val total: Int?,
    @SerialName("number_of_page_results") val count: Int?,
    val limit: Int?,
    val offset: Int?,
    val results: List<T>?
)

@Serializable
data class NetworkDetailWrapper<T>(
    @SerialName("status_code") val code: Int?,
    @SerialName("error") val status: String?,
    val results: T?
)
