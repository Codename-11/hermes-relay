# Gateway Contract Testing

Hermes-Relay keeps a reusable, client-neutral fixture for the standard vanilla
Hermes Dashboard/Gateway chat contract under
`test-fixtures/vanilla-gateway/`. It exists to reproduce transport, session,
event-ordering, and history-reconciliation failures without provider calls,
real conversation content, credentials, or Relay-only routes.

All lanes are **on demand**. The repository does not schedule fixture,
instrumentation, upstream-conformance, or physical-device runs. Scheduled or
hosted device execution is a possible future enhancement and requires a
separate decision.

## Test layers

| Layer | What it proves | Expected use |
|---|---|---|
| JVM/state tests | Event mapping, identity fences, queue ownership, REST-directory refresh policy, and history merging | Every relevant implementation change |
| Vanilla Gateway fixture | Real HTTP/WebSocket JSON-RPC, deterministic event ordering, socket gaps, and persisted history | On demand during client changes and incidents |
| Android instrumentation | Production `GatewayChatClient`, `ChatViewModel`, `ChatHandler`, main-looper dispatch, lifecycle-aware Compose collection, and rendered transcript state | On emulator or attached sideload device |
| Upstream conformance | The scenario requirements still exist in an unmodified current upstream checkout | On demand before integration or release certification |
| ADB certification | Exact APK/test APK, fixture port reversal, instrumentation result, process lifecycle smoke, bounded logs, and fixture evidence | Physical-device certification |

The deterministic fixture is the normal regression authority. Physical-device
results are additional lifecycle/runtime evidence, not a replacement for
hermetic tests.

## Session directory boundary

For duplicate resume-history memory pressure and post-OOM startup recovery, see
[Android conversation memory recovery](android-memory-recovery.md). The
`initial_history_bind` scenario also proves that `omit_messages` on resume and
activation leaves HTTP history available.

The Gateway fixture proves live chat transport, activity, reconnect, and
authoritative post-turn history reconciliation. It is not the route authority
for the session drawer. On the standard path, profile-scoped session browsing
and stored transcript reads are authenticated Dashboard REST operations and may
run while the independent Gateway socket is not ready.

Android state tests for this boundary must prove that:

- a bound Dashboard route can refresh recents without `chatReady`;
- a normal profile switch does not issue `model.options` before the independent
  Dashboard recents read;
- automatic stored-session restoration cannot issue `session.resume` before a
  fresh exact-owner directory success, while an explicit row open remains
  immediate;
- the initial request uses a bounded, Desktop-like recent window;
- an existing exact-owner cache stays rendered while refresh is in flight;
- a timeout produces retryable **Unavailable**, not an empty list or another
  automatic long request; and
- a connection/profile switch or newer refresh generation rejects the old
  completion before it can publish rows.

Oversized transcript pages retry the same offset with successively smaller
windows, down to one message. The 8 MiB response cap remains enforced for both
declared and streamed bodies. Latest reads assemble up to the same 500 newest
messages in chronological order; complete reads continue oldest-first under
the existing 32-million-character and 50,000-message aggregate limits.
Every request retains `include_compacted=true` and the owning profile. A single
oversized message or aggregate-limit failure is explicit, never a successful
partial/empty transcript. Open an individually oversized conversation in the
Dashboard; reopening on Android retries after its server-side content changes.

`DashboardApiClientTest` exercises replay-heavy synthetic pages over 9 MiB
through real HTTP and the production reader; `SessionMessagePaginationTest`
checks retry offsets, ordering, termination and unchanged memory guards.
The `initial_history_bind` fixture also checks latest-page offset direction.

Gateway startup/reconnect tests must also keep Dashboard availability separate
from socket truth: Chat is Ready only after `gateway.ready` from the current
connection and route. Timeout/DNS/reset/5xx/429 failures may retry within the
bounded cold-start budget; auth, unsupported, malformed-protocol, and access
policy failures may not. A delayed retry must retain the exact profile/session
generation that scheduled it.

Physical-device evidence is still required for claims about first-row latency
against a real large session database. A fixture or JVM pass proves ownership
and presentation invariants, not server-query performance.

## Scenario catalog

Scenarios are declarative JSON files bundled with the fixture. Each can declare
the upstream contract identifiers it depends on.

