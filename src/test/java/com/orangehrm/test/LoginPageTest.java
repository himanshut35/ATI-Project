package com.orangehrm.test;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.DataProviders;
import com.orangehrm.utilities.ExtentManager;

public class LoginPageTest extends BaseClass{ // extends baseclass here so that we can access the driver 
	
	private LoginPage loginPage;
	private HomePage homePage;
	
	@BeforeMethod
	public void setupPages() {
		loginPage=new LoginPage(getDriver()); // passing getDriver method here ...getter method
		homePage=new HomePage(getDriver());
		
	}
	
	@Test(dataProvider="validLoginData",dataProviderClass=DataProviders.class)
	public void verifyValidLoginTest(String username,String password) {
		
		//ExtentManager.startTest("Valid Login Test"); --//implemented in TestListener..
		System.out.println("running testMethod1 on thread: "+ Thread.currentThread().getId());
		ExtentManager.logStep("Entering username and password");
		loginPage.login(username, password);
		ExtentManager.logStep("verifying admin tab is visible");
		Assert.assertTrue(homePage.isAdminTabVisible(),"Admin tab not visible but it sgould");
		ExtentManager.logStep("Validation successful");
		homePage.logout();
		ExtentManager.logStep("logged out successfully");
		staticWait(2);
	}
	
	@Test(dataProvider="inValidLoginData",dataProviderClass=DataProviders.class)
	public void inValidLoginTest(String username,String password) {
		
		//ExtentManager.startTest("InValid Login Test"); -- implemented in TestListener..
		System.out.println("running testMethod2 on thread: "+ Thread.currentThread().getId());
		ExtentManager.logStep("Entering username and password");
		loginPage.login(username, password);
		//String expectedErrorMessage=loginPage.erroMessageText();
		String expectedErrorMessage="invalid";
		Assert.assertTrue(loginPage.verifyErrorMessage(expectedErrorMessage),"Test failed : Invalid error message");
		ExtentManager.logStep("validation successful");
	}
	
	

}
