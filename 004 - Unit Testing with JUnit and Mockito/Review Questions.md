# 004 - Unit Testing with JUnit and Mockito - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - JUnit Test Structure and Lifecycle

1. How does JUnit find and run tests without a main method?
2. Why does JUnit create a new instance of the test class for each test method by default?
3. How does setup that runs before each test differ from setup that runs once per class, and what does each risk?
4. What kinds of work belong in teardown, and why does it need to be executed even when a test fails?
5. How does the arrange, act, assert structure make a test easier to understand?
6. How does JUnit 4 code differ from JUnit 5 code in existing projects?

## 002 - Assertions and Exception Testing

7. How does a failed assertion differ from an unexpected exception in what it says about the code?
8. Why does a test for an expected exception need to fail when no exception is thrown?
9. When is it useful to evaluate several assertions together instead of stopping at the first failure?
10. When do several assertions in one test still describe a single behavior, and when do they point to separate tests?

## 003 - Parameterized Tests and Test Organization

11. What does a parameterized test improve over a loop inside a single test?
12. How do parameterized tests support equivalence partitioning and boundary value analysis?
13. How do tags and suites let a team run only part of its tests?
14. What does disabling a test preserve that deleting it doesn't, and what is the risk of leaving it disabled?

## 004 - Test-Driven Development

15. What does each step of the red, green, refactor cycle contribute, and how does writing the test first influence the design?

## 005 - Test Doubles and Dependency Isolation

16. Why does a unit test replace the real dependencies of the class it tests?
17. How do stubs and mocks differ in what they help a test check?
18. How does passing dependencies in through a constructor make a class easier to test?
19. In an application with controllers, services and repositories, what gets replaced when each layer is unit tested?
20. When is using a real object a better choice than replacing it?
21. What kinds of defects can go unnoticed when dependencies are replaced, and which test level catches them?

## 006 - Mocking, Stubbing and Verifying with Mockito

22. How does a Mockito mock respond to a call that hasn't been stubbed, and how can that mislead a test?
23. How do a mock and a spy differ, and when does each make sense?
24. What does stubbing a dependency to throw an exception make it possible to test?
25. When does verifying a method call add something that checking the result doesn't, and what does excessive verification cost?
26. How do Mockito's annotations reduce setup, and what do they rely on in the design of the class being tested?

## 007 - Integration Testing with a Database

27. What can a test against a real database reveal that a test with a mocked repository can't?
28. How do integration tests and unit tests differ in speed, setup and the range of things that can make them fail?
29. Why does each test need the database to start in a known state, and what are the ways to get it there?
30. How can a test show that the database itself enforces a rule, such as a unique name or a required relationship?
