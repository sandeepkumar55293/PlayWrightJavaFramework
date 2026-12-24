package Pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.impl.driver.Driver;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingFormPage {

    Page page;
    private static final String phoneNumLoc="#phone";
    private static final String confirmTicketBtn=  "Confirm Booking";

    public BookingFormPage(Page page)
    {
        this.page=page;
    }

    public void bookingTicket(String name,String email,String phoneNo)
    {
        //confirm booking page
        page.getByLabel("Full Name").fill(name);
        page.getByPlaceholder("you@email.com").fill(email);
        page.locator(phoneNumLoc).fill(phoneNo);
        page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName(confirmTicketBtn)).click();
        assertThat(page.getByText("Your tickets are reserved.")).isVisible();
    }

    public String getBookingReference()
    {
        return page.locator(".booking-ref").innerText();

    }

    public void addTicketBtn() {
        page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("+")).click();
    }
}
