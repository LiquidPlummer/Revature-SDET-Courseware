# Evaluating Non-Deterministic Systems

## Testing AI and Testing with AI

These sound alike, but they're different jobs:

| | Testing with AI | Testing an AI system |
| :--- | :--- | :--- |
| **What's being tested** | Ordinary software, such as a shopping cart | Software whose results come from a model, such as a support assistant |
| **What AI is for** | A tool that helps us write or run the tests | The thing that might be wrong |
| **Expected results** | Usually exact: the total is $36.00 | Often a range of acceptable answers |
| **What we review** | Whether the generated tests check the requirement | Whether the system's answers are good enough, often enough |

The two can be combined. We might use an AI tool to help write tests for an AI system, and then both the tests and the system need checking.

Much of an AI system is still ordinary software. The page that shows the answer, the database behind it and the login can all be tested in the usual way. The methods here are for the part where a model decides the result.

## Non-Deterministic Output

Ordinary code is **deterministic**: the same input gives the same result every time. Many AI systems are **non-deterministic**: the same input can give different results.

Suppose our online store has a support assistant, and the store accepts returns within 30 days of purchase. We ask it twice, "Can I return a stapler I bought 12 days ago?"

- "Yes. You can return items within 30 days of buying them."
- "You're well inside our 30-day return period, so that's no problem."

Both answers are right, and `assertEquals` could accept only one of them. An exact expected result would fail good answers for their wording. Some services have a setting that reduces the variation, but a small change to the question, or a new version of the model, can still change the words.

Exact results do work when the output is limited to a few values. If a model sorts messages into "return", "delivery" or "other", we can check the category exactly. For open text, we check other things:

- **Facts that must be there**: the answer says that the return is allowed, and gives the 30-day limit.
- **Things that must not be there**: it doesn't promise a refund by a certain date, because the policy has none.
- **Form**: it's under 100 words, or it's valid JSON with the fields we need.
- **Meaning**: it says the same thing as a reference answer that someone has approved. A person can judge this. So can another model, but a model used as a judge makes mistakes too, so we compare a sample of its scores with a person's.
- **Consistency**: asking the same thing in different words doesn't change the decision.

We still need requirements. "The answer should be good" can't be tested. "The answer must give the 30-day limit and must not promise anything outside the policy" can.

## Repeated Runs and Thresholds

One pass tells us little about a system that gives different answers. If the assistant is right 80% of the time, a single run passes four times out of five. Even ten runs would all pass about one time in ten. A single failure is just as hard to read, because it could be a rare slip or a common one.

So we run many examples, run each one several times, and measure how often the result is acceptable. Then we compare that rate with a **threshold**, the lowest rate we'll accept:

```java
@Test
void givesTheReturnPeriodReliably() {
    int passed = 0;
    for (int i = 0; i < 50; i++) {
        String answer = assistant.ask("Can I return a stapler I bought 12 days ago?");
        if (answer.contains("30 days") || answer.contains("30-day")) {
            passed++;
        }
    }
    assertTrue(passed >= 48, "Acceptable answers: " + passed + " of 50");
}
```
*Asks the same question 50 times and requires at least 48 acceptable answers, which is 96%.*

This check is simple, and it isn't perfect. "Sorry, you're outside our 30-day limit" would pass, although it's wrong. We test the check itself, using answers we know to be good and bad, before we trust its numbers.

The threshold should be agreed before the run, by the people who own the product. If it's chosen after we see the result, it's easy to pick a number that passes. It depends on what a mistake costs:

- A clumsy sentence is harmless, so a lower rate may be fine.
- A wrong answer about the return period costs money and trust, so we want a high one.
- Some results aren't acceptable at any rate, such as showing one shopper another shopper's address. A single case is a failure.

One overall rate can also hide a weak area, so we look at the rate for each kind of question as well.

We run the same evaluation again whenever the model, its instructions or its data changes, and compare the results. A small difference, such as 93 of 100 before and 94 of 100 after, may be only chance. More runs make it easier to tell.

## Evaluation Examples

An **evaluation example** is an input together with what a good result looks like. A set of them does the job that test cases do for ordinary software, and the measurements can't be better than the set. A set can be trusted when:

- **The expected results are right.** They come from the requirements, such as the return policy, and someone who knows the subject has checked them. They aren't copied from the system's own answers.
- **It looks like real use.** It has the questions that shoppers really ask, in the way they ask them, including short and badly spelled ones.
- **It includes the difficult cases**: rare questions, questions with no good answer, and ones where a mistake would do harm.
- **The system hasn't seen it before.** If the examples were used to train or adjust the system, a high score may show only that it remembers them. We keep the evaluation set separate.
- **It's big enough** in each area we want to draw a conclusion about. Three examples about gift cards say very little about gift cards.
- **It's kept up to date.** If the return period changes to 60 days, the old examples would mark correct answers as wrong. We keep the set in version control, like any other test.

Real conversations are a good source of examples, but we remove personal data before using them.

## Expert Evaluation

In **expert evaluation**, people who know the subject judge the output. We need them when:

- **being right takes special knowledge**, such as advice about medicine, law or tax
- **there's no simple rule for good**, such as whether a reply to an upset shopper is considerate
- **the expected results have to be written**, or an automated check has to be compared with a person's judgment
- **a mistake would be serious**, so a pass from an automated check isn't enough

It has limits:

- **It's slow and costly**, so experts see only a sample, and we can't repeat their review after every small change.
- **Experts disagree** with each other, and one person may score the same answer differently on another day.
- **Experts can be swayed.** A confident, well-written answer may be scored higher than it deserves, and so may an answer from the version they expect to be better.
- **An expert knows the subject, not every user.** A lawyer may approve an answer that a shopper can't follow.

We can reduce these problems. Written criteria tell everyone what each score means. Two people score the same answers separately, and we look at where they differ. We don't tell them which version of the system wrote which answer. A lot of disagreement often means that the criteria are unclear, not that one of the experts is wrong.

Automated checks and experts work best together: the checks cover many examples on every change, and the experts judge a smaller number in depth.
