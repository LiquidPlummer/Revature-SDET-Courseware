# API Testing with Bruno

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Bruno (desktop app) | 4.4.0 or later |
| Node.js | a current LTS release |
| Bruno CLI (`@usebruno/cli`) | 4.4.0 or later |

This lab's project is a small **practice API** for a product catalog. It's provided, and we don't edit it. We test it from the outside, the way a client would, so there's no need to open its code.

We start the API from the project folder:

```
mvn compile exec:java
```

The first run downloads the API's dependencies, so it takes a little longer. When the API is ready, the output ends with:

```
Practice API running at http://localhost:8080
```

The API keeps running in that terminal until we stop it with Ctrl+C. Its data lives in memory, so every restart begins with the same two products.

Exercise 6 uses Bruno's command-line runner, which installs with npm:

```
npm install -g @usebruno/cli
bru --version
```

The second command should print `4.4.0` or later.

As a quick check, let's open `http://localhost:8080/products` in a browser. If we see a list containing a Lamp and a Desk, the setup works and we're ready for exercise 1.

### The Practice API

These are the API's endpoints and the rules it's meant to follow. They're our requirements: when the API breaks one, that's a defect.

| Request | What it does |
|---|---|
| `GET /products` | Returns a list of all products. |
| `GET /products/{id}` | Returns one product, or `404` if there's no product with that id. |
| `POST /products` | Creates a product from a JSON body with a `name` and a `price`. Returns `201`, the new product, and a `Location` header with its address. |
| `DELETE /products/{id}` | Deletes a product and returns `204`. Once deleted, the product no longer exists, so requests for it return `404`. |

When creating a product, the name is required, and must be different from every existing product's name (`409` if it's taken). The price is required, and must be a whole number from 1 to 10000. A request that breaks a rule gets `400` and a JSON body with an `error` message.

## Primer

**API testing** checks an application through its API: we send HTTP requests directly and check the responses. API tests are fast, and they can reach behavior that a user interface hides or can't trigger easily, such as invalid input or a request for a record that doesn't exist.

**Bruno** is an API client: a desktop app for building requests, sending them, and checking the responses with scripts. It saves each collection of requests as plain text files in a folder we choose, so a collection can live in a project's repository next to the code it tests. **Postman** is the most widely used alternative, and works in much the same way: collections, environments, and scripts that run before a request and after its response. This course uses Bruno because Postman puts many of its features behind paid plans. Bruno has paid plans too, but everything this lab uses is free.

In this lab we'll practice:

- building **requests** and saving them in a **collection**
- writing **tests** that check a response's status code, body and headers after it arrives
- using **environments and variables** so one collection can target different copies of an API
- **passing values between requests** with a **post-response script**, to test a **sequence** of requests
- generating data with a **pre-request script**
- writing **negative tests**, and finding **defects**: places where the API breaks its rules
- running a request once for each row of a **data set**

## Exercise 1 - Requests, Collections and Tests

A **request** in Bruno is one HTTP call: a method, a URL, and optionally headers and a body. A **collection** groups related requests and saves them together. After a response arrives, Bruno runs two kinds of code we can attach to the request: a **post-response script** in the request's Script tab, for work such as saving values, and **tests** in its Tests tab, which check the response and report each check as passed or failed. Bruno groups both under scripts that run after the response.

1. With the practice API running, let's open Bruno. On the home screen, we'll select `+` and **Create Collection**, name it `Practice API`, and use the advanced options (the settings icon) to store it in this lab's project folder. Bruno creates a `Practice API` folder there for its files.

2. From the collection's `···` menu, we'll choose **New Request**, name it `List products`, and set the method to `GET` and the URL to:

   ```
   http://localhost:8080/products
   ```
   *The address of the list of products.*

   Sending it (Ctrl+Enter) shows the response on the right: status `200 OK` and a JSON list with the Lamp and the Desk.

