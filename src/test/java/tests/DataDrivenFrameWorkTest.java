package tests;

import Pages.*;
import Utils.DataProviderforTest;
import com.microsoft.playwright.Locator;
import org.jspecify.annotations.NonNull;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.HashMap;

public class DataDrivenFrameWorkTest extends TestBase {

    @DataProvider(name="dataProvideForTest")
    public Object[][] dataProvideForTest() throws IOException {
        return DataProviderforTest.getDataFromJsonAndConvert("/src/test/resources/eventDetails.json");
    }

    @Test(dataProvider = "dataProvideForTest",description = "Book the event and verify if its successfully booked"
    ,groups = {"smoke"})
    public void DemoTest(HashMap<String,String> data) throws InterruptedException {

        //String eventTitle="Sandy Events";
        LoginPage loginPage=new LoginPage(page,baseUrl);
        DashboardPage dashboardPage = loginPage.loginToApplication();

        dashboardPage.waitForEventstoLoad();

        AdminEventsPage adminEventsPage=new AdminEventsPage(page);
        adminEventsPage.goToEventsPage();//navigate to event page

        //create the event
        adminEventsPage.createEvent(data.get("eventName"),
                data.get("eventDescription"),
                data.get("Venue"),
                data.get("city"),
                data.get("address"),
                data.get("date"),
                data.get("Cost"),
                data.get("ticket")
        );


        //step 2- check newly created event is present in event page
        EventsPage eventsPage=new EventsPage(page);
        eventsPage.goToEventsPage();
        eventsPage.waitForEventsToLoad();
        //visibility of the card which we added

        Locator tarGetCard=eventsPage.findEventCard(data.get("eventName"));
        int seatsNumberBeforeBooking =eventsPage.getSeatsCount(tarGetCard);

        BookingFormPage bookingFormPage =eventsPage.proceedToBookingEvent(tarGetCard); //catching bookingformpage object


        //confirm booking page
        bookingFormPage.bookingTicket("sandeep","sandeepkumar44@gmail.com","8999833341");

        // booking confirmed page
        String bookingRef=bookingFormPage.getBookingReference();

        //My booking page
        MyBookingsPage myBookingsPage=new MyBookingsPage(page);
        myBookingsPage.goToMyBookingsPage();

        //validate my bookings page to check if booking made is present
        myBookingsPage.validateBookingPresent(bookingRef);


        //check if seat count reduced in events page
        eventsPage.goToEventsPage();
        eventsPage.waitForEventsToLoad();
        page.waitForTimeout(2000);
        eventsPage.validateBeforeAndAfterBooking(seatsNumberBeforeBooking);
    }


}