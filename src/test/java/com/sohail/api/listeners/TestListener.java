package com.sohail.api.listeners;

import java.util.function.Consumer;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import com.sohail.api.reporting.ExtentManager;
import com.sohail.api.reporting.ExtentTestManager;
import com.sohail.api.utils.ApiTestHelper;
import com.sohail.api.utils.ScreenshotUtils;

public class TestListener implements ITestListener, ISuiteListener {
	private ExtentReports extent;

	@Override
	public void onStart(ISuite suite) {
		extent = ExtentManager.getInstance();
		extent.setSystemInfo("Suite", suite.getName());
	}

	@Override
	public void onTestStart(ITestResult result) {
		String className = result.getTestClass().getRealClass().getSimpleName();
		String description = result.getMethod().getDescription();
		ExtentTest test = extent.createTest(
				className + " :: " + result.getMethod().getMethodName(),
				description == null ? "" : description);
		test.assignCategory("API Tests", className);
		test.assignAuthor("QA Automation");
		test.info("Test class: " + result.getTestClass().getName());
		test.info("Test suite: " + result.getTestContext().getSuite().getName());
		ExtentTestManager.setTest(test);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		finishTest(Status.PASS, "Test passed.");
	}

	@Override
	public void onTestFailure(ITestResult result) {
		Throwable throwable = result.getThrowable();
		String testName = buildTestIdentifier(result);
		finishTest(test -> {
			if (throwable == null) {
				test.log(Status.FAIL, "Test failed without exception details.");
			} else {
				test.log(Status.FAIL, throwable);
			}
			ApiTestHelper.attachFailureApiEvidence(test);
			ScreenshotUtils.attachFailureScreenshot(test, testName);
		});
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		Throwable throwable = result.getThrowable();
		if (throwable == null) {
			finishTest(Status.SKIP, "Test skipped.");
		} else {
			finishTest(Status.SKIP, throwable);
		}
	}

	@Override
	public void onFinish(ISuite suite) {
		int passed = 0;
		int failed = 0;
		int skipped = 0;
		for (ISuiteResult suiteResult : suite.getResults().values()) {
			ITestContext context = suiteResult.getTestContext();
			passed += context.getPassedTests().size();
			failed += context.getFailedTests().size();
			skipped += context.getSkippedTests().size();
		}
		extent.setSystemInfo("Passed", String.valueOf(passed));
		extent.setSystemInfo("Failed", String.valueOf(failed));
		extent.setSystemInfo("Skipped", String.valueOf(skipped));
		extent.flush();
	}

	private void finishTest(Status status, String details) {
		finishTest(test -> test.log(status, details));
	}

	private void finishTest(Status status, Throwable throwable) {
		finishTest(test -> {
			if (throwable == null) {
				test.log(status, "Test failed without exception details.");
			} else {
				test.log(status, throwable);
			}
		});
	}

	private String buildTestIdentifier(ITestResult result) {
		String className = result.getTestClass().getRealClass().getSimpleName();
		String methodName = result.getMethod().getMethodName();
		return className + "_" + methodName;
	}

	private void finishTest(Consumer<ExtentTest> logger) {
		ExtentTest test = ExtentTestManager.getTest();
		try {
			if (test == null) {
				throw new IllegalStateException("No Extent test is associated with the current TestNG test.");
			}
			logger.accept(test);
		} finally {
			ApiTestHelper.clearContext();
			ExtentTestManager.removeTest();
		}
	}
}
