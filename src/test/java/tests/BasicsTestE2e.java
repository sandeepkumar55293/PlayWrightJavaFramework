package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicsTestE2e {

    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod
    public void configurationStep()
    {
         playwright=Playwright.create();
        //Browser browser=  playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(false)); to launch firefox
         browser=playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
         page= browser.newPage();
        page.navigate("https://eventhub.rahulshettyacademy.com/login");
        PlaywrightAssertions.setDefaultAssertionTimeout(7000);// i want assertions to wait for 7 seconds before failing, so changing to 7
        page.setDefaultTimeout(8000); //by default it will be 10 sec, but i want 8 sec for my application, so made to 8 sec
    }

    @Test(description = "Book the event and verify if its successfully booked")
    public void DemoTest() throws InterruptedException {
        //login to page and validate if its succesfully loged in
        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
        page.getByPlaceholder("you@email.com").fill("sandeepkumar55293@gmail.com");
        page.getByLabel("Password").fill("Welcome@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

        //navigate to event page and create the event
        page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
        page.locator("#event-title-input").fill("Sandy Events",new Locator.FillOptions().setTimeout(9000)); //css based locator
        page.getByPlaceholder("Describe the event…").fill("this is a dummy event to verify");
        page.getByLabel("Category").selectOption("Concert"); //handling dropdown
        page.getByLabel("City").fill("Banglore");
        page.locator(".flex #venue").fill("sarjapura road");
        page.getByLabel("Event Date & Time").fill("2026-12-30T22:28");
        page.getByLabel("Price ($)").fill("100");
        page.getByLabel("Total Seats").fill("50");
        page.locator("#add-event-btn").click(new Locator.ClickOptions().setTimeout(9000)); // clicking add event button so event is created
        assertThat( page.getByText("Event created!")).isVisible();

        //step 2- check newly created event is present in event page

        page.locator("#nav-events").click();
        Locator eventCards=page.getByTestId("event-card");
        Thread.sleep(2000);
        System.out.println(eventCards.count());
        //visibility of the card which we added
        Locator targetCard=eventCards.filter(new Locator.FilterOptions().setHasText("Sandy Events") );
        assertThat(targetCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); //checking wheather that card is there and also overiding deafult wait for assertion
        String seatsText= targetCard.getByText("seats").innerText();//it will get the whole text which is present , like resular expression, it gets "50 seats availabale"
        System.out.println(seatsText);
        int seatsNumberBeforeBooking  =Integer.parseInt(seatsText.split(" ")[0]);
        targetCard.getByTestId("book-now-btn").click(); //we are using targetcard like frames concept, as we want to click on that fiunded button


        //confirm booking page
        page.getByLabel("Full Name").fill("Sandeep");
        page.getByPlaceholder("you@email.com").fill("sandeepkumar55293@gmail.com");
        page.locator("#phone").fill("90908786121");
        page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Confirm Booking")).click();

        // booking confirmed page
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
        String bookingRef=page.locator(".booking-ref").innerText();
        page.getByRole(AriaRole.LINK,new Page.GetByRoleOptions().setName("View My Bookings")).click();// navigates to view my bookings page


        //validate my bookings page to check if booking made is present
        Locator bookingCards= page.locator("#booking-card"); //returns multiple cards
        Locator targetBookingCard= bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
        assertThat(targetBookingCard).isVisible();

        //check if seat count reduced in events page
        page.locator("#nav-events").click();
        page.waitForTimeout(1000);
        Locator eventCardsAfterBooking=page.getByTestId("event-card");
        page.waitForTimeout(2000);
        Locator targetCardAfterBooking=eventCardsAfterBooking.filter(new Locator.FilterOptions().setHasText("Sandy Events") );
        String seatsTextAfterBooking= targetCardAfterBooking.getByText("seats").innerText();//it will get the whole text which is present , like resular expression, it gets "50 seats availabale"
        System.out.println(seatsTextAfterBooking);

        //lets verify if seats number is reduced after booking, lets split and get the number from that string
      int seatsNumAfterBooking  =Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
        Assert.assertTrue(seatsNumberBeforeBooking>seatsNumAfterBooking); //checking if seats count got reduced
        page.waitForTimeout(3000);


    }

}
