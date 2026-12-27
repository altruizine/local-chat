# Crash on multi-part SearXNG chat request

Status: needs-triage

The app eventually crashes when sending the following chat request:

```
What is SearXNG? Does it help get around rate limits for web search tools for agents? Can I run my own instance? Are there any open instances?
```

Depending on the state, it may leave a partial thinking trail behind in
the app. Reloading the app and sending `continue` in that chat crashes
the app again.

The left-behind state may even crash the app immediately when loading
that chat.

## Comments

Reproduced in a Robolectric Compose test: rendering any finished fenced
code block crashes with
`IllegalStateException: Horizontally scrollable component was measured with an infinity maximum width constraints`.

Cause: `MarkdownText.kt`'s `codeFenceComponent(highlight = true)` wraps
`MarkdownHighlightedCodeFence` in its own `horizontalScroll` `Box`, but
the markdown-renderer library's highlighted code fence already applies a
`horizontalScroll` internally. The nested scrollables pass unbounded
width to the inner one. Streaming tails avoid this because
`highlight = false` uses plain `Text`; the crash happens once the fence
closes (or when a persisted answer with a code block is loaded). The
SearXNG answer includes Docker/YAML code fences, which matches the
reported crash and left-behind states.
