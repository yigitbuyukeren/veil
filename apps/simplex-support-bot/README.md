# SimpleX Support Bot

A business-address bot that triages incoming support chats, optionally runs them through Grok, and routes handoffs to a team group.

This standalone Node.js application has its own dependencies and release cycle. The [Veil Android build](../../docs/veil/ANDROID_BUILD.md) does not include this bot.

## Prerequisites

- Node.js 24 LTS recommended
- `GROK_API_KEY` env var (xAI) — optional; the bot runs without it
- For the PostgreSQL backend: Linux x86_64, `libpq5` installed on the host, and a reachable PostgreSQL server

## Install & build

```bash
cd apps/simplex-support-bot
npm ci
npm run build    # tsc
npm test         # unit tests with a mock chat client
```

The bot defaults to **SQLite**. Set `SIMPLEX_BACKEND=postgres` when starting the bot to select PostgreSQL. Restart the process to switch backends.

On first use, the SimpleX Node.js library downloads the native add-on and backend libraries from [SimpleX releases](https://github.com/simplex-chat/simplex-chat-libs/releases), verifies their SHA-256 digests and caches them. Back up existing bot databases before starting a new major version, as startup can apply migrations.

## Run

```bash
mkdir -p data    # state file lives here by default

# SQLite (default)
npm start -- --team-group "Support Team"

# PostgreSQL
SIMPLEX_BACKEND=postgres npm start -- --team-group "Support Team" \
             --pg-conn "$PG_CONN"
```

For the PostgreSQL example, supply the connection string in `PG_CONN` before launching.

## Flags

Run `npm start -- --help` for the auto-generated reference. Summary:

| Flag | Backend | Required | Default | Description |
|---|---|---|---|---|
| `--team-group` | both | yes | — | team group display name |
| `--state-file` | both | no | `./data/state.json` | path to bot state JSON |
| `--sqlite-file-prefix` | sqlite | no | `./data/simplex` | DB file prefix (creates `<prefix>_chat.db`, `<prefix>_agent.db`) |
| `--sqlite-key` | sqlite | no | (unencrypted) | SQLCipher encryption key |
| `--pg-conn` | postgres | yes | — | PostgreSQL connection string |
| `--pg-schema` | postgres | no | `simplex_v1` | schema prefix used for bot tables |
| `-a` / `--auto-add-team-members` | both | no | | comma-separated `ID:name` pairs (e.g. `1:Alice,2:Bob`) |
| `--timezone` | both | no | `UTC` | IANA zone for weekend detection |
| `--complete-hours` | both | no | `3` | auto-complete chats after N hours idle (`0` disables) |
| `--card-flush-seconds` | both | no | `300` | debounce card state writes |
| `--context-file` | both | required with `GROK_API_KEY` | | text file with Grok system context |
| `-h` / `--help` | both | no | | show usage and exit |

## Environment variables

| Var | Purpose |
|---|---|
| `GROK_API_KEY` | xAI API key; enables Grok replies |
| `SIMPLEX_BACKEND` | selects the runtime backend (`sqlite` or `postgres`), overriding `npm_config_simplex_backend` |

## Local development against unreleased lib changes

This package depends on `simplex-chat` from npm. Only link a local version compatible with the installed types and the 7.x event API. The Android project's upstream snapshot can be older.

```bash
# In packages/simplex-chat-nodejs
npm link

# In apps/simplex-support-bot
npm link simplex-chat
```

`npm unlink simplex-chat && npm install` reverts to the registry version.

## Troubleshooting

- **`--pg-conn is required when backend is postgres`** — PostgreSQL was selected without a connection string.
- **`libpq5` errors at startup** — install `libpq5` on the host (`apt install libpq5` on Debian/Ubuntu).
- **`ENOENT: no such file or directory, open './data/state.json'`** — the parent directory of `--state-file` must exist; `mkdir -p data` before starting.
- **Unexpected backend** — check `SIMPLEX_BACKEND` and any existing npm backend setting, then restart with the intended backend.
