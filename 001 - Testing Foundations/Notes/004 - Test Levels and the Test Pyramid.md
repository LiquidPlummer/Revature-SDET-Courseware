# Test Levels and the Test Pyramid

## The Four Test Levels

A **test level** describes how much of the application is being tested at once. Each level can reveal problems that the others can't.

**Unit testing** checks one behavior of a small piece of code at a time, usually by calling a single method, separately from the things it depends on. It shows whether the logic inside that piece is right. When a unit test fails, there's very little code to search for the cause.

**Integration testing** checks that pieces work together, such as a class that reads from a real database or two services that exchange data. Each piece can be correct by itself and still fail here. For example, one side might send a date as `03-04-2027` meaning March 4, while the other reads it as April 3.

**System testing** checks the complete application against its requirements, in an environment similar to production. It reveals problems that only appear once everything is assembled, such as wrong configuration or a workflow that breaks between two screens.

**Acceptance testing** checks whether the finished product meets the needs of the people who asked for it. It reveals whether we built something they can actually use. When the people judging it are the ones who will use it, this is called **user acceptance testing (UAT)**. Many teams use the two names interchangeably.

| Level | What is tested | Example for an online store |
| :--- | :--- | :--- |
| Unit | One piece of logic | The shipping rule returns free shipping for an order of $50 |
| Integration | The connection between pieces | A saved order can be read back from the database |
| System | The whole application | A customer can search, add an item to the cart and check out |
| Acceptance | Fitness for the user's needs | Store staff confirm that they can process a day's orders |

## Who Carries Out Each Level

Each level tends to fall to the people whose knowledge it depends on:

- **Unit testing: developers.** The tests are closely tied to how the code is written, and developers need the results while they're still working on it.
- **Integration testing: developers, testers or both.** Developers often test connections inside the code, such as a class and its database. Testers often take on connections between whole systems, such as two services.
- **System testing: testers.** The work calls for a view of the whole application, and for someone who doesn't share the assumptions of the people who built it.
- **Acceptance testing: users or other stakeholders.** Only they can say whether the product meets their needs. Testers often help by preparing scenarios and recording the results.

These are tendencies, not rules. A tester who writes automated tests may work at several levels, and in a small team one person may cover most of them.

## End-to-End Testing

**End-to-end testing** follows a complete user workflow from start to finish, through every part of the system that the workflow touches. That can include outside systems, such as a payment provider.

System testing is a level, while end-to-end testing is a way of testing at that level. Many system tests are end-to-end tests, but not all of them. Checking that one page rejects an invalid email address is a system test when it runs against the complete application, but it doesn't follow a whole workflow.

## The Test Pyramid

The **test pyramid** describes how many tests to have at each level: many unit tests at the base, fewer integration tests in the middle, and a small number of tests through the user interface at the top.

```text
            /\
           /  \        User interface: few, slow, broad
          /----\
         /      \      Integration: some
        /--------\
       /          \    Unit: many, fast, narrow
      /------------\
```
*The test pyramid. The width shows how many tests belong at each level.*

The shape follows from what tests cost at each level:

- **Speed:** A unit test finishes in milliseconds. A test through the user interface has to start a browser and load pages, so it takes seconds.
- **Stability:** A user interface test depends on the browser, the network, the server and the data. Any of those can make it fail, even when the feature works.
- **Diagnosis:** A failed unit test points to one small piece of code. A failed user interface test could have a cause anywhere in the application.

When most of the tests are at the top, feedback is slow and failures are hard to trace. The few tests at the top still matter, because they're the only ones that show the assembled application working the way a user would use it.

## Choosing a Level

When a rule could be tested at several levels, a good default is the **lowest level that can show whether the rule works**. Then we add a small number of higher-level tests to confirm that the pieces are connected.

Take the rule that usernames must be 5 to 30 characters long. The logic can be checked thoroughly with unit tests: 4, 5, 30 and 31 characters, an empty value, and so on. Repeating all of those through the registration page would be slow and would tell us very little more. One or two tests through the page are enough to show that the rule is applied there and that the user sees a message.

Some rules can't be checked lower down. If the database is what guarantees that usernames are unique, we need an integration test with a real database to prove it.

## Acceptance Testing Compared with System Testing

Both levels use the complete application, but they ask different questions and have different judges.

| | System testing | Acceptance testing |
| :--- | :--- | :--- |
| **Question** | Does it meet the specified requirements? | Does it meet the users' needs, and are we willing to accept it? |
| **Judged by** | The testing team | Users, customers or other stakeholders |
| **Purpose** | Find defects | Decide whether the product is ready to use |

In the terms from the previous notes, system testing leans toward verification and acceptance testing toward validation.

## Alpha and Beta Testing

Alpha and beta testing are two forms of acceptance testing for products with many users.

**Alpha testing** happens first, in an environment that the organization controls. The testers are internal staff or invited users who weren't part of the development team. Because the team can watch them work and ask questions, problems can be investigated right away.

**Beta testing** happens next, with real users on their own devices and in their own surroundings. The team has less control and gets less detail about each problem, but sees a range of devices, data and habits that it couldn't reproduce itself.

Alpha testing finds the obvious problems before outsiders see them. Beta testing shows whether the product holds up in real use.
