package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class mockTesting {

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

    @Test(description = "sandbox banner is shown when 6 events in place")
    public void DemoTest() throws InterruptedException {
        //login to page and validate if its succesfully loged in
        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
        page.getByPlaceholder("you@email.com").fill("sandeepkumar55293@gmail.com");
        page.getByLabel("Password").fill("Welcome@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

        //below is the fake response we are giving the page to load, by using the response json and placing it in mentioned file and using it below
        page.route("**/api/events**", route -> route.fulfill(
                new Route.FulfillOptions()
                       // .setStatus(404) like this u can send fake error codes for the page to send
                        .setPath(Paths.get("src/test/resources/events.json"))
        )); //this fake res

        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        page.waitForTimeout(5000);

        //now validate if those 6 fake events we mocked is there or not
        Locator eventsCards=page.getByTestId("event-card");
      assertThat(eventsCards.first()).isVisible();
        Assert.assertEquals(eventsCards.count(),6);

        //Lets see if the message appreared after 6 mock events is added
      assertThat(page.locator(".mx-1").first()).isVisible();
    }
}
