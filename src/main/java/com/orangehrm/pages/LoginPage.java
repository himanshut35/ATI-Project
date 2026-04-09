package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;

public class LoginPage {
	
	// we r going to work with actiondriver class methids
	private ActionDriver actionDriver;
	
	//define locators By class
	
	private By userNameField=By.name("username");
	private By passwordField=By.cssSelector("input[name='password']");
	private By loginButton=By.xpath("//button[text()=' Login ']");
	private By errorMessage=By.xpath("//p[text()='Invalid credentials']");
	
	// to initialize the methods from actions class, we need to create CONSTRUCTOR
	public LoginPage(WebDriver driver) {
		//this.actionDriver=new ActionDriver(driver); // to initialize,we need to create an object of actionDriver
		
		this.actionDriver= BaseClass.getActionDriver(); // singletondesign pattern.......3:11
	}
	//we can initialise the actiondriver object by the constructor of this login page
	// so in the test class when we create the object of this login page, so automatically the constructor will be called
	// and it will initialize the actionDriver
	
	
	//METHODS
	
	//methods to perform login
	public void login(String userName,String password) {
		actionDriver.enterText(userNameField, userName);
		actionDriver.enterText(passwordField, password);
		actionDriver.click(loginButton);		  
	}
	
	//Method to check if error message is displayed
	public boolean errorMessageDisplayed() {
		 return actionDriver.isDisplayed(errorMessage);
	}
	
	//Method to get the text from error message
	public String erroMessageText() {
		return actionDriver.getText(errorMessage);
		 }
	
	//method to check if error message is correct or not.....return type changed to boolean...2:47
	public boolean verifyErrorMessage(String expectedError) {
		return actionDriver.compareText(errorMessage, expectedError);
	}

}
