# 01 — Clean up unused runCatching warnings

**What to build:** remove the compiler warnings produced by ignoring the
result of `runCatching` blocks across remote generation, on-device
Python execution, chat UI/view-model, and settings tool code. The
behaviour of each failure path must remain unchanged.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] Compiling debug sources produces none of the "Unused return value
  of 'runCatching'" warnings.
- [ ] Each affected failure path preserves its existing behaviour.
- [ ] Existing unit tests pass.
- [ ] The change is focused enough to propose upstream without unrelated
  refactors.
