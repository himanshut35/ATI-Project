package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;

public class HomePage {
	
	private ActionDriver actionDriver;
	
	// Initialize the ActionDriver object by passing WebDriver instance
	public HomePage(WebDriver driver) {
		//this.actionDriver=new ActionDriver(driver);
		
		this.actionDriver= BaseClass.getActionDriver(); // singletondesign pattern
	}
	
	private By adminTab=By.xpath("//span[text()='Admin']");
	private By userIdButton=By.className("oxd-userdropdown-name");
	private By logoutButton=By.xpath("//li//a[text()='Logout']");
	private By OrangeHRMlogo=By.xpath("//div[@class='oxd-brand-banner']//img");
	
	private By pimTab = By.xpath("//span[text()='PIM']");
	private By employeeSearch = By.xpath("//label[text()='Employee Name']/parent::div/following-sibling::div/div/div/input");
	private By searchButton = By.xpath("//button[@type='submit']");
	private By emplFirstAndMiddleName = By.xpath("//div[@class='oxd-table-card']/div/div[3]");
	private By emplLastName = By.xpath("//div[@class='oxd-table-card']/div/div[4]");

	
	//Methods to verify if Admin tab is visible
	public boolean isAdminTabVisible() {
		 return  actionDriver.isDisplayed(adminTab);
	}
	
	//verify the logo is present
	public boolean verifyOrangeHRMLogo() {
		return actionDriver.isDisplayed(OrangeHRMlogo);
	}
	

	//Method to Navigate to PIM tab
	public void clickOnPIMTab() {
		actionDriver.click(pimTab);
	}
	
	//Employee Search
	public void employeeSearch(String value) {
		actionDriver.enterText(employeeSearch, value);
		actionDriver.click(searchButton);
		actionDriver.scrollToElement(emplFirstAndMiddleName);
	}
	
	//Verify employee first and middle name
	public boolean verifyEmployeeFirstAndMiddleName(String emplFirstAndMiddleNameFromDB) {
		return  actionDriver.compareText(emplFirstAndMiddleName, emplFirstAndMiddleNameFromDB);
	}
	
	//Verify employee first and middle name
	public boolean verifyEmployeeLastName(String emplLastFromDB) {
		return  actionDriver.compareText(emplLastName, emplLastFromDB);
	}

	
	//method to perform logout operation
	public void logout() {
		actionDriver.click(userIdButton);
		actionDriver.click(logoutButton);
	}

}
 