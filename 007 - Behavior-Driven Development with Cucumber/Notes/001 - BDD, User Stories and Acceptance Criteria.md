# BDD, User Stories and Acceptance Criteria

## The Problem BDD Addresses

A business person asks for discount codes. The developer builds what they understood, and the tester checks what they understood. Each has filled the gaps with their own assumptions, and nobody notices until the feature is finished. Does an expired code show an error or do nothing? Can two codes be used together?

**Behavior-driven development (BDD)** addresses this by having the people involved agree on examples before anything is built. A business person, a developer and a tester talk through the feature together and ask, "What should happen if...?" Each brings something different: what the business needs, what's practical to build, and what could go wrong.

The answers are written as concrete examples, in language they all understand:

> The code SAVE10 takes 10% off. My cart total is $40. When I apply the code, the total is $36.

Everybody can read this and say whether it's right. A sentence such as "the system supports percentage discounts" would have hidden the disagreement. Later, the same examples are automated and become tests.

The conversation is the most important part. If a tester writes the examples alone after the feature is built, we get automated tests, but the misunderstanding has already happened.

## User Stories

A **user story** is a short description of something a user needs:

> **As a** customer, **I want** to use a discount code, **so that** I pay less for my order.

It says who wants something, what they want and why. The reason matters, because it helps the team judge whether a solution does the job.

A story is deliberately short. It's a starting point for the conversation, and there isn't enough in it to test.

## Acceptance Criteria

**Acceptance criteria** are the conditions that must be true for the story to be finished. For the discount code story, they might be:

1. A current code takes its percentage off the cart total.
2. An expired code leaves the total unchanged, and the customer sees "This code has expired."
3. Only one code can be used per order.

The story can now be tested. Each criterion states a situation and a result, so we can write at least one example for each. They also set limits on the work: anything that isn't in the list isn't part of this story.

### Criteria That Are Too Vague

A criterion is too vague if two people could look at the same result and disagree about whether it passes:

| Too vague | Testable |
| :--- | :--- |
| Discounts are applied correctly | A 10% code changes a $40 total to $36 |
| Expired codes are handled properly | An expired code leaves the total unchanged and shows "This code has expired." |
| The cart updates quickly | The new total appears within 1 second |

Words such as "correctly", "properly", "quickly" and "user-friendly" are warning signs. They hide a decision that nobody has made yet. The remedy is to ask for an example: "What would we see if it worked?"

## BDD Compared with TDD

Both write the example or test before the code, so they're easy to confuse.

| | Test-driven development | Behavior-driven development |
| :--- | :--- | :--- |
| **Question** | Does this piece of code work? | Are we building what the business needs? |
| **Focus** | The design and logic of a class or method | How the system behaves for its users |
| **Who takes part** | Developers | Business people, developers and testers |
| **Written in** | Code | Everyday language, connected to code |

They work well together. An example from the BDD conversation describes the behavior from the outside, and a developer can use TDD to write the classes that make it work.

## Examples as Documentation

In BDD, the agreed examples are kept in **feature files**, plain text files that are stored with the code and run as tests.

An ordinary document describes what the system was meant to do when somebody wrote it. The system changes, nobody updates the document, and after a while nobody trusts it. A feature file can't fall behind unnoticed in the same way. If the behavior changes and the file doesn't, a test fails. Someone then has to decide which is wrong, the code or the example.

This depends on two things. The files have to be run regularly, since an example that's never run is only another document. They also have to stay readable. A feature file full of technical details is still a test, but nobody from the business will read it.
