# Software Testing Life Cycle

## Two Life Cycles

The **software development life cycle (SDLC)** covers everything involved in producing software: gathering requirements, designing, building, testing, releasing and maintaining it.

The **software testing life cycle (STLC)** covers the testing work in more detail. It shows that testing is more than running tests, because there's work to do before and after.

The two run alongside each other and meet at several points:

- **Requirements** are the starting point for both. While developers plan how to build a feature, testers plan how to test it.
- **A finished build** has to come from development before tests can be executed.
- **Defects** go from testing back to development, and fixes come the other way.
- **Test results** feed into the decision to release.

## The Phases

Each phase produces something that the next one needs.

| Phase | What happens | What it produces |
| :--- | :--- | :--- |
| **1. Requirement analysis** | We study the requirements, raise questions, and work out what can be tested | A list of test conditions, and clearer requirements |
| **2. Test planning** | We decide on scope, approach, people, tools and timing | A test plan and a schedule |
| **3. Test case design** | We turn test conditions into test cases and prepare data | Test cases, automated tests and test data |
| **4. Environment setup** | We prepare the place where tests will be run | A working test environment |
| **5. Test execution** | We run the tests, report defects, and retest fixes | Test results and defect reports |
| **6. Test closure** | We review the results and what we learned | A summary report and improvements for next time |

Phases 3 and 4 can overlap, since both depend on the plan and both have to be ready before execution.

Two terms belong to the first phase. The **test basis** is whatever we derive tests from, such as requirements, user stories and designs. A **test condition** is something in the test basis that we can test, such as "a discount code stops working after its end date." In the design phase, each condition leads to one or more test cases.

The links between phases explain why skipping one causes trouble later. Without test conditions, the plan is a guess about how much work there is. Without a plan, the test cases may cover the wrong things in too much detail. Without prepared data and a working environment, execution stops on the first day.

## The Test Environment

The **test environment** is the hardware, software, settings and data that the tests are run against. It's set up to resemble production, because a result is only useful if it tells us what will happen there.

Differences can mislead us in both directions. If production uses a newer version of the database, a query that works in testing may fail after release. If the test server has far less memory, we may spend days investigating slowness that no user would ever see.

An exact copy is rarely practical. Outside systems such as payment providers are often replaced with test versions, and the hardware may be smaller. The differences should be known and written down, so that we can judge which results to trust.

## Entry and Exit Criteria

**Entry criteria** are the conditions that must be met before a phase starts. **Exit criteria** are the conditions that must be met before it's finished. Any phase can have them. For test execution, they might be:

| Entry criteria | Exit criteria |
| :--- | :--- |
| The build is deployed to the test environment | Every planned test has been executed |
| The smoke tests pass | Every requirement has at least one passing test |
| Test cases have been reviewed | No critical or major defects are open |
| Test data is loaded | All other open defects have been reviewed and accepted |

Entry criteria protect us from starting too soon. Testing a build that can't get past the login page wastes a day and produces a pile of defect reports with one cause.

Exit criteria protect us from stopping too soon, or from never stopping. Without them, "finished" tends to mean "out of time." They're agreed in advance, while nobody is under pressure, so the standard can't quietly drop as the deadline gets closer.

### Finishing with Defects Still Open

Testing rarely ends with no known defects, so useful exit criteria don't demand that. They say which defects are acceptable. In the example above, an open critical defect means that we aren't finished, while a misaligned label can stay open once the people responsible have looked at it and accepted it.

This changes the question from "Is the product perfect?" to "Is the remaining risk one we've agreed to take?" If the criteria can't be met before the deadline, the choice is to allow more time or to release anyway. That choice belongs to the stakeholders. Our part is to show them which criteria weren't met and what risk that leaves.

## Working in Short Iterations

In a long project, the phases might each take weeks. When a team works in iterations of a week or two, the same activities still happen, but on a small scale and for each feature:

- **Analysis** happens when the team discusses a user story. Testers ask about unclear rules before anyone starts building.
- **Design** happens while the developers are building the feature, so the tests are ready when it is.
- **Execution** starts as soon as the feature is ready, not on the last day of the iteration.
- **Closure** becomes a short review at the end of the iteration.

Some work continues across iterations. The environment stays in place, the overall plan is adjusted as we go, and the regression tests keep growing. Because every iteration can break something built in an earlier one, those regression tests are run again and again, which is a strong reason to automate them.

Exit criteria still apply, often as part of the team's agreed definition of "done." A story isn't done when the code is written. It's done when it has been tested and meets the criteria.

The common mistake is to build for most of the iteration and leave all of the testing to the end. Defects are then found when there's no time to fix them, and the work spills over into the next iteration.
