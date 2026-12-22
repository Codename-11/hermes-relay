# Run core — how a run works in an app repo

Canonical, fleet-wide (installed by `~/bin/game-orchestration --fleet app`; don't hand-edit here).
Each repo's **run doc** adds only what is specific to that run: scope and milestones, the named bar
files, the rig table (gate, capture, deploy commands and paths), checkpoints and the paste-ready
prompts. The roster and routing are in `docs/agents/orchestration-roles.md`. Explicit owner rulings take precedence; run docs specialize scope and instruments. They do not
silently override shared operating controls. Record any owner-authorized exception and its scope.

## A Codex lead

A Codex lead always runs `gpt-6.3-astra` at high effort. It deploys Codex agents only.
Every art assignment, including 3D design and image generation, requires `gpt-6.3-astra`.
For other work, including routine scouting, the lead selects any adequate Codex model and
reasoning effort for the task; the `advisor` is pinned to `gpt-6.3-astra` at high. Assign by roster name and keep each role's duties and permissions.
A separate actor judges the maker's work. Record the selected model and effort before dispatch
and compare them with actual runtime evidence under routing rule 6.

## The loop

A piece is built, rendered or measured, and **judged blind against its bar**. If it loses, the judge
names every BLOCKING finding, ranked (the first is the biggest); the lead triages them and the maker
answers the ones its brief lists in one *changed* candidate (*Findings*, below). Nothing is
accepted on a maker's description of its own work. **Loop until the owner stops you**: a wave
boundary or a named owner checkpoint is the only place the run stops, and at a checkpoint the lead
stops, publishes and asks — it never decides on the owner's behalf, **except inside the night
protocol** (orchestration.md › Night protocol), where `advisor` decides provisionally in the owner's
place and the 08:00 morning report is the ask.

## Night waves — weekdays 00:00–08:00

`orchestration.md` › Night protocol overrides the checkpoint rule for that window: the lead takes
each decision to `advisor` (roles rule 11), logs the ruling, and keeps the loop running. At 08:00
the morning report carries the wave report of anything that ended overnight — the night's
decisions with their overturn lines, and at its top the hard stops (money, destructive operations,
legal, policy) whose work is waiting. Work running at 08:00 finishes to its boundary; new decisions then wait again.

## The bar — three kinds, never blended

1. **The spec** — the plan docs plus `DECISIONS.md`. **The code wins over prose** when they
   disagree: report the contradiction, don't silently "fix" either. `OWNER` decisions are never
   re-litigated without new evidence.
2. **Numbers** — the gate lines (`failed=0`, and `total` never shrinks): unit/integration tests,
   typecheck, lint, build, bundle size, API response shapes, migration dry-runs, query counts,
   performance and accessibility budgets. A number closes on the instrument's output, never on
   "looks fine".
3. **Pixels** — each screen or piece is judged against **one** reference: the bar screen, mock or
   concept the run doc's index names for it, at the viewport the run doc names. Never blend two
   references in one judgement. The artefact is a **capture from the real app**, not a mock of it.

**Reference material is third-party.** Read it to judge; never copy it into the project and never
ship it — that includes text, copy and numbers, not just images. Copying also corrupts the
judgement (a screen judged against the thing it was copied from always "wins"). Nothing user-facing
carries a reference product's name.

## Findings — what a judge reports, and what happens to it

Every judge — `design-director`, `wave-check`, a critic, a refuter, a verifier — reports in two
classes only. A judge asked for gaps nearly always finds some; this keeps that from becoming rework.

- **BLOCKING** — the artefact fails a bar line, shown. It carries all three: **the bar line**, quoted
  with its source (a plan/`DECISIONS` requirement, a gate or budget number, or — for pixels — the
  plate/reference id, the element on it and the property that differs); **the evidence** (capture +
  region, `file:line`, the gate's output line — a pixel gap must show at the run's viewing size, the
  device frame at 1:1; one seen only zoomed in is a NOTE); **the smallest change that closes it**. Missing any
  of the three, it is a NOTE, whatever its author called it.
- **NOTE** — everything else: polish, taste with no plate element behind it (labelled `taste`), a
  better idea, a risk with no failing case, a test for a case the bar does not name. Notes stay in
  the verdict file; they are never dispatched by default and never make a REJECT.

One verdict names **every** BLOCKING finding, ranked (first = biggest), so one fix round can
answer every one the lead keeps; it never pads the list — "no blocking findings" is a complete verdict, and APPROVE/PASS.
The hand-back carries the BLOCKING lines only. A blind critic's gap is triaged like any other, never
pasted into a brief verbatim: a difference the winner or plate shows can be cited, a remedy the
critic proposes on its own is a NOTE, and nothing from a replica split is dispatched.

**The lead triages every finding before anything is dispatched**, one line each in the run's
`findings.tsv` (run-artefacts dir, tab-separated: `id piece judge round class disposition reason`):
`fix` (BLOCKING, cited, reproduced — it goes into the one fix-round brief); `rejected` + reason —
`uncited` (no bar line, or the line does not say that), `not-reproduced`, `out-of-scope` (another
piece, a SETTLED or `OWNER` decision) or `late` (below); `overruled` (a `fix` the owner or
`design-director` later ruled against); `noted`; `note-dispatched` (a note briefed anyway, with the
reason). Rejected findings join the run's SETTLED list, so no later round re-raises them. The lead
never rejects a cited, reproduced BLOCKING finding on taste — a critic's goes to `design-director`,
a `design-director` one to the owner — and on `wave-check`'s findings the lead is the party judged,
so every one it rejects is listed in the wave report. The fix-round brief lists its `fix` findings
by id with their bar lines; the maker answers those and only those — no hardening, abstraction or
tests the bar does not ask for.

**A re-review reopens two things only:** each prior `fix` finding (closed or still open, with
evidence) and a regression the change introduced (cite the diff hunk or changed region, and the bar
line). A new finding on what the change did not touch is `late`: recorded, not blocking — unless it
fails a gate number or a stated requirement; then the lead promotes it (`fix`, reason
`late-promoted: …`) and it still counts as the judge's miss. A candidate regenerated wholesale has
changed in full. A REJECT counts toward the three-rejection rule only if one of its BLOCKING findings
survived triage.

**Measured every wave:** the wave report carries the `FINDINGS:` line of `game-orchestration findings
<ledger>`, whose table gives per judge: BLOCKING issued, held = `fix`, rejected by reason, late,
notes, notes dispatched (`round` is 1 for a first review, 2+ for a re-review). A judge held under 70% across 5+ BLOCKING findings is a policy finding: its next brief
quotes the rejected lines as what is not blocking; a second such wave goes to the owner.

**Validate before reporting.** Use the current wave's ledger, not a historical aggregate.
Run `game-orchestration findings <current-wave-ledger> --json` after each update and reconcile
its coverage against the review-receipt index. Invalid syntax or missing reviewed pieces means
INVALID/PARTIAL metrics; never a zero or trustworthy held rate. Closure and acceptance dimension
belong in linked evidence, not free-form class/disposition values. Migration of legacy ledgers:
`run-operations.md` > State and findings. A complete no-findings review needs an index entry.

**Nothing unmeasurable is dispatched.** Every piece in the wave plan, and the brief that makes it,
names its **instrument** (gate or harness command, critics workflow, or judge) and its **bar line**
(the exact requirement, number, or plate/reference + the elements it is judged on). Without both it
is not dispatched — the lead makes it measurable first (a `scout` writes the check, or the owner
names the plate) — and `wave-check` returns it UNMEASURABLE, a BLOCKING finding citing this rule.

## What a wave is

A wave **starts** with the lead's plan in the run-artefacts dir (`w<N>-plan.md`: *Verified at
dispatch · Wave · Open questions for wave-check · LIVE STATUS*) and a `wave-check` pass over it
**before any brief goes out**. Every piece in the plan names its instrument and its bar line
(*Findings*, above). Preflight the instrument before a large matrix; name implementation,
verification and release criteria separately (`run-operations.md` > Validation and acceptance).

