# 010 - AI-Assisted Testing - Review Questions

Use these questions while you read the notes. Each one points at something worth understanding well enough to talk about on the job.

## 001 - Prompting for Test Work

1. What information in a prompt most affects the quality of the tests that come back?
2. What does a model need to be told to write useful assertions and test data?
3. How do zero-shot, few-shot and chain-of-thought prompting differ, and what kind of task suits each?
4. What can assigning a role to a model influence, and what can't it guarantee?
5. What should be weighed when choosing a model for a testing task?

## 002 - GitHub Copilot Context and Instructions

6. How do Copilot's chat modes differ, and how do we choose between them?
7. What does Copilot draw on as context, and how does that shape its suggestions?
8. What belongs in shared project instructions, and what belongs in a single prompt?
9. What kinds of information should be kept out of an AI tool's context, and why?

## 003 - AI Agents and Agent Mode

10. How does an AI agent differ from a chat assistant in the way it completes a task?
11. What does a custom agent define that a general-purpose one doesn't?
12. What kinds of test work suit an agent, and what makes a task a poor fit?
13. Why are limits placed on the tools and permissions an agent can use?

## 004 - Reviewing and Refactoring AI-Generated Tests

14. How can a generated test pass without verifying anything useful?
15. What does a reviewer learn by making a generated test fail on purpose?
16. How can a reviewer tell whether an assertion reflects the requirement or only the code's current behavior?
17. Why is it risky to have the same model write both the code and the tests for it?
18. What gaps should a reviewer look for in generated test data?
19. How can automation code be refactored with AI without weakening what the tests check?
