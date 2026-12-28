# API Test Automation with REST Assured

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |
| REST Assured | 7.0.1 (downloaded by Maven) |

The project contains a small **practice API** for a product catalog, in `src/main/java/com/example/practiceapi`. It's provided, and we don't edit it. Our tests go in `src/test/java/com/example/practiceapi`:

```
src/main/java/com/example/practiceapi/
    PracticeApi.java       provided, not edited
src/test/java/com/example/practiceapi/
    ProductApiTest.java    starts and stops the API; we write its tests
```

We build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads JUnit, REST Assured and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

There are no tests yet. If we see that, the setup works and we're ready for exercise 7.

The `pom.xml` includes `json-path-gpath` as well as `rest-assured`. Since REST Assured 7, the part that reads values out of a JSON response is a separate module, and our tests need it.

### The Practice API

`ProductApiTest` starts a fresh copy of the API before its tests and stops it afterward, so every run begins with the same two products: a Lamp (id 1, price 30) and a Desk (id 2, price 120). The API picks a free port, and the setup tells REST Assured which one.

| Request | What it does |
|---|---|
| `GET /products` | Returns a list of all products. |
| `GET /products/{id}` | Returns one product, or `404` with an `error` message if there's no product with that id. |
| `POST /products` | Creates a product from a JSON body with a `name` and a `price`. Returns `201` and the new product. |
| `DELETE /products/{id}` | Deletes a product and returns `204`. Only a logged-in user can delete: without a valid session, it returns `401`. |
| `POST /login` | Logs in with a JSON body containing a `username` and a `password`. The test user is `tester`, with the password `secret123`. Returns `200` and a session cookie named `JSESSIONID`. |

## Primer

**REST Assured** is a Java library for testing HTTP APIs. Its tests are ordinary JUnit tests, so they live in the project next to the code, run with the rest of the build, and can use everything Java offers, such as loops, helper methods and shared setup. In this lab we'll practice:

- writing tests in **given, when, then** form, and **checking responses**: status code, content type and body fields
- **mapping bodies to objects**: sending a Java object as a request body, and reading a response body back into one
- carrying a **login session** from the login request into the requests that need it

## Exercise 7 - Given, When, Then

Every REST Assured test reads in three parts, which match the parts of an HTTP exchange:

- **given**: what goes into the request, such as headers, cookies and a body
- **when**: the request itself, its method and path
- **then**: checks on the response

1. Let's open `ProductApiTest.java`. We'll add two static imports below the `package` line, for REST Assured's `given` and Hamcrest's `equalTo` matcher:

   ```java
   import static io.restassured.RestAssured.given;
   import static org.hamcrest.Matchers.equalTo;
   ```
   *The starting point of every request, and a matcher for checking values.*

   And two more imports with the others: `ContentType` below `io.restassured.RestAssured`, and `Test` below `org.junit.jupiter.api.BeforeAll`:

   ```java
   import io.restassured.http.ContentType;
   ```
   ```java
   import org.junit.jupiter.api.Test;
   ```
   *Constants for content types, and the `@Test` annotation.*

2. Now we'll add a test at the end of the class that gets the lamp and checks the response:

   ```java
   @Test
   void getProductReturnsTheLamp() {
       given()
       .when()
               .get("/products/1")
       .then()
               .statusCode(200)
               .contentType(ContentType.JSON)
               .body("name", equalTo("Lamp"))
               .body("price", equalTo(30));
   }
   ```
   *This request needs nothing extra, so `given()` is empty. Each `body` check names a field of the JSON response and the value it should have.*

3. And a second test, for a product that doesn't exist:

   ```java
   @Test
   void unknownProductIsNotFound() {
       given()
       .when()
               .get("/products/99")
       .then()
               .statusCode(404)
               .body("error", equalTo("Product 99 not found"));
   }
   ```
   *A negative test checks the status and the error message.*

