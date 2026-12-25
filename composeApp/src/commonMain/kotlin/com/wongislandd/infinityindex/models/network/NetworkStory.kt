package com.wongislandd.infinityindex.models.network

import com.wongislandd.infinityindex.infra.networking.models.NetworkImage
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkStory(
    val id: Int? = null,
    val name: String? = null,
    val description: String? = null,
    val deck: String? = null,
    @SerialName("date_last_updated") val modified: String? = null,
    val image: NetworkImage? = null,
    val characters: List<NetworkSummary>? = null
)
