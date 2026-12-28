# 007 - Behavior-Driven Development with Cucumber - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - BDD, User Stories and Acceptance Criteria

1. What communication problem does behavior-driven development address?
2. How do acceptance criteria turn a user story into something that can be tested?
3. What makes an acceptance criterion too vague to test?
4. How do behavior-driven and test-driven development differ in focus and in who takes part?
5. How can feature files serve as documentation that stays up to date?

## 002 - Features, Scenarios and Step Definitions

6. How do Gherkin and Cucumber relate to each other?
7. How does Cucumber connect a line in a feature file to the code that runs it?
8. What is the distinct purpose of Given, When and Then in a scenario?
9. Why are scenarios easier to maintain when they describe behavior instead of clicks and fields?
10. How do step parameters let one step definition serve many scenarios?
11. How do feature files, step definitions and page objects divide the work of a test?
12. Why is each scenario written so that it can run on its own?

## 003 - Scenario Outlines, Backgrounds and Rules

13. When does a scenario outline express a requirement better than several separate scenarios?
14. What does a background simplify, and when does it make a feature harder to read?
15. How does a rule help organize the scenarios in a feature?

## 004 - Hooks, Tags and Shared State

16. How do hooks and backgrounds differ in purpose and in who sees them?
17. What kinds of setup belong in a hook, and what kinds belong in a Given step?
18. How do tags control which scenarios run and which hooks apply?
19. How can step definitions share data within a scenario without leaking it into the next one?

## 005 - Test Execution and Reporting

20. What parts do Maven, JUnit and Cucumber each play when a feature file is run?
21. What does a runner class define that the feature files don't?
22. Why might a team produce both HTML and XML reports from the same run?
23. How do failed, skipped and undefined steps differ in what they tell a team?
24. What makes a test report useful to someone who didn't write the tests?
