# HumanFind 🔍

An open-source Android OSINT person lookup app built with Kotlin, MVVM architecture, and Material Design 3.

---

## Features

- **Name Search** — GitHub profile search + DuckDuckGo web results
- **Email Search** — Gravatar profile lookup, Hunter.io verification, web search
- **Phone Search** — Numverify carrier & country info, web search
- **Username Search** — Checks 50+ sites (GitHub, Reddit, Twitter, TikTok, etc.) + web search
- **Settings** — Securely store API keys on-device via DataStore

---

## Architecture

```
com.humanfind/
├── data/
│   ├── api/           # Retrofit interfaces (GitHub, Hunter, Numverify, Gravatar)
│   ├── models/        # Data classes + SearchResult (Parcelable)
│   └── repository/    # SearchRepository (all search logic)
├── di/                # Hilt modules (NetworkModule, AppModule)
├── ui/
│   ├── home/          # HomeFragment — search input + type chips
│   ├── results/       # ResultsFragment + ResultsAdapter
│   ├── detail/        # DetailFragment — full result view
│   └── settings/      # SettingsFragment + SettingsViewModel
└── utils/             # PreferencesManager (DataStore)
```

**Stack:** Kotlin · MVVM · Hilt · Retrofit · OkHttp · Coroutines · Flow · Navigation · Material 3 · Jsoup · Glide · DataStore

---

## Setup

### 1. Clone & Open
```bash
git clone https://github.com/yourname/humanfind.git
```
Open in **Android Studio Hedgehog** or later.

### 2. Build
The app builds and runs immediately. Free/keyless sources work out of the box:
- ✅ GitHub API (no key needed)
- ✅ Gravatar (no key needed)
- ✅ Username scanner — 50+ sites (no key needed)
- ✅ DuckDuckGo web search (no key needed)

### 3. Add Optional API Keys (in-app Settings)
For full functionality, add free keys in **Settings → API Keys**:

| Service | What it unlocks | Get Free Key |
|---|---|---|
| **Hunter.io** | Email verification, score, source domains | [hunter.io](https://hunter.io) |
| **Numverify** | Phone carrier, country, line type | [numverify.com](https://numverify.com) |

Keys are stored **only on your device** using Jetpack DataStore — never transmitted anywhere.

---

## Data Sources

### Name Search
| Source | Data |
|---|---|
| GitHub | Matching public profiles, usernames, avatars |
| DuckDuckGo | Top 5 web results |

### Email Search
| Source | Data |
|---|---|
| Gravatar | Profile photo, bio, location, linked social accounts |
| Hunter.io | Validity score, MX records, disposable/webmail check |
| DuckDuckGo | Top 5 web results |

### Phone Search
| Source | Data |
|---|---|
| Numverify | Country, carrier, line type, international format |
| DuckDuckGo | Top 5 web results |

### Username Search
| Source | Data |
|---|---|
| GitHub | Full profile: bio, repos, followers, location |
| Username Scanner | HEAD-checks 50+ platforms across Social, Tech, Gaming, Music, Design, Academic categories |

---

## Username Sites Covered (50+)

GitHub, GitLab, Twitter/X, Instagram, Reddit, LinkedIn, TikTok, YouTube, Pinterest, Tumblr, Twitch, Steam, Spotify, SoundCloud, Bandcamp, Keybase, HackerNews, Dev.to, Medium, Hashnode, Substack, Flickr, 500px, Behance, Dribbble, ProductHunt, AngelList, Patreon, Ko-fi, Vimeo, Dailymotion, DockerHub, NPM, PyPI, Codeforces, LeetCode, HackerRank, Codecademy, Replit, Kaggle, ResearchGate, Academia.edu, Goodreads, Letterboxd, Last.fm, Wattpad, Quora, StackOverflow, About.me, Gravatar

---

## Requirements

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 34
- Minimum API 26 (Android 8.0)
- JDK 17

---

## Legal & Ethical Notice

HumanFind uses **only publicly available data**. It does not:
- Bypass any authentication
- Scrape sites that prohibit it
- Store or transmit any search data

**Use responsibly.** This tool is intended for:
- Self-lookup / verifying your own online footprint
- Security researchers and OSINT professionals
- Journalists investigating matters of public interest

Misuse to stalk, harass, or harm individuals may violate local laws (GDPR, CCPA, CFAA, etc.). You are solely responsible for how you use this app.

---

## Contributing

PRs welcome! Ideas for expansion:
- Add more username check sites
- Integrate Shodan, FullContact, or Pipl APIs
- Export results to PDF/CSV
- Dark mode support
- Search history

---

## License

MIT License — see [LICENSE](LICENSE) for details.
