package tests;

import Pages.*;
import Utils.DataProviderforTest;
import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class frameWorkBuildTest extends TestBase {

    @Test( description = "Book the event and verify if its successfully booked")
    public void DemoTest() throws InterruptedException {

        String eventTitle="Sandy Events";
        LoginPage loginPage=new LoginPage(page,baseUrl);
        DashboardPage dashboardPage = loginPage.loginToApplication();

        dashboardPage.waitForEventstoLoad();

        AdminEventsPage adminEventsPage=new AdminEventsPage(page);
        adminEventsPage.goToEventsPage();//navigate to event page

        //create the event
        adminEventsPage.createEvent(eventTitle,"this is a dummy event to verify",
                "Concert","Banglore","sarjapura road",
                DataProviderforTest.eventDateFiveDaysFromNow(),"100","50");


        //step 2- check newly created event is present in event page
        EventsPage eventsPage=new EventsPage(page);
        eventsPage.goToEventsPage();
        eventsPage.waitForEventsToLoad();
        //visibility of the card which we added

        Locator tarGetCard=eventsPage.findEventCard(eventTitle);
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

    @Test(description = "verify booking and cancel the booking",groups = {"e2e"})
    public void demoTest2()
    {
        String eventTitle="Sandy Events";
        LoginPage loginPage=new LoginPage(page,baseUrl);
        DashboardPage dashboardPage = loginPage.loginToApplication();
        dashboardPage.waitForEventstoLoad();
        //create event
        AdminEventsPage adminEventsPage=new AdminEventsPage(page);
        adminEventsPage.goToEventsPage();//navigate to event page
        //create the event
        adminEventsPage.createEvent(eventTitle,"this is a dummy event to verify",
                "Concert","Banglore","sarjapura road",
                DataProviderforTest.eventDateFiveDaysFromNow(),"100","50");

        //click on event and book the ticket
        EventsPage eventsPage=new EventsPage(page);
        eventsPage.goToEventsPage();
        eventsPage.waitForEventsToLoad();

        //click on the event card and book the ticket
        Locator eventCards=eventsPage.waitForEventsToLoad();
        Locator DesiredCard= eventsPage.findEventCard(eventTitle);
        BookingFormPage bookingFormPage = eventsPage.proceedToBookingEvent(DesiredCard);
        //click on add ticket button and book the ticket
        bookingFormPage.addTicketBtn();
        bookingFormPage.bookingTicket("sandy","sand@gmail.com","1234567890");
        String ReferenceNum=bookingFormPage.getBookingReference();

        MyBookingsPage myBookingsPage=new MyBookingsPage(page);
        myBookingsPage.goToMyBookingsPage();

        //go to my bookings page and cancel the booking
        myBookingsPage.clickOnCancelBookingBtn(ReferenceNum);
        System.out.println(ReferenceNum);
        page.waitForTimeout(2000);
        page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Yes, cancel it")).click();
        assertThat(page.getByText("Booking cancelled successfully")).isVisible();
        }

        @Test(description = "search for event and delete the event and search again to validate event is deleted"
        ,groups = {"e2e"})
        public void demoTest3()
        {

            //Step1- create event
            String eventTitle="Sinch Events";
            LoginPage loginPage=new LoginPage(page,baseUrl);
            DashboardPage dashboardPage =loginPage.loginToApplication();
            dashboardPage.waitForEventstoLoad();

            AdminEventsPage adminEventsPage=new AdminEventsPage(page);
            adminEventsPage.goToEventsPage();//navigate to event page
            //create the event
            adminEventsPage.createEvent(eventTitle,"this is a dummy event to verify",
                    "Concert","Banglore","sarjapura road",
                    DataProviderforTest.eventDateFiveDaysFromNow(),"100","50");

            EventsPage eventsPage=new EventsPage(page);
            eventsPage.goToEventsPage();
            //step 2- search the event and verify event is there
            eventsPage.searchEvent(eventTitle);
            Locator eventCards = page.locator("#event-card");
            assertThat(page.locator("#event-card").first()).isVisible();
            boolean eventExists = eventCards.filter(new Locator.FilterOptions().setHasText(eventTitle)).isVisible();
            Assert.assertTrue(eventExists, "Event should be present before deletion");

            //step3 - delete the event
            adminEventsPage.goToEventsPage();
            adminEventsPage.deleteEvent(eventTitle);

            //step 4- search and validate no event
            eventsPage.goToEventsPage();
            eventsPage.searchEvent(eventTitle);
            assertThat(page.getByText("No events found")).isVisible();
            assertThat(page.getByText("Try adjusting your filters or search terms to find what you're looking for.")).isVisible();

        }

}