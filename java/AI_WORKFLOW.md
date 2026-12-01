# AI-assisted development workflow

## Tooling

- Coding assistant: OpenAI Codex Desktop, opened on this repository.
- Build and tests: Java 17 and the Maven multi-module build.
- Integration-test dependency: Docker Desktop, used by Testcontainers for PostgreSQL.
- No external agent framework or unattended coding loop is used. The developer controls planning, task execution, code review, and final changes.

The Maven project resolves dependencies from Maven Central. A first online build may be needed to populate the local Maven cache; then checks can run offline:

```bash
mvn clean verify
mvn -o clean verify
```

## Workflow

### 1. Understand and discuss the task

Before editing, read the assignment, README, source code, tests, and existing constraints. Summarize what already works, what is missing, and any conflicts or assumptions. Discuss the proposed approach and alternatives with the developer; do not start implementation while the plan is still being clarified.

**Planning prompt:**

> Read the assignment and repository documentation, source, and tests before proposing changes. Summarize the requirements, existing behavior, constraints, and gaps. Separate explicit requirements from assumptions. Recommend a small implementation plan and explain tradeoffs. Ask focused questions only for decisions that materially affect the design. Do not edit files yet.

### 2. Decompose and prioritize

Turn the agreed plan into a short task list. Each task should have a clear outcome, acceptance criteria, a test or verification step, priority, and dependencies when relevant. Keep tasks small enough to review and execute independently. For a small kata, use a concise checklist rather than creating a large artificial backlog.

**Task format:**

```text
[ID] [priority] Short outcome
Acceptance: observable behavior or artifact that proves completion
Verification: test or command to run
Depends on: task IDs, or none
Status: pending | in progress | review | done
```

### 3. Execute agreed tasks

Select a ready task and implement only its scope. Inspect nearby code before changing it. For behavior changes, add or update a focused test first, then implement the smallest change that satisfies the acceptance criteria. Run the relevant checks and summarize the result and any remaining risk before moving to the next task. Do not commit automatically.

**Implementation prompt:**

> Implement only [TASK-ID] from the agreed task list. Confirm its dependencies and acceptance criteria first. Read the relevant code and tests, add a focused test before refactoring when behavior changes, and avoid unrelated cleanup. Preserve the two public API operations and explicitly check the assignment's compatibility constraint for the original `TimeDeposit` type and `TimeDepositCalculator.updateBalance(List<TimeDeposit>)` signature. Run the verification step, inspect the diff, and report files changed, behavior affected, test results, assumptions, and remaining risks. Do not commit; leave the result ready for manual review.

### 4. Review the code manually and make developer changes

The developer reads the diff and generated tests, checks that the implementation matches the agreed plan, and asks for explanations where needed. The developer adds corrections and improvements directly; the assistant can help explain code, investigate findings, or prepare a follow-up task. No AI-generated change is considered accepted only because it compiles or passes tests.

**Review prompt:**

> Review this diff against the assignment, accepted plan, existing APIs, and tests. Do not edit code. Report concrete findings by severity with file and line references. Check correctness, transaction and concurrency behavior, API compatibility, test quality, architecture boundaries, security, and unnecessary complexity. For each finding, explain its impact and suggest a minimal correction. If there are no findings, say what was checked and what remains uncertain.

After the developer's review, incorporate the developer's edits, rerun affected checks, and update the task status only when its acceptance criteria are met.

### 5. Improve the solution incrementally

Move from the take-home's required behavior toward production readiness in evidence-based steps: correctness and data consistency first, then API validation and security, observability, deployment reliability, and scaling. For each idea, explain the production problem it addresses, record whether it is implemented or only a design note, and avoid adding infrastructure without a current requirement. This project documents multi-instance considerations but does not implement Kubernetes or Helm.

## AI-assisted work summary

Codex Desktop assisted with requirements and architecture review, implementation and refactoring, tests, container and environment configuration, and documentation. The workflow is developer-led: planning and task order are discussed, tasks are run in bounded steps, and the developer performs the final code review and adds personal corrections before submission. No autonomous commits or external communications are used.
