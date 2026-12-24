package tests;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class TestBase {

    Playwright playwright;
    Browser browser;
    Page page;
    String baseUrl;

    @BeforeMethod(alwaysRun = true)
    public void configurationStep() throws IOException {

        Properties prop=new Properties();
        FileInputStream fs=new FileInputStream("src/test/resources/config.properties");
        prop.load(fs);

        //Below Two lines creates conflict, like from where should i read browser name,so
        //String browserName= prop.getProperty("browser"); //getting browser from properties file
        //String browserName=System.getProperty("browser"); //Getting browser info from MVN command while running test in maven cmd

        //solution -lets create a ternary operator to decide. Like if we dont send any parameter from mvn command, then 1st should execute
                    //else second should execute
        String browserName=System.getProperty("browser")!=null ? System.getProperty("browser"):prop.getProperty("browser");

        String env=System.getProperty("env")!=null ? System.getProperty("env"):prop.getProperty("env");//same as above for env

        baseUrl= prop.getProperty(env+".Baseurl"); //getting url from properties file


        playwright=Playwright.create();


        if(browserName.equals("firefox"))
        {
            browser=  playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(false));

        } else if (browserName.equals("safari")) {
            browser=  playwright.webkit().launch(new BrowserType.LaunchOptions().setHeadless(false));

        }
        else
        {
            //browser=playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false)); //for local execution, we want to see the browser, so headless false
            browser=playwright.chromium().launch(); //for CI-CD, it will only run in headless mode, so no need to set headless false

        }

        page= browser.newPage();
        PlaywrightAssertions.setDefaultAssertionTimeout(7000);// i want assertions to wait for 7 seconds before failing, so changing to 7
        page.setDefaultTimeout(8000); //by default it will be 10 sec, but i want 8 sec for my application, so made to 8 sec
    }

    @AfterMethod
    public void tearDown()
    {
        page.locator("#logout-btn").click();
        page.close();
        browser.close();
        playwright.close();
    }
}
