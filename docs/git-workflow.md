# Git and CI workflow

## Branches

- `main` is the stable, CI-validated integration branch.
- `feature/<short-description>` is for new functionality.
- `bugfix/<short-description>` is for fixes to existing behavior.
- `hotfix/<short-description>` is for urgent production fixes.
- Keep `master` unchanged as the legacy branch until the repository owner
  chooses to retire it.

Start feature work from the latest `main`:

```sh
git fetch origin
git switch main
git pull --ff-only
git switch -c feature/<short-description>
```

Commit focused changes with imperative messages, for example
`Add response-time assertions to user tests`. Push the feature branch and open
a pull request into `main`; do not commit directly to `main`.

## Pull request checks

The `Maven / TestNG` GitHub Actions workflow runs
`mvn --batch-mode --no-transfer-progress clean verify` for pull requests into
`main` and pushes to `main` and development branches. It uses Java 21 and the
existing `testng.xml` Maven Surefire configuration.

The repository's existing `Jenkinsfile` is retained. Configure Jenkins as a
Multibranch Pipeline for this repository, point it at `Jenkinsfile`, and enable
branch and pull-request discovery so Jenkins runs the existing Maven/TestNG
pipeline for development branches and pull requests. Preserve its configured
JDK 21, Maven installation, reporting, and notification settings. Add the
Jenkins result as a required pull-request check only after it is visible under
the exact status-check name in GitHub.

## Repository settings

For `main`, configure a branch ruleset or branch protection rule that:

- requires pull requests and at least one approving review;
- dismisses stale approvals when new commits are pushed;
- requires the `Maven / TestNG` status check and, once configured, the Jenkins
  status check;
- requires branches to be up to date before merging;
- blocks force pushes and branch deletion.

Enable **Automatically delete head branches** in repository settings after a
pull request is merged. These protections and repository settings are managed
on GitHub, not by the checked-in workflow files.
