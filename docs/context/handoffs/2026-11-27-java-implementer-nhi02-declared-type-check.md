# Handoff 2026-11-27, java-implementer: does the second service principal's declared credential type change any lab output?

## Answer
No score, cell or replay result changes. The only differences are a text label and one extra finding on that identity's card.

## What was done
- Made a scratch copy of the private declared file with only the second service principal's declared type changed from client secret to certificate (the register's original entry). The real declared file was not edited (its hash still matches the extraction manifest).
- Ran the lab extraction (rules lab-rules-1.1, same export, same mapping, same cut-off, same key) twice into scratch folders outside results/: once with the real file, once with the modified copy. Nothing was committed; no code, rules, state, decisions or paper were touched.
- Sanity check: the scratch run with the real file matches the committed extraction-q130 folder. Cell file and replay-change file are byte-identical; the cards differ only in the rules status wording (the committed folder still has the older status text, already noted in the scoring handoff).

## Differences between the two runs (16 files compared)
- Cell file (all scored cells and raw quantities) and the replay-change file: identical.
- Both view card files and all nine replay card files: the second identity's card differs in exactly two ways, in every file: the declared-type field (client secret vs certificate), and one added finding, "declared type certificate differs from type seen in telemetry (client secret)". A structural comparison found no other difference on any card.
- Run manifest: only the declared-file hash differs.

## Scoring
Not re-run. The scoring reads the cell file, which is identical, and the label and finding are not inputs to it. This is an input-equality argument, not a literal re-run.

## Where the scratch output is
Scratch only, not kept as evidence: /private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/66073f9a-97c1-435d-ab99-7c84b4cc0ff3/scratchpad/out-orig and /private/tmp/claude-501/-Users-vinit-khera-nhi-experiment/66073f9a-97c1-435d-ab99-7c84b4cc0ff3/scratchpad/out-mod (modified file: .../scratchpad/mod/declared.json).

## Note for the critic
The telemetry shows a client secret for that identity, so the register's original certificate entry would add a mismatch finding but nothing else. The current declared file (client secret) is consistent with telemetry.
