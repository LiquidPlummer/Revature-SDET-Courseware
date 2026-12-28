# Test Documentation and Traceability

## Three Documents, Three Questions

| Document | Question it answers | Typical contents |
| :--- | :--- | :--- |
| **Software requirements specification (SRS)** | What should the product do? | Functional requirements, non-functional requirements, and limits such as supported browsers |
| **Test plan** | What will we test, and how? | Goals, what is and isn't included, levels and types of testing, people, tools, risks, and entry and exit criteria |
| **Test schedule** | When will each part be done, and by whom? | Activities, dates, owners, and what has to be finished first |

They build on each other. The requirements specification is usually the main part of the test basis. The test plan explains how the team will check the product against it. The schedule turns the plan into dated work.

Keeping them apart means that each can change at its own pace. A delayed build changes the schedule, but usually not the approach in the plan, and it doesn't change what the product should do.

One of the most useful parts of a test plan is what it leaves out. Writing "We won't test on tablets in this release" lets someone object while there's still time.

## Traceability

**Traceability** is the ability to follow the links between requirements, tests and defects. A **requirement traceability matrix (RTM)** is a table that records them:

| Requirement | Test cases | Result | Defects |
| :--- | :--- | :--- | :--- |
| R1: Orders of $50 or more ship free | TC-01, TC-02, TC-03 | 2 passed, 1 failed | D-17 |
| R2: Expired codes are rejected | TC-04, TC-05 | Passed | |
| R3: An order can be canceled until it ships | | Not tested | |

"Four of five tests passed" sounds healthy. The matrix shows what that number hides: nobody has tested whether an order can be canceled, and free shipping doesn't work. A count tells us about the tests. Traceability tells us about the product.

We can follow the links in both directions:

- **From requirements to tests**, we find requirements with no tests, like R3. When a requirement changes, we can also see which tests have to change with it.
- **From tests to requirements**, we find tests that don't belong to any requirement. Either the test isn't needed, or a requirement was never written down.

A link only shows that a test exists, not that it's a good one. R2 might have two tests that both check the same expired code. The matrix also has to be updated as requirements and tests change, or it gives false confidence.

## Progress and Summary Reports

Both reports use similar numbers, such as tests executed, passed and failed, and defects found. They differ in when they're written and what they help people decide.

| | Test progress report | Test summary report |
| :--- | :--- | :--- |
| **When** | Regularly during testing, such as daily or weekly | At the end of a test cycle or before a release |
| **Purpose** | Show whether testing is on track, and what's in the way | Show what was tested, what was found, and what risk remains |
| **Audience** | The test manager and the project team | Stakeholders and whoever decides on the release |
| **Decision it supports** | What should we change today? | Are we ready to release? |

A **test progress report** might say that 60 of 100 tests have been executed, that the payment tests are blocked because the test server is down, and that help is needed to fix it.

A **test summary report** looks back over the whole cycle. It compares the results with the exit criteria, lists the defects that are still open, says what wasn't tested, and gives a recommendation. Its readers may not know the details of the testing, so it should explain what the numbers mean and not only list them.
