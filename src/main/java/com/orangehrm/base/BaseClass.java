package com.orangehrm.base;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.LoggerManager;

// ctrl + shift + f tom align the lines and code
// By locates the element at run time

public class BaseClass {

	//also added static to avoid prop = null , prop config in beforesuite
	protected static Properties prop; // protected so that it can be used in the same package and in other packages
								// when that
	//protected static WebDriver driver; // class will be extended by other class
	// we will also create setter and getter method : encapsulation
	// to acceess this driver outside of package and modify the driver as well.
	
	//private static ActionDriver actionDriver; // for singletondesign pattern
	// there two isntances of actiondriver were getting created when we were using homepage and loginpage objects
	// to avoid it we r using single design pattern and we will create its object in before method below
	
	//creating threadlocal variables for parallel execution..while doing parll exc..we were getting issues.so to resolve
	private static ThreadLocal<WebDriver> driver=new ThreadLocal<>();
	private static ThreadLocal<ActionDriver> actionDriver=new ThreadLocal<>();
	// also add .get in getter methods
	
	protected ThreadLocal<SoftAssert> softAssert = ThreadLocal.withInitial(SoftAssert::new);
	
	public static final Logger logger= LoggerManager.getLogger(BaseClass.class);
	//loggerManager is the class
	
	//getter method for softAssert
	public SoftAssert getSoftAssert() {
		 return softAssert.get();
		
	}
	
	/*Driver getter method
	public WebDriver getDriver() {
		return driver;
		} */
	
	// Changing the above method after the singleton design pattern
	public static WebDriver getDriver() {
		if(driver.get() == null) {
			System.out.println("WebDriver is not initialised");
			throw new IllegalStateException("WebDriver is not initialised");
		}
		return driver.get();
		}
	
	//Driver setter method
	public void setDriver(ThreadLocal<WebDriver> driver) {
		this.driver=driver; 
	}
	
	//getter method for actionDriver
	public static ActionDriver getActionDriver() {
		if(actionDriver.get() == null) {
			System.out.println("ActionDriver is not initialised");
			throw new IllegalStateException("ActionDriver is not initialised");
		}
		return actionDriver.get();
		}
	
	//getter method for prop
	public static Properties getProp() { //static bcz we r loading the config only once
		return prop;
	}

	@BeforeSuite // beforesuite bcz we want to run it before running the suite
	public void loadConfig() throws IOException {
		// load the config.properties file
		prop = new Properties();
		FileInputStream fis = new FileInputStream(System.getProperty("user.dir")+"/src/main/resources/config.properties");
		prop.load(fis);
		logger.info("config.properties file loaded");
		
		//start the extent report
		//ExtentManager.getReporter();  ----this has been implememnted in testListener there commenting it

	}

	@BeforeMethod
	public synchronized void setup() throws IOException { // 
		// below line will print the class name
		System.out.println("Setting up WebDriver for:" + this.getClass().getSimpleName());
		launchBrowser();
		configureBrowser();
		staticWait(2);
		
		logger.info("Webdriver initialised and browser maximised");
		logger.trace("This is a Trace Message");
		logger.error("This is a Error Message");
		logger.debug("This is a debug message");
		logger.fatal("This is a fatal message");
		logger.warn("This is a warn message");
		
		//initialize the actiondriver only once
		/*if(actionDriver == null) {
			actionDriver= new ActionDriver(driver);
			//System.out.println("ActionDriver instance is created");
			logger.info("ActionDriver instance is created: "+ Thread.currentThread().getId()); // it will give threadId
			
		}*/
		
		//innitialisinng actiondriver for current thread
		actionDriver.set(new ActionDriver(getDriver()));
		logger.info("actiondriver initialised for thread: "+ Thread.currentThread().getId());
	}

	private synchronized void launchBrowser() {
		// initialize the webdriver based on browser in config.properties file
		String browser = prop.getProperty("browser");

		if (browser.equalsIgnoreCase("chrome")) {
			//driver = new ChromeDriver();
			driver.set(new ChromeDriver());
			ExtentManager.registerDriver(getDriver());
			logger.info("ChromeDriver instance is created");
		} else if (browser.equalsIgnoreCase("firefox")) {
			//driver = new FirefoxDriver();
			driver.set(new FirefoxDriver());
			ExtentManager.registerDriver(getDriver());
			logger.info("FirefoxDriver instance is created");
		} else if (browser.equalsIgnoreCase("edge")) {
			//driver = new EdgeDriver();
			driver.set(new EdgeDriver());
			ExtentManager.registerDriver(getDriver());
			logger.info("EdgeDriver instance is created");
		} else {
			throw new IllegalArgumentException("browser not supported " + browser);
		}
	}

	protected synchronized void configureBrowser() {
		// Implicit wait
		// all the values in the config.prop are strings , so we need to convert it to
		// int to use here
		int implicitWait = Integer.parseInt(prop.getProperty("implicitWait")); // converting string to int
		driver.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        // we can also use getDriver()
		// maximize the webdriver
		getDriver().manage().window().maximize();

		// navigate to url ... select the line -right clcik-surround with- try catch
		// block..to add try catch block
		try {
			getDriver().get(prop.getProperty("url"));
		} catch (Exception e) {
			logger.info("failed to navigate ton the url:" + e.getMessage());
		}

	}

	@AfterMethod
	public synchronized void tearDown() { //declared synchronized due to thread local..
		if (getDriver() != null) { // ensures code only runs if the WebDriver was actually created and prevents
								// NullPointerException.
			try {
				getDriver().quit();// closes the browser and ends the entire WebDriver session.
			} catch (Exception e) {
				logger.info("unable to quit the driver:" + e.getMessage());
			}
		}
           System.out.println("webdriver instance is closed");
          // driver=null;
          // actionDriver=null;
          // we r using remove instead of null 
           driver.remove();
           actionDriver.remove();
           
          // ExtentManager.endTest();// to flush the report after each test
           // commenting it as it has been implemented in ItestListener
           
           
	}

	// static wait for pause
	public void staticWait(int seconds) {
		LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds));
	}
	/* pass it in beforemethod
	 * TimeUnit.SECONDS.toNanos(seconds) converts the given seconds into nanoseconds.
	 * LockSupport.parkNanos(...) blocks (parks) the current thread for that duration.
	 * When the time is up, the thread is unblocked and continues executing.
	 */

}
