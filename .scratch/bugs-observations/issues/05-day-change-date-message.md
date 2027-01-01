# Insert a harness date message when a day changes

Status: resolved
Category: enhancement

Follow-up to `04-cold-prefills-in-long-conversations.md`. Once the
system prompt is made cache-stable, the model still needs current date
context for relative wording ("today", "latest", "last week") without
mutating earlier prompt tokens on every request.

## Proposal

When a user sends a message on a later calendar day than the
conversation's last known date, the harness should insert a generated
date message immediately before that user message in the persisted
conversation history. At the first user message of a new conversation,
insert one as well. The message is written once, persisted with the
conversation, and reused verbatim on all later requests, so it appends
to the cached prefix instead of rewriting it.

The generated message should state the date at the point it was created
in the device's local timezone, for example
`Today is Friday, 1 January 2027.` It is app-generated context, not a
user-authored or assistant message, and should be marked so the UI can
render it distinctly or not as a normal chat bubble.

## Why this shape works

- Existing history tokens stay untouched across requests; the date
  message is only appended at the current end of the transcript when the
  day actually changes.
- Because the message is persisted with fixed text, retries, reloads,
  regenerate, and later turns all render the same prefix.
- A day boundary is the only time the injected date can change; within a
  day no new date message is needed. Precise current time remains
  available through the existing `get_current_time` tool.
- Tool search result dates continue to be stamped as they are today.

## Questions to settle during implementation

- Wire role/representation: reuse `ChatRole.System` with a marker flag
  or add a dedicated harness role/message kind. `buildRequestMessages`
  currently filters every stored `ChatRole.System` row, so whichever
  representation is chosen must survive mapping into the request while
  still preventing duplicate personal system prompts.
- Visibility: render as a subtle day divider / system note or keep out
  of the visible chat list, and decide whether Markdown export includes
  it.
- Scope: preserve today's gating so date context appears when tools are
  enabled, or emit for all conversations. If gated, handle enabling
  tools mid-day without duplicating or mutating earlier history.
- First message of a new conversation always counts as a new day unless
  the conversation already has a date message.

## Agent Brief

**Category:** enhancement
**Summary:** Persist a harness-generated date message before the first user message of each new day so date context stays in append-only history

**Current behavior:**

Date/time context is currently prepended to the system prompt on every
request whenever tools are enabled, changing the prompt prefix every
minute and invalidating the KV cache (see
`04-cold-prefills-in-long-conversations.md`). There is no persisted
in-conversation representation of the current day.

**Desired behavior:**

When a user message is sent after the local calendar day has changed
relative to the conversation's last date marker (or on the first user
message of a conversation), the app inserts a persisted
harness-generated date message before that user message. The message
contains the local date at insertion time and never changes afterward.
Requests include these messages in chronological wire order so the model
sees the date context; no per-request timestamp is injected into the
system prompt. Within the same day, no extra date message is added. The
model still has access to precise time via `get_current_time`.

**Key interfaces:**

- `ChatViewModel.send` / `ChatRepository` — before inserting a new user
  message, check the conversation's last date marker against the current
  local date and insert a date message transactionally when needed.
- `ChatMessage` / `ChatRole` / `ChatEntities` / `ChatDao` — persist the
  generated message with a marker distinguishing it from user-authored
  messages.
- `buildRequestMessages` (`ChatRepository.kt`) — include persisted date
  messages in wire order before their associated user message while
  continuing to ignore legacy stored system rows and keep the personal
  system prompt single.
- Chat rendering / export paths — render or hide the marker
  consistently, and do not treat it as the first user message for
  auto-titling.
- Time source — inject or centralize the clock/date check so tests can
  cross midnight deterministically.

**Acceptance criteria:**

- [x] Starting a new conversation and sending a message inserts exactly
  one date message before the first user message.
- [x] Sending another message later the same local day inserts no new
  date message and leaves existing wire messages byte-identical.
- [x] Sending a message after local midnight inserts one date message
  between the prior history and the new user message; the earlier
  transcript prefix is unchanged and cache-reusable.
- [x] Reloading the conversation, retrying, regenerating, or sending
  later messages renders the persisted date messages with identical text
  and order.
- [x] The date message reaches the model in the request history without
  duplicating the personal system prompt, and legacy stored
  `ChatRole.System` rows remain filtered.
- [x] The date message is not treated as a user message for
  `autoTitleFromFirstMessage` or action rows, and UI/export behavior is
  covered by tests where applicable.
- [x] Tests cover first message, same-day message, next-day message,
  midnight crossing, persistence across reload, and repeated send/retry
  idempotency.
- [x] Existing unit tests pass.

**Out of scope:**

- Per-minute or per-request timestamp injection; precise time stays on
  the `get_current_time` tool.
- Removing the system-prompt timestamp itself (handled by ticket 04).
- Client-side context compaction or truncation.
- Changing tool definitions, search result date stamps, or title
  generation prompts beyond excluding harness messages.

Implemented in `f4d9c30`, merged into `main` in `cc57c5a`, and included
in upstream PR [#27](https://github.com/haydenkz/local-chat/pull/27).