A wave **ends** when all of this is true:

1. every live piece has its evidence — a gate line, a harness/benchmark JSON, or captures + critics,
   with `design-director`'s ruling on any disagreement;
2. every bead is closed with its evidence and verified by a different actor; the human tracker
   (GitHub issues) and the journal are updated, the lead has rewritten STATUS, **and the markdown
   tracker/digest is under 40k chars with no line over 2k** (`~/bin/gauntlet-tracker check
   <tracker…>`; over either, demote first — no COMPLETE claim on an oversize digest; send a progress/blocker report);
3. anything user-visible is **deployed and the served artifact verified**;
4. the models line and the `FINDINGS:` line are recorded (`game-orchestration --fleet app models
   <session-id>` for Claude or native Codex evidence under rule 6; `game-orchestration findings <ledger>`); every wave also carries the cost/coverage checkpoint from
   `run-operations.md` > Run ledger and cost checkpoint;
5. a **short wave report** is posted: what landed (shas), what was refuted, what is next.

**Restart safety:** keep the run's restart record current as things land — by default `w<N>-plan.md`
› LIVE STATUS plus the tracker; a run doc may name another source of truth. A restarted lead reads
that record, never the chat.

## Measurements

- **A number entering a brief must be re-derived by someone other than the brief's author.**
- **Tell every agent: "the code wins; report contradictions."** A brief's diagnosis is a hypothesis.
- Critics: two blind replicas per screen against its bar reference, plus one naive reader per
  capture. A replica split means the piece is at the noise floor — don't brief it. Record the
  workflow script hash, the capture and the reference with every verdict.
