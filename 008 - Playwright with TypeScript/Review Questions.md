# 008 - Playwright with TypeScript - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - Playwright Architecture and Setup

1. How does the way Playwright controls a browser differ from Selenium WebDriver?
2. What is a browser context, and how does it isolate tests without starting a new browser?
3. What kind of shared state does a browser context not isolate?
4. Why does Playwright manage its own browser versions?
5. Why are Playwright actions awaited, and what can happen when one isn't?
6. What does Playwright's test runner provide beyond controlling a browser?
7. How can one set of tests cover several browsers, and what does that cost?

## 002 - Locators, Actions and Assertions

8. How does automatic waiting change the way a test is written compared with Selenium?
9. How does a Playwright locator avoid the stale element problem?
10. What are the advantages of locating elements by what a user sees, such as a role or label?
11. How do assertions that retry differ from assertions that check once?

## 003 - Fixtures

12. What does a fixture offer that setup and teardown hooks don't?
13. How does a test receive only the fixtures it needs?
14. What kinds of setup are worth turning into a custom fixture?
15. How can a fixture supply page objects to the tests that need them?
16. What is the trade-off between creating a fixture for each test and sharing it across many tests?

## 004 - Recording, Tracing and Debugging

17. What does recorded test code usually need before it belongs in a suite?
18. How does inspecting the page while writing a test lead to better locators?
19. What does a trace show about a failure that a screenshot or video doesn't?
20. What can logging from a test add to what a trace already records?
21. Why might a team capture traces and videos only for failing tests?

## 005 - Visual Testing

22. What can a visual test catch that a functional assertion misses?
23. Why can the same page produce different screenshots, and how does that affect baseline images?
24. How can changing content, such as dates or animations, be kept from causing false failures?
25. Why does updating a baseline image need a human decision?
