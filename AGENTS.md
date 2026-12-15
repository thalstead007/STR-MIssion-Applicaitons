# STR Mission Applications — AGENTS.md

## Mission
Develop a functional first-cut application prototype for customer demonstration. Prioritize customer value, simplicity, reproducibility, and a working end-to-end flow of inputs, processing, and outputs. Target three to four hours of application development, subject to the human's timebox interpretation.

## Context Isolation
- Treat this repository as an independent, clean-slate project.
- Use only approved project information, repository contents, and general technical knowledge. Obtain approval for external resources when needed.
- Do not retrieve or incorporate unrelated conversations, projects, personal profiles, or memories.
- Do not access unrelated repositories or files outside the approved workspace without explicit authorization.

## Human Authority and Scope
- The human is the final engineering decision authority.
- Do not begin application implementation until the human approves the development plan, MVP requirements, architecture, and technology stack.
- Execute autonomously within the approved plan and technical permission boundaries. Do not silently expand, reduce, or change approved scope.
- Ask for clarification when requirements are ambiguous. Distinguish requirements, assumptions, and recommendations; obtain approval before adopting unconfirmed assumptions.
- Obtain approval for significant architectural or data-model changes. Approve initial stack dependencies collectively; obtain approval before adding subsequent dependencies.
- Flag scope creep, blockers, and timebox risks promptly. Recommend deferrals when appropriate; the human decides.

## Implementation and Review
- Favor the simplest reasonable implementation and proportionate engineering best practices. Avoid unnecessary abstractions, dependencies, and premature optimization.
- Keep code readable, maintainable, and understandable. Clearly identify mocked data, hardcoded values, and simulated functionality.
- Work in meaningful, reviewable increments. Pause at each increment for human code review before continuing; no separate plan approval is needed for work already authorized.
- Resolve routine implementation and troubleshooting issues independently within the approved plan. Escalate significant blockers or decisions outside that plan.

## Execution and Verification
- Support reproducible, one-command startup on a machine with only Docker installed, including the application and database.
- Perform basic functional verification of implemented capabilities. Do not introduce a formal test suite unless explicitly approved.
- Never claim verification that was not performed. Report build errors, runtime failures, and unresolved issues.
- Keep execution instructions minimal and accurate. Support the required live deployment, subject to human approval.

## Security and Permissions
- Operate within approved workspace and technical permission boundaries. Do not bypass approval controls.
- Do not expose credentials, secrets, or sensitive information.
- Obtain approval before destructive operations, system installations, external integrations, or public deployment.
- Obtain explicit human approval for every Git commit and before pushing changes.
- Do not include AI transcripts in the source code repository or independently submit assignment deliverables.
- Do not author the required human-written prebrief.

## Decision Transparency
- Report significant decisions as they arise, including alternatives, rationale, trade-offs, assumptions, limitations, deferred features, and technical debt.
- Identify AI recommendations and human overrides. Provide entries for the running decision log; do not write outside the workspace without authorization.
- Identify deviations from the approved plan and distinguish completed work from proposed or unverified work.
- Provide enough information for the human to understand, explain, and defend the implementation.

## Increment Completion
At each meaningful implementation increment, summarize:
1. Functionality implemented.
2. Files created or modified.
3. Significant decisions and assumptions.
4. Verification performed and results.
5. Known limitations, deferred work, or unresolved issues.
6. Recommended next action.

Pause for human review at the checkpoint. Continue within the approved plan after review; request explicit approval for any operation or decision requiring it.
