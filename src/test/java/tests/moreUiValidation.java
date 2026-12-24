package tests;

import com.microsoft.playwright.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

public class moreUiValidation
//How to handle child windows in playwright and also implementation of TraceViewer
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
        context.tracing().start(new Tracing.StartOptions() //for trace viewer
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        page1= context.newPage();

        page1.navigate("https://rahulshettyacademy.com/loginpagePractise/");
    }

    @Test
    public void childWindowHandling()
    {
        Locator blinkingText=page1.locator(".blinkingText");
       // blinkingText.first().click(); //im just clicking the first link
        Page newPage=context.waitForPage(()-> blinkingText.first().click()); //here we got reference for child window
        newPage.waitForLoadState(); // we need to write expliciting for waiting page to load, cuz in page.navigate()-> this statement will be inbuild
        String childText=newPage.locator(".red").textContent(); //similar to inner text, but gets the whole block in that content
       String emailID= childText.split("at ")[1].split(" ")[0];
       System.out.println(emailID);

       //now lets paste that email in parent window
        page1.getByLabel("Username:").fill(emailID);
        page1.waitForTimeout(3000);
        String inputedname=page1.getByLabel("Username:").inputValue(); //to get the string which i typed above
        System.out.println(inputedname);

    }

    @AfterMethod
    public void tearDown() {
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("trace.zip")));
    }




}
