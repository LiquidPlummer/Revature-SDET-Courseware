# Prompting for Test Work

## What a Model Knows

An AI **model** generates text from two things: the patterns it learned in training, and what we give it in the **prompt**, our request. Training taught it what JUnit tests usually look like. It didn't teach it what our store is supposed to do.

When something is missing, the model doesn't usually stop and ask. It fills the gap with something likely, and the result looks just as confident as the rest. "Write tests for the discount feature" could bring back tidy tests for a 20% discount that our store has never offered.

## The Information in a Prompt

The information that most affects generated tests is **what the code is supposed to do**. Without it, a model can only guess the expected results, or copy them from the code. After that, these make the biggest difference:

- **The code under test**, or at least its class, methods and parameters, so that the tests compile
- **The tools and versions**, such as JUnit 5 and Mockito
- **The scope**: which behavior to test, and what to leave alone
- **The conventions**: how tests are named and laid out
- **The form of the answer**, such as one test class, or a table of cases with no code

```
Write JUnit 5 tests for the attached QuantityRule class.

Requirement: a shopper can order from 1 to 20 of an item. isAllowed returns
true for a quantity in that range and false for any other.

Take expected results from the requirement, not from the code. If the
requirement doesn't say what should happen in some case, list it as a
question instead of guessing.
```
*A prompt that gives the requirement, the tool and where the expected results come from.*

The last sentence gives the model something to do other than guess. The questions it lists are often worth taking to the product owner.

A longer prompt isn't always a better one. Each line should change what comes back.

## Asking for Assertions and Test Data

A test needs an input and an expected result, and a request for "tests" says nothing about either.

For useful **assertions**, the model needs:

- the exact expected result for each rule, such as "$36.00" or "This code has expired."
- what should happen when something goes wrong, including the type of exception and its message
- what else must be true afterward, for example that a rejected code leaves the total unchanged

For useful **test data**, it needs:

- the valid range or format of each input, so that it can work out the partitions and boundary values
- the kinds of data we want: valid, invalid, boundary, empty and missing
- rules that link one input to another, such as a code that only works on orders over $25
- that all of it must be invented, never copied from real customers

"Include edge cases" is vague. "Test 0, 1, 20 and 21" isn't, and neither is "use boundary value analysis on the range 1 to 20".

## Zero-Shot, Few-Shot and Chain-of-Thought

These are three ways to write a prompt. They differ in how much help we give the model with the form of the answer, or with the reasoning behind it.

**Zero-shot prompting** gives the task with no examples. The prompt for `QuantityRule` above is zero-shot. It suits common, well-defined tasks where the usual style is good enough, and it's the place to start.

**Few-shot prompting** includes one or more examples of what we want. The model follows their pattern:

```
Turn each rule into a test name. Follow these examples:

Rule: An expired code is refused.
Name: expiredCodeIsRefused

Rule: A code can be used once per order.
Name: codeCanBeUsedOncePerOrder

Rule: A quantity of 0 is not allowed.
Name:
```
*A few-shot prompt. The examples show the naming style without having to describe it.*

It suits tasks where the format or style matters and is easier to show than to describe, such as matching the team's existing tests. The model copies what's weak in an example as well as what's good, so we choose examples we'd be happy to see repeated.

**Chain-of-thought prompting** asks the model to work through the problem in steps before giving its answer:

```
A discount code works only on orders over $25, only before its expiry date,
and only once per customer.

First, list the conditions. Next, list the combinations of conditions worth
testing, with the expected result of each and the rule it comes from.
Don't write any code yet.
```
*A chain-of-thought prompt. The reasoning comes back as a list that we can check before any tests are written.*

It suits tasks with several rules that affect each other, where an answer given straight away is likely to miss a case. It also lets us correct a mistake in the list before it becomes ten wrong tests. For a simple task, it only makes the answer longer. Some models work in steps by themselves, but asking for the steps still gives us something to review.

The three can be combined. A prompt can include an example and also ask for the cases to be listed first.

## Assigning a Role

**Role assignment** tells the model what point of view to take: "You are an experienced tester reviewing this test plan for missing cases."

A role can influence:

- **what gets attention**: a tester's view brings up invalid input, where a developer's might bring up the design
- **the vocabulary and tone**
- **the level of detail**, for example when the answer is for a product owner

A role can't guarantee that the answer is correct. It adds no knowledge the model didn't have, and it doesn't tell the model our requirements. "You are a senior SDET with 20 years of experience" makes an answer sound more expert, which can hide a mistake.

Specific instructions do more than an impressive title. "Look for missing boundary values and for assertions that can't fail" is more useful than "be an expert".

## Choosing a Model

Most tools let us choose from several models, and the list changes often. Instead of learning the names, we weigh what the task needs:

- **Difficulty.** Renaming tests or making simple data is routine, and a small, fast model does it well. Finding the gaps in a set of linked rules is worth a model that's better at reasoning.
- **Speed.** Larger models tend to take longer, which matters when we're going back and forth.
- **Cost.** Plans often have a usage allowance, and larger models use it up faster.
- **How much it can read at once.** A model has a limit, called its **context window**. A long requirements document and several classes may not fit in a small one.
- **What it accepts.** Only some models can read an image, such as a screenshot of a page.
- **Whether it's approved.** The company or client may allow only certain models, because of where the data is sent.

The best check is to try a task we can judge. The cost includes our time, so a cheap answer that takes an hour to correct isn't cheap. When the results are poor, we look at the prompt first. A better model still can't know a requirement that nobody gave it.
