package com.orangehrm.utilities;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {

	private static ExtentReports extent;

	// for thread-safe...bcz we may use it in parallel testing
	// creating a variable of threadlocal variable of extenttest
	private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
	// it defines the test that we r going to write on our extent report

	private static Map<Long, WebDriver> driverMap = new HashMap<>();// for storing the thread and webdriver instance

	// initialise the extent report
	public synchronized static ExtentReports getReporter() {
		if (extent == null) {
			// creating the path where the reports should be stored
			String reportPath = System.getProperty("user.dir") + "/src/test/resources/ExtentReport/ExtentReport.html";
			ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
			
			

			// setting different configurations
			spark.config().setReportName("Automation Report");
			spark.config().setDocumentTitle("OrangeHRM Report");
			spark.config().setTheme(Theme.DARK);
			
			extent = new ExtentReports();
			extent.attachReporter(spark);

			// adding system information
			extent.setSystemInfo("Operation system", System.getProperty("os.name"));
			extent.setSystemInfo("Java version", System.getProperty("java.version")); // ctrl+Alt+down key to copy the
																						// linne below
			extent.setSystemInfo("User name", System.getProperty("user.name"));
		}
		return extent;

	}

	// start the test
	public synchronized static ExtentTest startTest(String testName) {
		ExtentTest extentTest = getReporter().createTest(testName);// it will create the test
		// setting the value to actually start the test
		test.set(extentTest);
		return extentTest;
	}
	
	//End a test
	public synchronized static void endTest() {
		getReporter().flush();
	}
	
	// get current thread's test
	public synchronized static ExtentTest getTest() {
		return test.get();
	}
	
	//method to get the name of the current test..it will give the actual test name
	public static String getTestName() {
		ExtentTest currentTest=getTest();
		if(currentTest!=null) {
			return currentTest.getModel().getName();
		}
		else {
			return "No test is currently active for this thread";
		}
		
	}
	
	//log a step
	public static void logStep(String logMessage) {
		getTest().info(logMessage);
	}
	
	//log a step validation with screenshot
	public static void logStepWithScreenshot(WebDriver driver,String logMessage,String screenShotMessage) {
		getTest().pass(logMessage);
		
		//screenshot method
		attachScreenshot(driver,screenShotMessage);
	}
	
	//log a step validation with screenshot for API
		public static void logStepValidationForAPI(String logMessage) {
			getTest().pass(logMessage);
			
			
		}
	
	//log a failure
	public static void logFailure(WebDriver driver,String logMessage,String screenShotMessage) {
		String colorMessage=String.format("<span style='color:red'>%s</span>", logMessage);
		getTest().fail(colorMessage);
		//screenshot method
		attachScreenshot(driver,screenShotMessage);
	}
	
	//log a failure for API
		public static void logFailureAPI(String logMessage) {
			String colorMessage=String.format("<span style='color:red'>%s</span>", logMessage);
			getTest().fail(colorMessage);
			//screenshot method
			//attachScreenshot(driver,screenShotMessage); ...we dont need it in API
		}
	
	//log a skip
	public static void logSkip(String logMessage) {
		String colorMessage=String.format("<span style='color:orange'>%s</span>", logMessage);
		getTest().skip(colorMessage);
	}
	
	//take screenshot with date and time
	public synchronized static String takeScreenshot(WebDriver driver,String screenshotName) {
		TakesScreenshot ts=(TakesScreenshot)driver;
		File src=ts.getScreenshotAs(OutputType.FILE);
		//format date and time for filename
		String timeStamp=new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
		
		//savinng the ss to the file
		String destPath=System.getProperty("user.dir") + "/src/test/resources/screenshots/"+screenshotName+"_"+timeStamp+".png";
		
		File finalPath= new File(destPath);
		
		try {
			FileUtils.copyFile(src, finalPath);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		//convert screenshot to base64 for embedding in the report
		String base64Format=convertToBase64(src);
		return base64Format;
	}
	
	//method to convert ss to base64 format
	public static String convertToBase64(File screenShotFile) {
		String base64Format="";
		
		//read the file convert into a byte array
		byte[] fileContent;
		try {
			fileContent = FileUtils.readFileToByteArray(screenShotFile);
			base64Format=Base64.getEncoder().encodeToString(fileContent);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//Convert the byte array to Base64 String
		return base64Format;
		
		
	}

    //Attach screnshot to report using base64
	public synchronized static void attachScreenshot(WebDriver driver,String message) {
		try {
			String screenshotBase64=takeScreenshot(driver,getTestName());
			getTest().info(message,com.aventstack.extentreports.MediaEntityBuilder
					.createScreenCaptureFromBase64String(screenshotBase64).build());
		} catch (Exception e) {
			getTest().fail("failed to attach screenshot: "+ message);
			e.printStackTrace();
		}
		
	}
	
	
	// register the webdriver for current thread
	public static void registerDriver(WebDriver driver) {
		driverMap.put(Thread.currentThread().getId(), driver);
	}

}
