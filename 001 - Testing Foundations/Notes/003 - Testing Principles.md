# Testing Principles

Seven principles are commonly used to describe what testing can and can't tell us, and how to spend limited time well:

1. Testing shows the presence of defects, not their absence.
2. Exhaustive testing is impractical.
3. Early testing saves time and money.
4. Defects cluster together.
5. Repeated tests find fewer new defects.
6. Testing depends on context.
7. Absence of defects is not enough.

## Testing Shows the Presence of Defects

When a test fails because of a defect, we know that the defect exists. When a test passes, we know only that this input, in these conditions, gave the expected result. Every input, sequence and environment we didn't try is still unknown.

So a run in which every test passes doesn't prove that the software is free of defects. It lowers the chance that defects remain in the areas we tested. "All of our tests passed" is accurate. "There are no bugs" is not.

## Exhaustive Testing Is Impractical

**Exhaustive testing** means trying every possible combination of inputs and conditions. Even small features make this unrealistic. A search form with six filters and ten options in each has 1,000,000 combinations. At one test per second, that takes more than 11 days, and we haven't yet considered different browsers or the order in which the filters are used.

Since we can't test everything, we have to choose, and **risk** gives us a basis for choosing. Risk combines two questions:

- **How likely is a failure?** Code that is new, complex or recently changed is more likely to contain defects.
- **How much harm would it cause?** A failed payment matters more than a misaligned icon.

Areas that score high on both get tested first and most thoroughly. Areas that score low on both get light testing, or none. This approach is called **risk-based testing**. Test design techniques, covered in the next unit, then help us choose a small number of inputs that represent many others.

## Deciding When to Stop

Because testing can't prove that software is free of defects, there's no natural point at which it's finished. The team has to agree in advance on what "enough" means. Typical signs include:

- every requirement has been tested, and the high-risk areas have been tested in depth
- no serious defects are still open, and the people responsible have accepted the rest
- new testing is finding few new defects, and those are minor
- the cost of more testing is higher than the risk that remains

Running out of time does end testing in practice. When it does, the useful thing to report is what wasn't tested and what risk that leaves, so that the decision to release is an informed one.

## Early Testing Saves Time and Money

The later a defect is found, the more work has been built on top of it. Suppose a requirement is misunderstood. If we catch it in a requirements review, the fix is to change a sentence. If we catch it after the feature is built, the code and its tests have to change. If users find it after release, we also have to investigate reports, correct stored data, release a fix and deal with the people affected.

This is why testing starts with requirements and designs instead of waiting for finished code.

## Defects Cluster Together

Defects aren't spread evenly. A small number of modules usually contains most of them, often because those modules are complex, change often or were built in a hurry. This is called **defect clustering**. Finding several defects in one area is a reason to look harder there, not a sign that we've found them all.

## Repeated Tests Find Fewer New Defects

A **test suite** is a group of tests that are kept and run together, such as all of the tests for checkout. Running the same suite over and over gradually stops revealing anything new. The defects those tests could find have already been found and fixed, and defects elsewhere stay out of their reach. This is sometimes called the **pesticide paradox**, after insects that become resistant to a pesticide used repeatedly.

Those tests still have a job, because they show that existing behavior hasn't broken. They just won't find new kinds of problems.

Together, these two principles tell us how to maintain a suite. We review it regularly, add tests where defects have been appearing, vary the data, and remove tests that no longer tell us anything useful.

## Testing Depends on Context

There's no single right way to test, because products carry different risks. Compare two examples:

- **A banking system** handles money and private data, and has to follow regulations. Its testing puts the most effort into accuracy, security and keeping records that show what was tested. A release can wait until that work is done.
- **A marketing site** for a short campaign mostly has to look right, load quickly and work on many devices. Light testing that finishes before the campaign starts is worth more than thorough testing that finishes after it.

Testing the marketing site as if it were a bank would waste time and money. Testing the bank as if it were a marketing site would be dangerous. The kind of product, the harm a failure could do, the deadlines and any regulations all shape which tests we choose and how much evidence we keep.

## Absence of Defects Is Not Enough

Software can work exactly as specified and still fail its users. It may solve the wrong problem, be too confusing to use, or arrive after the need has passed. Finding and fixing defects doesn't help if the product isn't what people needed, which is why validation matters alongside verification.
