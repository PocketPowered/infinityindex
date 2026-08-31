package com.wongislandd.infinityindex.models.network

import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.networking.models.NetworkImage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkCreator(
    val id: Int? = null,
    val name: String? = null,
    val deck: String? = null,
    val description: String? = null,
    @SerialName("date_last_updated") val dateLastUpdated: String? = null,
    val image: NetworkImage? = null,
    @SerialName("count_of_issue_appearances") val countOfIssueAppearances: Int? = null,
    val country: String? = null,
    val hometown: String? = null,
    val website: String? = null,
    @SerialName("created_characters") val createdCharacters: List<NetworkSummary>? = null,
    @SerialName("issue_credits") val issueCredits: List<NetworkSummary>? = null,
    @SerialName("volume_credits") val volumeCredits: List<NetworkSummary>? = null,
    @SerialName("site_detail_url") val siteDetailUrl: String? = null
)
