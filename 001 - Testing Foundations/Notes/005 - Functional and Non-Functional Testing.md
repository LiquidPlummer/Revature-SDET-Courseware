# Functional and Non-Functional Testing

## Two Kinds of Questions

**Functional testing** asks what the system does. Given this input, does it produce the right result? Can a customer add an item to a cart? Is an expired discount code rejected?

**Non-functional testing** asks how well the system does it. How quickly does the page respond? Is it secure? Is it easy to use? Does it work in every browser we support?

Both matter to users. A checkout that calculates every total correctly but takes a minute to load passes its functional tests and still loses customers.

Functional tests usually have a clear right answer. Non-functional tests need a measurable target before they can pass or fail, such as "95% of searches finish within 2 seconds with 500 users online."

## Kinds of Non-Functional Testing

Each kind of non-functional testing looks at a different quality:

| Kind | What it looks for | Example for an online store |
| :--- | :--- | :--- |
| **Security** | Ways to see or do something that shouldn't be allowed | A customer can't open the pages meant for store staff |
| **Usability** | Anything that makes a task confusing or harder than it should be | A first-time customer can find the checkout without help |
| **Compatibility** | Differences between browsers, devices and operating systems | The cart works the same way on a phone and on a laptop |
| **Accessibility** | Barriers for people with disabilities | An order can be placed using only a keyboard or a screen reader |
| **Performance** | Slowness or instability under a workload | Search stays fast during a sale |

Some of these can be measured by a tool, while others need a person. Automated checks can find an image with no text description, for example, but whether a page is confusing is best learned by watching someone use it.

## Performance Testing

**Performance testing** is non-functional testing that measures how a system behaves under a workload. Each kind applies a different pattern of use and answers a different question.

| Kind | Pattern of use | What it reveals |
| :--- | :--- | :--- |
| **Load testing** | The number of users we expect, including busy periods | Whether the system meets its targets in normal use |
| **Stress testing** | More and more users, past the expected limit | Where the system breaks, how it fails and whether it recovers |
| **Spike testing** | A sudden jump in users, then a drop | Whether the system copes with abrupt change, such as the start of a sale |
| **Endurance testing** | A steady load over many hours or days | Problems that build up slowly, such as memory that is never released |

A system can pass one kind and fail another. A server that handles its expected load for ten minutes might still run out of memory after two days, and only endurance testing would show that.

### Measuring Performance

Three measurements describe how the system is coping:

- **Response time** is how long a user waits for a request to complete.
- **Throughput** is how many requests the system completes in a given time, such as 200 per second.
- **Error rate** is the share of requests that fail.

We read them together because any one of them can be misleading by itself. An average response time of 0.2 seconds looks excellent until we see that 40% of the requests failed immediately. High throughput looks healthy, but each user might still be waiting ten seconds.

Together they also show when a system reaches its limit. As more users arrive, throughput rises and then levels off. From that point, extra requests have to wait, so response times climb, and eventually requests start to fail.

## Testing After a Change

Four terms come up whenever software changes. They're easy to confuse because all of them can follow a new build, but each has a different purpose.

**Smoke testing** asks whether the build works well enough to be worth testing. It's broad and shallow: the application starts, users can log in, and the main pages open. If it fails, the build goes back without further testing.

**Sanity testing** asks whether one particular area works sensibly after a small change. It's narrow and goes a little deeper. If the shipping calculation was changed, we try a few orders to see whether the results look right before testing further.

**Retesting** asks whether a specific defect has been fixed. We repeat the test that failed, with the same steps and data, and expect it to pass this time. It's also called confirmation testing.

**Regression testing** asks whether the change broke anything that used to work. It repeats existing tests across the application, including areas that weren't changed.

Suppose a developer fixes a defect in which orders of exactly $50 were charged for shipping:

1. **Smoke testing** shows that the new build starts and that the main pages work.
2. **Sanity testing** tries several order totals to see whether shipping charges look reasonable.
3. **Retesting** repeats the $50 order that failed before.
4. **Regression testing** repeats the existing tests for carts, discounts, taxes and order history.

Teams use "smoke" and "sanity" loosely, and some treat them as the same thing. It's worth asking what a team means by each.

## Why Unchanged Code Needs Testing

Parts of an application depend on each other, so a change in one place can affect another that nobody touched. Common reasons include:

- **Shared code:** A method is changed to suit one page, and three other pages call it too.
- **Shared data:** One feature starts saving a value in a new format, and a report that reads the value can't handle it.
- **Shared configuration or libraries:** A library is upgraded for one feature, and behavior changes wherever the library is used.

The person making the change often doesn't know about every dependency. Regression testing covers for that by checking existing behavior instead of relying on anyone to predict what might be affected. The same tests are repeated after every change and their expected results are already known, which makes them good candidates for automation.
