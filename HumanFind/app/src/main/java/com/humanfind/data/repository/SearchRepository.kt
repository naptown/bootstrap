package com.humanfind.data.repository

import android.util.Log
import com.humanfind.R
import com.humanfind.data.api.GitHubApi
import com.humanfind.data.api.GravatarApi
import com.humanfind.data.api.HunterApi
import com.humanfind.data.api.NumverifyApi
import com.humanfind.data.models.*
import com.humanfind.utils.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val gitHubApi: GitHubApi,
    private val hunterApi: HunterApi,
    private val numverifyApi: NumverifyApi,
    private val gravatarApi: GravatarApi,
    private val httpClient: OkHttpClient,
    private val preferencesManager: PreferencesManager
) {

    // ─── Name Search ─────────────────────────────────────────────────────────

    fun searchByName(name: String): Flow<List<SearchResult>> = flow {
        val results = mutableListOf<SearchResult>()

        coroutineScope {
            val githubDeferred = async { searchGitHubByName(name) }
            val duckDuckGoDeferred = async { searchDuckDuckGo(name) }

            results.add(githubDeferred.await())
            results.add(duckDuckGoDeferred.await())
        }

        emit(results)
    }.flowOn(Dispatchers.IO)

    // ─── Email Search ─────────────────────────────────────────────────────────

    fun searchByEmail(email: String): Flow<List<SearchResult>> = flow {
        val results = mutableListOf<SearchResult>()

        coroutineScope {
            val gravatarDeferred = async { searchGravatar(email) }
            val hunterDeferred = async { verifyEmailHunter(email) }
            val duckDuckGoDeferred = async { searchDuckDuckGo(email) }

            results.add(gravatarDeferred.await())
            results.add(hunterDeferred.await())
            results.add(duckDuckGoDeferred.await())
        }

        emit(results)
    }.flowOn(Dispatchers.IO)

    // ─── Phone Search ─────────────────────────────────────────────────────────

    fun searchByPhone(phone: String): Flow<List<SearchResult>> = flow {
        val results = mutableListOf<SearchResult>()

        coroutineScope {
            val numverifyDeferred = async { validatePhone(phone) }
            val duckDuckGoDeferred = async { searchDuckDuckGo(phone) }

            results.add(numverifyDeferred.await())
            results.add(duckDuckGoDeferred.await())
        }

        emit(results)
    }.flowOn(Dispatchers.IO)

    // ─── Username Search ──────────────────────────────────────────────────────

    fun searchByUsername(username: String): Flow<List<SearchResult>> = flow {
        val results = mutableListOf<SearchResult>()

        coroutineScope {
            val githubDeferred = async { searchGitHubByUsername(username) }
            val usernameCheckDeferred = async { checkUsernameAcrossSites(username) }

            results.add(githubDeferred.await())
            results.add(usernameCheckDeferred.await())
        }

        emit(results)
    }.flowOn(Dispatchers.IO)

    // ─── GitHub ───────────────────────────────────────────────────────────────

    private suspend fun searchGitHubByUsername(username: String): SearchResult {
        return try {
            val response = gitHubApi.getUserByUsername(username)
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                SearchResult(
                    source = "GitHub",
                    sourceIcon = R.drawable.ic_github,
                    status = ResultStatus.FOUND,
                    data = buildMap {
                        user.name?.let { put("Name", it) }
                        user.login?.let { put("Username", it) }
                        user.bio?.let { put("Bio", it) }
                        user.company?.let { put("Company", it) }
                        user.location?.let { put("Location", it) }
                        user.email?.let { put("Email", it) }
                        user.blog?.let { if (it.isNotBlank()) put("Website", it) }
                        user.public_repos?.let { put("Public Repos", it.toString()) }
                        user.followers?.let { put("Followers", it.toString()) }
                        user.twitter_username?.let { put("Twitter", "@$it") }
                    },
                    profileUrl = user.html_url,
                    avatarUrl = user.avatar_url
                )
            } else {
                SearchResult(
                    source = "GitHub",
                    sourceIcon = R.drawable.ic_github,
                    status = ResultStatus.NOT_FOUND,
                    data = mapOf("Info" to "No GitHub user found for this username")
                )
            }
        } catch (e: Exception) {
            errorResult("GitHub", R.drawable.ic_github, e)
        }
    }

    private suspend fun searchGitHubByName(name: String): SearchResult {
        return try {
            val response = gitHubApi.searchUsers(name)
            if (response.isSuccessful && response.body()?.items?.isNotEmpty() == true) {
                val users = response.body()!!.items!!
                val dataMap = mutableMapOf<String, String>()
                dataMap["Total Results"] = response.body()!!.total_count.toString()
                users.take(5).forEachIndexed { i, user ->
                    user.login?.let { dataMap["Profile ${i + 1}"] = it }
                }
                SearchResult(
                    source = "GitHub",
                    sourceIcon = R.drawable.ic_github,
                    status = ResultStatus.FOUND,
                    data = dataMap,
                    profileUrl = users.first().html_url,
                    avatarUrl = users.first().avatar_url
                )
            } else {
                SearchResult(
                    source = "GitHub",
                    sourceIcon = R.drawable.ic_github,
                    status = ResultStatus.NOT_FOUND,
                    data = mapOf("Info" to "No GitHub profiles found for this name")
                )
            }
        } catch (e: Exception) {
            errorResult("GitHub", R.drawable.ic_github, e)
        }
    }

    // ─── Gravatar ─────────────────────────────────────────────────────────────

    private suspend fun searchGravatar(email: String): SearchResult {
        return try {
            val hash = md5(email.trim().lowercase())
            val response = gravatarApi.getProfile(hash)
            if (response.isSuccessful && response.body()?.entry?.isNotEmpty() == true) {
                val entry = response.body()!!.entry!!.first()
                SearchResult(
                    source = "Gravatar",
                    sourceIcon = R.drawable.ic_gravatar,
                    status = ResultStatus.FOUND,
                    data = buildMap {
                        entry.displayName?.let { put("Display Name", it) }
                        entry.preferredUsername?.let { put("Username", it) }
                        entry.aboutMe?.let { put("About", it) }
                        entry.currentLocation?.let { put("Location", it) }
                        entry.accounts?.forEach { acc ->
                            acc.domain?.let { domain ->
                                acc.display?.let { display -> put(domain, display) }
                            }
                        }
                    },
                    profileUrl = entry.profileUrl,
                    avatarUrl = entry.thumbnailUrl
                )
            } else {
                SearchResult(
                    source = "Gravatar",
                    sourceIcon = R.drawable.ic_gravatar,
                    status = ResultStatus.NOT_FOUND,
                    data = mapOf("Info" to "No Gravatar profile linked to this email")
                )
            }
        } catch (e: Exception) {
            errorResult("Gravatar", R.drawable.ic_gravatar, e)
        }
    }

    // ─── Hunter.io ────────────────────────────────────────────────────────────

    private suspend fun verifyEmailHunter(email: String): SearchResult {
        val apiKey = preferencesManager.getHunterApiKey()
        if (apiKey.isBlank()) {
            return SearchResult(
                source = "Hunter.io",
                sourceIcon = R.drawable.ic_hunter,
                status = ResultStatus.ERROR,
                data = mapOf("Info" to "Hunter.io API key not set. Add it in Settings.")
            )
        }
        return try {
            val response = hunterApi.verifyEmail(email, apiKey)
            if (response.isSuccessful && response.body()?.data != null) {
                val data = response.body()!!.data!!
                SearchResult(
                    source = "Hunter.io",
                    sourceIcon = R.drawable.ic_hunter,
                    status = ResultStatus.FOUND,
                    data = buildMap {
                        put("Result", data.result ?: "Unknown")
                        put("Score", "${data.score ?: 0}/100")
                        put("Disposable", if (data.disposable == true) "Yes" else "No")
                        put("Webmail", if (data.webmail == true) "Yes" else "No")
                        put("MX Records", if (data.mx_records == true) "Valid" else "Invalid")
                        put("SMTP Valid", if (data.smtp_check == true) "Yes" else "No")
                        data.sources?.firstOrNull()?.domain?.let { put("Found On", it) }
                    }
                )
            } else {
                SearchResult(
                    source = "Hunter.io",
                    sourceIcon = R.drawable.ic_hunter,
                    status = ResultStatus.NOT_FOUND,
                    data = mapOf("Info" to "Could not verify email")
                )
            }
        } catch (e: Exception) {
            errorResult("Hunter.io", R.drawable.ic_hunter, e)
        }
    }

    // ─── Numverify ────────────────────────────────────────────────────────────

    private suspend fun validatePhone(phone: String): SearchResult {
        val apiKey = preferencesManager.getNumverifyApiKey()
        if (apiKey.isBlank()) {
            return SearchResult(
                source = "Numverify",
                sourceIcon = R.drawable.ic_phone,
                status = ResultStatus.ERROR,
                data = mapOf("Info" to "Numverify API key not set. Add it in Settings.")
            )
        }
        return try {
            val response = numverifyApi.validatePhone(phone, apiKey)
            if (response.isSuccessful && response.body()?.valid == true) {
                val data = response.body()!!
                SearchResult(
                    source = "Numverify",
                    sourceIcon = R.drawable.ic_phone,
                    status = ResultStatus.FOUND,
                    data = buildMap {
                        data.international_format?.let { put("International", it) }
                        data.local_format?.let { put("Local Format", it) }
                        data.country_name?.let { put("Country", it) }
                        data.location?.let { if (it.isNotBlank()) put("Region", it) }
                        data.carrier?.let { if (it.isNotBlank()) put("Carrier", it) }
                        data.line_type?.let { put("Line Type", it) }
                    }
                )
            } else {
                SearchResult(
                    source = "Numverify",
                    sourceIcon = R.drawable.ic_phone,
                    status = ResultStatus.NOT_FOUND,
                    data = mapOf("Info" to "Phone number invalid or not found")
                )
            }
        } catch (e: Exception) {
            errorResult("Numverify", R.drawable.ic_phone, e)
        }
    }

    // ─── Username Checker ─────────────────────────────────────────────────────

    private suspend fun checkUsernameAcrossSites(username: String): SearchResult {
        return try {
            val found = mutableListOf<String>()
            val notFound = mutableListOf<String>()

            coroutineScope {
                UsernameSites.sites.map { site ->
                    async {
                        val url = site.url.replace("{}", username)
                        try {
                            val request = Request.Builder()
                                .url(url)
                                .head()
                                .addHeader("User-Agent", "Mozilla/5.0 (compatible; HumanFind/1.0)")
                                .build()
                            val response = httpClient.newCall(request).execute()
                            val code = response.code
                            response.close()
                            if (code in 200..299) {
                                found.add("${site.name}: $url")
                            } else {
                                notFound.add(site.name)
                            }
                        } catch (e: Exception) {
                            notFound.add(site.name)
                        }
                    }
                }.awaitAll()
            }

            val dataMap = mutableMapOf<String, String>()
            dataMap["Found On"] = "${found.size} sites"
            found.take(20).forEachIndexed { i, entry ->
                dataMap["Site ${i + 1}"] = entry
            }

            SearchResult(
                source = "Username Scanner",
                sourceIcon = R.drawable.ic_username,
                status = if (found.isNotEmpty()) ResultStatus.FOUND else ResultStatus.NOT_FOUND,
                data = dataMap
            )
        } catch (e: Exception) {
            errorResult("Username Scanner", R.drawable.ic_username, e)
        }
    }

    // ─── DuckDuckGo Web Search ────────────────────────────────────────────────

    private suspend fun searchDuckDuckGo(query: String): SearchResult {
        return try {
            val encodedQuery = java.net.URLEncoder.encode("\"$query\"", "UTF-8")
            val url = "https://html.duckduckgo.com/html/?q=$encodedQuery"
            val doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (compatible; HumanFind/1.0)")
                .timeout(15000)
                .get()

            val results = doc.select(".result__body").take(5)
            if (results.isNotEmpty()) {
                val dataMap = mutableMapOf<String, String>()
                results.forEachIndexed { i, el ->
                    val title = el.select(".result__title").text()
                    val snippet = el.select(".result__snippet").text()
                    val link = el.select(".result__url").text()
                    if (title.isNotBlank()) {
                        dataMap["Result ${i + 1}"] = title
                        if (snippet.isNotBlank()) dataMap["Snippet ${i + 1}"] = snippet
                        if (link.isNotBlank()) dataMap["URL ${i + 1}"] = link
                    }
                }
                SearchResult(
                    source = "Web Search",
                    sourceIcon = R.drawable.ic_search,
                    status = ResultStatus.FOUND,
                    data = dataMap
                )
            } else {
                SearchResult(
                    source = "Web Search",
                    sourceIcon = R.drawable.ic_search,
                    status = ResultStatus.NOT_FOUND,
                    data = mapOf("Info" to "No web results found")
                )
            }
        } catch (e: Exception) {
            errorResult("Web Search", R.drawable.ic_search, e)
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun errorResult(source: String, icon: Int, e: Exception): SearchResult {
        Log.e("SearchRepository", "$source error: ${e.message}")
        return SearchResult(
            source = source,
            sourceIcon = icon,
            status = ResultStatus.ERROR,
            data = mapOf("Error" to (e.message ?: "Unknown error"))
        )
    }

    private fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        return md.digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}
