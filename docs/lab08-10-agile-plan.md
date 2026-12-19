# Labs 8–10: Agile Backlog, Sprints & GitHub Workflow

## User Stories (8 Stories Across 2 Sprints)

| ID | Sprint | User Story | Priority | Status |
|----|--------|------------|----------|--------|
| US-1 | Sprint 1 | As a receptionist, I want to add, edit, search, and delete patients so clinic records stay accurate. | High | Done |
| US-2 | Sprint 1 | As an admin, I want to manage doctors and their weekly working hours/slot durations. | High | Done |
| US-3 | Sprint 1 | As a receptionist, I want to book appointments only in free slots to prevent double-booking. | High | Done |
| US-4 | Sprint 1 | As a cashier, I want automatic fee calculation with Follow-up (30%) and Senior (20%) precedence. | High | Done |
| US-5 | Sprint 2 | As a receptionist, I want to edit pending appointments and mark them Completed, Cancelled, or Missed. | Medium | Done |
| US-6 | Sprint 2 | As a manager, I want a live Dashboard that updates automatically when records change. | Medium | Done |
| US-7 | Sprint 2 | As a manager, I want daily and monthly reports with CSV export. | Medium | Done |
| US-8 | Sprint 2 | As an admin, I want to import legacy patient CSVs and configure clinic settings. | Low | Done |

## Kanban Workflow
Columns: `Backlog` -> `Ready` -> `In Progress` -> `In Review` -> `Done` (WIP limit: 2 per developer).

## GitHub Actions & Protected Main Setup (Action Required on GitHub)
1. Create a GitHub repository and push `main` and feature branches.
2. Under **Settings -> Branches -> Branch protection rules**, protect `main`:
   - Require a pull request before merging (at least 1 approval).
   - Require status checks to pass (`build-and-verify` from `.github/workflows/ci.yml`).
3. Create and review 3+ PRs linked to GitHub Issues (`Closes #1`, etc.), and tag `v1.0.0`.
