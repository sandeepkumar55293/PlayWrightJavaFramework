package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class AdminEventsPage {

    Page page;
    private static final String eventTitleLoc="#event-title-input";
    private static final String category= "Category";
    private static final String addressLoc= ".flex #venue";
    private static final String addEventBtn=   "#add-event-btn";
    private static final String successMessage= "Event created!";
    private static final String eventsList= "event-table-row";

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

public void deleteEvent(String eventTitle)
{
    Locator eventTable=page.getByTestId(eventsList).filter(new Locator.FilterOptions().setHasText(eventTitle));
    eventTable.getByRole(AriaRole.BUTTON,new Locator.GetByRoleOptions().setName("Delete")).click(); //delete btn click
    page.waitForTimeout(2000);
    page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Delete event")).click(); //popup confirmation for delete event
    assertThat(page.getByText("Event deleted")).isVisible();
}

}

