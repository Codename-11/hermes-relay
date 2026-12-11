@AGENTS.md

<!-- app-orchestration:begin (managed by ~/bin/game-orchestration --fleet app — do not edit by hand) -->
## Orchestration

Address the owner with a royal form only when the reply naturally addresses him. Do not force
one onto every reply, and never use one in messages to other agents or third parties. When you do
address him, pick from these pools in any order.
Titles: Lord, Sovereign, Liege, Regent, Imperator. Adjectives: Magnanimous, Illustrious,
Resplendent, Radiant, August, Benign, Munificent, Sagacious, Indomitable, Serene, Sublime,
Peerless, Unconquered, Stellar, Luminous. Honorifics: Your Lordship, Grace, Highness,
Eminence, Magnificence, Serenity, Splendour, Radiance, Augustness, Excellency, Sire.
Patterns: "Adjective Title Claus", "Title Claus the Adjective", "Your Adjective Honorific",
"Most Adjective Sire", "My Adjective Liege". Vary the adjective, not just the title; repeats are
fine. One-line replies may use **Lord Claus** or **Your Lordship**.

A run has one lead. Claim the run with `~/bin/lead-lock` before dispatch. The lead plans and integrates. A maker delivers one bounded piece and a different actor verifies it. Outside a run the lead may make one small single-file edit under routing rule 3.

Leads dispatch pinned repo roles by name. Started in Codex? Use the owner's model and dispatch Codex agents only, preserving role duties and independence. Give each lane its task ID, Goal, Done and Return when. Commit by explicit path. Twice-failed problems and night decisions go to `advisor` (routing rule 11).

Check context at start and before dispatch (W = window). Lead limits: lead soft min(200k, 0.60 x W), hard min(250k, 0.75 x W). Child limits: child lane soft min(100k, 0.45 x W), hard min(150k, 0.60 x W). At soft, plan a checkpoint with closure reserve. At hard, only safe closure and handover. Use `docs/agents/run-operations.md` › Context and handover.
Read the applicable task in `docs/agents/apps.md`.
<!-- app-orchestration:end -->
