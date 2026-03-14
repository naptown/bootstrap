package com.humanfind.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// ─── Search Types ───────────────────────────────────────────────────────────

enum class SearchType {
    NAME, PHONE, EMAIL, USERNAME
}

// ─── Unified Result Wrapper ──────────────────────────────────────────────────

@Parcelize
data class SearchResult(
    val source: String,
    val sourceIcon: Int,
    val status: ResultStatus,
    val data: Map<String, String>,
    val profileUrl: String? = null,
    val avatarUrl: String? = null,
    val rawJson: String? = null
) : Parcelable

enum class ResultStatus {
    FOUND, NOT_FOUND, ERROR, LOADING
}

// ─── GitHub Models ───────────────────────────────────────────────────────────

data class GitHubUser(
    val login: String?,
    val name: String?,
    val avatar_url: String?,
    val html_url: String?,
    val bio: String?,
    val company: String?,
    val blog: String?,
    val location: String?,
    val email: String?,
    val public_repos: Int?,
    val followers: Int?,
    val following: Int?,
    val created_at: String?,
    val twitter_username: String?
)

// ─── Hunter.io Models ────────────────────────────────────────────────────────

data class HunterEmailVerifyResponse(
    val data: HunterEmailData?
)

data class HunterEmailData(
    val result: String?,
    val score: Int?,
    val email: String?,
    val regexp: Boolean?,
    val gibberish: Boolean?,
    val disposable: Boolean?,
    val webmail: Boolean?,
    val mx_records: Boolean?,
    val smtp_server: Boolean?,
    val smtp_check: Boolean?,
    val accept_all: Boolean?,
    val block: Boolean?,
    val sources: List<HunterSource>?
)

data class HunterSource(
    val domain: String?,
    val uri: String?,
    val extracted_on: String?,
    val last_seen_on: String?,
    val still_on_page: Boolean?
)

// ─── Numverify Models ────────────────────────────────────────────────────────

data class NumverifyResponse(
    val valid: Boolean?,
    val number: String?,
    val local_format: String?,
    val international_format: String?,
    val country_prefix: String?,
    val country_code: String?,
    val country_name: String?,
    val location: String?,
    val carrier: String?,
    val line_type: String?
)

// ─── Gravatar Models ─────────────────────────────────────────────────────────

data class GravatarProfile(
    val entry: List<GravatarEntry>?
)

data class GravatarEntry(
    val id: String?,
    val hash: String?,
    val requestHash: String?,
    val profileUrl: String?,
    val preferredUsername: String?,
    val thumbnailUrl: String?,
    val displayName: String?,
    val aboutMe: String?,
    val currentLocation: String?,
    val emails: List<GravatarEmail>?,
    val urls: List<GravatarUrl>?,
    val accounts: List<GravatarAccount>?
)

data class GravatarEmail(
    val primary: String?,
    val value: String?
)

data class GravatarUrl(
    val value: String?,
    val title: String?
)

data class GravatarAccount(
    val domain: String?,
    val display: String?,
    val url: String?,
    val username: String?,
    val verified: Boolean?,
    val shortname: String?
)

// ─── Username Check Models ───────────────────────────────────────────────────

data class UsernameCheckResult(
    val site: String,
    val url: String,
    val found: Boolean,
    val category: String
)

// ─── DuckDuckGo Models ───────────────────────────────────────────────────────

data class DuckDuckGoResult(
    val title: String,
    val url: String,
    val snippet: String
)
