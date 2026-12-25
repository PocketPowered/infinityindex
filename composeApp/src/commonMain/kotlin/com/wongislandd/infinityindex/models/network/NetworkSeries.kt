package com.wongislandd.infinityindex.models.network

import com.wongislandd.infinityindex.infra.networking.models.NetworkImage
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.networking.models.RoledNetworkSummary
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkSeries(
    val id: Int? = null,
    val name: String? = null,
    val deck: String? = null,
    val description: String? = null,
    @SerialName("start_year") val startYear: String? = null,
    @SerialName("count_of_issues") val countOfIssues: Int? = null,
    @SerialName("date_last_updated") val dateLastUpdated: String? = null,
    val image: NetworkImage? = null,
    val issues: List<NetworkSummary>? = null,
    val publisher: NetworkSummary? = null,
    @SerialName("first_issue") val firstIssue: NetworkSummary? = null,
    @SerialName("last_issue") val lastIssue: NetworkSummary? = null,
    @SerialName("person_credits") val personCredits: List<RoledNetworkSummary>? = null,
    @SerialName("site_detail_url") val siteDetailUrl: String? = null
)
