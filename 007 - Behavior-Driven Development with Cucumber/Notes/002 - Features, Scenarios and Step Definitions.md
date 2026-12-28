# Features, Scenarios and Step Definitions

## Gherkin and Cucumber

**Gherkin** is a language for writing examples of behavior. It's ordinary sentences with a few keywords, such as `Feature`, `Scenario`, `Given`, `When` and `Then`.

**Cucumber** is the tool that reads Gherkin and runs it as tests. Gherkin by itself does nothing. It's only text until Cucumber connects each line to code.

## A Feature File

```gherkin
Feature: Discount codes
  As a customer
  I want to use a discount code
  So that I pay less for my order

  Scenario: Using a current code
    Given the code "SAVE10" takes 10% off
    And my cart total is $40
    When I apply the code "SAVE10"
    Then the total is $36
```
*One scenario, in a file named `discount_codes.feature`.*

A **feature** describes one capability of the system, with one feature in each file. The lines under its name are a description for the reader, and Cucumber doesn't run them. A **scenario** is one concrete example, made of **steps**.

## Given, When and Then

Each keyword has its own purpose:

- **Given** describes the situation before anything happens. It puts the system into a known state.
- **When** is the action the scenario is about.
- **Then** is the result we expect. It should be something a user or another system could observe.

`And` and `But` continue the step before them, so the `And` above is another Given.

This is arrange, act and assert, in words the whole team can read. Keeping the parts separate shows what's being tested. If a scenario goes When, Then, When, Then, it's testing two behaviors and is usually better as two scenarios.

A Given step can use the quickest way to reach its state, such as an API request or a row in the database. Only the When step has to go through the part of the system we're testing.

## Step Definitions

A **step definition** is a Java method that carries out a step. Its annotation holds the text to match:

```java
@When("I apply the code {string}")
public void iApplyTheCode(String code) {
    cartPage.applyCode(code);
}

@Then("the total is ${int}")
public void theTotalIs(int expected) {
    assertEquals(expected, cartPage.total());
}
```
*Two step definitions. `cartPage` is a page object, as in the Selenium unit.*

When Cucumber reaches a step, it compares the text after the keyword with the text of every step definition. There are three possible outcomes:

- **One matches.** Cucumber calls the method. If it finishes, the step passes, and if it throws an exception, such as a failed assertion, the step fails.
- **None match.** The step is **undefined**, and Cucumber prints a suggested method for it.
- **More than one matches.** The step is ambiguous, and Cucumber reports an error, because it can't tell which one we meant.

The keyword isn't part of the match. A method marked `@Given("I'm on the cart page")` also matches `When I'm on the cart page`. The annotations are there to help us, so two step definitions can't have the same text even if their keywords are different.

## Step Parameters

Values in a step can be passed to the method as **parameters**. In the step definition, a type in braces marks where the value goes:

| In the step definition | Matches in the step | Java type |
| :--- | :--- | :--- |
| `{string}` | Text in quotes: `"SAVE10"` | `String` |
| `{int}` | A whole number: `40` | `int` |
| `{double}` | A number with decimals: `12.50` | `double` |
| `{word}` | One word without spaces: `express` | `String` |

`@When("I apply the code {string}")` works for every code in every scenario. Without parameters, we'd need a method for "I apply the code SAVE10", another for "I apply the code OLD5", and so on.

After a while, a team has a set of steps that can be combined into new scenarios with no new code. This works best when everyone uses the same wording. "I apply the code", "I enter the code" and "I use the code" would need three step definitions that do the same thing.

## Describing Behavior

Here's the same scenario, written as instructions for using the page:

```gherkin
Scenario: Using a current code
  Given I open "/cart"
  When I type "SAVE10" into the "discount-code" field
  And I click the "Apply" button
  Then the "total" element contains "$36"
```
*A scenario tied to the page's fields and buttons. We should avoid this style.*

It has several problems:

- **It breaks when the page changes.** If the Apply button is removed and the code is applied automatically, this scenario is wrong, even though the behavior is the same. Every scenario that uses a code has the same problem.
- **It hides the point.** The reader has to work out that this is about a discount. Nothing says that the cart was worth $40, so we can't tell whether $36 is right.
- **It doesn't help the conversation.** A business person can confirm a rule about discounts, but has no opinion about a field called `discount-code`.

A useful question is whether the scenario would still be true if the page were redesigned. If it wouldn't, some detail belongs in the code instead.

## Three Layers

With Selenium, the work of a test is divided between three layers:

| Layer | Answers | Changes when |
| :--- | :--- | :--- |
| **Feature file** | What should happen? | The business rule changes |
| **Step definitions** | Which actions and checks does each step need? | The wording of a step changes |
| **Page objects** | How is it done on the page? | The page changes |

Step definitions should be short. They take the values from the step, call a page object, and make the assertion. If one contains locators, a change to the page affects step definitions as well as page objects, and we lose the benefit of having both.

## Independent Scenarios

Each scenario has to be able to run on its own, in any order. It creates what it needs in its Given steps and doesn't rely on what another scenario left behind.

Suppose one scenario applies a code and the next one, "Removing a code", assumes that it's still there. If we run only the second, it fails. If the first one fails, so does the second, and the report shows two problems where there's only one. The scenarios also can't be run at the same time to save time.

It matters for readers too. Someone who opens the file to read one scenario should find the whole example there.