3. Looking at a response by eye isn't a test, because nothing records whether it was right. Let's open the request's **Tests** tab and add three checks:

   ```javascript
   test("status is 200", function () {
     expect(res.getStatus()).to.equal(200);
   });
   test("body is a list", function () {
     expect(res.getBody()).to.be.an("array");
   });
   test("response is JSON", function () {
     expect(res.getHeader("content-type")).to.include("application/json");
   });
   ```
   *`res` is the response. Each `test` has a name and a check written with `expect`.*

   We save the request (Ctrl+S) and send it again. The **Tests** tab in the response pane lists the three checks, all passing.

4. Now we'll add a second request named `Get product`, with method `GET` and URL `http://localhost:8080/products/1`, and these tests:

   ```javascript
   test("status is 200", function () {
     expect(res.getStatus()).to.equal(200);
   });
   test("product is the lamp", function () {
     expect(res.getBody().name).to.equal("Lamp");
     expect(res.getBody().price).to.equal(30);
   });
   ```
   *A check on the body's fields, not just the status code.*

**Check:** sending each request shows all of its tests passing.

The status code says whether the request worked. The body and headers say whether the API returned the right thing. A test that checks only the status would pass even if product 1 came back with the wrong name.

## Exercise 2 - Environments and Variables

Both URLs start with `http://localhost:8080`. If the API moves to another address, every request needs editing. An **environment** is a named set of **variables**, and a request refers to a variable as `{{name}}`. Switching environments changes every request that uses the variable at once.

1. In the top right of Bruno, we'll select **No environment** and create an environment named `port-8080`, with one variable:

   | Name | Value |
   |---|---|
   | `baseUrl` | `http://localhost:8080` |

   We save it, and select `port-8080` as the active environment.

2. Now we'll replace the start of each request's URL with the variable:

   ```
   {{baseUrl}}/products
   ```
   *The `List products` URL. `Get product` becomes `{{baseUrl}}/products/1`.*

   Sending both requests again, all their tests still pass.

3. Let's create a second environment, `port-8081`, with `baseUrl` set to `http://localhost:8081`, and select it. When we send `List products`, Bruno reports that it couldn't connect, because nothing is running on port 8081 yet.

4. In a second terminal, we'll start another copy of the API from the project folder, on port 8081:

   ```
   mvn compile exec:java -Dexec.args=8081
   ```
   *The same API, listening on a different port.*

   When it prints `Practice API running at http://localhost:8081`, we send `List products` again. This time its tests pass. The request went to the second copy without any change to the request itself.

5. We'll switch back to `port-8080`, and stop the second copy with Ctrl+C in its terminal.

**Check:** with `port-8080` selected, both requests pass their tests.

One switch retargeted every request. In a real project, environments hold the addresses of a local copy, a test server and a staging server, and the same collection runs against any of them.

## Exercise 3 - A Sequence of Requests

Some defects only show up across several requests: a record that's created but can't be read back, or one that's deleted but doesn't go away. Testing a **sequence** means creating something, then using it in the requests that follow. The new product's id isn't known until the create request's response arrives, so a **post-response script** saves it in a variable for the later requests.

1. We'll add a request named `Create product`, with method `POST` and URL `{{baseUrl}}/products`. In its **Body** tab, we'll choose JSON and enter:

   ```json
   {
     "name": "Chair",
     "price": 45
   }
   ```
   *The product to create.*

2. In the request's **Script** tab, under **Post Response**, we'll save the new id:

   ```javascript
   bru.setVar("productId", res.getBody().id);
   ```
   *`bru.setVar` stores a value in a runtime variable, which later requests can use as `{{productId}}`.*

3. And in its **Tests** tab:

   ```javascript
   test("status is 201", function () {
     expect(res.getStatus()).to.equal(201);
   });
   test("body has the name we sent", function () {
     expect(res.getBody().name).to.equal("Chair");
   });
   test("Location header points to the new product", function () {
     expect(res.getHeader("location")).to.equal("/products/" + res.getBody().id);
   });
   ```
   *The create request's checks, including its `Location` header.*

