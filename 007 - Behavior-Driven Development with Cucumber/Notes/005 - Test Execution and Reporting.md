# Test Execution and Reporting

## Who Does What

When we type `mvn test`, three tools are involved, each handing over to the next:

1. **Maven** builds the project. It downloads the libraries, compiles the code and starts the tests. If any test fails, Maven fails the build.
2. **JUnit** finds the test classes and runs them. One of them, the runner class, tells it to use Cucumber.
3. **Cucumber** reads the feature files, matches each step to a step definition and calls it. It reports each scenario back to JUnit as a test.

That's why Maven's test count is a count of scenarios, with each row of an outline counted separately.

Because Cucumber fits into JUnit this way, scenarios can be run together with ordinary unit tests, by one command, in an IDE or on a build server.

## The Runner Class

```java
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.example.store")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/cucumber.html, junit:target/cucumber.xml")
public class RunCucumberTest {
}
```
*A runner class. The class is empty, because the annotations hold all of the settings.*

Feature files say what the system should do. The **runner class** says how to run them:

- **which feature files to run**, here the ones in the `features` folder under `src/test/resources`
- **where the step definitions and hooks are**. Cucumber calls this the **glue**.
- **which reports to write**, and where. These are called plugins.
- **which tags to include**, if the runner is for part of the suite

The class name should end in `Test`, or Maven won't find it.

Settings that change from one run to the next are better given on the command line, such as `"-Dcucumber.filter.tags=@smoke"`.

## Step Results

Each step in a report has a result:

| Result | What happened | What it tells the team |
| :--- | :--- | :--- |
| **Passed** | The step definition finished without an exception | This part worked |
| **Failed** | The step definition threw an exception | Something is wrong with the application, the test or the environment. This is where to look. |
| **Skipped** | An earlier step in the scenario didn't pass, so this one wasn't run | Nothing about this step. It might work or it might not. |
| **Undefined** | No step definition matches the text | The code hasn't been written, or the wording doesn't match |

A scenario passes only if every step does.

The keyword of the failed step is a clue. A failed Then means that the action was carried out and the result was wrong, which often points to a defect. A failed Given means that the scenario never reached the behavior it was meant to test, so the cause is more likely to be the setup or the environment.

An undefined step isn't a defect in the application. If it appears in a scenario that used to work, someone has probably reworded the step or renamed the step definition.

## HTML and XML Reports

One run can write several reports, because they have different readers:

- The **HTML report** is for people. It opens in a browser and shows each feature, scenario and step with its result, the error for each failure, and any screenshots we attached.
- The **XML report** is for tools. It holds results in the format that JUnit made common, which build servers understand. They use it to list failures, show whether a test failed before, and draw trends over time.

A person wouldn't want to read the XML, and a build server can't make sense of the HTML. Writing both costs almost nothing, and it means that they describe the same run.

## Reports That Help Other People

A product owner or a manager who opens a report wants to know what works, what doesn't, and whether it matters. The report helps when:

- **The names say what was tested.** "An expired code can't be used" means something. "Test 14" or "Code negative 2" doesn't.
- **The steps describe behavior**, so that a reader can follow what was attempted and where it stopped.
- **Failures explain themselves.** "Expected $36 but was $40" is a start. "NullPointerException" tells most readers nothing.
- **There's evidence**, such as a screenshot of the page.
- **It says what was tested**, including the version, the environment and the date.
- **The failures are real.** If five scenarios always fail and "everyone knows about those", a reader can't tell which failures matter.

Most of this is decided when the scenarios are written. A report only repeats the words we chose, so a clear feature file gives a clear report.

Numbers need some explanation too. "95% passed" sounds good, unless the other 5% is the checkout.
