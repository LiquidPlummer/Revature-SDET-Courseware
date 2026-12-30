# Module 002 - My Answers

Type under each question. Short is fine.

---

## 001 - Anatomy of a Test Case

**1. How do a test scenario and a test case differ, and how does one lead to the other?**

A scenario names what exactly you are testing. The test cases are the how. What path are we going to go down for this scenario. One leads to the other because you must have a scenario before a test case so it's harder to miss somethign important with that smaller list. 

**2. What does a test case need so that someone else can run it and reach the same verdict?**

Test case needs same preconditions, data, and steps and the expected result. 

**3. Why is the expected result decided before the test is run?**

So we're not coping with the final result of the test and convince ourselves that that is what we expected.

**4. How do positive and negative tests differ, and why does a requirement usually need both?**

Positive, or happy path, tests and negative, sad path, tests differ in what path we're taking. Posiitve means we're going to assume everything goes correctly within the test checking the normal expected route where sad path is testing if some case goes wrong. A rquirement usually needs both because a rule can mention 2 things at once. "You can withdraw up to your balance" also means "you cannot withdraw more than your balance".

**5. What does a negative test need to check beyond the fact that an input was rejected?**

It needs to check that it was rejected for the right reason. that the message is helpful and not showing a generic error like a db exception. It needs to check if the data stayed the same meaning nothing changed and no transactions were committed. It also needs to check if the customer can try again without completely starting over. 

---

## 002 - Equivalence Partitioning and Boundary Value Analysis

**6. Why can one value stand in for a whole equivalence partition?**

Because the same logic handles all of them. Testing $100 would be the same as testing $101 unless said otherwise.

**7. Why do defects tend to appear at boundaries, and how does boundary value analysis choose its values?**

Because here is where the developer decided the logic from the requirements. Whether to use < or <=. Boundary balue analysis chooses it's values by testing both sides of each edge.

**8. How do two-value and three-value boundary analysis differ, and when is the extra value worth testing?**

two value boundary analysis will test both sides of the edge giving us a happy and a sad path. three way is testing less, exact, and above a boundary and is worth testing where we have a rule that has == that may have been meant to be >= so this will catch that. Save it for a place where mistakes are expensive, like payments. 

**9. How do the two techniques work together on an input with a valid range?**

Partitioning tells you which behaviors exist, and boundaries tell you where one turns into another. Then you add a value for any group the edges didn't reach, like "abc." STUDY!!!! --------------------

**10. How do these techniques apply to something other than a number, such as the length of a username?**

a string like username has length requirements as well and those become our edges. 

**11. Why are invalid partitions tested one at a time instead of combined in a single test?**

to avoid error masking where we're testing an outcome that combines multiple fialures so we won't know which one is actually failing. one of those checks might not exist at all, and the test would still pass.

---

## 003 - Decision Tables, State Transitions and Use Cases

**12. What kind of requirement suits a decision table, and what gaps can the table expose?**

When several conditions together decides a result. The gaps the table can expose are combinations where the requirements never covered leading to questioning what is the expected outcome for that case.

**13. How do the conditions and actions in a decision table turn into test cases?**

The conditions are the preconditions and the actions would be the expected result. It spells out its own test case. this is correct be confident bruh

**14. Why do some systems respond differently to the same input, and how does state transition testing cover that?**

because some precondition might be in a different state like an account being open/closed. State transition testing covers this because now each will have their own test.

**15. How do states, events and transitions work together to describe the behavior of a system?**

States is the current state of something, events is what happens, and transitions is the move it causes. You test every allowed move atleast once. 

**16. Why is it worth testing transitions that shouldn't be possible?**

It may not be possible on the front end since the button is disabled but if someone we're to curl a request to our api and still call it from the backend then that is bad. We need to ensure the state didn't change

**17. How are tests derived from the main and alternative flows of a use case?**

The main flow is when everythign goes right and alternative flows branch off when something changes. One test for the main, and then another test for each branch. 

**18. What makes all three of these black box techniques?**

The tests come from what the system is supposed to do not from any code. 

---

## 004 - Statement and Branch Coverage

**19. What can white box testing reveal that black box testing can't, and what can it miss?**

Anything that the developer had decided that wasn't explicit in the requirements like some sort of special handling. It can miss things that were'nt build but are in the reqs which is what black box can reveal.

