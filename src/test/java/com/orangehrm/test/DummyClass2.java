package com.orangehrm.test;

import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;

public class DummyClass2 extends BaseClass{
	
	@Test
	public void dummyTest()  {
		
		//ExtentManager.startTest("HomePage Logo Test"); -- implemented in TestListener..
		String title= getDriver().getTitle();
		ExtentManager.logStep("verifying the title");
		assert title.equals("OrangeHRM"):"Test Failed- Title is not matching"; 
		
		System.out.println("Test passed - title is matching");
		
	}

}
