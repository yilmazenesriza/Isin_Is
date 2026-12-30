# Isin Is (İşin İş)

Job-listing aggregator and rule-based matching engine for Turkey. It collects public-sector and private-sector job announcements from several Turkish sources, compares each one against a candidate profile (KPSS, department, age, city, driving licence, skills, and more), and explains why a listing fits.

![Java 21](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot-3.5.16-6DB33F?logo=springboot&logoColor=white)
![React 19](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![TypeScript 5](https://img.shields.io/badge/TypeScript-5.8-3178C6?logo=typescript&logoColor=white)
![Vite 6](https://img.shields.io/badge/Vite-6-646CFF?logo=vite&logoColor=white)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)

> **Disclaimer:** This is not an official government or employer service. Requirements are extracted from announcement text by heuristics and can be wrong. Always verify the original announcement before applying.

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Technologies & Tools](#2-technologies--tools)
3. [Features](#3-features)
4. [Architecture](#4-architecture)
5. [Project Structure](#5-project-structure)
6. [Installation & Setup](#6-installation--setup)
7. [Configuration](#7-configuration)
8. [Running the Application](#8-running-the-application)
9. [API Documentation](#9-api-documentation)
10. [Screenshots / Demo](#10-screenshots--demo)
11. [Future Improvements](#11-future-improvements)
12. [License](#12-license)

## 1. Project Overview

Finding a suitable job in Turkey, especially a public-sector position, means reading many announcements published in different places (Kariyer Kapısı, Kamu İlan, ilan.gov.tr, the Official Gazette, İŞKUR, municipality announcements, and private job boards). Each announcement states its own conditions: KPSS score, accepted departments, age limit, driving licence, language exam, and so on.

Isin Is automates that screening:

- It **collects** listings from nine sources, in parallel, on demand and on an hourly background schedule.
- It **matches** each listing against one saved candidate profile using explicit, explainable rules.
- It **shows the reasons** behind every match (for example "KPSS requires at least 80, your score is 80") and flags listings whose conditions need a manual check.
- It **merges duplicates** of the same announcement published on several sources and links to all of them.

The user interface and the generated match explanations are in **Turkish**. This README and the source code are in English.

## 2. Technologies & Tools

| Category | Technology | Notes |
|---|---|---|
| Backend language | Java 21 | `java.version` in `backend/pom.xml` |
| Backend framework | Spring Boot 3.5.16 | `web`, `data-jpa`, `validation` starters; scheduling enabled |
| Persistence | Spring Data JPA / Hibernate | Schema generated with `ddl-auto: update`; JSON (`jsonb`) columns for list fields |
| Database | PostgreSQL | PostgreSQL 16 is used in this README's examples; driver `org.postgresql` |
| HTML parsing | jsoup 1.18.1 | Scraping of HTML sources |
| PDF parsing | Apache PDFBox 3.0.3 | Text extraction from PDF announcements |
| HTTP client | `java.net.http.HttpClient` | Custom `PageClient` with cookie handling |
| Testing (backend) | JUnit via `spring-boot-starter-test` | Unit tests for `CriteriaMatcher` and `Cities` |
| Build tool (backend) | Apache Maven | No Maven wrapper in the repository |
| Frontend language | TypeScript 5.8 | `strict` mode |
| Frontend framework | React 19 | Function components and hooks |
| Frontend routing | React Router 7 | Client-side routing |
| Frontend tooling | Vite 6 | Dev server on port 15173 with `/api` proxy |
| Web server | Nginx 1.27 (Alpine) | Serves the SPA and proxies `/api/` to the backend |
| Containerization | Docker | One Dockerfile each for `backend` and `frontend` (multi-stage) |

## 3. Features

### Candidate profile

- Single profile form covering identity, city and preferred cities, education level, department, university, graduation year, KPSS scores (P1, P2, P3, P93, P94), YDS and ALES scores, driving licence classes, occupations, experience, skills, programming languages, and free keywords.
- Search target: `KAMU` (public), `OZEL` (private), or `HER_IKISI` (both). The target decides which sources are queried.
- Server-side validation (score ranges, experience years, birth date, graduation year, allowed licence classes, list size limits).

### Data sources

| Source | Public sector | Private sector | Included in hourly catalog crawl |
|---|:-:|:-:|:-:|
| Kariyer Kapısı (`KARIYER_KAPISI`) | Yes | No | Yes |
| Kamu İlan (`KAMUILAN`) | Yes | No | Yes |
| ilan.gov.tr (`ILAN_GOV`) | Yes | No | Yes |
| Resmî Gazete (`RESMI_GAZETE`) | Yes | No | Yes |
| ÇŞB Yerel Yönetimler (`CSB_YEREL`) | Yes | No | Yes |
| TÜBİTAK Kariyer (`TUBITAK`) | Yes | No | Yes |
| İŞKUR (`ISKUR`) | Yes | Yes | Yes |
| LinkedIn, public guest search (`LINKEDIN`) | No | Yes | No |
| Kariyer.net (`KARIYER_NET`) | No | Yes | No |

Kamu İlan listings only carry a title and organisation, so the real conditions live in the announcement PDF. For each query the source downloads these PDFs (up to 70 per run, 6 in parallel, within a 32-second budget), reads the first pages with PDFBox, and caches the text so later queries are faster. Announcements whose PDF is a scanned image have no text layer and are matched on title only.

To avoid false positives from long documents, the word ilgisayar only counts toward a department or occupation match when it is part of a role or field name (for example *bilgisayar mühendisi* or *bilgisayar işletmeni*), not in phrases such as *bilgisayar çıktısı*.

### Matching engine (`CriteriaMatcher`)

- Evaluates a listing's text against the profile and produces a score (capped at 100) and a list of reasons.
- Criteria include department, occupation/title, programming languages and skills, KPSS minimum score, YDS requirement, driving licence, age limit, education level, minimum experience, and preferred city. A gender mention in the listing is flagged for manual check and is not used to exclude a candidate.
- A listing is shown when its score is at least 28 and it has at least one reason.
- Verdict is `UYGUN` (suitable) or `KONTROL` (needs a manual check, for example an unmet or unverifiable requirement such as a licence).
- Turkish-aware text normalization, city normalization, and date parsing.

### Aggregation

- All applicable sources are queried in parallel, with a 50-second timeout per source on manual queries.
- Per-source result report: status (`TAMAM`, `HATA`, `ATLANDI`), number of listings read, number matched, and a message.
- Duplicate detection across sources (`ListingIdentity`): the same announcement from several sources is shown once, with links to every place it was published.
- Each manual query replaces the previous match list for the profile. Every match carries a `fresh` flag that is `true` when it was created by the latest query run.
- Background catalog crawl once per hour for public-sector-capable sources, stored in the database.

### Web interface

- **Profile** page: profile form with searchable chips and suggestion lists.
- **Query** page: run a scan and review per-source results.
- **Matches** page: filter by city, sector, and source, and search by institution, title, or city.
- **Match detail** page: score, verdict, dates, remaining days to the deadline, per-criterion explanation, links to all publication sources.

## 4. Architecture

A single-page application talks to a layered Spring Boot REST backend through an Nginx reverse proxy. Listings and matches are stored in PostgreSQL.

```mermaid
flowchart LR
    User([Browser]) --> Nginx["Nginx<br/>SPA + /api proxy"]
    Nginx -->|"/api/*"| Web

    subgraph Backend["Backend (Spring Boot)"]
        Web["Controllers<br/>Profile / Query / Match"]
        QS["QueryService"]
        PS["ProfileService"]
        MS["MatchStore"]
        CM["CriteriaMatcher"]
        CI["CatalogIngestService<br/>@Scheduled hourly"]
        Src["ListingSource implementations<br/>9 scrapers / API clients"]
        Repo["Spring Data JPA repositories"]

        Web --> PS
        Web --> QS
        Web --> Repo
        QS --> PS
        QS --> Src
        QS --> MS
        MS --> CM
        MS --> Repo
        CI --> Src
        CI --> Repo
        PS --> Repo
    end

    Repo --> DB[("PostgreSQL")]
    Src --> Ext["Public job sites<br/>and announcement APIs"]
```

### Layers and modules

| Package | Responsibility |
|---|---|
| `web` | REST controllers, request/response records, global error handling (`ApiErrors`) |
| `profile` | Profile validation, cleaning, and persistence (`ProfileService`) |
| `query` | Query orchestration (`QueryService`), match persistence (`MatchStore`), cross-source duplicate identity (`ListingIdentity`) |
| `match` | Rule engine: `CriteriaMatcher`, `Decision`, `Reason` |
| `source` | One `ListingSource` implementation per data source, plus `PageClient`, `PdfText`, `SearchTerms` |
| `catalog` | Hourly background crawl and upsert of postings (`CatalogIngestService`) |
| `domain` / `repo` | JPA entities (`Profile`, `JobPosting`, `JobMatch`, `MatchReason`, `QueryRun`) and repositories |
| `text` | Turkish text helpers: `TextKit`, `Cities`, `TurkishDates` |
| `config` | CORS configuration |

### Query flow

1. `POST /api/queries` loads the profile and rejects it if it has no matching signal.
2. Every source enabled for the profile's target is fetched in parallel.
3. Fetched jobs are de-duplicated and upserted as `JobPosting` rows; postings seen within the last 10 days (for example from the hourly crawl) are included.
4. `CriteriaMatcher` evaluates each posting; listed results are stored as `JobMatch` rows with their reasons.
5. A `QueryRun` with the per-source report is saved and returned.

The application is designed for a **single profile** (the first stored profile is used) and has no authentication.

## 5. Project Structure

```text
Isin_Is/
├── backend/
│   ├── Dockerfile                          # Multi-stage build (Maven -> JRE 21)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/isininis/
│       │   │   ├── IsinIsApplication.java
│       │   │   ├── catalog/                # CatalogIngestService (hourly crawl)
│       │   │   ├── config/                 # WebConfig (CORS)
│       │   │   ├── domain/                 # JPA entities and enums
│       │   │   ├── match/                  # CriteriaMatcher, Decision, Reason
│       │   │   ├── profile/                # ProfileService
│       │   │   ├── query/                  # QueryService, MatchStore, ListingIdentity
│       │   │   ├── repo/                   # Spring Data repositories
│       │   │   ├── source/                 # 9 ListingSource implementations + helpers
│       │   │   ├── text/                   # Cities, TextKit, TurkishDates
│       │   │   └── web/                    # Controllers, DTO records, ApiErrors
│       │   └── resources/application.yml
│       └── test/java/com/isininis/
│           ├── match/CriteriaMatcherTest.java
│           └── text/CitiesTest.java
├── frontend/
│   ├── Dockerfile                          # Multi-stage build (Node 22 -> Nginx)
│   ├── nginx.conf                          # SPA fallback + /api proxy to host "backend"
│   ├── index.html
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts                      # Dev server :15173, /api proxy to :18080
│   └── src/
│       ├── main.tsx, App.tsx               # Entry point and routes
│       ├── api.ts, types.ts                # API client and shared types
│       ├── catalog.ts, days.ts             # Static lists and deadline helper
│       ├── components/                     # Shell, JobCard, EvaluationPanel
│       ├── pages/                          # ProfilePage, QueryPage, JobsPage, MatchPage
│       └── styles.css
├── docs/screenshots/                       # Images used in this README
├── docker-compose.yml                      # db + backend + frontend
├── .gitignore
└── README.md
```

> `backend/target/`, `frontend/node_modules/`, and `frontend/dist/` are build outputs excluded by `.gitignore`.

## 6. Installation & Setup

### Prerequisites

| Requirement | Version | Needed for |
|---|---|---|
| Docker | Recent | Docker setup and the PostgreSQL container |
| JDK | 21 or newer | Local backend development |
| Apache Maven | 3.9+ | Local backend development |
| Node.js and npm | Node 22 recommended (used by `frontend/Dockerfile`) | Local frontend development |

Outbound internet access is required because the application reads public third-party websites.

### Clone

```bash
git clone <your-repository-url>
cd Isin_Is
```

### Install dependencies (local development)

```bash
cd frontend
npm ci
```

Backend dependencies are resolved by Maven on the first build.

If you only use Docker Compose (Option A below), no local Java or Node installation is needed.

## 7. Configuration

The backend reads `backend/src/main/resources/application.yml`. No API keys or secrets are required. Environment variables override the defaults:

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:55432/isinis` | JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `isinis` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `isinis` | Database password |
| `SERVER_PORT` | `8080` | Standard Spring Boot override for `server.port` |
| `FRONTEND_PORT` | `8081` | Docker Compose only: host port for the web UI |
| `WORKFLOW_URL` | `http://localhost` | Docker Compose only: Workflow app URL baked into the frontend |
| `SSO_SECRET` | `local-shared-sso-secret-change-me-32b` | Shared secret for the single login ticket used with Workflow; must match Workflow |
| `PUBLIC_URL` | `http://localhost:8081` | Public site URL used in password-reset links |
| `MAIL_HOST` | `srvm06.trwww.com` | SMTP host for password-reset mail |
| `MAIL_PORT` | `465` | SMTP SSL port |
| `MAIL_USERNAME` | `isinis@isinis.com.tr` | SMTP username |
| `MAIL_PASSWORD` | empty | SMTP password; required before reset mail can be sent |
| `MAIL_FROM` | `isinis@isinis.com.tr` | From address for password-reset mail |
| `SIGNUP_NOTIFY_TO` | `yilmazenesriza@gmail.com` | Address that receives a notice when a new account is created |
| `GOOGLE_CLIENT_ID` | empty | Google OAuth client id; login button works after this and the secret are set |
| `GOOGLE_CLIENT_SECRET` | empty | Google OAuth client secret |

Catalog crawl properties (milliseconds), overridable with standard Spring mechanisms such as `ISINIS_CATALOG_DELAY_MS`:

| Property | Default | Description |
|---|---|---|
| `isinis.catalog.delay-ms` | `3600000` | Delay between crawls (1 hour) |
| `isinis.catalog.initial-delay-ms` | `90000` | Delay before the first crawl after start |

The repository contains no `.env` file and none is read. Example values for a local run (development credentials only; change them for any shared environment):

```bash
# Linux / macOS
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/isinis
export SPRING_DATASOURCE_USERNAME=isinis
export SPRING_DATASOURCE_PASSWORD=change-me
export SERVER_PORT=18080
```

```powershell
# Windows PowerShell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:55432/isinis"
$env:SPRING_DATASOURCE_USERNAME = "isinis"
$env:SPRING_DATASOURCE_PASSWORD = "change-me"
$env:SERVER_PORT = "18080"
```

> Local development note: the Vite dev server proxies `/api` to `http://localhost:18080` and the backend CORS configuration only allows `http://localhost:15173` and `http://127.0.0.1:15173`. The backend default port is `8080`, so set `SERVER_PORT=18080` when running it locally with the Vite dev server.

## 8. Running the Application

### Option A: Docker Compose (recommended)

Builds and starts PostgreSQL, the backend, and the Nginx-served frontend:

```bash
docker compose up -d --build
```

Open http://localhost:8081 (change the host port with `FRONTEND_PORT`, for example `FRONTEND_PORT=9000 docker compose up -d`). The API is available through the same origin at `http://localhost:8081/api`. The backend and database ports are not published to the host.

Useful commands:

```bash
docker compose logs -f backend    # follow backend logs
docker compose down               # stop (keeps the database volume)
docker compose down -v            # stop and delete the database volume
```

> `frontend/nginx.conf` forwards the browser's `Host` header (`proxy_set_header Host $http_host`). Without it the backend's CORS check rejects same-origin `POST`/`PUT` requests with `403 Invalid CORS request`, which the UI shows as "İstek tamamlanamadı."

> The first build downloads Maven and npm dependencies and can take a few minutes. If the port is already allocated, another container or process is using it; pick a different `FRONTEND_PORT`.
### Option B: Local development

1. Start PostgreSQL on port `55432` (the default expected by `application.yml`):

   ```bash
   docker run -d --name isinis-db -p 55432:5432 -e POSTGRES_DB=isinis -e POSTGRES_USER=isinis -e POSTGRES_PASSWORD=isinis postgres:16-alpine
   ```

2. Start the backend on port `18080` (see [Configuration](#7-configuration) for setting `SERVER_PORT`):

   ```bash
   cd backend
   mvn spring-boot:run
   ```

3. In a second terminal, start the frontend:

   ```bash
   cd frontend
   npm run dev
   ```

4. Open http://localhost:15173.

### Tests and builds

```bash
# Backend tests
cd backend && mvn test

# Backend JAR -> backend/target/isin-is-backend.jar
cd backend && mvn -DskipTests package

# Frontend type check + production bundle -> frontend/dist
cd frontend && npm run build
```

> The first catalog crawl starts about 90 seconds after the backend starts. A manual query from the UI does not depend on it.

## 9. API Documentation

Base path: `/api`. The examples below use the Docker Compose address `http://localhost:8081`; when running locally (Option B) use `http://localhost:18080` instead. All endpoints exchange JSON and are unauthenticated. Errors are returned as `{ "message": "..." }` (in Turkish): `400` for invalid input or unknown identifiers, `500` for unexpected failures.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/profile` | Get the current profile (an empty default profile if none is saved) |
| PUT | `/api/profile` | Create or update the profile |
| POST | `/api/queries` | Fetch all applicable sources, match, and store results |
| GET | `/api/queries/latest` | Latest query run (`204 No Content` if none) |
| GET | `/api/matches` | List matches, highest score first |
| GET | `/api/matches/{id}` | Get one match |
| GET | `/api/open?url=...` | Open a Kamu İlan (`kamuilan.sbb.gov.tr`) announcement PDF through the backend |

### Merkezi atama preference list

Signed-in members keep their preference list in the `merkezi_preference_lists` table, one row per account and guide. Guests keep it in `localStorage` (`isinis-merkezi-list`); it is merged into the account the next time they open `/merkezi-atama` signed in.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/merkezi-atama/tercihler` | The member's list and its `revision` |
| PUT | `/api/merkezi-atama/tercihler` | Replace the list (`account`, `codes`, `revision`); `409` with the current list if `revision` is stale |
| POST | `/api/merkezi-atama/tercihler/aktar` | Append browser-kept codes (`account`, `codes`) |

Lists left in `www.isinis.com.tr` storage before the `www` redirect are moved through `/tercih-aktar/`. This needs the exception in `deploy/nginx-www-tercih-aktar.conf` on the host Nginx.

### Profile

**`PUT /api/profile`**: request body fields (all optional unless noted):

| Field | Type | Notes |
|---|---|---|
| `fullName` | string | |
| `birthDate` | `YYYY-MM-DD` | Must be in the past and within roughly 80 years |
| `gender` | enum | `BELIRTILMEDI`, `KADIN`, `ERKEK` |
| `city`, `preferredCities` | string, string[] | |
| `educationLevel` | enum | `LISE`, `ONLISANS`, `LISANS`, `YUKSEK_LISANS`, `DOKTORA` (default `LISANS`) |
| `department`, `university` | string | |
| `graduationYear` | integer | 1970 to current year + 6 |
| `kpssP1`, `kpssP2`, `kpssP3`, `kpssOnlisans`, `kpssOrtaogretim`, `ydsScore`, `alesScore` | integer | 0 to 100 |
| `experienceYears` | integer | 0 to 50 |
| `experienceSummary` | string | Clipped to 1500 characters |
| `occupations`, `skills`, `programmingLanguages`, `keywords` | string[] | Cleaned and limited to 8, 20, 15, and 12 items respectively |
| `licenses` | string[] or null | Allowed: `A`, `B`, `BE`, `C`, `CE`, `D`, `D1`, `DE`, `G`. `null` = unknown, `[]` = no licence |
| `target` | enum | `KAMU`, `OZEL`, `HER_IKISI` (default) |

```bash
curl -X PUT http://localhost:8081/api/profile \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Demo User",
    "birthDate": "1998-05-10",
    "city": "Ankara",
    "preferredCities": ["Ankara", "İstanbul"],
    "educationLevel": "LISANS",
    "department": "Bilgisayar Mühendisliği",
    "kpssP3": 80,
    "occupations": ["Yazılım Geliştirme Uzmanı"],
    "programmingLanguages": ["Java"],
    "skills": ["Spring Boot"],
    "licenses": ["B"],
    "target": "HER_IKISI"
  }'
```

Response (`ready` is `true` for a saved profile that has at least one of: department, a KPSS score, occupation, skill, programming language, or keyword):

```json
{
  "id": 1,
  "fullName": "Demo User",
  "birthDate": "1998-05-10",
  "gender": "BELIRTILMEDI",
  "city": "Ankara",
  "preferredCities": ["Ankara", "İstanbul"],
  "educationLevel": "LISANS",
  "department": "Bilgisayar Mühendisliği",
  "university": "",
  "graduationYear": null,
  "kpssP1": null, "kpssP2": null, "kpssP3": 80,
  "kpssOnlisans": null, "kpssOrtaogretim": null,
  "experienceYears": null,
  "experienceSummary": "",
  "occupations": ["Yazılım Geliştirme Uzmanı"],
  "ydsScore": null, "alesScore": null,
  "licenses": ["B"],
  "skills": ["Spring Boot"],
  "programmingLanguages": ["Java"],
  "keywords": [],
  "target": "HER_IKISI",
  "ready": true
}
```

### Queries

**`POST /api/queries`** has no request body. It returns `400` with `{"message":"Önce profilini kaydet."}` if no profile exists, or if the profile has no usable signal (department, occupation, KPSS score, skill, programming language, or keyword). The request can take a minute or more because sources are read live.

Response (abridged and trimmed from a real run; messages are in Turkish):

```json
{
  "id": 1,
  "startedAt": "2026-12-16T17:13:13.486562600Z",
  "finishedAt": "2026-12-16T17:14:57.523466100Z",
  "status": "DONE",
  "newMatchCount": 83,
  "totalMatchCount": 83,
  "sources": [
    {
      "source": "KARIYER_KAPISI",
      "status": "TAMAM",
      "fetched": 43,
      "matched": 12,
      "message": "Kariyer Kapısı'nda 43 aktif ilan okundu. ..."
    },
    {
      "source": "ISKUR",
      "status": "HATA",
      "fetched": 0,
      "matched": 0,
      "message": "ISKUR yanıtı zaman aşımına uğradı."
    }
  ]
}
```

`status` (run): `RUNNING`, `DONE`, `FAILED`. Per-source `status`: `TAMAM`, `HATA`, `ATLANDI`.

### Matches

**`GET /api/matches`** query parameters:

| Parameter | Description |
|---|---|
| `source` | Optional. A source enum name (for example `KARIYER_KAPISI`, case-insensitive) |
| `sector` | Optional. `KAMU` or `OZEL` |

Response item (`summary` shortened here; the real value contains the announcement text):

```json
{
  "id": 4,
  "score": 100,
  "verdict": "UYGUN",
  "fresh": true,
  "createdAt": "2026-12-16T17:14:50.798427Z",
  "lastSeenAt": "2026-12-16T17:14:50.798427Z",
  "job": {
    "id": 125,
    "source": "KARIYER_KAPISI",
    "title": "REKABET KURUMU BAŞKANLIĞI - REKABET UZMAN YARDIMCILIĞI GİRİŞ SINAVI",
    "organization": "REKABET KURUMU BAŞKANLIĞI",
    "city": "Ankara",
    "url": "https://kariyerkapisi.gov.tr/IlanDetay?i=...",
    "publishedAt": "2026-12-07",
    "deadline": "2026-12-21",
    "summary": "...",
    "sector": "KAMU",
    "municipality": false
  },
  "reasons": [
    { "code": "BOLUM", "label": "Bölüm", "detail": "İlan, «Bilgisayar Mühendisliği» bölümünle örtüşüyor." },
    { "code": "KPSS", "label": "KPSS", "detail": "KPSS en az 80 · puanın 80" }
  ],
  "publishedSources": [
    { "source": "KARIYER_KAPISI", "url": "https://kariyerkapisi.gov.tr/IlanDetay?i=..." }
  ]
}
```

`verdict` is `UYGUN` or `KONTROL`. `GET /api/matches/{id}` returns a single object of the same shape, or `400` with `{"message":"İlan kaydı bulunamadı."}` if the id does not exist.

### Source documents

**`GET /api/open?url=<url-encoded announcement link>`** exists because `kamuilan.sbb.gov.tr` answers announcement links with a 404 page unless the request carries a `Referer` from the site itself, which a browser clicking through from this app cannot send. The backend fetches the document with that header and streams the PDF back (`Content-Type: application/pdf`). The UI uses it automatically for Kamu İlan links.

Only `https://kamuilan.sbb.gov.tr/ilanDetay.aspx` is accepted; any other URL returns `400` with `{"message":"Bu adres bu uç nokta üzerinden açılamaz."}`. The same `400` shape is returned if the site does not answer with a PDF.

## 10. Screenshots / Demo

Screenshots were captured from a running instance using a fictitious demo profile and live public listings. The interface is in Turkish.

### Profile

![Profile form](docs/screenshots/profile.png)

### Query and per-source report

![Query page with per-source results](docs/screenshots/query.png)

### Matching listings

![List of matching job listings](docs/screenshots/matches.png)

### Match detail

![Match detail with per-criterion explanation](docs/screenshots/match-detail.png)

## 11. Future Improvements

These are suggestions based on gaps visible in the current code. None of them are implemented.

- **Source reliability:** the application scrapes third-party websites and unofficial endpoints, which can change or block requests without notice. In a verified local run, İŞKUR timed out and the TÜBİTAK source failed on TLS certificate validation (`PKIX path building failed`), so some sources may return no data in some environments. Per-source retries, diagnostics, and integration tests with recorded fixtures would help.
- **Terms of use:** review the terms and `robots.txt` of each source, and add polite rate limiting and caching.
- **Test coverage:** only `CriteriaMatcher` and `Cities` have tests. Source parsers, `ListingIdentity`, `MatchStore`, and the REST layer are untested.
- **Security and multi-user support:** the app assumes a single profile and has no authentication. Add accounts, per-user profiles, and stricter input validation (Bean Validation annotations are not used on `ProfileRequest`).
- **Database migrations:** replace Hibernate `ddl-auto: update` with Flyway or Liquibase.
- **Deployment:** publish an OpenAPI specification and add a production-oriented configuration (secrets handling, TLS termination).
- **Notifications:** alert users about new matches and approaching deadlines (not implemented).
- **Asynchronous queries:** `POST /api/queries` blocks until all sources finish; a job/status model would avoid long-running HTTP requests.
- **Observability:** add Spring Boot Actuator, health checks, and metrics.
- **Internationalization:** the UI and match explanations are Turkish only.
- **CI/CD:** add a pipeline for build, test, and image publishing.

## 12. License

No license file is present in this repository, so all rights are reserved by default. If you plan to open-source the project, add a `LICENSE` file. A permissive license such as MIT or Apache-2.0 is a common choice, but the decision belongs to the project owner.
