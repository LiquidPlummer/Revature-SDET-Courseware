# Decision Tables, State Transitions and Use Cases

Partitions and boundaries work well for one input at a time. The three techniques here deal with behavior that depends on a combination of conditions, on what happened earlier, or on a sequence of steps.

## Black Box Testing

**Black box testing** designs tests from what a system is supposed to do, without using knowledge of the code inside it. The tests come from requirements, user stories and other descriptions of behavior.

All three techniques in these notes are black box techniques, because each starts from a description of behavior: a set of rules, a set of states, or a user's path to a goal. Equivalence partitioning and boundary value analysis are black box techniques too. The tests stay valid if the code is rewritten, as long as the required behavior stays the same.

## Decision Tables

A **decision table** suits a requirement where the result depends on several conditions together. It lists every combination, so that none gets overlooked.

Consider these shipping rules:

- Members get free shipping.
- Other customers get free shipping on orders of $50 or more.
- Customers pay for shipping on orders with an oversized item.

There are three conditions, and each is either true or false, so there are 2 × 2 × 2 = 8 combinations. Each column is one combination, called a **rule**. The result at the bottom is the **action**.

| | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Member** | Yes | Yes | Yes | Yes | No | No | No | No |
| **$50 or more** | Yes | Yes | No | No | Yes | Yes | No | No |
| **Oversized item** | Yes | No | Yes | No | Yes | No | Yes | No |
| **Shipping** | ? | Free | ? | Free | ? | Free | Paid | Paid |

Filling in the last row exposes a gap. The requirement doesn't say what happens when a member orders an oversized item, or when an oversized order is $50 or more. Two rules apply, and they disagree. Reading the three sentences one at a time, it's easy to miss that. A table can also reveal a combination that no rule mentions at all.

### From Table to Test Cases

Suppose the answer comes back that an oversized item always means paid shipping. Now every column has a result, and each one can become a test case. The conditions become the preconditions and data, and the action becomes the expected result. For rule 2, a member with a $60 order and no oversized item gets free shipping.

Some columns can be combined when a condition no longer affects the result. A dash means that the value doesn't matter:

| | A | B | C | D |
| :--- | :---: | :---: | :---: | :---: |
| **Oversized item** | Yes | No | No | No |
| **Member** | - | Yes | No | No |
| **$50 or more** | - | - | Yes | No |
| **Shipping** | Paid | Free | Free | Paid |

Four tests now cover the rules instead of eight. The cost is that we're trusting the dashes. If the code wrongly gives members free shipping on oversized items, a single test of rule A with a non-member won't show it. For a rule where mistakes are expensive, we keep the full table.

## State Transition Testing

Some systems give different responses to the same input, because the response also depends on what has already happened. Selecting Cancel on an order that was placed a minute ago cancels it. Selecting Cancel on an order that has already shipped shouldn't. The input is the same, but the order is in a different state.

Three terms describe this kind of behavior:

- A **state** is a condition that something stays in until something happens, such as Paid.
- An **event** is what happens, such as the customer canceling.
- A **transition** is the move from one state to another that the event causes.

A **state transition diagram** shows them together. Boxes are states, arrows are transitions, and the label on each arrow is the event.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> Placed
    Placed --> Paid: pay
    Paid --> Shipped: ship
    Shipped --> Delivered: deliver
    Placed --> Canceled: cancel
    Paid --> Canceled: cancel
```
*The states of an order. The dot marks the starting point.*

To test this, we choose sequences of events that follow every arrow at least once. Three are enough here:

1. Place the order, pay, ship, deliver
2. Place the order, cancel
3. Place the order, pay, cancel

### Transitions That Shouldn't Be Possible

The diagram shows what's allowed. What isn't allowed is easier to see in a **state table**, which has a cell for every pairing of state and event:

| State | pay | ship | deliver | cancel |
| :--- | :--- | :--- | :--- | :--- |
| **Placed** | Paid | Invalid | Invalid | Canceled |
| **Paid** | Invalid | Shipped | Invalid | Canceled |
| **Shipped** | Invalid | Invalid | Delivered | Invalid |
| **Delivered** | Invalid | Invalid | Invalid | Invalid |
| **Canceled** | Invalid | Invalid | Invalid | Invalid |

Each invalid cell is a possible negative test. They're worth testing because developers tend to build the arrows and may not think about the missing ones. The harm can be serious: paying twice for one order, or shipping an order that was canceled and refunded.

Hiding a button isn't enough to prevent an invalid transition. A customer might have the page open in two tabs, or a request might be sent straight to the API. The test should attempt the event, then check that it was refused and that the state didn't change.

## Use Case Testing

A **use case** describes how a user reaches a goal, as a sequence of steps between the user and the system. It has two kinds of path:

- The **main flow** is the usual route, where everything goes as intended.
- **Alternative flows** leave the main flow at some step, because the user makes a different choice or something goes wrong. Some teams call the ones where something goes wrong **exception flows**.

Here's a use case for buying the items in a cart:

| Step | Main flow | Alternative flows |
| :--- | :--- | :--- |
| 1 | The customer opens the cart and selects Checkout. | 1a. An item has sold out. The system says so and asks the customer to update the cart. |
| 2 | The customer enters a delivery address. | 2a. The customer picks a saved address instead. |
| 3 | The customer pays by card. | 3a. The card is declined. The system asks for another payment method and keeps the cart. |
| 4 | The system confirms the order. | |

In **use case testing**, we write at least one test for the main flow and at least one for each alternative. Each alternative test follows the main flow up to the point where it branches, then continues until the goal is reached or the attempt ends. For 3a, that means checking out with a declined card, confirming that the cart is intact, then paying with a valid card and receiving the confirmation.

Tests like these show whether the steps work as a connected whole, which separate tests of the cart, the address form and the payment form can't do. The other techniques still help us choose the data used at each step.
