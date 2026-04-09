package com.orangehrm.utilities;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class APIUtility {
	
	//Method to send the get request
	public static Response sendGetRequest(String endPoint) { // response is the return type
		
		return RestAssured.get(endPoint);
	}
	
	//Method to send the post request
	public static Response sendPostRequest(String endPoint,String payLoad) {
		 return RestAssured.given().header("Content-Type","application/json")
		                   .body(payLoad)
		                   .post();
	}
	
	//Method to validate response status code
	public static boolean validateStatusCode(Response response,int statusCode) { //response is the response we have received
		// and statusCode is the expected status code
		return response.getStatusCode()==statusCode;
	}
	
	//Method to extract the value from response
	public static String getJsonValue(Response response,String value) {
		//response is the response we have received and value is the expected value
		return response.jsonPath().getString(value);
	}
	
	

}
