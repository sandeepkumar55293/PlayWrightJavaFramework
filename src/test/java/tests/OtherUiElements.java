package tests;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class OtherUiElements
//RadioBox and checkBox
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

        page1.navigate("https://rahulshettyacademy.com/loginpagePractise/");
    }

    @Test
    public void radioButton()
    {
      Locator userRadioBtn=  page1.getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName("User"));
      //clicking radio button
        userRadioBtn.click();
        page1.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click(); // clicking on Okay as soon as some popup appears
        Assert.assertTrue(userRadioBtn.isChecked()); //tells if radio button is checked or not
       Locator checkBox= page1.getByRole(AriaRole.CHECKBOX,new Page.GetByRoleOptions().setName("I Agree to the terms and conditions"));
        checkBox.check();
        Assert.assertTrue(checkBox.isChecked());
        page1.waitForTimeout(3000);
    }






}
