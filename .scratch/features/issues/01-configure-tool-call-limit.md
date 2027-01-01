# 01 — Make the tool-call limit configurable

Status: needs-triage
Category: feature

Long research sessions often abort with a message similar to "Stopped
after 12 tool calls without a final answer." The assistant is currently
capped at a fixed number of tool-call iterations
(`MAX_TOOL_ITERATIONS = 12` in `ChatViewModel`), so multi-step research
tasks hit the cap before they can finish.

Users should be able to configure a higher number of tool calls,
including an option for unlimited tool calls.

## Current behavior

`ChatViewModel.runCompletion` loops while
`iterations < MAX_TOOL_ITERATIONS`, where `MAX_TOOL_ITERATIONS` is a
private constant set to `12`. Each iteration is one assistant response
that may request one or more tool calls. When the cap is reached, the
app makes one final request without tools; if that still produces no
answer, the chat shows
`Stopped after 12 tool calls without a final answer.` The number of tool
calls in a single iteration does not affect the cap — the limit is on
loop iterations, not individual tool invocations or parallel tool calls
within one iteration. The work log counts every individual `ToolCall`,
so a run with two parallel calls per iteration can show 24 executed tool
calls when the 12-iteration cap is reached. The error message calls the
limit "tool calls" even though it counts iterations.

There is no setting to change this value.

## Desired behavior

Allow the user to raise the limit and to disable it entirely.

## Open decisions

- Where the setting belongs (for example Settings → Tools or a chat
  generation setting) and how it is presented.
- Whether "unlimited" removes the cap or keeps a very large safety
  limit.
- Whether the limit counts assistant tool-calling iterations (current
  behavior: one pass counts once even if it requests several parallel
  tool calls) or individual tool invocations, and whether the
  user-facing error wording should match that unit.
- Whether the limit is global or per-conversation/per-model.
- What happens to the final no-tools fallback when unlimited is
  selected.

## Acceptance criteria

- [ ] The tool-call iteration limit can be configured to a higher value
  than the current default of 12.
- [ ] An unlimited option exists and lets long research sessions keep
  calling tools until the model produces a final answer or the user
  stops generation.
- [ ] The configured limit persists across app restarts.
- [ ] When a finite limit is reached, the existing fallback and
  user-facing error behavior remain clear and consistent.