| Scenario | Contract exercised |
|---|---|
| `initial_history_bind` | Durable, profile-scoped history is already available when the client resumes and first binds its rendered transcript |
| `cold_resume_readiness` | A cold resume acknowledges `info.lazy` before its deferred agent build, and the exact-session `session.info` readiness edge follows the acknowledgement |
| `ordinary_turn` | Normal message start, deltas, completion, and persisted history |
| `quiet_turn_recovery` | Quiet tool and provider waits retain the local stream; a subsequent unsolicited turn missing its final frame settles from exact server state and HTTP history |
| `notification_terminal_outcomes` | Successful, failed, and interrupted terminal envelopes remain distinguishable for detached-turn alerts |
| `unsolicited_voice_completions` | One submitted turn followed by live same-session process, watch, and delegation answers, including duplicate start/terminal frames; Standard Voice receives each admitted answer once |
| `clarify_legacy` | Top-level single question and unkeyed `clarify.respond` |
| `clarify_normalized_single` | Native request with one normalized question, capability advertisement and exact `clarify.lock` |
| `clarify_batch` | Native request, per-question locks, partial progress and `open_requests` replay |
| `clarify_batch_legacy`, `clarify_normalized_single_legacy` | Notification-era batch compatibility |
| `session_initialization_failure` | Exact-session initialization error arrives before a lazy create acknowledgement; Android must fail the pending send without waiting for the readiness deadline |
| `subagent_child_preview` | Child activity continues after the parent terminal, followed by child completion and a separate completion wake; preview ownership remains on the same profile/session |
| `ownership_rejection` | A submit acknowledged before the defense-in-depth ownership check emits the canonical terminal refusal; no user/model row is persisted and clients must not enter history recovery |
| `compaction_status` | Compaction status is client-visible before terminal completion and may repeat as a heartbeat |
| `rapid_tools_interims` | Rapid chunks, reasoning, tool activity, and interim assistant boundaries |
| `queued_follow_up` | Two explicitly owned turns and ordered queue drainage |
| `queued_stop_resume` | Explicit queue choice, removal of a predecessor, Stop/pause, lifecycle return, and explicit Resume through production Android controls |
| `scope_rejection_inputs` | Exact, foreign, and unscoped event inputs |
| `terminal_gap_activate` | Socket closes after live output; replacement `session.activate` reports `running=false`; history is authoritative |
| `terminal_gap_active_list` | An exact Android-owned turn receives deltas but no terminal; `session.active_list` reports the same live/durable owner idle; history is authoritative |
| `terminal_gap_session_info` | Scoped `session.info {running:false}` settles a turn without `message.complete` |
| `active_status_lifecycle` | `session.active_list` reports starting, working, waiting, and idle, then a complete empty process-wide snapshot permits removal of unambiguously owned prior rows |
| `active_status_profile_scope` | A row has no profile metadata and a caller profile hint has no effect; the client must use exact client-held ownership and reject invented attribution |
| `active_status_unsupported` | An older Gateway returns JSON-RPC method-not-found; the client retains Unknown rather than inventing Idle or Working |
| `cross_client_observation` | A second client observes a Desktop-owned working session through active status and history without resume, activate, submit, or interrupt; the producing client receives the terminal event |

The activation and active-list contracts also cover a start frame lost during
socket replacement. `GatewayChatClientTest` verifies that exact running activation
establishes activity proof before a later scoped Idle state, while Idle alone
cannot complete a pre-start turn. The embedded real-socket fixture in
`GatewayForegroundRecoveryInstrumentedTest#lostStartRunningActivation_recoversEndedTurnFromHistory`
verifies that the rendered stream settles and loads the saved answer without a
duplicate submit or an interrupt, even when no original turn frame was received.

Activity receipts join canonical completion metadata by exact delegation identity
within the connection/profile/session owner. Process notices use the canonical
process ID; ambiguous reused process generations do not attach cached output.
Local metadata recovery never asserts live execution, and receipt projection
does not modify the transport/model/voice transcript. Controller/store tests
cover late identity enrichment, partial groups, stale loads, removal, and bounded
retention; rendered tests cover active-strip disappearance and historical controls.

Fixture evidence is a bounded metadata-only ring. It records sequence,
connection number, RPC method, event type, scope classification, and outcome.
It never records prompts, responses, RPC parameters, credentials, URLs,
hostnames, headers, or filesystem paths.