4. Next come three requests that use the saved id. We'll create each with the URL `{{baseUrl}}/products/{{productId}}`:

   | Name | Method | Tests |
   |---|---|---|
   | `Get created product` | `GET` | status is 200, and the name is `"Chair"` |
   | `Delete product` | `DELETE` | status is 204 |
   | `Get deleted product` | `GET` | status is 404 |

   Their tests follow the same pattern as before. For example, `Get deleted product`:

   ```javascript
   test("status is 404", function () {
     expect(res.getStatus()).to.equal(404);
   });
   ```
   *After the delete, the product shouldn't exist.*

5. Let's send the four requests in order: `Create product`, `Get created product`, `Delete product`, `Get deleted product`.

**Check:** the first three requests pass all their tests. `Get deleted product` fails:

```
✕ status is 404
   expected 200 to equal 404
```

The API reported the delete as successful, but still returns the product afterward. That's a defect: the requirements say a deleted product no longer exists. No single request shows it. Each one looks fine on its own, and only the sequence exposes it.

## Exercise 4 - Pre-Request Scripts

Product names have to be unique. Let's send `Create product` twice in a row. The first send passes its tests. The second fails with `409` and the error "A product named Chair already exists". A request with fixed data can only be sent once. A **pre-request script** runs before the request is sent, so it can generate fresh data each time.

1. In the `Create product` request's **Script** tab, under **Pre Request**, we'll generate a unique name:

   ```javascript
   bru.setVar("productName", "Chair " + Date.now());
   ```
   *`Date.now()` is the current time in milliseconds, so each name is different.*

2. In the **Body** tab, we'll use the variable instead of the fixed name:

   ```json
   {
     "name": "{{productName}}",
     "price": 45
   }
   ```
   *The body now uses whatever name the script generated.*

3. The tests still expect `"Chair"`. In the **Tests** tab, we'll change the name check to compare with the variable:

   ```javascript
   test("body has the name we sent", function () {
     expect(res.getBody().name).to.equal(bru.getVar("productName"));
   });
   ```
   *`bru.getVar` reads the variable the pre-request script set.*

   In `Get created product`, we'll make the same change to its name check.

4. Let's send `Create product` twice in a row again.

**Check:** both sends pass all their tests, each creating a product with a different name. The sequence from exercise 3 can now be run as often as we like.

## Exercise 5 - Negative Tests

A **positive test** checks that a valid request works. A **negative test** checks that an invalid one is refused, with the right status and a useful error. A thorough set covers missing fields, invalid values and records that don't exist. Values just outside an allowed range are especially worth testing, because that's where the code makes a decision. Negative tests are where many API defects turn up: input that should be refused but isn't.

1. We'll add four requests. Each `POST` goes to `{{baseUrl}}/products` with a JSON body:

   | Name | Method and URL | Body |
   |---|---|---|
   | `Create without name` | `POST` | `{ "price": 45 }` |
   | `Create with price 0` | `POST` | `{ "name": "Price check {{$timestamp}}", "price": 0 }` |
   | `Create with price 10001` | `POST` | `{ "name": "Price check {{$timestamp}}", "price": 10001 }` |
   | `Get unknown product` | `GET {{baseUrl}}/products/9999` | none |

   `{{$timestamp}}` is one of Bruno's built-in variables, the current time in seconds. It keeps the names unique without a script.

2. Each request gets a test for the status the requirements call for. For `Create without name`, we'll also check the error message:

   ```javascript
   test("status is 400", function () {
     expect(res.getStatus()).to.equal(400);
   });
   test("error says the name is required", function () {
     expect(res.getBody().error).to.equal("Name is required");
   });
   ```
   *A negative test checks the refusal and its message.*

   The two price requests expect `400` as well, and `Get unknown product` expects `404`.

