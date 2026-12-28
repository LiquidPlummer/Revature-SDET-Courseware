# Test Independence and Flaky Tests

## Independent Tests

A test is **independent** when its result doesn't depend on any other test. It can be run by itself, first, last or alongside others, and the result is the same.

Here's a pair that isn't independent:

1. Test A creates an account for `sam@example.com`.
2. Test B logs in as `sam@example.com`.

Test B passes only if Test A has already been run and has succeeded. This causes trouble in several ways:

- **In a different order**, B is run before the account exists and fails. Test tools don't always run tests in the order they were written.
- **In parallel**, when several tests are run at the same time to finish sooner, B may try to log in while A is still creating the account. It might pass on one run and fail on the next.
- **By itself**, B always fails, which is frustrating for a developer trying to investigate it.
- **When A fails**, B fails too. One defect looks like two, and B tells us nothing about whether login works.

The answer is for Test B to create its own account. Tests that are run in parallel also need to avoid sharing anything they change, so each one should use its own records, for example an email address that is unique to that test.

## Starting from a Known State

A test can only have a predictable result if it starts from a predictable place. There are two ways to arrange that: prepare the state before each test, or clean up after the previous one.

Preparing beforehand is more dependable. Cleanup might never happen, because the previous test could crash, the run could be stopped, or someone could have changed the data by hand. The next test then starts from whatever was left behind, and it fails for a reason that has nothing to do with what it checks.

When a test prepares what it needs, it doesn't matter what happened earlier. It might reset the database to a fixed set of records, or create a new customer for its own use.

Cleanup is still useful for things that would pile up or run out, such as open browsers, connections and temporary files. We just don't rely on it to make the next test correct.

## What Makes a Test Flaky

A **flaky test** passes on some runs and fails on others without any change to the code. Something that affects the result isn't under the test's control.

| Cause | Example | What helps |
| :--- | :--- | :--- |
| **Timing** | The test checks for a message before the page has finished loading | Wait for the message itself, not for a fixed number of seconds |
| **Shared data** | Two tests change the same customer at the same time | Give each test its own data |
| **Test order** | A test relies on a record left by an earlier one | Prepare the state before each test |
| **Outside systems** | A payment provider's test service is slow or unavailable | Replace it with a stand-in we control |
| **Dates and random values** | A test of next-day delivery fails only when it's run on the last day of a month | Use fixed values that the test controls |
| **Environment** | The test machine is short of memory and responds slowly | Use a consistent, dedicated environment |

Timing causes particular trouble in browser tests, so the Selenium and Playwright units come back to it.

## The Damage to a Suite

A suite is useful because a failure means that something is wrong. A flaky test breaks that link. After a few failures that turn out to be nothing, people stop looking into them and simply run the suite again. Sooner or later one of those failures is caused by a real defect, and it gets ignored along with the rest.

The harm spreads past the one flaky test, because people begin to doubt the whole suite. It also costs time, since each false alarm has to be investigated or waited out, and it can hold up a release while the application is working correctly.

## Flaky Test or Intermittent Defect?

An application can be the part that behaves inconsistently. If two customers buying the last item at the same moment can both succeed, that's a defect, and a test that catches it one time in ten looks exactly like a flaky test.

We treat the failure as a possible defect until we know its cause, then narrow it down:

1. **Collect evidence from the failed run**, such as logs, screenshots, the time and the data used. Compare it with a run that passed.
2. **Change how the test is run.** Run it many times by itself, then with the rest of the suite. If it fails only alongside other tests, shared data or order is likely.
3. **Work out which side was wrong.** If the application did the right thing and the test looked too early or used stale data, the test is at fault. If the application gave a wrong result for valid input, it's a defect, however rarely it happens.
4. **Try to reproduce it without the test**, by following the same steps with the same timing. If a user could run into it, it needs a defect report.

## Why Rerunning Isn't a Fix

Many tools can rerun a failed test automatically and report a pass if any attempt succeeds. The report looks better, but whatever caused the failure is still there.

It can hide real defects as well. If a defect makes a test fail one time in five, and the test gets up to three attempts, all three will fail only about 1 time in 125. The defect is still there for users to run into, while the report almost always says that everything passed.

Rerunning does help as a way to gather information, as long as the first failure is recorded and someone looks into it. If a flaky test can't be fixed right away, it's better to move it out of the main suite, give it an owner and fix it soon. That keeps the suite's results believable without pretending that the problem is gone.
