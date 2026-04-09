package com.orangehrm.listeners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.RetryAnalyzer;

//remember to add listeners tag in testng.xml file
//// it is an interface - ITestListener
public class TestListener implements ITestListener,IAnnotationTransformer { 
	// IAnnotationTransformer(it will modify @Test annotation at the run time)..used for retrying failed tests

	// below methods are printed from right click-source-override/implement methods

	// triggered when a test starts
	@Override
	public void onTestStart(ITestResult result) {

		String testName = result.getMethod().getMethodName(); // it will give test name
		// start logging in extent report
		ExtentManager.startTest(testName);
		ExtentManager.logStep("Test started :" + testName);

		// implementing startTest,logStep so remove from tests.
	}

	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		
		annotation.setRetryAnalyzer(RetryAnalyzer.class);
	}

	// triggered when a test succeeds
	@Override
	public void onTestSuccess(ITestResult result) {
		String testName = result.getMethod().getMethodName(); /// it will give test name
		
		//using if condition bcz we dont want to take ss for API
		if(!result.getTestClass().getName().toLowerCase().contains("api")) {
		ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "test passed successfully",
				"Test End: " + testName + " -✓ Test Passed");
		}
		
		else {
			ExtentManager.logStepValidationForAPI("Test End: " + testName + " -✓ Test Passed");
		}

	}

	// triggered when test fails....here we have a methid in extentreport with log
	// failure, which logs the failure in extent reports
	// and which in turn has a method takesScreenshot in it.
	//remember to add listeners tag in testng.xml file
	@Override
	public void onTestFailure(ITestResult result) {
		String testName = result.getMethod().getMethodName();
		String failureMessage = result.getThrowable().getMessage();
		ExtentManager.logStep(failureMessage);
		
		if(!result.getTestClass().getName().toLowerCase().contains("api")) {
		ExtentManager.logFailure(BaseClass.getDriver(), "Test Failed", "Test End: " + testName + " -❌ Test Failed");
		}
		else {
			ExtentManager.logFailureAPI("Test End: " + testName + " -✓ Test Passed");
		}
	}

	// triggered when a test skips
	@Override
	public void onTestSkipped(ITestResult result) {
		String testName = result.getMethod().getMethodName();
		ExtentManager.logSkip("Test Skipped :" + testName);
	}

	// triggered when a suite starts
	@Override
	public void onStart(ITestContext context) {
		// initialize the extent reports......remove from the base class
		ExtentManager.getReporter();
	}

	// triggered when the suite ends
	@Override
	public void onFinish(ITestContext context) {
		// flush the extent reports
		ExtentManager.endTest(); // removing from the base class
	}

}
