package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class iFrames
//Iframes and more // Screenshot
{

    Playwright playwright;
    Browser browser;
    Page page1;
    BrowserContext context;

    @BeforeMethod
    public void configurationStep()
    {
        playwright=Playwright.create();
        browser=playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        //for parent tab
        context=browser.newContext();
        page1= context.newPage();

        page1.navigate("https://rahulshettyacademy.com/AutomationPractice/");
    }

    @Test
    public void OtherUIValidations()
    {
        //hide after click on hide box
     assertThat(page1.getByPlaceholder("Hide/Show Example")).isVisible();
     page1.locator("#hide-textbox").click(); //click on hide button
        assertThat(page1.getByPlaceholder("Hide/Show Example")).isHidden(); //now checks that input box is hidden

        //Handling dialougeBox

        page1.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Alert")).click();
        page1.onDialog(dialog -> dialog.accept());

        //How to handle hover options
        page1.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Mouse Hover")).hover();
        page1.waitForTimeout(2000);
       // page1.getByRole(AriaRole.LINK,new Page.GetByRoleOptions().setName("Top")).click();


        //frames
        FrameLocator framePage = page1.frameLocator("#courses-iframe");
        framePage.getByRole(AriaRole.LINK, new FrameLocator.GetByRoleOptions().setName("More")).hover();
        page1.waitForTimeout(3000);
    }

    @Test(description = "take screenshot")
    public void takescreenShot()
{
    page1.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pageScreenshot.png"))); //page level Screenshot
  Locator disPlayedEditbox=  page1.getByPlaceholder("Hide/Show Example");
    disPlayedEditbox.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("editBox.png"))); //Locator level Screenshot


}





}
