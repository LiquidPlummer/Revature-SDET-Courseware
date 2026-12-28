# Integration Testing with a Database

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |
| Mockito | 5.25.0 (downloaded by Maven) |
| H2 Database | 2.5.252 (downloaded by Maven) |

The project is a small product catalog that stores its products in a database. The classes live in `src/main/java/com/example/catalog`, and the tests in `src/test/java/com/example/catalog`:

```
src/main/java/com/example/catalog/
    Product.java                 provided, not edited
    ProductRepository.java       provided; we fix one line in exercise 11
    PriceList.java               provided, not edited
    Schema.java                  provided, not edited
src/test/java/com/example/catalog/
    PriceListTest.java           provided unit test, not edited
    ProductRepositoryTest.java   database setup provided; we write its tests
```

We build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads JUnit, Mockito, H2 and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

That's the provided `PriceListTest`. If we see that, the setup works and we're ready for exercise 11.

## Primer

A unit test replaces a class's dependencies with test doubles, so it can't find mistakes in the dependencies themselves. When the dependency is a database, the SQL never runs in a unit test at all. An **integration test** runs the code against the real thing. In this lab we'll practice:

- testing a repository against a **real database**, and finding a defect that a test with a **mocked repository** misses
- **resetting the database state** before each test, so tests can't affect each other
- testing a **database constraint**: a rule the database enforces itself

We use **H2**, a database that runs in memory inside the test process. It needs no installation and starts in a fraction of a second, but it's still a real database running real SQL.

Here's what the classes do:

- `Product` holds a product's name and price.
- `ProductRepository` stores products in the database with JDBC. `save` inserts a product, `findByName` looks one up, and `count` returns how many there are.
- `PriceList` uses the repository to look up a product's price.
- `Schema` creates the `product` table, where each product's name must be unique.

## Exercise 11 - Testing Against a Real Database

Let's open `PriceListTest.java`. It's a unit test of `PriceList`, with the repository replaced by a Mockito mock that's stubbed to return a lamp priced at $30. It passes. But the mock never runs any SQL, so this test says nothing about whether `ProductRepository` works.

Now let's open `ProductRepositoryTest.java`. Its setup is provided. Before each test, it connects to an in-memory H2 database, creates the table, and builds a real repository. After each test, it closes the connection. We'll write a test that saves a product and reads it back.

1. We'll add the imports this test needs. The `assertEquals` import goes below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;
   ```
   *The equality assertion.*

   `Optional` goes below the `java.sql.SQLException` import, and `Test` below the `BeforeEach` import:

   ```java
   import java.util.Optional;
   ```
   ```java
   import org.junit.jupiter.api.Test;
   ```
   *`findByName` returns an `Optional`, and `@Test` marks the test.*

2. Then we'll add the test at the end of the class:

   ```java
   @Test
   void savedProductCanBeFoundByName() throws SQLException {
       // Arrange
       repository.save(new Product("Lamp", 30));

       // Act
       Optional<Product> found = repository.findByName("Lamp");

       // Assert
       assertEquals(Optional.of(new Product("Lamp", 30)), found);
   }
   ```
   *A round trip through the real database: save a lamp, then find it by name.*

3. Let's run the tests:

   ```
   mvn test
   ```

   The run ends with:

   ```
   [ERROR] Errors:
   [ERROR]   ProductRepositoryTest.savedProductCanBeFoundByName:36 » JdbcSQLSyntaxError Table "PRODUCTS" not found; SQL statement:
   SELECT name, price FROM products WHERE name = ? [42102-252]
   [ERROR] Tests run: 2, Failures: 0, Errors: 1, Skipped: 0
   [INFO] BUILD FAILURE
   ```

   The table is called `product`, but `findByName` queries `products`. `PriceListTest` still passes, because its mock never runs that query. This is the limit of isolating a class with test doubles: a test is only as good as the doubles' behavior is accurate, and the mock was told to return a lamp no matter what the real query does.

4. We'll fix the defect so the rest of the lab works with a correct repository. In `ProductRepository.java`, we'll change `products` to `product` in the `findByName` query:

   ```java
   String sql = "SELECT name, price FROM product WHERE name = ?";
   ```
   *The query now names the right table.*

5. Let's run the tests again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The integration test found a defect in the SQL, the one part of the repository that no unit test runs. Unit tests and integration tests work together: the unit tests are fast and pinpoint logic errors, and the integration tests check that the pieces really fit.

## Exercise 12 - Resetting the Database Between Tests

The database URL in `setUp` ends with `DB_CLOSE_DELAY=-1`, which keeps the in-memory database alive after a connection closes, for as long as the tests are running. That's convenient, but it means data saved by one test is still there for the next.

1. Let's add a second test at the end of the class:

   ```java
   @Test
   void savingAProductAddsOneRow() throws SQLException {
       // Act
       repository.save(new Product("Desk", 120));

       // Assert
       assertEquals(1, repository.count());
   }
   ```
   *Saving one product into an empty table should leave one row.*

2. Let's run the tests:

   ```
   mvn test
   ```

   The run ends with:

   ```
   [ERROR] Failures:
   [ERROR]   ProductRepositoryTest.savingAProductAddsOneRow:48 expected: <1> but was: <2>
   [ERROR] Tests run: 3, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

   The repository works. The lamp from the first test was still in the table, so the count was 2. This test's result depends on which tests ran before it, which makes it unreliable: it could pass on its own and fail in the full suite.

3. Each test needs the database to start in a **known state**. We'll empty the table at the start of every test. In `setUp`, after `Schema.create(connection);`, we'll add:

   ```java
   try (Statement statement = connection.createStatement()) {
       statement.execute("DELETE FROM product");
   }
   ```
   *Every test now starts with an empty table.*

   And the import, below the `java.sql.SQLException` import:

   ```java
   import java.sql.Statement;
   ```
   *The JDBC class for running a SQL statement.*

   Deleting the rows is one way to reset. Others include dropping and recreating the tables, or running each test inside a transaction that's rolled back at the end.

4. Let's run the tests again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Each test now starts from an empty table, so its result no longer depends on what ran before it.

## Exercise 13 - Testing a Database Constraint

The `product` table declares the name column `UNIQUE`, so the database itself refuses a second product with the same name. The application code doesn't check for duplicates at all. A test against the real database is the only kind that can show the rule is enforced. When the database refuses a row, JDBC throws a `SQLIntegrityConstraintViolationException`.

1. We'll add two imports. `assertThrows` goes below the `assertEquals` import:

   ```java
   import static org.junit.jupiter.api.Assertions.assertThrows;
   ```
   *The assertion for an expected exception.*

   The exception type goes below the `java.sql.SQLException` import:

   ```java
   import java.sql.SQLIntegrityConstraintViolationException;
   ```
   *The exception JDBC throws when a constraint is broken.*

2. Then we'll add a test at the end of the class:

   ```java
   @Test
   void duplicateNameIsRefused() throws SQLException {
       // Arrange
       repository.save(new Product("Chair", 45));

       // Act and Assert
       assertThrows(SQLIntegrityConstraintViolationException.class,
               () -> repository.save(new Product("Chair", 50)));
   }
   ```
   *Saving a second chair breaks the unique name rule, and the database refuses it.*

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test confirms that the database enforces the unique name rule. If someone later drops the constraint from the schema, this test fails, even though no application code changed.

## Summary

We tested a repository against a real in-memory database, and found a defect in its SQL that a unit test with a mocked repository passed straight over. We saw leftover data from one test break another, and fixed it by resetting the table before each test. Finally, we showed that the database itself refuses a duplicate name, a rule that only a test against the real database can check.
