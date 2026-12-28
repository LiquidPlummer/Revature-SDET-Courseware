# GitHub Copilot Context and Instructions

## Chat Modes

**GitHub Copilot** is an AI assistant that works inside the editor. In VS Code, we use it mostly through the Chat view. A picker by the chat input sets the **chat mode**, which decides how much Copilot can do with our request:

| Mode | What it does | When to choose it |
| :--- | :--- | :--- |
| **Ask** | Answers in the chat and changes nothing | We want an explanation, an idea or a piece of code to look at first |
| **Plan**, also started by typing `/plan` | Reads the project, asks questions and writes a plan for us to approve before anything is changed | The work covers several files, or we aren't sure of the approach |
| **Agent** | Edits files, runs commands and works through the results | We know what we want and can check the result |

The choice depends on two questions: do we want anything changed, and how clear is the task?

- "Why does this test fail only on the build server?" is a question, so we use Ask.
- "Move our checkout tests to page objects" affects many files, so we start with Plan.
- "Add the three missing boundary tests to `QuantityRuleTest`" is small, clear and easy to check, so Agent suits it.

If we're not sure, Ask is the safest place to start, because it can't change the project. We can move to another mode once we know what we want.

## What Copilot Uses as Context

The **context** is everything the model is given along with our prompt. Copilot collects some of it for us, and we add the rest. It can include:

- **the file in the active editor**, and any code we've selected
- **files we attach**, with **Add Context** or by typing `#` and the file's name
- **files found by searching the project**, when Copilot looks for code related to the request
- **the conversation so far**, including earlier answers
- **shared instructions**, covered below
- **output we give it**, such as an error message or the results of a test run

The context shapes the suggestions directly. With an existing test class open, new tests tend to use the same names and layout. With only `CartService` open, Copilot sees what the code does but not what it should do, and its tests will reflect that.

A few habits follow from this:

- **Attach what matters.** Copilot may find the right file by searching, or it may not. If the expected results are in a requirements document, we attach it.
- **Leave out what doesn't.** Unrelated files give the model more to be misled by. An old test class with bad habits is an example too.
- **Start a new chat for a new task.** Otherwise the earlier conversation is still in the context. A wrong assumption from ten messages ago can keep coming back.
- **Check what was used.** Copilot usually lists the files it referred to with its answer. If the requirements aren't on the list, the expected results came from somewhere else.

## Shared Instructions

Some information is needed in every request. Instead of typing it each time, we can write it once in a file named `copilot-instructions.md`, in the project's `.github` folder. These **shared instructions** are added to the context of each chat request, and because the file is kept in version control, the whole team gets the same ones.

```markdown
# Project instructions

- This is a Java 21 project, built with Maven. Run the tests with `mvn test`.
- Write unit tests with JUnit 5 and Mockito.
- Keep Selenium locators in page objects, never in test classes.
- Use explicit waits. Never use Thread.sleep.
- Take expected results from the requirements. If one is missing, ask.
```
*An example of `.github/copilot-instructions.md`. Every line is true for any task in the project.*

To decide where something belongs, we ask whether it will still be true for the next task:

| Shared instructions | A single prompt |
| :--- | :--- |
| Tools and versions | What to do now |
| Naming and layout conventions | The requirement being tested |
| How to build and run the tests | The files involved |
| Things to avoid everywhere | Limits for this task, such as "don't change any other file" |

Details of one task don't belong in the shared file. They'd be sent with every other request, where they're a distraction or simply wrong. Shared instructions work best when they're short and specific. "Never use Thread.sleep" can be followed and checked, and "write good tests" can't.

Instructions guide the model, but they don't guarantee anything. We still check that the result follows them, and we update the file when the project changes.

## Information to Keep Out

Whatever is in the context is sent from our computer to a service that runs the model. Before adding something, we ask whether we're allowed to send it there. These should be kept out:

- **Passwords, access keys and tokens.** Anyone who gets hold of one can use it.
- **Personal data**, such as customers' names, addresses and card numbers. Privacy laws and contracts limit where it can go.
- **Production data.** A copy of a real database is full of personal data, even when it's used for testing.
- **Confidential material**, such as a client's code or unreleased plans, unless the company has approved the tool for it.

There are several reasons. Once the information has been sent, we can't take it back. Depending on the plan and its settings, it may be stored for a time or used to improve the product. It can also turn up in the output, such as a real password written into a generated test and then committed.

Information can get into the context without our pasting it. A configuration file may be open in the editor, or a log may have a token in it. In practice:

- Use invented data, such as `pat@example.com`.
- Read logs and error messages before pasting them, and take out anything private.
- Keep secrets out of the project's files, for example in environment variables.
- Use the company's approved tools and accounts. Some plans let an administrator exclude files from Copilot, but that has limits, so it doesn't replace the other habits.

If a secret does get out, we report it and have it changed. Deleting the chat doesn't undo it.
