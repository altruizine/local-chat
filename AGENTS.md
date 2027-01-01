## Agent skills

### Issue tracker

Issues and specs live as local Markdown files under `.scratch/`. See
`docs/agents/issue-tracker.md`.

### Triage labels

Default canonical labels (`needs-triage`, `needs-info`,
`ready-for-agent`, `ready-for-human`, `wontfix`). See
`docs/agents/triage-labels.md`.

### Domain docs

Single-context repo: `CONTEXT.md` and `docs/adr/` at the root. See
`docs/agents/domain.md`.

## Local git workflow

Tracked workflow files (`AGENTS.md`, `docs/agents/`, `.flowing.toml`,
`.githooks/`, `.scratch/`) live only on `main`, the local integration
branch. They must never appear in upstream pull requests.

- `main` tracks `origin/main` and holds the local setup and shared
  `.scratch/` ticket queue. Do not open PRs from `main`.
- Create every PR branch fresh from `upstream/main` with
  `tools/new-worktree <branch>` from the primary checkout. It fetches
  `upstream`, creates the branch and worktree at `.worktrees/<slug>`
  inside the primary checkout, ensures `.worktrees/` is ignored locally
  through `.git/info/exclude`, and symlinks the local setup into the
  worktree as ignored files.
- Linked worktrees live under `.worktrees/` in the primary checkout. The
  `.worktrees/` directory is local-only and must never be added to the
  repository; the branch checked out inside a worktree is committed
  normally. Create worktrees only through `tools/new-worktree`.
- `tools/new-worktree` is not symlinked into feature worktrees. From a
  worktree, find the primary checkout path with
  `git worktree list --porcelain` (first `worktree` entry). Do not use
  plain `git worktree add` for PR branches: it bypasses the overlay
  symlinks and per-worktree excludes.
- After a PR merges or is abandoned, remove its worktree with
  `git worktree remove <path>` and delete its local branch with
  `git branch -D <branch>`.
- Never merge `main` into a PR branch. Merge PR branches into `main` for
  local integration builds.
- Before pushing or updating a PR branch, rebase it onto current
  upstream: `git fetch upstream && git rebase upstream/main`.
- Commit messages are validated by `.githooks/commit-msg` using the
  flowing policy in `.flowing.toml`: one subject line, exactly one blank
  line before any body, and body lines reflowed to 72 columns.
- Never `git add -f` or otherwise commit the symlinked overlay files on
  a PR branch. The overlay is ignored per worktree through
  `tools/worktree-overlay.exclude`; normal `git add` works on `main` for
  new tickets and setup files. Change `.scratch/` tickets through the
  shared symlink and commit those changes on `main`.
- `local.properties` is machine-specific and remains ignored.
