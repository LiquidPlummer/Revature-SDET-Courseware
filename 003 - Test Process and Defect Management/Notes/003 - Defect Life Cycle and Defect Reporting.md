# Defect Life Cycle and Defect Reporting

## The Stages of a Defect

The **defect life cycle** is the series of stages a defect passes through from the time it's reported until it's closed. The names vary between teams and tools, but the usual path is:

1. **New:** Someone has found a problem and reported it.
2. **Triaged:** The team has reviewed the report, confirmed that it's a defect, and decided how serious and how urgent it is.
3. **In progress:** A developer has been assigned and is finding the cause and fixing it.
4. **Fixed:** The fix is in a build that can be tested.
5. **Closed:** A tester has verified that the fix works.

```mermaid
stateDiagram-v2
    state "In progress" as InProgress
    [*] --> New
    New --> Triaged: review
    Triaged --> InProgress: assign
    InProgress --> Fixed: deliver fix
    Fixed --> Closed: verification passes
    Fixed --> Reopened: verification fails
    Reopened --> InProgress: assign
    Triaged --> Rejected: not a defect
    Triaged --> Deferred: fix later
    Deferred --> Triaged: review again
    Closed --> Reopened: problem returns
```
*The stages of a defect. Rejected, Deferred and Reopened are departures from the usual path.*

### Why Verification Is Separate

Making a fix and verifying it are separate stages, and usually involve different people. A developer checks the fix against their own understanding of the problem. If they misunderstood the report, the fix and their check will both be wrong in the same way. The person who reported the problem knows what they saw and can tell whether it's gone.

The surroundings matter too. The fix may work on the developer's machine and still be missing from the build, or depend on a setting that the test environment doesn't have. Verification is done in the environment where testing takes place.

## Severity and Priority

**Severity** describes how much harm the defect does to the product. **Priority** describes how soon it should be fixed.

Severity is mostly a technical judgment, so the tester usually proposes it. Priority also depends on business matters such as deadlines, how many customers are affected, and what else the team has to do. It's usually set by whoever is responsible for the product.

The two often match, but they don't have to:

| | High priority | Low priority |
| :--- | :--- | :--- |
| **High severity** | Customers can't pay for their orders | The application crashes when a report covers more than ten years, and the store opened two years ago |
| **Low severity** | The company's name is misspelled on the home page, and a campaign starts tomorrow | An icon on a settings page is slightly out of line |

Keeping them separate lets us describe the damage honestly without arguing about the order of work. If there were only one scale, people would exaggerate the severity of a defect to have it fixed sooner.

## Writing a Defect Report

A developer needs two things from a **defect report**: a way to make the problem happen again, and a clear statement of what's wrong. If they can't reproduce it, they can't find the cause or confirm that a fix works.

| Part | Example |
| :--- | :--- |
| **Title** | Order of exactly $50.00 is charged $8 shipping |
| **Environment** | Test server, build 214, Chrome on Windows 11 |
| **Preconditions** | Logged in as a customer who isn't a member, with an empty cart |
| **Steps to reproduce** | 1. Add one item priced at $50.00. 2. Open the cart. 3. Select Checkout. |
| **Expected result** | Shipping is free, because the requirement says that orders of $50 or more ship free |
| **Actual result** | Shipping is $8.00 |
| **How often** | Every time. Orders of $49.99 and $50.01 are handled correctly. |
| **Severity** | Major |
| **Evidence** | Screenshot of the checkout page |

A few habits make reports more useful:

- **Put the problem in the title.** "Shipping is wrong" could describe dozens of defects. People scan lists of titles when they plan work and look for duplicates.
- **Find the shortest set of steps.** If the problem happens without logging in, leave the login out. Each step we remove narrows the search.
- **Say where the expected result comes from.** Pointing to the requirement prevents an argument later.
- **Report what was seen, not a guess at the cause.** "The shipping calculation uses the wrong comparison" might be right, but if it isn't, it sends the developer to the wrong place. A suspicion can go in a separate note.
- **Report one problem at a time.** Two problems in one report can't be fixed, verified or closed separately.

## Rejected, Deferred and Reopened

Not every report goes straight from New to Closed.

A **rejected** defect is one that the team decides not to act on as a defect. The usual reasons are that the product is behaving as required, that the same problem has already been reported, that nobody can reproduce it, or that the test itself was wrong. A rejection should include its reason. If the reason is that it couldn't be reproduced, the answer is often to add detail and submit it again.

A **deferred** defect is real, but it will be fixed later. The fix may be riskier than the problem, the release may be too close, or other work may matter more. Deferring is a decision that should be recorded with its reason and looked at again, so that it doesn't turn into forgetting.

A **reopened** defect is one that was thought to be fixed and isn't. Either verification failed, or the problem came back after the defect was closed. Reopening the original keeps its history together, which helps because the last fix is the first place to look.

## Showing That a Fix Is Safe

Repeating the original steps is retesting. It shows that the reported case now works, and that's all it shows. Two risks remain:

- **The fix may be too narrow.** A developer could fix the $50 order and leave the same wrong comparison in the mobile checkout. We try related cases: nearby values, other types of customer, and other places where the same rule applies.
- **The fix may have broken something else.** Other features may depend on the code that changed, which is why regression tests follow the retest.

It also helps to add an automated test for the defect. If the problem ever comes back, the suite will show it.

## When People Disagree

A tester says that something is a defect, and a developer says that it works as intended. The way to settle it is to look at the requirement and not at who argues better:

1. **Check the requirement together.** If it's clear, it decides the matter.
2. **If it's unclear or says nothing, ask the person who owns it**, usually a business analyst or stakeholder. Show them what happens now and what each side expected.
3. **Record the decision and update the requirement**, so that the same argument doesn't come up again.

Sometimes the answer is that the product matches the requirement, but the requirement isn't what users need. It isn't a defect in the code, but it's still worth raising as a change to the requirement.

Keeping the discussion on what the product does, with evidence, makes it easier for either side to change their mind.
