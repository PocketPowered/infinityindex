package com.wongislandd.infinityindex.infra.util

enum class EntityType(
    val displayName: String,
    val key: String,
    val detailKey: String,
    val detailPrefix: String,
    val searchResource: String,
    val listFields: String
) {
    COMICS(
        "Comics",
        "issues",
        "issue",
        "4000",
        "issue",
        "id,name,issue_number,volume,cover_date,store_date,date_last_updated,deck,image,api_detail_url,site_detail_url"
    ),
    CHARACTERS(
        "Characters",
        "characters",
        "character",
        "4005",
        "character",
        "id,name,real_name,publisher,count_of_issue_appearances,date_last_updated,deck,image,api_detail_url,site_detail_url"
    ),
    CREATORS(
        "Creators",
        "people",
        "person",
        "4040",
        "person",
        "id,name,count_of_issue_appearances,date_last_updated,deck,image,api_detail_url,site_detail_url"
    ),
    EVENTS(
        "Story Arcs",
        "story_arcs",
        "story_arc",
        "4045",
        "story_arc",
        "id,name,publisher,count_of_issue_appearances,date_last_updated,deck,image,api_detail_url,site_detail_url"
    ),
    SERIES(
        "Series",
        "volumes",
        "volume",
        "4050",
        "volume",
        "id,name,start_year,count_of_issues,publisher,date_last_updated,deck,image,api_detail_url,site_detail_url"
    ),
    STORIES(
        "Stories",
        "teams",
        "team",
        "4060",
        "team",
        "id,name,date_last_updated,deck,image,api_detail_url,site_detail_url"
    ),
}