## Local fixture checks

From the repository root:

```powershell
python -W error::ResourceWarning -m unittest discover -s test-fixtures/vanilla-gateway/tests -v
python -m unittest discover -s scripts/tests -p "*gateway*test.py" -v
```

Start the issue #365 fixture on loopback:

```powershell
$env:PYTHONPATH = "test-fixtures/vanilla-gateway"
python -m vanilla_gateway.cli terminal_gap_activate --host 127.0.0.1 --port 8765
```

Loopback plus `adb reverse` may use HTTP/WS for the isolated test process.
Non-loopback fixture exposure must supply `--tls-cert` and `--tls-key` so the
surface runs as HTTPS/WSS.

## Android instrumentation

The standalone on-device regression embeds a real loopback ticket/WebSocket
peer and deterministically exercises Activity `STARTED` to `RESUMED` while the
turn is live. The external lane consumes the shared Python fixture and reads
its authoritative history over HTTP.

```powershell
.\scripts\android-lane.ps1 gradle :app:compileSideloadDebugAndroidTestKotlin
.\scripts\android-lane.ps1 gradle :app:assembleSideloadDebug :app:assembleSideloadDebugAndroidTest
```

The external test is opt-in through the instrumentation argument
`gatewayFixtureBaseUrl`; without it, that test skips rather than contacting an
unreviewed endpoint.

## Physical-device certification

The queue-control instrumentation uses the `queued_stop_resume` fixture on
loopback with an explicit ADB reverse. Run only
`GatewayExternalFixtureInstrumentedTest#queuedStopResume_preservesWorkAcrossLifecycleAndUsesExplicitResume`
with `gatewayFixtureBaseUrl` set to that fixture. It verifies two submits, one
interrupt, no redirect, and a single completed resumed reply. This is a separate
scenario from the terminal-gap certification runner below, whose evidence
contract requires socket loss and activation. The fixture emits the upstream
interrupted terminal before the next turn; omitting it would exercise a broken
server contract rather than the queue controls.

Inspect the exact plan first. The runner requires an explicit serial or
transport ID, targets only `com.axiomlabs.hermesrelay.sideload`, and performs no
installation unless its corresponding install flag is supplied.

```powershell
.\scripts\android-lane.ps1 exec python scripts/android-gateway-certify.py `
  --transport-id <adb-transport-id> `
  --apk app/build/outputs/apk/sideload/debug/<sideload-apk> `
  --test-apk app/build/outputs/apk/androidTest/sideload/debug/<test-apk> `
  --fixture-url http://127.0.0.1:8765 `
  --fixture-host-port 8765 `
  --fixture-device-port 8765 `
  --scenario terminal_gap_activate `
  --output-dir build/gateway-certification `
  --dry-run
```

After reviewing the dry run, repeat without `--dry-run`. Add `--install` or
`--install-test` only when replacing the corresponding sideload package is
intended. Screenshots require both `--app-lifecycle-smoke` and
`--confirm-synthetic-fixture`. Device-wide Wi-Fi/data cycling is disabled by
default and requires the exact confirmation plus matching receipt produced by
a prior radio-enabled dry run.

A successful certification requires the instrumentation result and fixture
proof of `prompt.submit`, controlled socket gap, exact `session.activate`,
history read, and authoritative settled state. Evidence output is bounded and
redacted.

## Current-upstream conformance

For quiet-turn regression coverage, run the `quiet_turn_recovery` fixture and
select `GatewayExternalFixtureInstrumentedTest#quietTurns_surviveToolAndProviderSilenceAndRecoverUnsolicitedHistory`
on `standardPhoneApi36`, with `gatewayFixtureBaseUrl` pointing to the host fixture
(for example `http://10.0.2.2:8765` on the emulator). The adapter shortens only
the diagnostic/probe interval, observes streaming across multiple quiet windows,
then verifies final HTTP history, one submit, and zero interrupts or activations.
The focused `GatewayChatClientTest` wire suite additionally covers read-only Idle
settlement of exact unsolicited streams, delayed/stale snapshots, pending asks,
explicit Stop, and route replacement. These lanes make no physical-device claim.

