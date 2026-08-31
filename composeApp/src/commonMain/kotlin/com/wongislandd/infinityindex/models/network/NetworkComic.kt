package com.wongislandd.infinityindex.models.network

import com.wongislandd.infinityindex.infra.networking.models.NetworkImage
import com.wongislandd.infinityindex.infra.networking.models.NetworkSummary
import com.wongislandd.infinityindex.infra.networking.models.RoledNetworkSummary
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkComic(
    val id: Int? = null,
    val name: String? = null,
    @SerialName("issue_number") val issueNumber: String? = null,
    val deck: String? = null,
    val description: String? = null,
    @SerialName("cover_date") val coverDate: String? = null,
    @SerialName("store_date") val storeDate: String? = null,
    @SerialName("date_last_updated") val dateLastUpdated: String? = null,
    val image: NetworkImage? = null,
    val volume: NetworkSummary? = null,
    @SerialName("person_credits") val personCredits: List<RoledNetworkSummary>? = null,
    @SerialName("character_credits") val characterCredits: List<NetworkSummary>? = null,
    @SerialName("team_credits") val teamCredits: List<NetworkSummary>? = null,
    @SerialName("story_arc_credits") val storyArcCredits: List<NetworkSummary>? = null,
    @SerialName("first_appearance_characters") val firstAppearanceCharacters: List<NetworkSummary>? = null,
    @SerialName("first_appearance_teams") val firstAppearanceTeams: List<NetworkSummary>? = null,
    @SerialName("first_appearance_concepts") val firstAppearanceConcepts: List<NetworkSummary>? = null,
    @SerialName("first_appearance_objects") val firstAppearanceObjects: List<NetworkSummary>? = null,
    @SerialName("first_appearance_locations") val firstAppearanceLocations: List<NetworkSummary>? = null,
    @SerialName("characters_died_in") val charactersDiedIn: List<NetworkSummary>? = null,
    @SerialName("teams_disbanded_in") val teamsDisbandedIn: List<NetworkSummary>? = null,
    @SerialName("site_detail_url") val siteDetailUrl: String? = null
)

// Kept for the still-compiled legacy story/detail helpers; Comic Vine issues do not use them.
@Serializable
data class NetworkTextObject(
    val type: String? = null,
    val language: String? = null,
    val text: String? = null
)

@Serializable
data class NetworkComicDate(
    val type: String? = null,
    val date: String? = null
)

@Serializable
data class NetworkComicPrice(
    val type: String? = null,
    val price: Float? = null
)


