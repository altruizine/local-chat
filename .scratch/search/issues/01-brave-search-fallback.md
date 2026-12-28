# 01 — Add Brave Search as a web-search fallback

**What to build:** when the built-in DuckDuckGo search strategy fails
(HTTP 202/CAPTCHA challenge or no results), and optionally when a
configured SearXNG endpoint fails, fall back to the Brave Search API
when the user has configured a Brave API key. The model-facing
`web_search` tool keeps its current name, description, and arguments;
backend selection stays internal to `WebSearchTool`.

**Blocked by:** None — can start immediately.

**Status:** needs-triage

## Context

`WebSearchTool` currently tries DuckDuckGo HTML, then DuckDuckGo Lite,
and returns a rate-limit error if both are challenged. Users who do not
self-host SearXNG have no reliable recovery path once DuckDuckGo
challenges the device. A Brave Search API key is a low-setup fallback
that avoids CAPTCHA handling entirely; its free tier has its own quota
(roughly 2,000 queries/month, 1 query/second), so it only complements
the existing strategy rather than replacing it.

## Scope

- Add a `braveApiKeyProvider: suspend () -> String = { "" }` constructor
  parameter to `WebSearchTool`, mirroring `searxngUrlProvider`. A blank
  key disables the Brave attempt.
- Add `searchBrave(key, query, maxResults)` calling
  `GET https://api.search.brave.com/res/v1/web/search` with the
  subscription token header and `Accept: application/json`, mapping
  `web.results[]` into the existing `SearchHit` type and reusing
  `formatHits`.
- Refactor backend selection so the attempts form an ordered chain
  (SearXNG if configured → DuckDuckGo HTML → DuckDuckGo Lite → Brave if
  configured), where each attempt can report failure and the chain
  continues to the next backend. Today a failing SearXNG request returns
  early without falling through; decide whether to include it in the
  chain.
- Store the Brave API key in `SettingsRepository`, ideally encrypted
  with the existing `AndroidKeystoreCipher` pattern used for server API
  keys rather than plaintext DataStore.
- Wire the key provider in `AppContainer` and expose the Brave key field
  plus a "Test Brave" check in the existing "Web search backend" card on
  `ToolsScreen`, following the SearXNG field and test flow in
  `ToolsViewModel`. Update the backend description text, the tools
  summary in `SettingsScreen`, and `README.md`.
- Add unit tests for Brave JSON parsing and for fallback ordering.

## Open decisions

- Whether a DuckDuckGo "no results" response should trigger the Brave
  fallback, or only an explicit block/HTTP error.
- Whether a failing SearXNG request should fall through to DuckDuckGo
  and Brave.
- Whether the Brave key must be encrypted at rest in this change or can
  follow up separately.

## Acceptance criteria

- [ ] Without a Brave key, search behaviour is unchanged.
- [ ] With a Brave key configured, a DuckDuckGo challenge (and, if
  decided in scope, a SearXNG failure or empty result) produces results
  from Brave instead of a rate-limit error.
- [ ] `web_search` results are formatted identically regardless of which
  backend answered.
- [ ] The key can be entered, saved, and tested from Settings → Tools.
- [ ] Brave JSON parsing and fallback ordering have unit tests.