4. Let's run the tests:

   ```
   mvn test
   ```

   Both pass. To see how REST Assured reports a failed check, we'll change `equalTo("Lamp")` to `equalTo("Desk")` for a moment and run the tests again. The run ends with:

   ```
   [ERROR] Failures:
   [ERROR]   ProductApiTest.getProductReturnsTheLamp:37 1 expectation failed.
   JSON path name doesn't match.
   Expected: Desk
     Actual: Lamp

   [ERROR] Tests run: 2, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

5. We'll change it back to `"Lamp"` and run the tests once more.

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Each test reads top to bottom like the HTTP exchange it makes: what we send, the request, and what we expect back.

## Exercise 8 - Mapping Bodies to Objects

Building JSON as strings is error-prone, and checking a response field by field with paths gets long as responses grow. REST Assured can turn a Java object into a request body, and a response body back into a Java object, using Jackson, the JSON library on the project's classpath. One class describes the data in both directions.

1. In `src/test/java/com/example/practiceapi`, we'll create `Product.java`:

   ```java
   package com.example.practiceapi;

   public record Product(Integer id, String name, int price) {
   }
   ```
   *The shape of a product. The id is an `Integer` so it can be `null` in a request, before the API has assigned one.*

2. In `ProductApiTest.java`, we'll add two JUnit assertions below the `equalTo` import:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;
   import static org.junit.jupiter.api.Assertions.assertNotNull;
   ```
   *Assertions for checking the object we get back.*

3. Then we'll add a test at the end of the class that creates a chair:

   ```java
   @Test
   void createdProductComesBackAsAnObject() {
       Product created = given()
               .contentType(ContentType.JSON)
               .body(new Product(null, "Chair", 45))
       .when()
               .post("/products")
       .then()
               .statusCode(201)
               .extract().as(Product.class);

       assertNotNull(created.id());
       assertEquals("Chair", created.name());
       assertEquals(45, created.price());
   }
   ```
   *`body(...)` turns the object into JSON, and `extract().as(...)` turns the response back into a `Product`.*

4. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The request body and the response both went through the `Product` class. The checks read like ordinary Java, and a misspelled field name is a compile error instead of a path that silently matches nothing.

## Exercise 9 - Login Sessions

Deleting a product needs a logged-in user. The API keeps track of a login with a **session**: a successful login returns a cookie named `JSESSIONID`, and later requests prove they're logged in by sending that cookie back. A browser does this automatically. A test has to do it explicitly: log in, keep the cookie, and add it to the requests that need it. Logging in once, before all the tests, keeps each test focused on what it's testing.

1. We'll add the `Map` import below `java.io.IOException`:

   ```java
   import java.util.Map;
   ```
   *Used to build the login body.*

2. Below the `api` field, we'll add a field for the session:

   ```java
   private static String sessionId;
   ```
   *The session cookie's value, shared by every test in the class.*

3. At the end of `setUp`, after the line that sets the port, we'll log in and keep the cookie:

   ```java
   sessionId = given()
           .contentType(ContentType.JSON)
           .body(Map.of("username", "tester", "password", "secret123"))
   .when()
           .post("/login")
   .then()
           .statusCode(200)
           .extract().cookie("JSESSIONID");
   ```
   *One login before all the tests. `extract().cookie(...)` returns the value of the session cookie.*

   This goes in `setUp` rather than a second `@BeforeAll` method, because JUnit doesn't guarantee the order of `@BeforeAll` methods, and the login has to come after the API starts.

4. Then we'll add a test at the end of the class that deletes the desk:

   ```java
   @Test
   void loggedInUserCanDeleteAProduct() {
       given()
               .cookie("JSESSIONID", sessionId)
       .when()
               .delete("/products/2")
       .then()
               .statusCode(204);

       given()
       .when()
               .get("/products/2")
       .then()
               .statusCode(404);
   }
   ```
   *The delete carries the session cookie. Reading a product doesn't need a login, so the second request goes without it.*

5. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The tests now log in once and send the session with the requests that need it. Any test of a protected endpoint follows the same pattern, so the whole API is open to testing, not just its public endpoints.

## Summary

We wrote API tests in Java with REST Assured. Each test follows given, when, then: what goes into the request, the request itself, and the checks on the response. We checked status codes, content types and body fields, sent a Java object as a request body and read the response back into one, and logged in once before the tests so the requests that need a session can carry it.
