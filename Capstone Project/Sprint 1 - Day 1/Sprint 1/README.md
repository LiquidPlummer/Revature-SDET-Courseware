# Capstone Project

The SDET capstone is a three-week project in which the whole cohort, working as one team, builds a test suite for the Planetarium application. The plan and its decisions are in [Brainstorming.md](Brainstorming.md).

## How the Project Runs

The project has two sprints, split where the source code is released.

- **Sprint 1, black box (week 1).** The team gets the runnable jar and the specifications, but not the code. They test the application from the outside, the way a user would: exploring it, writing acceptance tests in Cucumber, automating them through the UI with Selenium, and reporting the defects they find.
- **Sprint 2, white box (weeks 2 and 3).** The team gets the source code. They finish the UI suite, then test the layers underneath: the API, the service logic and the database code. The sprint ends with defect triage and a presentation.

## Tests We Want to See

The suite should have between 100 and 200 tests, with a happy path and a sad path for each requirement. From the top of the testing pyramid to the bottom:

```
                 /\
                /  \
               / UI \         Acceptance and system
              /------\        Cucumber, Selenium
             /  API   \       Integration
            / and DB   \      REST Assured, JUnit
           /------------\
          /    Unit      \    Unit
         /   (services)   \   JUnit, Mockito
        /__________________\
```

| Level | Tests | Tools | Sprint |
| :--- | :--- | :--- | :--- |
| Acceptance and system, the top | Scenarios that follow the user stories through the UI, plus exploratory and manual testing | Cucumber, Selenium | 1, finished in 2 |
| Integration, the middle | API tests that send requests and check responses, including that users can't reach each other's data. Repository tests against a real database. | REST Assured, JUnit | 2, with the security checks starting in 1 |
| Unit, the base | Service layer tests with the repository replaced by mocks | JUnit, Mockito | 2 |

The levels near the top are slower and fewer, because each one runs the whole application. The unit tests at the base are fast, so they cover the many variations of each business rule.

## Hand-outs

| File | When | Contents |
| :--- | :--- | :--- |
| [Sprint 1 - Day 1.zip](Sprint%201%20-%20Day%201.zip) | Day 1 | The runnable jar, the database reset script and note, sprint 1's documents, the workflow diagrams, the example traceability matrix and the API testing requirements |
| [Sprint 2 - Source Release.zip](Sprint%202%20-%20Source%20Release.zip) | Start of sprint 2 | The Planetarium source code, sprint 2's documents, and the API, service layer and repository layer testing requirements |

## Setting Up the Database

The application uses SQLite. To create the database, install the [SQLite command-line tool](https://sqlite.org/download.html), then run the setup script from the folder that holds it:

```
sqlite3 planetarium.db ".read setup-reset.sql"
```

That creates `planetarium.db` with the seed users, planets and moons. The `DATABASE_URL` that `Sprint 1.md` describes is then `jdbc:sqlite:planetarium.db`, relative to the folder the jar is run from.

## Reading Order

### Sprint 1

1. `Sprint 1.md`: the brief, and how to set up and run the application
2. `reset-database-note.txt`: the command that resets the data between tests
3. `Software Requirement Specifications.md`: the requirements the tests are checked against
4. `workflows/`: how each feature is meant to behave, step by step
5. `Test Plan - Sprint 1.md`: the user stories, what to test and what to report
6. `Test Schedule - Sprint 1.md`: the phases and what each one delivers
7. `Example-RTM.xlsx`: the starting point for the traceability matrix
8. `API Testing Requirements.md`: needed for the test plan's security checks, which are verified at the API level
9. `Presentation Instructions.md`: read near the end of the sprint

### Sprint 2

1. `Sprint 2.md`: the brief and setup
2. `Planetarium/README.md`: building and running the application from source
3. `Software Requirement Specifications.md`: sprint 2's version, which adds the stretch goals
4. `Test Plan - Sprint 2.md`: the objectives, with links to the three layer documents
5. `API Testing Requirements.md`, `Service Layer Testing Requirements.md` and `Repository Layer Testing Requirements.md`: what to test at each layer
6. `Test Schedule - Sprint 2.md`: the phases
7. `Presentation Instructions.md`: read near the end of the sprint
