# 005 - API Testing - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - API Testing and Common Defects

1. What can tests at the API level check that tests through the user interface can't, or can only check slowly?
2. Which parts of a response are worth checking besides the status code?
3. What does a thorough set of negative tests for an endpoint cover?
4. What kinds of defects are typically found in an API?
5. How can a sequence of requests, such as create, read and delete, reveal defects that single requests don't?
6. Why does access control have to be tested at the API even when the user interface hides restricted actions?

## 002 - Bruno Requests, Scripts and Environments

7. How do scripts that run before a request and scripts that run after the response divide the work of a test?
8. Why might a value from one response be needed in the next request, and how does Bruno make that possible?
9. What do environments and variables solve that hard-coded values don't?
10. How does running a collection against a data set extend what one request can test?

## 003 - API Test Automation with REST Assured

11. How does the given, when, then structure map onto an HTTP request and its checks?
12. What does an API test written in Java offer that a Bruno collection doesn't, and when is Bruno the better fit?
13. Why are request and response bodies often mapped to Java objects instead of handled as raw strings?
14. Why does an API that uses login sessions need the session carried from one request to the next, and what does that mean for test setup?