3. Let's send all four.

**Check:** three of the requests pass. `Create with price 0` fails:

```
✕ status is 400
   expected 201 to equal 400
```

The requirements say the price must be from 1 to 10000, but the API accepted 0 and created the product. The other edge, 10001, is refused correctly. Only a test right at the boundary found this defect.

## Exercise 6 - Running Against a Data Set

Testing a range thoroughly means several values: each side of each edge. Instead of a request for every value, we can write one request and run it once for each row of a **data set**. Each column of the data file becomes a variable for that row's run. Bruno's app can run a collection with a data file on its paid plans, but Bruno's command-line runner does it for free.

1. From the collection's `···` menu, we'll choose **New Folder** and name it `Price checks`. In the folder, we'll add a request named `Create product from data`, with method `POST`, URL `{{baseUrl}}/products`, and this body:

   ```json
   {
     "name": "Price {{price}} {{$timestamp}}",
     "price": {{price}}
   }
   ```
   *`{{price}}` comes from the data file. Without one, there's no value for it, so we don't send this request from the app.*

2. Its test compares the status with the row's expected status:

   ```javascript
   test("status matches the data file", function () {
     var expected = Number(bru.runner.iterationData.get("expectedStatus"));
     expect(res.getStatus()).to.equal(expected);
   });
   ```
   *`bru.runner.iterationData` holds the current row of the data file.*

3. In the `Practice API` collection folder, we'll create a file named `prices.csv` with the boundary values on both edges of the price range:

   ```
   price,expectedStatus
   0,400
   1,201
   10000,201
   10001,400
   ```
   *One row per run: the price to send, and the status the requirements call for.*

4. In a terminal, from the `Practice API` collection folder, we'll run the folder with the data file:

   ```
   bru run "Price checks" --env port-8080 --csv-file-path prices.csv
   ```

**Check:** the runner makes four runs and ends with a summary table:

```
┌───────────┬────────┬────────────────────────┬───────┬────────────┬───────────────┐
│ Iteration │ Status │        Requests        │ Tests │ Assertions │ Duration (ms) │
├───────────┼────────┼────────────────────────┼───────┼────────────┼───────────────┤
│ #1        │ ✗ FAIL │      1 (1 Failed)      │  0/1  │    0/0     │      51       │
├───────────┼────────┼────────────────────────┼───────┼────────────┼───────────────┤
│ #2        │ ✓ PASS │      1 (1 Passed)      │  1/1  │    0/0     │       5       │
├───────────┼────────┼────────────────────────┼───────┼────────────┼───────────────┤
│ #3        │ ✓ PASS │      1 (1 Passed)      │  1/1  │    0/0     │       7       │
├───────────┼────────┼────────────────────────┼───────┼────────────┼───────────────┤
│ #4        │ ✓ PASS │      1 (1 Passed)      │  1/1  │    0/0     │      12       │
├───────────┼────────┼────────────────────────┼───────┼────────────┼───────────────┤
│ TOTAL     │ ✗ FAIL │ 4 (3 Passed, 1 Failed) │  3/4  │    0/0     │      75       │
└───────────┴────────┴────────────────────────┴───────┴────────────┴───────────────┘
```

The durations will differ. Run #1 is the price of 0, the defect from exercise 5. The other three rows pass. One request now covers every boundary value of the price, and adding a case is one more line in the file.

## Summary

We built a collection of requests against a practice API, with tests that check each response's status, body and headers. An environment variable let the same collection target two copies of the API. A post-response script carried a new product's id through a create, read, delete and read sequence, which exposed a defect no single request showed: deleted products were still returned. A pre-request script generated unique names so requests could be repeated. Negative tests at the edges of the price range found a second defect: a price of 0 was accepted. Finally, a data file ran one request across every boundary value of the price.

When we're done, we stop the practice API with Ctrl+C in its terminal.
