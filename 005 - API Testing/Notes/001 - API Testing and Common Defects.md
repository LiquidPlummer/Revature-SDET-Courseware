# API Testing and Common Defects

## Testing at the API Level

In **API testing**, we send HTTP requests straight to the application and check the responses. There's no browser and no page. We take the place of the client, so we decide exactly what gets sent.

Suppose an online store's order page has a quantity box that only accepts 1 to 20. Through the page, we can confirm that the box refuses 21. We can't find out what the server would do with 21, because the page never sends it. An API test can send it.

Working at this level lets us check things that are out of reach, or slow to reach, through the user interface:

- **Input the page would block**, such as a quantity of 21, a missing field or text where a number belongs
- **Details the page doesn't show**, such as the status code, the headers and fields that are returned but never displayed
- **Actions the page hides**, such as a request that only an administrator should be able to make
- **Many variations of a rule.** A request usually takes a fraction of a second. The same check through a browser means loading pages, filling in forms and waiting.

API tests are also less likely to break for unrelated reasons, since moving a button doesn't affect them. They can't tell us whether the page itself works, though, so we still need some tests through the user interface.

## Checking a Response

The status code says how the server classified the result. It doesn't say that the result is right. Suppose we order two notebooks:

```http
POST /orders
Content-Type: application/json

{ "product": "notebook", "quantity": 2 }
```
*A request to place an order.*

```http
HTTP/1.1 201 Created
Content-Type: application/json
Location: /orders/57

{ "id": 57, "product": "notebook", "quantity": 1, "status": "PLACED" }
```
*The response. The status code is correct, but the order isn't: we asked for two notebooks.*

A test that only checks for `201` would pass. These parts of a response are worth checking as well:

| Part | What to check |
| :--- | :--- |
| **Body values** | They match what we sent, and what the server works out for itself, such as a total, is correct |
| **Body structure** | The expected fields are present with the right types, and nothing private is included, such as a password |
| **Headers** | The content type is right, and headers with a job to do are correct, such as `Location` pointing to the new order |
| **Error body** | The message explains the problem, without exposing internal details such as a stack trace |
| **Response time** | It's within the limit, if the requirements set one |

Not every test needs all of these. We check what the requirement promises, and leave out values that nobody has promised, such as the exact id. Otherwise the test fails when nothing is wrong.

## Negative Tests

A user interface filters out a lot of bad input before it reaches the server. Other clients won't, so the API has to protect itself. A thorough set of negative tests for `POST /orders` would cover:

| Kind of problem | Example | Typical status |
| :--- | :--- | :--- |
| **Missing data** | No `quantity`, or an empty body | `400` |
| **Wrong type or format** | A quantity of `"two"`, or a body that isn't valid JSON | `400` |
| **Value outside the rules** | A quantity of 0 or 21 | `400` |
| **Something that doesn't exist** | Reading order 9999 | `404` |
| **Conflict with existing data** | Registering a username that's already taken | `409` |
| **Not logged in** | Placing an order without a session | `401` |
| **Not allowed** | Reading another customer's order | `403` |

APIs differ in which codes they use, so the expected status should come from the API's own requirements.

Each request should have one thing wrong with it. If a request has a quantity of 21 and no product, a `400` doesn't tell us which problem was caught.

The status alone isn't proof of a proper refusal either. The error message should name the right problem, and nothing should have been saved. An API can return `400` after it has already stored the order.

## Request Sequences

Each response only tells us what the server says it did. To find out what it really did, we send another request.

1. **Create** an order, and note its id.
2. **Read** that order. It should hold what we sent.
3. **Update** the quantity, then **read** again. The quantity should have changed, and nothing else.
4. **Delete** the order.
5. **Read** it once more. It should now be `404`.

*A sequence for one order, from creation to deletion.*

A sequence can reveal defects that every single request would hide:

- The create request returns a perfect response, but one field was never saved.
- An update changes the right field and clears another.
- The delete request returns `204`, but the order can still be read.

In each case, the response that contains the defect looks correct. Only the next read shows the problem.

A sequence has a cost: if the first step fails, the later ones fail too. It's best to keep each sequence to one record's story, starting with a record it creates for itself.

## Typical API Defects

The same kinds of defects come up again and again, which makes them a useful checklist:

- **Missing validation:** The rule is only enforced on the page, so the API accepts a quantity of 0.
- **Wrong status code:** The body holds an error but the status is `200`, so a client treats the failure as a success. Bad input that causes a `500` is similar: the request should have been refused, but it caused an unhandled exception instead.
- **Wrong or missing data:** A field is empty, has the wrong type, or holds another field's value.
- **Too much data:** The response includes something it shouldn't, such as a password hash. The page doesn't display it, so nobody notices.
- **Changes that aren't saved:** The response says the update worked, but the next read shows the old value.
- **Unhelpful errors:** The message is vague, blames the wrong field or exposes internal details.
- **Duplicates:** Sending the same request twice creates two records where only one is allowed.
- **Missing access control:** The API carries out a request without checking who sent it.

## Access Control

**Access control** decides who may do what. It involves two questions. **Authentication** asks who is making the request, and a failure is normally `401`. **Authorization** asks whether that person may do this, and a failure is normally `403`.

A page often handles this by hiding things. A customer doesn't see a Delete button, and the order list only shows that customer's own orders. That's helpful, but it isn't protection. The page runs in the user's browser, and the API is open to anyone who can send a request. A customer who sees `/orders/57` in the browser's developer tools can try `/orders/58`.

If the server doesn't check, that customer reads someone else's order. Tests through the page would never notice, because the page never sends that request. The server's check has to be tested by sending the request that the page wouldn't.

For each protected action, we try it as:

- **Nobody:** no login at all. We expect `401`.
- **The wrong user:** logged in, but as another customer or without the right role. We expect `403`. Some APIs return `404` instead, so as not to reveal that the record exists.
- **The right user:** the action works. Without this test, an API that refuses everyone would pass.

When the refused action would change something, we also check that it didn't. After a refused delete, the order should still be there.
