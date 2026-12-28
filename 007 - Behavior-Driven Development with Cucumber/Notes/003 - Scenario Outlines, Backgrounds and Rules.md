# Scenario Outlines, Backgrounds and Rules

These three features of Gherkin keep a feature file short and organized. Each one trades something for that, so it helps to know when not to use them.

## Scenario Outlines

A **scenario outline** is a scenario that's run several times with different values. Placeholders in angle brackets mark where the values go, and an **examples table** supplies them:

```gherkin
Scenario Outline: Adding different quantities to the cart
  When I add <quantity> notebooks to my cart
  Then I see the message "<message>"

  Examples:
    | quantity | message                       |
    | 0        | Quantity must be from 1 to 20 |
    | 1        | Added to cart                 |
    | 20       | Added to cart                 |
    | 21       | Quantity must be from 1 to 20 |
```
*One outline that covers the boundaries of the quantity rule. Cucumber runs it once for each row.*

This is Cucumber's form of data-driven testing. Each row is a separate scenario with its own result, so a failure shows which values caused it. The placeholders are replaced before the steps are matched, so `I add {int} notebooks to my cart` works for every row.

An outline expresses a requirement better than separate scenarios when the steps are the same and only the values change. Side by side in a table, the values show the rule: from 1 to 20 is accepted, and anything outside is refused. In four separate scenarios, the reader has to compare them line by line to find what's different.

Separate scenarios are better when:

- **The situations mean different things.** "An expired code" and "a code that doesn't exist" may have the same steps, but each deserves a name that says what it's about.
- **The steps are different.** If the table needs a column that only some rows use, there's more than one behavior in it.

Every row also takes time to run. Through a browser, that's several seconds each. If a rule needs dozens of combinations, unit tests are a better place for most of them, with a few examples in the feature file.

## Backgrounds

A **background** holds steps that are run before every scenario in the feature:

```gherkin
Feature: Discount codes

  Background:
    Given the code "SAVE10" takes 10% off
    And my cart total is $40

  Scenario: Using a current code
    When I apply the code "SAVE10"
    Then the total is $36

  Scenario: Removing a code
    Given I have applied the code "SAVE10"
    When I remove the code
    Then the total is $40
```
*Both scenarios start with the same code and the same cart.*

It removes repetition, so each scenario shows only what makes it different.

The cost is that a scenario is no longer complete by itself. To understand why the total is $36, the reader has to look at the background as well. That's fine when it's two lines at the top of a short file. It makes a feature harder to read when:

- **The background is long**, and the reader has to remember all of it
- **The file is long**, and the background has scrolled out of sight
- **Not every scenario needs it.** Steps that matter only to some scenarios mislead the reader of the others, and are run for nothing.
- **It holds the detail that matters.** If a scenario is about a $40 cart, the $40 may be clearer in the scenario, even if that means repeating it.

## Rules

A story usually has several business rules, and a feature file with fifteen scenarios doesn't show which rule each one belongs to. The `Rule` keyword groups them:

```gherkin
Feature: Discount codes

  Rule: An expired code can't be used

    Example: The code expired yesterday
      Given the code "OLD5" expired yesterday
      And my cart total is $40
      When I apply the code "OLD5"
      Then I see the message "This code has expired."
      And the total is $40

  Rule: Only one code can be used per order

    Example: Applying a second code
      Given the code "SAVE10" takes 10% off
      And the code "SAVE20" takes 20% off
      And my cart total is $40
      And I have applied the code "SAVE10"
      When I apply the code "SAVE20"
      Then I see the message "Only one code can be used per order."
      And the total is $36
```
*Two rules, each with an example that illustrates it.*

A rule often matches one acceptance criterion. Organized this way, the file reads as a list of what the system promises, with examples as evidence. A rule that has no examples stands out as untested, and an example that doesn't fit under any rule may point to a rule nobody has written down.

`Example` means exactly the same as `Scenario`. It reads more naturally under a rule, but either can be used anywhere.

A rule can also have its own background, which applies only to the examples inside it. That helps when a background suits some scenarios in a feature and not others.

Rules are for features that need organizing. With three scenarios, a rule adds a heading and nothing else.