- **Look at the pixels.** A green gate says nothing about a mis-aligned label, a 12 px tap target or
  a contrast failure. Check the capture at the real viewport, and check the phone width.

## Behavioural hunt — the instrument for web UI pieces

A gate proves the flows someone already wrote; a refuter reads the diff; **neither drives the running
app and tries to break it**. For a web UI piece that gap is closed by **stillhunter** — the runner at
`~/tools/stillhunter`, pinned to commit `b58cdde`, driven as `node ~/tools/stillhunter/dist/hunt.mjs
start|probe|finish` by a lane that follows `~/tools/stillhunter/agents/hunter.md`. It is an
**optional per-piece instrument, dispatched as one `scout` lane** — never a fleet default, never a
substitute for a gate number or a `design-director` verdict. (The plugin form `/stillhunter:hunt` is
available under a Claude lead when Claude Code can load it; this account's organization policy allows only
`claude-plugins-official` marketplaces, so the pinned checkout is the path that works here.)

- **When.** The piece changes user-facing behaviour in a **DOM app** (`tether`, `TwoZero`,
  `omnio-web`, `omnio-lists`, `mrclaus.io`, `weight.it`, `NVRViewer`) and no lane in the wave
  exercises that flow. Skip it for a change the scale rule already exempts (≤20 lines, no behaviour)
  and for a canvas/WebGL screen — a probe asserts on DOM text, screenshots and request shape, so a
  canvas game view is out of scope, as is the native `tether-android` client.
- **Where.** A disposable instance on its own port with its own test data, and a `reset` command in
  `.stillhunter/config.json` so every probe starts from the same state. **Never the shared dev
  instance, never production.** The tool is loopback-only by construction; a target it cannot reach
  on `127.0.0.1` is not a hunt, it is an unreviewed change to the containment rules.
- **How.** One hunt per piece per round (`--depth default`, ~10 min; `quick` for a small change;
  `--focus` names the piece), run by the scout the lead briefs; a second hunt only after a fix
  round. The lane never starts or stops another lane's server and never writes outside its worktree.
  The brief holds it to the runner and to reads under `.stillhunter/` — nothing else — because the
  plugin's Bash guard is not in play without the plugin.
- **What enters the ledger.** Only findings the tool reproduced **twice from scratch**, and only in
  our triad: the bar line quoted with its source, the evidence (probe path under
  `.stillhunter/runs/<run>/probes/`, capture + region, the failing expectation), and the smallest
  change that closes it. BLOCKING only if it fails a stated requirement or a gate number;
  everything else is a NOTE, triaged by the lead like any other. A claim without all three is
  `rejected` — reason `uncited`.
- **Kept probes.** `/stillhunter:keep <finding>` commits the probe to `.stillhunter/tests/`; it then
  belongs to the **Numbers** bar and replays in the gate without a model. A kept test that fails on
  clean code is a wrong expectation, not a bug: fix the test, don't weaken the gate.
- **What it buys, and what it does not.** The measured gain is **precision** — in the author's own
  81-trial benchmark, 0.26 false alarms per run against 3.37 for a Playwright-MCP arm — at ~3x a
  lane's wall time and tokens. The recall advantage is **not established** (18/18 vs 16/18 planted,
  McNemar p = 0.5), so never dispatch it as "it will find more bugs"; dispatch it because a clean
  behavioural finding with a repro is worth a triage-free BLOCKING line.
- **Install here — the plugin works only through the `jean-claude` wrapper.** `~/tools/stillhunter` is a
  git checkout pinned to commit `b58cdde`, built with `npm ci && npm run build` (Node 22.23.4,
  Chromium on this host). Two ways to drive it:
  - **Claude leads only.** The scout can launch the full plugin with its skills, `hunter` agent and guard hooks:
    `jean-claude run -- claude --plugin-dir ~/tools/stillhunter -p "/stillhunter:hunt <focus>" --model
    sonnet`, run from the repo under test. Verified 2026-11-22: a hunt found two bugs, each reproduced
    twice, and the hook refused an agent write into `.stillhunter/`. `jean-claude` lives at
    `~/.nvm/versions/node/v24.21.0/bin`; it freezes `api.anthropic.com/api/claude_code/settings`, so
    the corporate managed settings never arrive in that session. **Caveat:** Claude Code also applies a
    cached `~/.claude/remote-settings.json` without asking the server, and while that file is present
    `--plugin-dir` is refused ("disableSideloadFlags"). The lane must run with that cache absent (a
    jean-claude session rewrites it from the stub); the session writes its own empty copy, so the real
    policy has to be set aside and restored if the account is shared. A dedicated config dir for the
    lane is the clean answer and is not built yet.
  - **Codex scouts use the CLI runner** (no hooks, no plugin): `node ~/tools/stillhunter/dist/hunt.mjs start|probe|finish`
    with the lane's brief holding the agent to the runner. This is the only route inside a Tether
    run today: Tether launches agents with `claudeLaunchCommand` and has no way to pass `--plugin-dir`.
  Moving the pin: `git -C ~/tools/stillhunter fetch && git -C ~/tools/stillhunter checkout <sha> &&
  npm ci && npm run build`, then update the sha here. Moving it is a policy change recorded in the run
  log.

