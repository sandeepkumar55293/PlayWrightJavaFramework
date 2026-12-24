package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AdminEventsPage {

    Page page;
    private static final String eventTitleLoc="#event-title-input";
    private static final String category= "Category";
    private static final String addressLoc= ".flex #venue";
    private static final String addEventBtn=   "#add-event-btn";
    private static final String successMessage= "Event created!";

   public AdminEventsPage (Page page)
    {
        this.page=page;
    }

public void goToEventsPage()
{
    page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
}

public void createEvent(String event,String Description,String categoryy,String city,String address,
                        String Date,String price,String seats)
{
    //create the event
    page.locator(eventTitleLoc).fill(event,new Locator.FillOptions().setTimeout(9000)); //css based locator
    page.getByPlaceholder("Describe the event…").fill(Description);
    page.getByLabel(category).selectOption(categoryy); //handling dropdown
    page.getByLabel("City").fill(city);
    page.locator(addressLoc).fill(address);
    page.getByLabel("Event Date & Time").fill(Date);
    page.getByLabel("Price ($)").fill(price);
    page.getByLabel("Total Seats").fill(seats);
    page.locator(addEventBtn).click(new Locator.ClickOptions().setTimeout(9000)); // clicking add event button so event is created
    assertThat( page.getByText(successMessage)).isVisible();
}

}

