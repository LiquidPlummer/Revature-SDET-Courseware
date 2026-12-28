# 002 - Test Case Design - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - Anatomy of a Test Case

1. How do a test scenario and a test case differ, and how does one lead to the other?
2. What does a test case need so that someone else can run it and reach the same verdict?
3. Why is the expected result decided before the test is run?
4. How do positive and negative tests differ, and why does a requirement usually need both?
5. What does a negative test need to check beyond the fact that an input was rejected?

## 002 - Equivalence Partitioning and Boundary Value Analysis

6. Why can one value stand in for a whole equivalence partition?
7. Why do defects tend to appear at boundaries, and how does boundary value analysis choose its values?
8. How do two-value and three-value boundary analysis differ, and when is the extra value worth testing?
9. How do the two techniques work together on an input with a valid range?
10. How do these techniques apply to something other than a number, such as the length of a username?
11. Why are invalid partitions tested one at a time instead of combined in a single test?

## 003 - Decision Tables, State Transitions and Use Cases

12. What kind of requirement suits a decision table, and what gaps can the table expose?
13. How do the conditions and actions in a decision table turn into test cases?
14. Why do some systems respond differently to the same input, and how does state transition testing cover that?
15. How do states, events and transitions work together to describe the behavior of a system?
16. Why is it worth testing transitions that shouldn't be possible?
17. How are tests derived from the main and alternative flows of a use case?
18. What makes all three of these black box techniques?

## 004 - Statement and Branch Coverage

19. What can white box testing reveal that black box testing can't, and what can it miss?
20. How do statement and branch coverage differ, and why does full branch coverage include full statement coverage but not the reverse?
21. How does testing each condition in a compound decision go further than testing only its overall outcome?
22. Why doesn't full coverage show that the code is correct?
23. What can happen to a test suite when a coverage percentage becomes the goal?

## 005 - Experience-Based Testing

24. How does error guessing differ from deriving tests from a specification?
25. How does exploratory testing combine learning, test design and execution, and when is it most useful?
26. How can exploratory testing be given enough structure to report on?
27. What does a checklist add to experience-based testing, and what does it leave to the tester?

## 006 - Test Data and Data-Driven Testing

28. Why is test data kept separate from test logic?
29. When does it make sense to run one test against many sets of data, and when does a case deserve its own test?
30. What makes a set of test data effective, and what are the risks of using production data?
31. How do writing test data by hand, generating it and copying it from an existing source compare?
32. How does the way test data is organized affect the upkeep of a test suite?

## 007 - Test Independence and Flaky Tests

33. What does it mean for tests to be independent, and why does it matter when they run in a different order or in parallel?
34. Why is preparing a known state before a test more dependable than relying on cleanup after the previous one?
35. What are the common causes of a test that passes and fails without any change to the code?
36. How does a flaky test damage a suite even when the application is working correctly?
37. How can a flaky test be told apart from a defect that only appears occasionally?
38. Why does automatically rerunning failed tests hide a flaky test rather than fix it?
