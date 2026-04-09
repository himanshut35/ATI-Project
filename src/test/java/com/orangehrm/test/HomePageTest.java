package com.orangehrm.test;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utilities.ExtentManager;
 
public class HomePageTest extends BaseClass{
	
	private LoginPage loginPage;
	private HomePage homePage;
	
	@BeforeMethod  //before every test method we are creating the object of loginPage and HomepAge classes
	public void setupPages() {
		loginPage=new LoginPage(getDriver()); // passing getDriver method here ...getter method
		homePage=new HomePage(getDriver());
		
	}
	
	@Test
	public void verifyOrangeHRMLogo() {
	//	ExtentManager.startTest("HomePage Logo Test"); -- implemented in TestListener...14:45..14
		ExtentManager.logStep("Entering username and password");
		loginPage.login("admin", "admin123");
		Assert.assertTrue(homePage.verifyOrangeHRMLogo(),"not visible");
		ExtentManager.logStep("verifying logo is visible or not");
		ExtentManager.logStep("Validation successfull");
	}

}
