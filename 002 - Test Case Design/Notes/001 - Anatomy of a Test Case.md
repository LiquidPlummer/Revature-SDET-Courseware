# Anatomy of a Test Case

## From Scenario to Test Case

A **test scenario** is a short statement of something worth testing, such as "a customer applies a discount code at checkout." It says what to test, but not how.

A **test case** is one specific check, with exact data, exact steps and one expected result. A single scenario usually leads to several test cases, because there are several ways it can play out:

- a valid code lowers the total
- an expired code is rejected
- a code that doesn't exist is rejected
- a code is rejected when the cart is below the code's minimum order

Writing scenarios first gives us an overview of what needs testing while it's still quick to change. We can review the list with the rest of the team and notice what's missing before spending time on the details.

The word is used differently in Cucumber, which we'll reach in a later unit. A scenario there has specific steps and expected results, so it's closer to a test case.

## Parts of a Test Case

Someone who has never seen the feature should be able to run a test case and reach the same verdict as the person who wrote it. That depends on leaving nothing to guess.

| Part | Purpose | Example |
| :--- | :--- | :--- |
| **ID and title** | Identify the test and say what it checks | TC-014: Expired discount code is rejected |
| **Requirement** | Show which rule the test comes from | Discount codes can't be used after their end date |
| **Preconditions** | State what must be true before the first step | The cart holds one $40 item. The code SPRING10 ended yesterday. |
| **Test data** | Give the exact values to use | SPRING10 |
| **Steps** | List the actions in order | 1. Open the cart. 2. Enter the code. 3. Select Apply. |
| **Expected result** | Describe what should be seen | The message "This code has expired" appears, and the total is still $40. |

**Preconditions** are easy to forget, because the person writing the test already has everything set up. If the cart is empty when someone else runs this test, they'll see a different message and may report a defect that isn't there.

When the test is run, we record the **actual result** and a status. The test passes if the actual result matches the expected one, and fails if it doesn't. If something prevents it from being run at all, such as a login page that won't load, it's recorded as blocked.

## Deciding the Expected Result First

The expected result comes from the requirement, so it can be written before the test is run, and often before the feature exists. There are two reasons to do it in that order:

- **It keeps the verdict honest.** If we run the test first and then ask whether the result looks right, it's easy to talk ourselves into accepting what we see. A total of $36.40 looks believable until we work out that it should have been $36.00.
- **It tests the requirement too.** If we can't say what should happen, the requirement has a gap, and it's better to find that out now.

"The code is applied correctly" isn't an expected result, because two people could disagree about it. "The total changes from $40.00 to $36.00" leaves no room for that.

## Positive and Negative Tests

A **positive test** uses valid input and normal conditions, and checks that the feature does what it's meant to do. The route it follows is often called the **happy path**.

A **negative test** uses invalid input or a situation that shouldn't be allowed, and checks that the system handles it properly. This is the **sad path**.

A requirement usually needs both because it usually says two things at once. "Customers can use a discount code until its end date" means that a current code works, and also that an expired one doesn't. If we test only a current code, we'd never notice that the end date is being ignored.

## What a Negative Test Checks

Seeing that the input was rejected is only the start. A good negative test also checks that:

- **It was rejected for the right reason.** If an expired code is refused because the page failed to load the cart, the rule about end dates hasn't been tested. To be sure of the reason, everything else in the test has to be valid.
- **The message helps.** It tells the user what went wrong without revealing internal details, such as a database error.
- **Nothing changed.** The total is the same as before, and no partial order was saved.
- **The user can carry on.** They can enter a different code without starting again.
