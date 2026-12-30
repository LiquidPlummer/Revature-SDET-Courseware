# Module 003 - My Answers

Type under each question. Short is fine.

---

## 001 - Testing Team Roles

**1. How do the responsibilities of a test manager, tester, business analyst and stakeholder differ?**

TM: How will we test this and are we on track? - Plan the work and report on risk
T: Does it behave the way it shoul? - Design tests, run them, report bugs, check fixes
BA: What does the business need, and is it written clearly? - Sit between the business and the tech team
SH: Does this meet our needs, are we ready to release? - A customer, a user, dep head makes or approve the release decision

Ask the BA -> BA Asks SH -> SH decides -> BA updates req -> you write test -> TM adjusts plan if needs time
---

## 002 - Software Testing Life Cycle

**2. How does the software testing life cycle differ from the software development life cycle, and where do they meet?**

SDLC covers making software from reqs to maintainance. STLC focuses just on the tests. Both start at req, testers need a finished build, defects go back and fixes come over, and test results feed the release decision.

**3. What does each phase of the testing life cycle produce that the next phase depends on?**

Phase	                    What it produces
1. Requirement analysis	    A list of what can be tested
2. Test planning	        A test plan and schedule
3. Test case design	        Test cases and data
4. Environment setup	    A working place to test
5. Test execution	        Results and defect reports
6. Test closure	            A summary report and lessons learned

without the list from phase 1, the plan is a guess, and without data and an environment, you can't run anything.

**4. Why is a test environment set up to resemble production?**

Because a result only matters if it can resemble what will happen during a simulated user interaction. If prod runs a newer db a query can pass in testing but fail live. 

**5. What do entry and exit criteria protect a team from?**

Entry criteria is what must be true before we start. It protects us from starting too soon. Exit criteria is what must be true before we finish. That protects us from stopping too soon or never stopping.

**6. How do exit criteria help a team decide whether testing is finished when some defects are still open?**

We decide which open bugs left are acceptable. Criticals mean you arent done

**7. How does the testing life cycle fit alongside development when work is done in short iterations?**

IN short iterations the same phases happen in small pieces for each feature, We ask questions while the stories are beign discussed, writee tests while devs build and test as soon as it's ready instead of leaving testing for last min.

---

## 003 - Defect Life Cycle and Defect Reporting

**8. What stages does a defect pass through, and why is verifying a fix separate from making it?**

New -> Triaged -> In Progress -> Fixed -> Closed

Verifying a fix seperate from making it because Fixed just means a Fixed is in the build but not that it actually has been tested or verified. Only after that is it closed. if the developer misunderstood the bug, their fix and their own check will be wrong in the same way, so a different person should verify it.

**9. How do severity and priority differ, and how can a defect be high in one and low in the other?**

Severity means how dangerous is this bug/how much damge it does. Priority means how soon to fix it. A defect can be high in serverity and low in priority because the damage is high but this defect only exists in an admin panel last used 5 years ago.

**10. What does a defect report need so that a developer can reproduce and understand the problem?**

Specfic title, enviorment, preconditions, shortest steps, expected and actual results, how often it happens, severitym evidence (screenshot/screen recording).

**11. Why might a defect be rejected, deferred or reopened instead of moving straight to closed?**

Rejected -> working as required, no one can repro, test was wrong
Deferred -> real but fix is coming later
Reopened -> fix failed or bug persists

**12. Why isn't repeating the original failing steps enough to show that a fix is safe?**

Repeating is only retesting. The fix might be too narrow meaning it fixed something at the reported location but it is still broken for a releated case somewhere else. Or it may have even broken somethign else. Run the regression tests 

**13. How can a disagreement over whether something is a defect be settled?**

Sitting down with the developer and looking over the requiremenets together. If that doesn't clear it, ask whoeever ownes it and record the answer and update the reqs.

---

## 004 - Test Documentation and Traceability

**14. What different questions do a requirements specification, a test plan and a test schedule answer?**

SRS -> What should the product do?
TP -> What will we test and how?
TS -> When and by whom?

**15. What does tracing tests back to requirements show that a count of passing tests doesn't?**

Shows when nobody has tested something. Count tells you about the tests and tracing tells you about the product. 

**16. How do a test progress report and a test summary report differ in purpose and audience?**

Progress report (regularly) -> For test managers and the team - What should we change today?
Summary report (at the end) -> For stakeholders - Are we ready to release?

---

## 005 - Automated Tests in Continuous Integration

**17. What does a team gain by running automated tests on every change instead of only before a release?**

The time it will take to fix it now is significantly less than if we were to wait till right before release. Developers remember their code as well which gives an advantage. you know exactly which change broke it. Before a release, it could be any of hundreds.

**18. Why are different levels of tests often run at different stages of a pipeline?**

follows the testing pyramid to save time:
fastest first: unit tests on every change, then integration tests, then a few UI tests once the app is deployed, then the full regression and performance tests overnight
