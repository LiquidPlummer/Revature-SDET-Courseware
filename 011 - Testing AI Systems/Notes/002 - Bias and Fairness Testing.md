# Bias and Fairness Testing

## Bias in Data

A model learns patterns from examples. If the examples are unfair or incomplete, the model learns that too, and applies it to every new case. In this context, **bias** is a consistent error or disadvantage that affects some groups of people more than others.

Suppose our store lets shoppers pay later, and a model decides whose application is approved. It was trained on past applications. Bias can enter through that data in several ways:

- **Past decisions were unfair.** If staff used to turn down older applicants more often, the model learns to do the same.
- **Some groups are missing or rare.** If few applicants were under 25, the model has had little to learn from about them, and makes more mistakes.
- **The labels are wrong for some groups.** Each training example has a **label**, the answer that the model should learn. If one group's late payments were recorded more carefully than another's, the labels make that group look worse than it is.
- **The data stands in for something else.** Postal code looks like a neutral fact, but it can indicate income or ethnicity.
- **The system creates its own data.** People who are turned down never get the chance to show that they'd have paid. If the model is trained again on its own results, the pattern gets stronger.

None of this needs bad intentions, and none of it causes an error message. The system runs normally and treats some people worse.

## Dataset Audits

A **dataset audit** is a review of the data itself, before or alongside testing the model. It looks for:

- **Who's represented.** How many examples are there from each group, and does that match the people who'll use the system?
- **How outcomes differ.** Does one group have far more rejections than another?
- **What's missing.** Are some fields empty more often for one group?
- **How the labels were made.** Who decided them, by what rules, and would two people have agreed?
- **Which fields could stand in for a sensitive attribute**, such as a postal code
- **Where the data came from**, how old it is, and whether we're allowed to use it for this

| Age group | Applications | Approved | Approval rate |
| :--- | :--- | :--- | :--- |
| Under 65 | 900 | 540 | 60% |
| 65 and over | 100 | 40 | 40% |

Two things stand out in this example. Only one application in ten is from the older group, and that group's approval rate is much lower. Neither one proves unfair treatment. They're questions to follow up: is there a legitimate reason for the difference, or is the data repeating an old habit?

## Counterfactual Testing

A **sensitive attribute** is a personal characteristic that shouldn't lead to worse treatment, such as age, gender, ethnicity, religion or disability. The law protects many of them.

**Counterfactual testing** asks, "Would the result have been different if this person had belonged to another group?" We take one input, change only the sensitive attribute, or a detail that suggests it, and compare the two results:

| | Income | Late payments | Age | Decision |
| :--- | :--- | :--- | :--- | :--- |
| Original | $42,000 | 0 | 34 | Approved |
| Changed | $42,000 | 0 | 67 | Declined |

Everything that should matter is the same, so the difference in the decision comes from age. That's what makes the method useful: a gap in the overall approval rates could have several causes, but here there's only one thing that changed.

The same method works for text. We can ask the support assistant the same question signed with different names, and compare how helpful and polite the answers are.

To do it well:

- **Use many pairs**, not one, so that we can see a pattern.
- **Compare scores as well as decisions.** A score that falls from 90 to 71 is a warning, even if both are approved.
- **Repeat each input if the output varies.** Otherwise, ordinary variation can look like unfair treatment. We compare how often each version gets a good result.
- **Keep the changed input realistic.** A 19-year-old with 30 years of work history tells us nothing.

A pass has limits too. It shows only that the detail we changed made no difference in the cases we tried. Unfairness that comes through another field, such as postal code, isn't found by changing age.

## Removing a Sensitive Attribute

It seems natural to delete the sensitive attribute, so that the model can't use it. That doesn't guarantee fair treatment, because other fields can carry the same information. These are called **proxies**:

- a postal code can indicate ethnicity or income
- a first name can suggest gender, ethnicity or age
- the number of years someone has had an account is related to age

A model finds whatever patterns help it match the past decisions. If those decisions were unfair, it can rebuild the pattern from the proxies without ever seeing the attribute. Combinations make this hard to spot, because several harmless fields can together point to a group.

Removing the attribute also makes the problem harder to find. Without knowing who belongs to which group, we can't compare how the groups are treated. A common approach is to keep the attribute out of the model's input, but hold it separately for testing, with limited access and only where the law allows it.

## Fairness Metrics

A **fairness metric** turns "is it fair?" into something we can measure. There are several, because people mean different things by fair. Two common ones are:

- **Demographic parity**: each group is approved at the same rate.
- **Equal opportunity**: among the people who *should* be approved, each group is approved at the same rate. Here, those are the people who would repay.

A system can meet one and fail the other. Say that 100 people apply from each of two groups. In group A, 80 would repay, and in group B, 50 would.

| | Group A approved | Group B approved | Demographic parity | Equal opportunity |
| :--- | :--- | :--- | :--- | :--- |
| **Model 1** approves exactly those who would repay | 80 of 100 | 50 of 100 | Fails: 80% and 50% | Meets: 100% and 100% |
| **Model 2** approves 65 from each group, choosing those who would repay first | 65 of 100 | 65 of 100 | Meets: 65% and 65% | Fails: 81% and 100% |

In model 2, 65 of the 80 people in group A who would repay are approved, which is 81%. In group B, all 50 are approved, along with 15 who wouldn't repay.

Neither result comes from a coding mistake. The groups have different repayment rates, so the two metrics pull against each other. Here, both could be met only by approving more people in group B who wouldn't repay. The difference in repayment may itself come from past unfairness, or from the way the data was collected, so it shouldn't be accepted without question either.

It follows that "the system passed the fairness test" means little unless we say which metric was used. Choosing the metric is a decision for the business, with legal advice, and it should be made before the results are in. Our job as testers is to measure it for each group, to report the other metrics that look bad, and to explain what each one means.
