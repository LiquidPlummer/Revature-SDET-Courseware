# Sprint 1: Finishing Black Box Testing

Sprint 2 starts when the Planetarium source code is released. Before then, the team needs the following finished, all from testing the running application without the code.

## Before the Source Release

1. **Traceability matrix.** Every SRS requirement is mapped to a user story in the RTM, with acceptance criteria for its happy and sad paths.
2. ~~**Feature files.** There's a Cucumber scenario for every acceptance criterion in the RTM. The step definitions and test runner are set up, and a hook resets the data before each scenario. Not every scenario needs to be automated yet; the UI suite is finished in sprint 2.~~

    *We're skipping this for now, because Cucumber comes later in training.*
3. **Security testing.** Each of the three security requirements has been probed, by hand or through the API, and each probe has a short write-up: what feature was tested, what action was taken and what the result was.
4. **User acceptance testing report.** Every user story is scored from 1 to 4, with a paragraph explaining the score, as described in the Test Plan.
5. **Defect reports.** Every defect found so far is reported in Jira or GitHub Issues, using the parts listed under "Writing a Defect Report" in the Test Plan.
