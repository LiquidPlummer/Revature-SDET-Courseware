# API Test Automation with REST Assured

**REST Assured** is a Java library for testing HTTP APIs. The tests are ordinary JUnit tests, and REST Assured sends the requests and checks the responses.

Our examples use the store's order API. Customers have to log in, and they can only see their own orders.

## Given, When, Then

```java
@Test
void customerCanReadTheirOrder() {
    given()
            .cookie("JSESSIONID", samSession)
    .when()
            .get("/orders/57")
    .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("product", equalTo("notebook"))
            .body("quantity", equalTo(2));
}
```
*A test that Sam can read order 57. We'll see where `samSession` comes from below.*

A REST Assured test has three parts, which match the parts of an HTTP exchange:

| Part | In HTTP | Examples |
| :--- | :--- | :--- |
| `given` | What the request carries | Headers, cookies, query parameters, the body |
| `when` | The request being sent | The method and the path |
| `then` | The response, and our checks on it | Status code, headers, body fields |

This is the same shape as arrange, act and assert. If a request needs nothing extra, `given()` is left empty.

In `body("product", equalTo("notebook"))`, the first argument is a path into the JSON and the second is what we expect to find there. Dots reach into nested objects, as in `customer.name`, and brackets pick an item from a list, as in `items[0].product`. `equalTo` is a **matcher** from Hamcrest, a library that REST Assured uses for its checks.

When a check fails, the message shows the path, the expected value and the actual one:

```
1 expectation failed.
JSON path quantity doesn't match.
Expected: <2>
  Actual: <1>
```
*A failed check on the quantity.*

The address of the server is normally set once, before the tests, with `RestAssured.baseURI` and `RestAssured.port`. The tests then only need paths.

## Mapping Bodies to Objects

We could write a request body as a string, but it's awkward. Quotes need escaping, and a missing comma isn't noticed until the test is run. REST Assured can convert a Java object to JSON and back instead:

```java
record Order(Integer id, String product, int quantity, String status) {
}

@Test
void newOrderIsReturnedWithAnId() {
    Order created = given()
            .cookie("JSESSIONID", samSession)
            .contentType(ContentType.JSON)
            .body(new Order(null, "stapler", 3, null))
    .when()
            .post("/orders")
    .then()
            .statusCode(201)
            .extract().as(Order.class);

    assertNotNull(created.id());
    assertEquals("stapler", created.product());
    assertEquals(3, created.quantity());
    assertEquals("PLACED", created.status());
}
```
*A test that sends one object and reads another back. The id and status are `null` in the request because the server sets them.*

The conversion is done by a JSON library such as Jackson, which has to be in the project. It has several benefits:

- **The compiler helps.** A misspelled `created.quantty()` won't compile. A misspelled path in a string is only found when the test is run.
- **Values have types.** The quantity is an `int`, ready to compare or calculate with.
- **The structure is described once.** If a field is renamed, we change the class instead of every string that mentions it.
- **The test is easier to read**, because the values that matter aren't buried in JSON.

The class has to match the response. By default, Jackson reports an error if the JSON contains a field that the class doesn't have.

There are times when raw JSON is the better choice:

- **Invalid requests.** An `Order` can't hold a quantity of `"two"` or leave the quantity out. For negative tests like those, we write the body as a string or build it from a `Map`.
- **Checking that a field is present.** If the response has no quantity at all, the object holds 0 instead of reporting a problem. A `body("quantity", ...)` check fails, because it looks at the JSON itself.

It's also better for the tests to have their own class than to use the application's. If someone renames a field in the application's class by mistake, tests that share it change along with it and still pass, while every real client breaks.

## Login Sessions

HTTP is **stateless**: each request stands alone, and the server doesn't connect it with the ones before. An API with logins needs a way to recognize a returning user. With a **session**, the server creates an id when the user logs in and sends it back in a cookie. The client includes the cookie in every later request, and the server looks up who it belongs to.

A browser stores and sends that cookie by itself. REST Assured doesn't by default, so logging in has no effect on the next request unless we carry the session over:

```java
static String logIn(String username, String password) {
    return given()
            .contentType(ContentType.JSON)
            .body(Map.of("username", username, "password", password))
    .when()
            .post("/login")
    .then()
            .statusCode(200)
            .extract().cookie("JSESSIONID");
}
```
*A helper method that logs in and returns the session cookie's value.*

```java
private static String samSession;
private static String alexSession;

@BeforeAll
static void logInUsers() {
    samSession = logIn("sam", "secret123");
    alexSession = logIn("alex", "secret456");
}
```
*Setup that logs in two customers once, before any of the tests.*

This affects how we set up tests:

- **Logging in belongs in the setup.** It's a precondition for the tests, not the thing they check. Doing it once for the class is usually fine, because the tests only read the session id.
- **A failed login should stop everything.** The `statusCode(200)` check in the helper reports the real problem. Without it, every test would fail later with a puzzling `401`.
- **A test that ends the session needs its own.** If a logout test uses the shared session, the tests after it are no longer logged in.
- **Testing access control takes more than one user.** With two sessions, we can show that one customer can't read another's order.

```java
@Test
void customerCannotReadAnotherCustomersOrder() {
    given()
            .cookie("JSESSIONID", alexSession)
    .when()
            .get("/orders/57")
    .then()
            .statusCode(403);
}

@Test
void orderCannotBeReadWithoutLoggingIn() {
    given()
    .when()
            .get("/orders/57")
    .then()
            .statusCode(401);
}
```
*Two access control tests. Only the session differs from the first test in these notes, which shows that the right customer can read the order.*

## Choosing Between REST Assured and Bruno

Both can send the same requests and make the same checks. They differ in what surrounds the request:

| | REST Assured | Bruno |
| :--- | :--- | :--- |
| **Trying out an unfamiliar API** | Slow, because each change means editing and running a test | Quick: change a value, send it and look at the response |
| **Who can use it** | People who write Java | Anyone who knows HTTP, with a little JavaScript for the checks |
| **Reuse** | Methods, classes and shared setup | Variables, and scripts shared by a folder or collection |
| **Complex checks** | All of Java, including reading the database to confirm what was saved | Best for checks on the response itself |
| **Running with the build** | Part of `mvn test`, with the other JUnit tests | A separate command and tool |

REST Assured suits a regression suite that developers and testers maintain together, especially when tests need a lot of setup or shared code. Bruno is the better fit for exploring an API, reproducing a defect to attach to a report, or sharing working requests with people who don't write Java.

Many teams use both. We might explore an endpoint in Bruno until we understand it, then write the checks worth keeping as REST Assured tests.
