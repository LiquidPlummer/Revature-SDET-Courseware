# AI Agents and Agent Mode

## Agents and Chat Assistants

A **chat assistant** answers one message at a time. We ask for a test and it writes one. Then we copy it into the project, run it, and paste the error back into the chat. Every step between the answers is ours.

An **AI agent** is given a goal and works toward it in a loop:

1. Decide on the next step.
2. Use a **tool** to carry it out, such as reading a file or running a command.
3. Look at the result.
4. Repeat until the goal is met, or until it needs our help.

The model behind both can be the same. What's different is that an agent has tools, and that it uses the result of each step to choose the next one. When a test doesn't compile, an agent sees the error and corrects the code without being asked.

This changes our part of the work. With a chat assistant, we check each answer before we use it. With an agent, many steps have been taken by the time we look, so we put more care into the goal at the start and the review at the end.

## Agent Mode

In Copilot, **agent mode** is the Agent option in the chat mode picker. Its tools let it:

- search the project and read files
- create and edit files
- run commands in the terminal, such as `mvn test`
- read the output, and respond to compile errors and failing tests

A prompt for an agent needs everything a good prompt for tests needs, plus a clear end and clear limits:

```
Add tests to QuantityRuleTest for the quantity rules in the attached
requirements. Cover the values on each side of both boundaries.

Run them with: mvn test -Dtest=QuantityRuleTest

Change only QuantityRuleTest.java. If a test fails because the code doesn't
meet a requirement, leave the test failing and tell me. Don't change the
expected result to make it pass.
```
*A prompt for agent mode. It says what to do, how to check it, what may be changed, and what to do about a failure.*

The last part matters. An agent told to "make the tests pass" can do that by fixing the code, by correcting the test, or by changing the expected result to match a defect. All three end with a passing run, and only the first two can be right.

When the agent has finished, VS Code shows the files it changed, and we can keep or undo each change. We read them as we'd read a colleague's work.

## Custom Agents

The built-in agent is general-purpose. A **custom agent** is set up for one kind of work that we do repeatedly. It's a Markdown file in the project's `.github/agents` folder, with a name that ends in `.agent.md`:

```markdown
---
name: Test Reviewer
description: Reviews test classes against the requirements without changing files
tools: ['read', 'search']
---
Review the test classes named in the request against the attached requirements.

Report:
- requirements that no test covers
- assertions that would pass even if the code were wrong
- boundary values and invalid input that are missing

Give the file and line for each finding. If there are no requirements to
compare with, say so and stop.
```
*A custom agent for reviewing tests, saved as `.github/agents/test-reviewer.agent.md`.*

It defines things that a general-purpose agent leaves open:

- **its role**: what it does, how it goes about it, and what it reports
- **its tools**: this one can read and search, but it's given no tool for editing files or running commands
- **its model**, if one suits the job better. This is optional.

Once the file is in the project, we choose the agent by name from the same picker as the built-in modes, and the whole team can use it. Older material calls these **custom chat modes**.

Shared instructions and custom agents do different jobs. Conventions that apply to all work go in the shared instructions. A role that applies only when we choose it goes in a custom agent.

## Work That Suits an Agent

An agent works best when the task has a clear goal and a result that can be checked. Good fits include:

- **adding tests** for rules that are written down
- **repeating a change** across many files, such as replacing a locator strategy
- **fixing compile errors** after a library upgrade
- **finding the cause of a failure** that can be reproduced with a command
- **setting up routine code**, such as a page object for a simple page

A task is a poor fit when:

- **The expected result isn't known.** If nobody has decided what an expired code should do, the agent will choose for us.
- **It needs judgment about people or priorities**, such as what to test first before a release, or whether a page is confusing to use.
- **The result is hard to check.** If reviewing the work takes longer than doing it, nothing has been saved.
- **A mistake would be costly or hard to undo**, such as anything that touches production or real customer data.
- **It's tiny.** Changing one value by hand is quicker than describing it.

Size matters too. One large request brings back one large change that's hard to review. Several small ones, each checked before the next, are easier to correct.

## Tools and Permissions

A wrong answer in a chat does nothing until someone uses it. A wrong step by an agent has already happened. It can delete files, change test data that other people rely on, or send information outside the company. The agent doesn't need to be faulty for this. A misunderstood request is enough, and it works too quickly for us to catch every step by watching.

Limits keep a mistake small. The general rule is **least privilege**: give the agent only what the task needs. A reviewer needs to read files, not edit them.

There are several kinds of limit:

- **Which tools it has.** A tool that isn't available can't be misused. This is firmer than writing "don't edit files", which is only an instruction.
- **Which actions need approval.** By default, VS Code asks us before many actions, such as running a command it hasn't been told to trust. We can allow the action once, or allow similar ones from then on.
- **What it can reach.** We use a test environment and test accounts, never production passwords.

Approval only helps if we read what we're approving. We check the command and what it will act on, and allow it once unless we're sure that every later use would be safe too. Allowing everything is faster, but it removes the moment when we could have said no.

Version control is the safety net. If we commit our own work before the agent starts, we can see exactly what it changed in the project and undo it. That doesn't help with anything it changed elsewhere, such as rows in a database.
