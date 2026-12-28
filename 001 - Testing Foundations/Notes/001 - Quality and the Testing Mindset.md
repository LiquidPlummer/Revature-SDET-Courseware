# Quality and the Testing Mindset

## Quality Management, Assurance and Control

**Quality management** is everything an organization does to decide how good its product needs to be and to get it there. That includes setting quality goals, planning how to reach them, and improving over time. Quality assurance and quality control are both parts of it. Those two terms are often used interchangeably, but they describe different work.

**Quality assurance (QA)** looks at the process used to build software. Its goal is to prevent defects by improving how the team works, for example by agreeing on coding standards, requiring code reviews, or defining what "done" means.

**Quality control (QC)** looks at the product itself. Its goal is to find out whether what was built meets expectations, and to get problems corrected before release.

Testing is a quality control activity, because it examines the product. It also supports quality assurance. If testing keeps finding the same kind of defect, such as missing input validation, that pattern points to a gap in the process. Fixing each defect is quality control. Changing the process so that the defects stop appearing is quality assurance.

Testing plays the same supporting role for quality management as a whole. Goals don't help unless we can tell whether we're meeting them, and test results are one of the main ways to find out. They show where the product falls short and where the next improvement is most needed.

## What Testing Is For

A **testing objective** is a reason for testing. Finding defects is the most visible one, but testing also sets out to:

- **Reduce risk** by finding the problems that would do the most harm before users meet them.
- **Check that requirements are met**, including any legal or contractual ones.
- **Give people information** so they can make decisions, such as whether a release is ready.
- **Build confidence** in the parts of the product that behave as expected.
- **Prevent defects**, because questions raised while planning tests often expose a problem before the code is written.

This is why a test run that finds nothing still has value. It tells us something about the state of the product that we didn't know before.

## The Tester's Mindset

Developers and testers want the same thing, a product that works, but they approach it from different directions. A developer asks, "How do I make this work?" A tester asks, "How could this fail, and what happens when it does?"

Both questions are needed. Someone building a feature naturally concentrates on the path that leads to success. They also carry their own assumptions into their testing. If a developer misunderstood a rule while writing the code, they're likely to check the code against the same misunderstanding. A tester comes to the feature without those assumptions and tries what the developer may not have considered: empty fields, unusual sequences, a user who clicks twice.

This mindset is skeptical, but it isn't adversarial. A defect report describes the product, not the person who wrote it. Reports that stay factual and specific are easier to act on.

## Manual and Automated Testing

In **manual testing**, a person carries out the steps and judges the result. In **automated testing**, a script carries out the steps and compares the result with an expected value.

Automation does well at work that is repetitive and exact. An automated test follows the same steps every time, finishes quickly, and can be run on every code change without anyone being present. That makes it practical to check hundreds of existing behaviors whenever something changes.

An automated test only checks what it was written to check, though. If a page loads with overlapping text but the button still works, a test of the button passes. People are still needed to:

- judge whether something is clear, pleasant or confusing to use
- notice problems nobody thought to look for
- explore a new feature while it's still changing
- decide what is worth testing in the first place

## Choosing What to Automate

Automating a test costs time up front, and more time whenever the application changes and the test has to be updated. The test needs to be run often enough to repay that cost.

| Good candidates | Poor candidates |
| :--- | :--- |
| Run often, such as on every change | Run once or twice |
| Cover stable behavior | Cover a feature that changes every few days |
| Have a clear pass or fail result | Depend on opinion, such as whether a layout looks right |
| Repeat the same steps with many inputs | Need setup that is hard to reproduce reliably |
| Protect something important, such as login or payment | Cover something rarely used and low in risk |

A login check that is run on every change belongs in the left column. A one-time check that a holiday banner looks right belongs in the right one.
