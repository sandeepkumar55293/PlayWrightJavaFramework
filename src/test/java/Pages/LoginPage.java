package Pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPage {

    Page page;
    String baseUrl;
   private static final String emailPlaceholder="you@email.com"; //private- no other class can access it// static- oly one copy of data will be created
   private static final String passwordLoc= "Password"; //final acts as constant, even from this class you cant change

    public LoginPage(Page page,String baseUrl)
    {
    this.page=page;
    this.baseUrl=baseUrl;
    }

    public DashboardPage loginToApplication()
    {
        page.navigate(baseUrl);
        //login to page and validate if its succesfully loged in
        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
        page.getByPlaceholder(emailPlaceholder).fill("sandeepkumar55293@gmail.com");
        page.getByLabel(passwordLoc).fill("Welcome@123");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();

        DashboardPage dashboardPage=new DashboardPage(page);
        return dashboardPage;

    }
}
