# Runbook: operating the agent cohort

## Setup (once)
1. Copy this pack into the repository root (merge `.claude/agents/`, `CLAUDE.md`, `docs/`).
   If the repo already has a `CLAUDE.md`, merge the two; keep the academic-independence section.
2. Put the existing critique into `docs/critique/2026-11-08-critique-v3.md`.
3. Commit: `git add -A && git commit -m "Add research agent cohort and shared context"`.
4. In Claude Code, run `/agents` to confirm the three agents are listed.

## The cycle
```
research-modeler  →  researcher decides  →  java-implementer  →  independent-critic  →  researcher decides  → …
  (propose)            (Accept / Reject)       (build + run)         (challenge)
```
Every step ends with a handoff note, so the next agent starts from the latest state.

## Prompts for the first cycle

**1. Research: analysis plan and baselines**
> Use the research-modeler agent. Address critique items C1, C2, C6 and C7 and proposal P-001.
> Draft `docs/research/analysis-plan.md` (hypotheses, outcomes, statistics, decision rules,
> how configurations will be chosen) and `docs/research/baselines.md` defining three
> baselines precisely enough to implement. Use public sources only and update SOURCES.md.
> Propose decisions in DECISIONS.md; do not accept them.

**2. Researcher decision (you)**
> Review the plan and proposals. Mark the ones you agree with as Accepted in DECISIONS.md,
> with the date. Commit the analysis plan before any expert data arrives.

**3. Implementation: baselines and statistics**
> Use the java-implementer agent. Implement the Accepted decisions since the last handoff:
> the three baselines and scenario-cluster bootstrap confidence intervals. Run baseline,
> perturbation and sensitivity experiments for v3 and all baselines and save each run under
> results/. All tests must pass.

**4. Critique**
> Use the independent-critic agent. Review the analysis plan, the baselines and the new
> results. Verify the headline numbers yourself. Rank issues by impact on the conclusions
> and say which earlier critique items are now resolved.

Repeat from step 1, addressing the newest critique.

## Rules for you as the researcher
- You are the only one who marks decisions Accepted.
- Keep a short note of which judgments were yours and which were AI-suggested (add a line
  to each Accepted decision: "Researcher judgment" or "AI-suggested, researcher-accepted").
- Freeze the model (tag a commit) before evaluating on held-out scenarios or expert data.
