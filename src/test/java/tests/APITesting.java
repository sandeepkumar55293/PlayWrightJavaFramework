package tests;

import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;

public class APITesting {


    @Test(description = "ApiAutomation")
    public void e2eApiAutomation()
    {

        HashMap<Object,Object> hs=new HashMap<>();
        hs.put("email", "sandeepkumar55293@gmail.com");
        hs.put("password", "Welcome@123");

        Playwright playwright=Playwright.create();
      APIRequestContext apiRequest= playwright.request().newContext();

      //Login Api
      APIResponse loginResponse =apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
         RequestOptions.create().setData(hs));
        Assert.assertTrue(loginResponse.ok());
        System.out.println(loginResponse.text());
        //Using JsonPath like restassured
        String Token=JsonPath.read(loginResponse.text(),"$.token");
        System.out.println("LoginToken " +Token);

        //CreateEvent api
        HashMap<Object,Object> createEventPayload=new HashMap<>();
        createEventPayload.put("title", "sansanTest");
        createEventPayload.put("description", "sanNewEvent");
        createEventPayload.put("category", "Concert");
        createEventPayload.put("venue", "aaaa");
        createEventPayload.put("city", "BBB");
        createEventPayload.put("eventDate", "2026-12-31T07:08:00.000Z");
        createEventPayload.put("price", 100);
        createEventPayload.put("totalSeats", 10);

       APIResponse eventResponse=apiRequest.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization","Bearer "+Token)
                        .setData(createEventPayload)    );
       Assert.assertTrue(eventResponse.ok(),"Create Event is created buddy");
       int eventID=JsonPath.read(eventResponse.text(),"$.data.id");
        String eventTitle=JsonPath.read(eventResponse.text(),"$.data.title");
        System.out.println("Event ID is " +eventID);


        //Get Event call
       APIResponse retrieveEvents= apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events",
               RequestOptions.create().setQueryParam("page","1")
                .setQueryParam("limit","12").setHeader("Authorization","Bearer "+Token));

        Assert.assertTrue(retrieveEvents.ok());
       List<Integer> allEvents= JsonPath.read(retrieveEvents.text(),"$.data[*].id");
        Assert.assertTrue(allEvents.contains(eventID),"created event should be under this list");


        //Delete Event api
      APIResponse  DeleteResponse=apiRequest.delete("https://api.eventhub.rahulshettyacademy.com/api/events/"+eventID,RequestOptions.create()
                .setHeader("Authorization","Bearer "+Token));
        Assert.assertTrue( DeleteResponse.ok(),"Event ddidnt delete check why");


        //Verify Event deletion is done successfull
        APIResponse retrieveEventsAfterDeletion= apiRequest.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setQueryParam("page","1")
                .setQueryParam("limit","12").setHeader("Authorization","Bearer "+Token));
        List<Integer> listAfterDeletion=JsonPath.read(retrieveEventsAfterDeletion.text(),"$.data[*].id");
        System.out.println("error Here Completed");
        Assert.assertFalse(listAfterDeletion.contains(eventID));
        System.out.println("E2e Completed");



    }
}
