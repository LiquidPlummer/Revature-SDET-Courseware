# Bruno Requests, Scripts and Environments

**Bruno** is an API client: an app for building HTTP requests, sending them and checking the responses. We can use it to explore an API by hand, then add checks so that the same requests become repeatable tests.

**Postman** is a common alternative that works in much the same way, so what we learn here carries over. This course uses Bruno because Postman puts many of its features behind paid plans.

Our examples use a store's coupon API. A coupon has a `code`, which must be unique, and a `percent` off, which must be from 1 to 50.

## Requests and Collections

A **request** holds everything needed for one HTTP call: the method, the URL, the headers and the body. A **collection** is a group of related requests, which can be sorted into folders.

Bruno saves a collection as text files in an ordinary folder. That means it can be stored in version control beside the application, and a change to a request can be reviewed like any other change.

Requests in a collection can be sent one at a time or run together in order.

## Scripts Before and After

A request can have code attached to it, written in JavaScript. The code is divided by when it's run:

| | Pre-request script | Post-response script and tests |
| :--- | :--- | :--- |
| **When** | Before the request is sent | After the response arrives |
| **Job** | Prepare what the request needs | Check the result, and save values for later |
| **Can use** | Variables and the request | Variables, the request and the response |
| **Example** | Generate a unique coupon code | Check for `201`, and save the new coupon's id |

This is the arrange, act and assert pattern again. The pre-request script arranges, sending the request is the act, and the tests assert.

A coupon code can only be used once, so a request with a fixed code works the first time and is refused after that. A pre-request script can make a new code for each send:

```javascript
bru.setVar("couponCode", "SAVE" + Date.now());
```
*A pre-request script. `Date.now()` is the current time in milliseconds, so the code is different each time.*

The request body then uses the variable, by putting its name in double braces:

```json
{
  "code": "{{couponCode}}",
  "percent": 20
}
```
*The body of the request. Bruno replaces `{{couponCode}}` with its value before sending.*

After the response arrives, tests check it:

```javascript
test("status is 201", function () {
  expect(res.getStatus()).to.equal(201);
});

test("coupon has the code and percent we sent", function () {
  expect(res.getBody().code).to.equal(bru.getVar("couponCode"));
  expect(res.getBody().percent).to.equal(20);
});
```
*Two tests in the request's Tests tab. `res` is the response, and each test is reported separately.*

Bruno has separate places for the post-response script and the tests. Both are run after the response, but only a `test` is reported as a pass or a fail. We save values in the script and make checks in the tests.

## Passing Values Between Requests

In a sequence of requests, a later one often needs something that only an earlier response can tell us. When we create a coupon, the server chooses its id. We can't write that id into the next request ahead of time, because it's different on every run.

The solution is to save it from the response:

```javascript
bru.setVar("couponId", res.getBody().id);
```
*A post-response script on the create request. It saves the new coupon's id.*

The next request can then use `{{baseUrl}}/coupons/{{couponId}}` as its URL. The read, update and delete requests all act on the coupon that was just created. Login tokens are passed along in the same way.

The requests now depend on each other. Sending the read request by itself fails if nothing has set `couponId`, so a sequence should be kept together in a folder and run in order.

## Environments and Variables

A **variable** is a named value, such as `couponId`. An **environment** is a named set of variables, and we choose which one is active. In the URL above, `baseUrl` comes from the environment:

| Variable | `local` environment | `test-server` environment |
| :--- | :--- | :--- |
| `baseUrl` | `http://localhost:8080` | `https://test.example.com` |
| `username` | `sam` | `qa-sam` |

If the address were written into every request, moving from one server to the other would mean editing all of them, or keeping two copies of the collection that slowly drift apart. With environments:

- **One switch redirects every request**, so the same tests can check a developer's own copy and the test server.
- **A changed value is updated in one place.**
- **Each person can use their own settings** without changing the shared requests.

They also help with passwords and tokens, which don't belong in version control. A variable can be marked as a secret, and Bruno then leaves its value out of the collection's files.

Choosing the environment decides which server the requests change, so it's worth checking the active one before running anything that creates or deletes data.

## Running with a Data Set

Checking the percent rule takes at least four values: 0, 1, 50 and 51. We could make four copies of the request, but they'd be the same apart from two values. Instead, we can write one request and supply the values from a file:

```csv
percent,expectedStatus
0,400
1,201
50,201
51,400
```
*A data set for the percent rule, with one case per row.*

Bruno runs the request once for each row, and each column becomes a variable. The body uses `{{percent}}` without quotes, since it's a number, and the test compares the status with the one in the row:

```javascript
test("status matches the data set", function () {
  const expected = Number(bru.runner.iterationData.get("expectedStatus"));
  expect(res.getStatus()).to.equal(expected);
});
```
*One test that works for every row. Values from a CSV file arrive as text, so `Number` converts the status.*

By itself, a request tests one case. With a data set, it tests a whole rule, and a new case is a new line in the file. Each row is reported as its own run, so we can see which value failed.

The coupon code still has to be unique for each row, so the pre-request script that generates it matters here too.

Bruno's command-line runner, `bru`, runs a folder of requests with a data file:

```
bru run "Percent rule" --env local --csv-file-path percents.csv
```
*Runs every request in the `Percent rule` folder once for each row, using the `local` environment.*

Because it's a command, it can also be part of a continuous integration pipeline. If a test fails, the command fails, and so does the pipeline.
