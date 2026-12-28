# Automated Tests in Continuous Integration

## Testing Every Change

In **continuous integration (CI)**, developers merge small changes into a shared codebase often, usually at least once a day. Each change is built and tested automatically on a separate server.

Compare that with running the tests only before a release. By then, hundreds of changes have piled up. A failure could come from any of them, the developer who made the change has moved on to other work, and the release is waiting.

When tests are run on every change:

- **The cause is easy to find.** If the tests passed before the change and fail after it, the change is the first place to look.
- **Fixes are cheaper.** The developer still remembers the code, and nothing else has been built on top of the mistake.
- **Others aren't held up.** A change that breaks the tests can be stopped before the rest of the team starts working with it.
- **The state of the product is always known.** There's no long period of testing and fixing before anyone can say whether it works.
- **Everyone gets the same result.** The tests are run in one consistent environment, so "it works on my machine" doesn't settle anything.

This only works if people respond to failures. If a failed run is ignored, the next failure is hidden behind it. Flaky tests do particular damage here, because they teach the team to ignore failures.

## Stages of a Pipeline

A **pipeline** is the series of automated steps that a change goes through. Tests at different levels are often placed at different stages:

| Stage | Tests | Why here |
| :--- | :--- | :--- |
| On every change | Unit tests | They finish quickly and need nothing but the code |
| After the unit tests pass | Integration tests | They take longer and need things such as a database |
| After the application is deployed to a test environment | A small set of system tests through the user interface | They're slow and need the whole application running |
| Every night or before a release | The full regression suite and performance tests | They may take hours |

The order puts the fastest tests first. If a unit test fails after two minutes, the change goes back to the developer right away, and nobody waits an hour for browser tests on a build that's already known to be broken.

It also means that the slower, more expensive tests are only run on changes that have passed the cheaper ones. This is the test pyramid put to use: many quick tests give feedback on every change, and a few slow ones confirm that the assembled application works.

The cost is that a problem only the later tests can find is found later. If a nightly test keeps catching the same kind of defect, it's worth asking whether a faster test could catch it sooner.
