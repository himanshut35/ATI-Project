package com.orangehrm.utilities;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

public class RetryAnalyzer implements IRetryAnalyzer{
	
	private int retryCount=0; //no of retries
	private static final int maxRetryCount=2; //max no of retries

	@Override
	public boolean retry(ITestResult result) {
		
		if(retryCount < maxRetryCount) {
			retryCount++;
			return true; //retry the test if true
		}
		return false;
	}

}
// now we casn either directly pass it in test or we can use it in TestListener(generic part must follow).
//@Test(retryAnalyzer= RetryAnalyzer.class)
// secomnd way is in Itestlistener implements IAnnotationTransformer(it will modify @Test annotation at the run time)
// right click-source-override/implement methods-expand IAnnotationTransformer and select transform(ITestAnnotation,class
// ,Constructor,Method)....

/* paass this in testlistener
  @Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		
		annotation.setRetryAnalyzer(RetryAnalyzer.class);
	}*/
