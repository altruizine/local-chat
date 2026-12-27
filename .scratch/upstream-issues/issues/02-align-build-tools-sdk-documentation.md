# 02 — Align documented Android build-tools requirements

**What to build:** make the documented and CI Android SDK requirements
match what the build actually needs. A fresh SDK set up from the README
currently causes Gradle to auto-install an additional build-tools
version beyond the one listed.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] A fresh Android SDK containing only the packages documented in the
  README can run `./gradlew testDebugUnitTest` without Gradle installing
  another build-tools version — either by pinning the build-tools
  version or by documenting the required version explicitly.
- [ ] The CI workflow explicitly installs every required SDK package.
- [ ] No application source or runtime behaviour changes.
- [ ] Existing unit tests pass.
