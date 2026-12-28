# Experience-Based Testing

The techniques so far derive tests from a specification or from code. **Experience-based testing** draws on what testers know about how software tends to fail. It's usually an addition to the other techniques, because it finds problems that neither the specification nor the code points to.

## Error Guessing

In **error guessing**, we predict where defects are likely and write tests aimed at those places. The predictions come from past defects, from similar applications, and from knowing the mistakes developers commonly make.

Deriving tests from a specification is systematic. Two testers who apply boundary value analysis to the same rule should arrive at nearly the same tests, and we can say which rules have been covered. Error guessing depends on who is doing it, and there's no way to tell when it's complete. Its strength is that it goes where the specification is silent. Few requirements mention what happens when someone:

- selects Place Order twice in quick succession
- uses the browser's Back button after paying
- pastes a name with spaces before and after it
- enters an apostrophe, an accented letter or an emoji
- loses the network connection halfway through an upload

Recording good guesses, along with the defects they found, lets the rest of the team use them too.

## Exploratory Testing

In **exploratory testing**, learning about the application, designing tests and running them all happen at the same time. We try something, notice how the application responds, and use that to decide what to try next. With scripted tests, by contrast, the design is finished before anything is run.

Suppose we notice that the cart takes a moment to update after we change a quantity. No script mentions it, but it suggests a question: what happens if we select Checkout before the update finishes? The idea for the test came from using the application.

Exploratory testing is most useful when:

- a feature is new, and we're still learning how it behaves
- requirements are thin or out of date
- there isn't enough time to write detailed test cases
- scripted tests all pass, and we want to look for what they missed

It's less suited to checks that must be repeated in exactly the same way, such as regression tests.

### Adding Structure

Unscripted doesn't mean aimless. Without some structure, it's hard to say afterward what was tested. **Session-based testing** supplies that structure:

- A **charter** sets a goal for the session, such as "Explore changing the cart during checkout, looking for wrong totals."
- A **time limit**, often 60 to 90 minutes, keeps the session focused.
- **Notes** record what was tried, what was found, and any questions that came up.
- A short **review** with the team covers the results and what to explore next.

The charter leaves the steps open, so we can still follow what we notice. The notes and charters together show which areas have been explored, for how long, and what was found. A defect found this way should be reproduced and reported like any other, and it's often worth adding a scripted test for it.

## Checklist-Based Testing

In **checklist-based testing**, we work through a list of things to check. The list is built from experience, often from defects that were missed before. A checklist for any form might include:

- Required fields are marked, and leaving one empty shows a message.
- The message appears next to the field it's about.
- What the user typed is still there after an error.
- The form can be completed using only the keyboard.

A checklist adds consistency. Nobody has to remember everything, different testers cover the same ground, and the list can be reused on the next form.

It leaves the details to the tester. Each item says what to check, but not which data to use or which steps to follow. Two testers may test the same item differently, which makes the result harder to repeat exactly but gives more variety than a script. Deciding whether a message is clear enough is also still a judgment.

Checklists need upkeep. We add items when a new kind of defect gets through, and remove those that no longer find anything.