**20. How do statement and branch coverage differ, and why does full branch coverage include full statement coverage but not the reverse?**

Statement coverage checks if every line has run vs branch coverage that checks if every decision went both ways. like an if two branches

**21. How does testing each condition in a compound decision go further than testing only its overall outcome?**

Condtion testing checks that each one has been both true and false on the both sides of the ||. Java will return immedieate if the left side is true meaning if we only have tests for that left side that's technically 100% statement coverage but it doesn't test every outcome. (50% branch)

**22. Why doesn't full coverage show that the code is correct?**

Coverage just checks if the code ran not that it's correct. I can have a test that might not check the result at all or I may have missed a revealing value etc.

**23. What can happen to a test suite when a coverage percentage becomes the goal?**

People will write tests for simple getters or tests that check nothing which will contribute to that coverage percentage but now we have tests that don't get better. 

---

## 005 - Experience-Based Testing

**24. How does error guessing differ from deriving tests from a specification?**

You predict where bugs are based off personal past bugs or common mistakes. This differs because each person can bring their own tests to the table compared to going off the requirments which may lead to boundary testing, a test that can be made by anyone. 

**25. How does exploratory testing combine learning, test design and execution, and when is it most useful?**

Explorartory testing is learning, designing, and running tests at the same time. You may notice somethign when clicking around qand decide to experiment on it. This is the most useful for a new feature, reqs are thin, or you're short on time and just finding out what your tests you have already may have missed. 

**26. How can exploratory testing be given enough structure to report on?**

You can do session-based testing which you start with a charter which is a goal, and a timelimit. You take notes and then review them with the team afterwards giving you something to report on.

**27. What does a checklist add to experience-based testing, and what does it leave to the tester?**

Checklist adds the what to check but still leaves us, the testers, responsible for the data and steps and preconditions.

---

## 006 - Test Data and Data-Driven Testing

**28. Why is test data kept separate from test logic?**

logic is the steps and checks and the data is thew values. keeping them seperate means only one can change without touching the other. 

**29. When does it make sense to run one test against many sets of data, and when does a case deserve its own test?**

It makes sense when the steps and checks are the same but the values is different. A case deserve it's own tests when it needs different steps or has a different check or stands for an important rule that deserves it's own name.

**30. What makes a set of test data effective, and what are the risks of using production data?**

When it covers different behaviors not just the happy path. The risk of using production data is we may be using a real customers private information. We could use their email and actually end up sending them an email from a test. If we have to do this, we should data mask. 

**31. How do writing test data by hand, generating it and copying it from an existing source compare?**

Writing tests by hand gives you control but it's slow. Generatign tests is fasts and good for large amounts but the values can be unrealistic. Copying from exisiting data is risky because may contaon PII or not even include what we need. 

**32. How does the way test data is organized affect the upkeep of a test suite?**

If every test shares one big set of data, one change to one row for their test can cause it to break other tests. 

---

## 007 - Test Independence and Flaky Tests

**33. What does it mean for tests to be independent, and why does it matter when they run in a different order or in parallel?**

Independent means the test will result int he same thing no matter what runs before, after, or along side it. It matters when they run in a different order or in prallele because steps may require some other thing to be done first before it can execute this step. It can now fail when out of order because of that. Which is why @BeforeEach is great (or just making it's own account for the step that may need an account keeping it an independent test)

**34. Why is preparing a known state before a test more dependable than relying on cleanup after the previous one?**

Cleanup might never happen becaue a test can crash or someone can stop the run halfway. (You mention @BeforeEach here lol. crazy since i made that connection before i even saw it was mentioned here)

**35. What are the common causes of a test that passes and fails without any change to the code?**

Netowrk, timing, shared data or test order, dates, the enviorment, outside systems.

**36. How does a flaky test damage a suite even when the application is working correctly?**

When there are a few false alarms we let our gaurd down and just pass it as a flaky test which may make us ignore a real bug. Jebaited

**37. How can a flaky test be told apart from a defect that only appears occasionally?**

Collect the logs and compare a pass with a fail. Running them alone along side the rest and if it only fails with the others it's shared data. 

**38. Why does automatically rerunning failed tests hide a flaky test rather than fix it?**

It masks intermittent failures by turning a failing build green on a subsequent attempt, leaving the underlying instability unresolved.
