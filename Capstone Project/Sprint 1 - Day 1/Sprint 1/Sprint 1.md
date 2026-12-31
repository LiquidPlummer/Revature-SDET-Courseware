# Sprint 1
The Planetarium is a web application designed by Revature Space Initiative for astronomers to track celestial bodies they discover in the night sky. Development work on the application is progressing, and the company wants to bring in testers to implement Quality Control to improve product quality. Your job this Sprint is to build an initial test suite with two main goals: to look for defects in the product, and to give feedback on the user experience working with the app

## Project Technology Focus
- Jira
- Manual Testing
- Automated Testing
- Test Case Creation
- Test Reporting
- System Testing
- Acceptance Testing

## Setup Requirements

### Database Setup
- an environment variable called `DATABASE_URL` needs to be set with the JDBC url for the planetarium database
    - SQLite3 is used by the application
- a database needs to be created and set up for the planetarium to work properly. Use the `setup-reset.sql` file to create the database at the same location as your `DATABASE_URL` environment variable

### Webserver Setup
- an environment variable called `PLANETARIUM_URL` needs to be set with the url for the webserver
    - if running the app locally set it to `localhost:8080`
    - if running in the cloud set it to "{public ip or dns}:8080"
- an environment variable called `ENVIRONMENT` needs to be set with the value "test" to enable a reset route for testing

### Resetting the Data
- when the application is started with `ENVIRONMENT` set to `test` (or `--environment test`), it has a `/reset` route that puts the database back to its starting state
- send a POST request to it to drop every table and recreate it with the seed data from `setup-reset.sql`: the users Batman and Superman, and their planets and moons
    - for example: `curl -X POST http://localhost:8080/reset`
    - no login is needed
- reset before each test, or before each scenario in a Cucumber hook, so that every test starts from the same data and data left by one test can't affect another
- without `ENVIRONMENT` set to `test`, the route doesn't exist, and a request to it returns 404

### Application start
- start the application with the command `java -jar path/to/Planetarium.jar`
- Note: the Planetarium Jar also allows for providing the setup data at runtime:
```bash
java -jar Planetarium.jar --database-url "url goes in quotes, relative to cwd" --planetarium-url localhost:8080 --environment test
```