## Standing rules (carry these into every brief)

- **Every brief opens with three lines.** **Goal** — what the piece is for. **Done** — the
  finished artefact, its path, and the check that accepts it. **Return when** — the conditions
  under which the lane stops and hands back instead of deciding: a missing input or plate, the
  brief contradicting the repo, a check it cannot pass without widening scope, anything that
  needs the engine/editor or the owner. A lane that hits a Return-when line writes its receipt
  and hands back; it does not guess.
- The lead fans out and never implements (routing rule 3). The shared dev instance is the lead's:
  **"do not start or stop the dev server / deployed instance"** is in every brief.
- **Git** — commit by explicit path only; **never `git add -A`**, `git add .` or `commit -a` (the
  fleet gate, `~/bin/fleet-gate.py`, denies them); never
  discard uncommitted work in a shared checkout (`checkout -- <path>`, `restore`, `stash drop`);
  work in a worktree (`~/git/<repo>-wt/<lane>`) when the work is parallel with another lane;
  `git show --stat <sha>` before pushing: deletions you didn't author mean you reverted someone;
  push the **gated sha explicitly** (`git push origin <sha>:refs/heads/main`).
- **`design` briefs** name the exact reference (bar screen/mock/concept) and viewport(s), the files
  it may touch, "read CLAUDE.md first", whether it holds the **image lane** (one lane at a time) and
  the exact command, "never start/stop the shared dev instance", and a deliverable path in the
  run-artefacts dir or a named repo path — **never an `artifacts/` folder in the repo**.
- **Judge briefs are run-relative.** A `wave-check`, `design-director` or critic brief names THIS run's
  record (plan/state file), its bar (reference screen/mock), its capture dir and its SETTLED list. A
  judge given none of them refuses the case and says so; it never falls back to a previous run's
  references, captures or defect list, and a role file may cite another run's paths only as history.
- **The tracker is beads, and every brief names its bead:** the lead claims the bead before writing
  the brief and hands over the ID; the leaf checkpoints it as it goes and closes it with evidence; a
  different lane verifies. A lane that dies leaves a checkpointed bead, not a mystery.
- **Run artefacts live outside git** — plans, verdicts, captures, pairs — in `~/gauntlet/<project>/`
  unless the run doc names another out-of-git path. Generated images are the same: the committed
  artefact is the asset plus its recipe, never a scratch render tree.
- **The tracker is an index.** One line per item: state, verdict, evidence path. Keep history
  in dated records and the live state small. After writes and before dispatch/handover/completion,
  run `gauntlet-tracker check <live-files...>`; preserve unresolved obligations when archiving
  (`run-operations.md` > State and findings).
- **Working state, acceptance and cost:** `docs/agents/run-operations.md` owns context limits,
  handover, job records, instrument preflight, validation reuse, the three acceptance dimensions,
  state/ledger checks and cost checkpoints. Read the relevant section before dispatch. A live
  file failing its size check or an invalid current-wave ledger prevents a COMPLETE claim;
  report the blocker honestly and normalize before further dispatch.

## Running in ultracode

Ultracode (dashboard Effort row "Ultra code") integrates lanes about 1.8× faster per hour at about
the same tokens per lane, but burns about twice as fast. The orchestration rules still apply: named
roles, `effort` on every `agent()`, lanes created by the lead, and integration and deploys never
inside a workflow. On top of them:

1. **At most 3–4 lanes in flight.**
2. **No stranded work.** Every lane commits its work in progress to its own branch at each lead
   check-in (`wip(<lane>): …`) and checkpoints its bead. The lead squashes the lane before
   integrating: a session that dies leaves commits, not dirty trees.
3. **Scale the checking to the change.** A trivial change (about 20 lines or fewer, no behaviour
   change) gets no refuters — the gate and the lead's own read are enough. A real lane gets 2
   read-only refuters, spawned as `scout` (never `builder`, policy › Cost discipline). One wave-check panel per wave, plus at most one delta.