The `secure_link_gateway_auth` scenario exercises query and subprotocol ticket
admission through the real Secure Link proxy, single-use rejection, a completed
turn, and live-session activation after reconnect. Run its wire regression with
`python -m unittest plugin.tests.test_secure_proxy_contract`; it also checks
compression boundaries, health coalescing, and bounded Dashboard rewrites.
Pass that scenario's JSON manifest to the conformance checker below to verify
the upstream ticket/public-protocol and live-activation seams. Android's focused
`PluginProxyTransportTest`, `GatewayChatClientTest`, and `RelayVoiceClientRoutingTest`
cover pin rejection, route replacement during an active turn or ticket mint, and
the voice HTTP/WebSocket client selection. These are protocol tests, not physical
device or OEM TLS certification.

Standard Voice receives successful unsolicited assistant answers from live Chat
admission, with a receipt captured before the new assistant placeholder exists.
The receipt belongs to the active voice generation and conversation binding;
history reads, passive Desktop observation, unmatched terminal recovery, and
queued-checkpoint restoration do not create speech receipts. Stop, voice exit,
engine changes, and conversation changes invalidate pending receipts. An active
microphone capture or earlier spoken answer finishes before queued speech starts.
The existing Continuous microphone release barrier still owns rearming.

Process completion/watch notifications and async delegation wakes enter upstream's
ordinary prompt runner (`tui_gateway/session_notifications.py` and `prompt_turn.py`
in current split upstream sources). The resulting assistant answer uses the same
live admission contract, regardless of its trigger. Raw process output, child
previews, and `background.complete` side-agent events are not assistant answers
and do not independently trigger narration. Reconnect history remains silent;
new live turns after reconnect can receive new receipts for the same owner.

`VoiceInboundCompletionTest` exercises the voice receipt and configured synthesis
path; `ChatViewModelGatewayInboundTurnTest` exercises real WebSocket admission.
The `unsolicited_voice_completions` manifest certifies the upstream terminal
contract without making provider or physical-audio claims.

For emulator lifecycle coverage, start that fixture on host loopback and run
`GatewayExternalFixtureInstrumentedTest#unsolicitedVoiceCompletions_surviveActivityPauseWithoutHistorySpeech`
on `standardPhoneApi36`, passing its emulator-accessible URL through
`gatewayFixtureBaseUrl`. The test uses production Chat/Voice view models and a
synthetic Standard audio client returning silent WAVs; it asserts three synthesis
requests across Activity pause/resume, with no provider calls or microphone capture.

Run against a clean checkout of `NousResearch/hermes-agent`:

```powershell
python scripts/check-gateway-scenario-conformance.py `
  <clean-upstream-checkout> `
  --scenario-manifest test-fixtures/vanilla-gateway/vanilla_gateway/scenarios/terminal_gap_activate.json
```

The check is source-only and non-mutating. It starts no runtime, creates no
sessions, and uses no provider or authentication credentials. It fails closed
for dirty, fork-marked, or non-vanilla checkouts.

For activity scenarios, the adapter confirms that current upstream owns
`session.active_list`, emits `starting`, `working`, `waiting`, and `idle`, lets
pending input outrank running work, accepts only `current_session_id` as its
optional selector, and returns both the live runtime id and durable session key
from the process-local registry. The runtime fixture then
tests client reconciliation, including successful disappearance and explicit
method-not-found behavior. Because rows normally carry no profile, partial
ownership resolution may update exact matches but cannot infer absence for an
unresolved scope. Source inspection alone does not claim a client pass.

## Planned extensions

The scenario format is intentionally usable by future official Desktop and TUI
client adapters. Potential later work includes hosted emulator/device lanes,
performance scenarios, and explicitly approved scheduled execution. None of
those are configured today.


## Server request migration

See [the method matrix and wire semantics](gateway-server-requests.md). Current
Clarify scenarios require `gateway.server_requests`; the old `gateway.clarify`
conformance identifier is retained only for historical notification servers.
In addition to the source checker, run the real upstream registry without a
Gateway, provider, database or operator credentials:

```powershell
python scripts/check-gateway-server-requests-runtime.py <clean-upstream-checkout>
```

This runner verifies response settlement, capability refusal, per-question locks,
replay, partial timeout, skip, cancel-all and unsupported-method errors against
the imported upstream implementation. It requires upstream's Pydantic dependency.
It reports the exact clean upstream SHA; it does not certify a physical device.
