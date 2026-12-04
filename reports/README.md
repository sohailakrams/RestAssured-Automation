# Automation report

The Extent report is written to `reports/AutomationReport.html` and replaced
on each test execution. Jenkins removes any prior workspace copy before testing
and archives the newly generated file for that build, so an earlier report
cannot be mistaken for the result of a run that did not generate a report.