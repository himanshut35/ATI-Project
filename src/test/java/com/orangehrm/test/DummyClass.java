package com.orangehrm.test;

import org.testng.SkipException;
import org.testng.annotations.Test;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;

public class DummyClass extends BaseClass { /// this class iks just for testing
	
	@Test
	public void dummyTest()  {
		
	//	ExtentManager.startTest("Dummytest1 Test"); -- implemented in TestListener..
		String title= getDriver().getTitle();
		ExtentManager.logStep("verifying the title");
		assert title.equals("OrangeHRM"):"Test Failed- Title is not matching"; 
		
		System.out.println("Test passed - title is matching");
		//ExtentManager.logSkip("this is skipped");
		
		throw new SkipException("Skipping the test as part of testing");
		
	}

}
