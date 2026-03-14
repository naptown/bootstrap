package com.humanfind.data.repository

data class UsernameSite(
    val name: String,
    val url: String,      // Use {} as placeholder for username
    val category: String
)

object UsernameSites {
    val sites = listOf(
        UsernameSite("GitHub", "https://github.com/{}", "Tech"),
        UsernameSite("GitLab", "https://gitlab.com/{}", "Tech"),
        UsernameSite("Twitter/X", "https://twitter.com/{}", "Social"),
        UsernameSite("Instagram", "https://www.instagram.com/{}/", "Social"),
        UsernameSite("Reddit", "https://www.reddit.com/user/{}", "Social"),
        UsernameSite("LinkedIn", "https://www.linkedin.com/in/{}", "Professional"),
        UsernameSite("TikTok", "https://www.tiktok.com/@{}", "Social"),
        UsernameSite("YouTube", "https://www.youtube.com/@{}", "Social"),
        UsernameSite("Pinterest", "https://www.pinterest.com/{}", "Social"),
        UsernameSite("Tumblr", "https://{}.tumblr.com", "Social"),
        UsernameSite("Twitch", "https://www.twitch.tv/{}", "Gaming"),
        UsernameSite("Steam", "https://steamcommunity.com/id/{}", "Gaming"),
        UsernameSite("Spotify", "https://open.spotify.com/user/{}", "Music"),
        UsernameSite("SoundCloud", "https://soundcloud.com/{}", "Music"),
        UsernameSite("Bandcamp", "https://{}.bandcamp.com", "Music"),
        UsernameSite("Keybase", "https://keybase.io/{}", "Tech"),
        UsernameSite("HackerNews", "https://news.ycombinator.com/user?id={}", "Tech"),
        UsernameSite("Dev.to", "https://dev.to/{}", "Tech"),
        UsernameSite("Medium", "https://medium.com/@{}", "Writing"),
        UsernameSite("Hashnode", "https://hashnode.com/@{}", "Writing"),
        UsernameSite("Substack", "https://{}.substack.com", "Writing"),
        UsernameSite("Flickr", "https://www.flickr.com/people/{}", "Photo"),
        UsernameSite("500px", "https://500px.com/p/{}", "Photo"),
        UsernameSite("Behance", "https://www.behance.net/{}", "Design"),
        UsernameSite("Dribbble", "https://dribbble.com/{}", "Design"),
        UsernameSite("ProductHunt", "https://www.producthunt.com/@{}", "Tech"),
        UsernameSite("AngelList", "https://angel.co/u/{}", "Professional"),
        UsernameSite("Patreon", "https://www.patreon.com/{}", "Creative"),
        UsernameSite("Ko-fi", "https://ko-fi.com/{}", "Creative"),
        UsernameSite("Vimeo", "https://vimeo.com/{}", "Video"),
        UsernameSite("Dailymotion", "https://www.dailymotion.com/{}", "Video"),
        UsernameSite("DockerHub", "https://hub.docker.com/u/{}", "Tech"),
        UsernameSite("NPM", "https://www.npmjs.com/~{}", "Tech"),
        UsernameSite("PyPI", "https://pypi.org/user/{}", "Tech"),
        UsernameSite("Codeforces", "https://codeforces.com/profile/{}", "Tech"),
        UsernameSite("LeetCode", "https://leetcode.com/{}", "Tech"),
        UsernameSite("HackerRank", "https://hackerrank.com/{}", "Tech"),
        UsernameSite("Codecademy", "https://www.codecademy.com/profiles/{}", "Tech"),
        UsernameSite("Replit", "https://replit.com/@{}", "Tech"),
        UsernameSite("Kaggle", "https://www.kaggle.com/{}", "Data"),
        UsernameSite("ResearchGate", "https://www.researchgate.net/profile/{}", "Academic"),
        UsernameSite("Academia.edu", "https://independent.academia.edu/{}", "Academic"),
        UsernameSite("Goodreads", "https://www.goodreads.com/{}", "Books"),
        UsernameSite("Letterboxd", "https://letterboxd.com/{}", "Movies"),
        UsernameSite("Last.fm", "https://www.last.fm/user/{}", "Music"),
        UsernameSite("Wattpad", "https://www.wattpad.com/user/{}", "Writing"),
        UsernameSite("Quora", "https://www.quora.com/profile/{}", "Q&A"),
        UsernameSite("StackOverflow", "https://stackoverflow.com/users/{}","Tech"),
        UsernameSite("About.me", "https://about.me/{}", "Personal"),
        UsernameSite("Gravatar", "https://gravatar.com/{}", "Personal")
    )
}
