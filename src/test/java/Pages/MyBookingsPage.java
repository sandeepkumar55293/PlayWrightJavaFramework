package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MyBookingsPage {
Page page;

   public MyBookingsPage(Page page)
    {
        this.page=page;
    }

    public void goToMyBookingsPage ()
    {
        page.getByRole(AriaRole.LINK,new Page.GetByRoleOptions().setName("View My Bookings")).click();// navigates to view my bookings page

    }

    public void validateBookingPresent(String bookingRef)
    {
        Locator bookingCards= page.locator("#booking-card"); //returns multiple cards
        Locator targetBookingCard= bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
        assertThat(targetBookingCard).isVisible();
    }


    public void clickOnCancelBookingBtn(String bookingRef)
    {
        Locator BookingCards=page.locator("#booking-card");
        Locator TarGetCard=BookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
        TarGetCard.getByRole(AriaRole.BUTTON,new Locator.GetByRoleOptions().setName("Cancel Booking")).click();
    }

}
