# Robot Framework and Keyword-Driven Testing

## Keyword-Driven Testing

In **keyword-driven testing**, a test case is a list of named actions, called **keywords**, with the data each one needs. The names are in plain language, such as `Apply Discount Code`. The code that carries out each action is kept somewhere else.

This makes test cases accessible to people who don't program. A manual tester, a business analyst or a product owner can read a test and see what it checks. Once the keywords exist, they can also write new tests by combining them. Someone still has to build and maintain the keywords, and that's where the technical work goes.

**Robot Framework** is a tool for writing and running keyword-driven tests. It's written in Python and installed with Python's package manager, but the tests themselves aren't Python code. They're written in plain text files that end in `.robot`.

Cucumber also separates readable tests from code. The difference is in what gets written. A Cucumber step is matched to a step definition, which we write in a programming language. A Robot Framework test calls keywords, and many of those come ready-made or are built from other keywords without any programming.

## Test Cases and Libraries

A `.robot` file is divided into sections. This one tests discount codes in an online store:

```robotframework
*** Settings ***
Library           SeleniumLibrary
Test Setup        Open Cart Page
Test Teardown     Close Browser

*** Variables ***
${CART_URL}         http://localhost:8080/cart.html
${BROWSER}          chrome
${VALID_CODE}       SAVE10
${EXPIRED_CODE}     SPRING20

*** Test Cases ***
Valid Code Lowers The Total
    Apply Discount Code    ${VALID_CODE}
    Cart Total Should Be    $36.00

Expired Code Is Rejected
    Apply Discount Code    ${EXPIRED_CODE}
    Discount Message Should Be    This code has expired.
    Cart Total Should Be    $40.00

*** Keywords ***
Open Cart Page
    Open Browser    ${CART_URL}    ${BROWSER}

Apply Discount Code
    [Arguments]    ${code}
    Input Text    id:discount-code    ${code}
    Click Button    id:apply-discount

Cart Total Should Be
    [Arguments]    ${expected}
    Element Text Should Be    id:total    ${expected}

Discount Message Should Be
    [Arguments]    ${expected}
    Wait Until Element Is Visible    id:discount-message
    Element Text Should Be    id:discount-message    ${expected}
```
*A complete test suite, `discount_codes.robot`. The cart holds $40 of goods when the page opens, and SAVE10 takes 10% off.*

The indentation shows which lines belong to a test or keyword. At least two spaces separate a keyword from its data, and each piece of data from the next. That's why a keyword's name can contain single spaces.

The suite has three layers:

1. **Test cases** say what is checked, in the language of the store. They mention codes and totals, not buttons or element ids.
2. **Our own keywords** say how each action is done on this page.
3. **Libraries** do the work. A **library** is a set of ready-made keywords, written in code. The `Library` line in the settings makes its keywords available.

**SeleniumLibrary** is the library for browser tests. Its keywords, such as `Open Browser`, `Input Text` and `Click Button`, use Selenium WebDriver to control the browser. In `id:discount-code`, the part before the colon is the locator strategy and the part after it is the value.

Because the layers are separate, each can change without the others. If the Apply button gets a new id, we change one line in `Apply Discount Code`, and no test case is touched.

`Test Setup` and `Test Teardown` name a keyword to run before and after each test. The teardown is run even if the test fails, so the browser is always closed.

## Building Keywords from Other Keywords

A keyword in the `Keywords` section is called a **user keyword**. It's made of other keywords, which can come from a library or be user keywords themselves. `[Arguments]` lists the values it needs, like the parameters of a method.

If several tests check that a code is refused, those steps can become one keyword:

```robotframework
*** Test Cases ***
Expired Code Is Rejected
    Code Should Be Rejected    SPRING20    This code has expired.

Unknown Code Is Rejected
    Code Should Be Rejected    SAVE99    This code is not valid.

*** Keywords ***
Code Should Be Rejected
    [Arguments]    ${code}    ${message}
    Apply Discount Code    ${code}
    Discount Message Should Be    ${message}
    Cart Total Should Be    $40.00
```
*A keyword built from three of our own keywords, and two tests that reuse it with different data.*

This supports reuse in the same way that methods and page objects do:

- The steps are written once, and each test supplies only what's different.
- A change to the page is made in one place, and every test that uses the keyword gets it.
- New tests are quick to write, because most of what they need already exists.

Keywords that several suites need can go in a **resource file**, a file of shared keywords and variables that each suite loads with a `Resource` line in its settings.

## Variables and Test Data

A **variable** gives a value a name, written as `${NAME}`. The `Variables` section keeps the values together, away from the steps that use them. When the expired code changes, we edit one line, and the test cases and keywords stay as they are.

Data reaches a keyword through its arguments. `Apply Discount Code` has no code written inside it, so it works for any code a test gives it.

A variable can also be replaced when we start the run, without editing the file:

```
robot --variable BROWSER:firefox --variable CART_URL:http://test.example.com/cart.html tests
```
*Runs the same tests in a different browser, against a different environment.*

That suits values that depend on where the tests are run, such as the address, the browser or a password that shouldn't be saved in the file.

## Running a Suite

A `.robot` file is a **test suite**, and so is a folder of them. We run either one with the `robot` command:

```
robot tests
robot --test "Expired*" tests/discount_codes.robot
```
*The first command runs every suite in the `tests` folder. The second runs only the tests in one file whose names start with "Expired".*

Each test is listed with PASS or FAIL as it finishes. When a keyword fails, the rest of that test is skipped and the run moves on to the next test. The command's exit code is 0 only if every test passed, so a build server can tell when a run has failed.

## The Report and the Log

Every run writes two HTML files, for two different questions:

| File | Question it answers | What it shows |
| :--- | :--- | :--- |
| `report.html` | Did the run pass? | A summary: how many tests passed and failed, totals for each suite, and the result of each test. The background is green if everything passed and red if anything failed. |
| `log.html` | What happened, and why did it fail? | The detail: every keyword that was run in each test, with its data, result, time taken and any error message. |

We usually start with the report, and open the log when something has failed. Keywords in the log expand to show the keywords inside them, so we can follow a failure from `Cart Total Should Be` down to the library keyword that failed:

```
The text of element 'id:total' should have been '$36.00' but it was '$40.00'.
```
*The error message for a cart total that didn't change.*

When a SeleniumLibrary keyword fails, a screenshot of the page is saved and shown in the log.

A third file, `output.xml`, holds the same results in a form that other tools can read. The report and the log are made from it.
