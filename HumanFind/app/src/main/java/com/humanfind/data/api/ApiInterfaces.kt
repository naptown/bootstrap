package com.humanfind.data.api

import com.humanfind.data.models.*
import retrofit2.Response
import retrofit2.http.*

// ─── GitHub API ──────────────────────────────────────────────────────────────

interface GitHubApi {

    @GET("users/{username}")
    suspend fun getUserByUsername(
        @Path("username") username: String
    ): Response<GitHubUser>

    @GET("search/users")
    suspend fun searchUsers(
        @Query("q") query: String,
        @Query("per_page") perPage: Int = 5
    ): Response<GitHubSearchResponse>
}

data class GitHubSearchResponse(
    val total_count: Int?,
    val items: List<GitHubUser>?
)

// ─── Hunter.io API ───────────────────────────────────────────────────────────

interface HunterApi {

    @GET("email-verifier")
    suspend fun verifyEmail(
        @Query("email") email: String,
        @Query("api_key") apiKey: String
    ): Response<HunterEmailVerifyResponse>
}

// ─── Numverify API ───────────────────────────────────────────────────────────

interface NumverifyApi {

    @GET("validate")
    suspend fun validatePhone(
        @Query("number") number: String,
        @Query("access_key") accessKey: String
    ): Response<NumverifyResponse>
}

// ─── Gravatar API ────────────────────────────────────────────────────────────

interface GravatarApi {

    @GET("{hash}.json")
    suspend fun getProfile(
        @Path("hash") emailMd5Hash: String
    ): Response<GravatarProfile>
}
