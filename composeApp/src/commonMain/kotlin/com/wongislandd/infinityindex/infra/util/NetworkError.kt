package com.wongislandd.infinityindex.infra.util

enum class NetworkError(override val displayMessage: String) : Error {
    REQUEST_TIMEOUT("Request timed out"),
    UNAUTHORIZED("Unauthorized request"),
    NOT_FOUND("Resource not found"),
    CONFLICT("Network Conflict"),
    TOO_MANY_REQUESTS("Too many requests"),
    NO_INTERNET("No internet connection"),
    PAYLOAD_TOO_LARGE("Payload too large"),
    COMIC_VINE_API_RATE_LIMITED("Comic Vine API rate limit reached. Please try again later."),
    SERVER_ERROR("Internal Server Error"),
    COULD_NOT_CONTACT_DATA_SOURCE("Could not contact Comic Vine"),
    SERIALIZATION("Serialization Error"),
    UNKNOWN("Unknown error");
}
