# 006 - Selenium WebDriver - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - WebDriver Architecture and Browser Setup

1. How does a command in test code reach the browser, and what part does the driver play?
2. What kinds of testing is Selenium WebDriver unable to do on its own?
3. Why does a driver have to match its browser, and how does Selenium Manager replace manual driver setup?
4. What do browser options control, and what does running without a visible window change?
5. Why does every test need to end its browser session, even when it fails?
6. How does closing a window differ from ending the whole session?

## 002 - Navigation, Locators and CSS Selectors

7. How does opening a page directly by its address differ from reaching it through the application, and what does each one test?
8. What makes a locator likely to keep working as a page changes?
9. How do the available locator strategies compare, and why is a unique ID often the first choice?
10. How do CSS selectors identify an element by its attributes and its position in the page?
11. How do searches for one element and for many elements behave differently when nothing matches?
12. What causes a reference to an element to go stale?

## 003 - XPath

13. How do absolute and relative XPath expressions differ, and why does an absolute path break easily?
14. How does XPath find an element by its text or by its relationship to another element?
15. How do functions and logical operators narrow down an XPath match?
16. When is matching part of a value more reliable than matching all of it, and what is the risk?
17. Why can selecting by position give a different result depending on how an expression is grouped?
18. How do XPath and CSS selectors compare, and what decides which one suits an element?

## 004 - Element Interaction and the Actions API

19. Why can an element be found on the page but still not accept a click or typed text?
20. How does a click made through Selenium differ from one triggered with JavaScript, and what does the JavaScript version skip?
21. What kinds of user behavior need the Actions API instead of the basic interaction methods?
22. Why does Selenium's support for select elements not work on custom-built dropdowns?

## 005 - Waits and Synchronization

23. Why can a test run ahead of the page even after the page has loaded?
24. Why is a fixed pause both slow and unreliable?
25. How do implicit, explicit and fluent waits differ in what they wait for?
26. Why is it often not enough to wait for an element to be present?
27. Why can combining implicit and explicit waits lead to unpredictable wait times?

## 006 - Alerts, Windows, Frames and Screenshots

28. Why does the driver have to switch to an alert, window or frame before working with it?
29. How does an alert created by the browser differ from a dialog built into the page?
30. Why does the driver need to switch back after it finishes with a frame or closes a window?
31. How does a test keep track of several windows and return to the original one?
32. What does a screenshot add to a failed test result, and what can't it show?

## 007 - Page Object Model

33. What problem does the Page Object Model solve as a suite grows?
34. What belongs in a page object, and what belongs in the test?
35. Why are assertions usually kept out of page objects?
36. How does a page object limit the effect of a change to the user interface?
37. What does it express when a page object method returns another page object?
38. What does Page Factory do in existing page objects, and how does that differ from using locators directly?

## 008 - Selenium IDE and Grid

39. What is Selenium IDE used for, and what are the limits of recorded tests?
40. What problem does Selenium Grid solve that running tests on one machine doesn't?
