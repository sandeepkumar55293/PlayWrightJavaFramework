package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import org.testng.Assert;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EventsPage {
Page page;
    public EventsPage(Page page)
    {
        this.page=page;
    }

    public void goToEventsPage()
    {
        page.locator("#nav-events").click();
        page.waitForTimeout(1000);
    }

    public Locator waitForEventsToLoad()
    {
        Locator eventCards=page.getByTestId("event-card");
        assertThat(eventCards.first()).isVisible();
        return eventCards;
    }

    public Locator findEventCard(String eventName)
    {
        Locator eventCards=waitForEventsToLoad();
        System.out.println(eventCards.count());
        Locator targetCard=eventCards.filter(new Locator.FilterOptions().setHasText(eventName) );
        assertThat(targetCard).isVisible();
        return targetCard;

    }

    public int getSeatsCount(Locator targetCard)
    {

        assertThat(targetCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); //checking wheather that card is there and also overiding deafult wait for assertion
        String seatsText= targetCard.getByText("seats").innerText();//it will get the whole text which is present , like resular expression, it gets "50 seats availabale"
        System.out.println(seatsText);
        int seatsNumberBeforeBooking  =Integer.parseInt(seatsText.split(" ")[0]);
        return seatsNumberBeforeBooking;
    }

    public BookingFormPage proceedToBookingEvent(Locator targetCard)
    {
        targetCard.getByTestId("book-now-btn").click(); //we are using targetcard like frames concept, as we want to click on that finded button
        return new BookingFormPage(page);
    }

    public void validateBeforeAndAfterBooking(int seatsNumberBeforeBooking)
    {
        Locator eventCardsAfterBooking=waitForEventsToLoad();
        Locator targetCardAfterBooking=eventCardsAfterBooking.filter(new Locator.FilterOptions().setHasText("Sandy Events") );
        String seatsTextAfterBooking= targetCardAfterBooking.getByText("seats").innerText();//it will get the whole text which is present , like resular expression, it gets "50 seats availabale"
        System.out.println(seatsTextAfterBooking);

        //lets verify if seats number is reduced after booking, lets split and get the number from that string
        int seatsNumAfterBooking  =Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
        Assert.assertTrue(seatsNumberBeforeBooking>seatsNumAfterBooking); //checking if seats count got reduced
        page.waitForTimeout(1000);
    }

    public void searchEvent(String eventTitle)
    {
        page.getByPlaceholder("Search events, venues…").fill(eventTitle);
    }

}
