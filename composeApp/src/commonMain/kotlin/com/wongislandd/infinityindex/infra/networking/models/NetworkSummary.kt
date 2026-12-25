package com.wongislandd.infinityindex.infra.networking.models

import com.wongislandd.infinityindex.infra.util.EntityType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class EntityReference(
    val entityType: EntityType,
    val entityId: Int,
    val name: String,
    val imageUrl: String? = null
)

@Serializable
data class NetworkSummary(
    @SerialName("issue_number") val issueNumber: String? = null,
    val id: Int? = null,
    val name: String? = null,
    @SerialName("api_detail_url") val apiDetailUrl: String? = null,
    @SerialName("site_detail_url") val siteDetailUrl: String? = null,
    val resourceURI: String? = null,
    val image: NetworkImage? = null,
)

@Serializable
data class RoledNetworkSummary(
    val id: Int? = null,
    val name: String? = null,
    val role: String? = null,
    @SerialName("api_detail_url") val apiDetailUrl: String? = null,
    val resourceURI: String? = null,
    val image: NetworkImage? = null,
)

@Serializable
data class TypedNetworkSummary(
    val resourceURI: String?,
    val name: String?,
    val type: String?
)
