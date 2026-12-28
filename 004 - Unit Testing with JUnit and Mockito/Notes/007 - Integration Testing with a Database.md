# Integration Testing with a Database

## What a Real Database Shows

When we mock a repository, we decide what it returns. That's useful for testing the service above it, but it tells us nothing about the repository itself. A test against a real database can reveal:

- **Mistakes in the SQL**, such as a misspelled column or a condition that selects the wrong rows
- **Mistakes in mapping**, such as reading the price into the wrong field
- **Rules the database enforces**, such as unique names and required relationships
- **Differences in data types**, such as a date or a decimal that comes back slightly changed
- **Effects of real data**, such as how a query treats a missing value

For the result to mean anything, it should be the same kind of database that the application uses. Databases differ in their SQL and in which rules they enforce.

## Compared with Unit Tests

| | Unit test with a mock | Integration test with a database |
| :--- | :--- | :--- |
| **Speed** | Milliseconds | Slower, because it connects and runs queries |
| **Setup** | Create objects | Create tables, load data and manage connections |
| **What can make it fail** | The class being tested | The class, the SQL, the table definitions, the data, the connection or the database's settings |
| **A pass shows that** | The logic is right, if the dependency behaves as we assumed | The code and the database work together |

This is why both are worth having. We check the many variations of a business rule with unit tests, and use a smaller number of integration tests to show that each query does its job.

## Starting from a Known State

A database outlives the test, so whatever one test inserts is still there for the next. JUnit's new instance for each test doesn't help, because the data isn't in the instance.

Suppose a test inserts a product called "notebook" and the name has to be unique. It passes the first time and fails on every run after that, because the product is already there. A test that counts products is worse off, since its answer depends on what every earlier test did.

There are several ways to start from the same place each time:

| Approach | How it works | Things to consider |
| :--- | :--- | :--- |
| **Run a reset script** | Drop and recreate the tables, then insert a standard set of data | Simple and thorough, but takes longer as the script grows |
| **Clear and insert** | Delete the rows in the tables the test uses, then add what it needs | Quick, but rows have to be deleted in an order that respects relationships |
| **Roll back** | Start a transaction before the test and undo it afterward | Fast, but doesn't work if the code being tested commits its own transaction |
| **Use a new database** | Create an empty database for each test, often in memory | Tests can't affect each other, but the tables have to be created each time |

The first two are best done before each test, not after, because cleanup may never happen if a run is interrupted.

```java
class ProductRepositoryTest {

    private Connection connection;
    private ProductRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        connection = TestDatabase.connect();
        TestDatabase.runScript(connection, "reset.sql");
        repository = new ProductRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void savedProductCanBeFound() {
        repository.save(new Product("stapler", 12.50));

        Product found = repository.findByName("stapler");

        assertEquals(12.50, found.getPrice());
    }
}
```
*A repository test that resets the database before each test. `TestDatabase` is a small helper class we'd write ourselves.*

Integration tests must never be pointed at a database that people are using. The reset would delete their data, so tests should have their own database and their own connection settings.

## Testing the Database's Own Rules

A rule such as "product names are unique" is often checked in two places. The service checks it so that it can show a helpful message, and the database has a constraint as the last line of defense. The constraint matters because two requests could pass the service's check at the same moment, or another program could write to the same tables.

If we test only through the service, its check refuses the duplicate and the request never reaches the database. The constraint could be missing, and the test would still pass. To test the database's rule, we have to go around the service and send the insert directly:

```java
@Test
void databaseRejectsDuplicateProductName() throws SQLException {
    insertProduct("stapler");

    assertThrows(SQLException.class, () -> insertProduct("stapler"));

    assertEquals(1, countProducts("stapler"));
}

private void insertProduct(String name) throws SQLException {
    String sql = "INSERT INTO products (name, price) VALUES (?, 5.00)";
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, name);
        statement.executeUpdate();
    }
}
```
*A test that the database refuses a duplicate name. `countProducts` is a similar helper that counts the matching rows.*

Three details make this convincing:

- **The first insert succeeds.** That shows that the SQL is valid, so the second failure isn't caused by a typing mistake.
- **Only one thing is wrong.** The second insert is valid in every other way, so the duplicate name is the only reason to refuse it.
- **The final count shows the effect.** The database still holds one row, not two.

A required relationship works the same way. If every review must belong to a product, we try to insert a review for a product number that doesn't exist, and expect the database to refuse it. Then we insert one for a product that does exist and expect it to work.

These tests are worth writing even when the rule is clearly visible in the table definition. A rule can be declared and not enforced. SQLite, for example, ignores foreign keys unless each connection turns them on.
