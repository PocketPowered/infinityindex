package com.wongislandd.infinityindex.models.network

import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.networking.models.NetworkImage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkEvent(
    val id: Int? = null,
    val name: String? = null,
    val deck: String? = null,
    val description: String? = null,
    @SerialName("date_last_updated") val dateLastUpdated: String? = null,
    val image: NetworkImage? = null,
    val publisher: NetworkSummary? = null,
    @SerialName("count_of_issue_appearances") val countOfIssueAppearances: Int? = null,
    @SerialName("first_appeared_in_issue") val firstAppearedInIssue: NetworkSummary? = null,
    val issues: List<NetworkSummary>? = null,
    @SerialName("site_detail_url") val siteDetailUrl: String? = null
)
