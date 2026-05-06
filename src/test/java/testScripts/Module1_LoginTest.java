package testScripts;

import org.testng.annotations.Test;

import genericLib.BaseTest;
import repo.Pages.DashboardPage;
import repo.Pages.LoginPage;

public class Module1_LoginTest extends BaseTest { 

	@Test
	public void verifyLoginWithValidData()
	{
		web.launchBrowser("Chrome");
		web.maximizeBrowser();
		web.navigateTo("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
		web.verifyDisplayOf(LoginPage.loginHeading());
		web.enterInto(LoginPage.userNameTextBox(), "Admin");
		web.enterInto(LoginPage.passwordTextBox(), "admin123");
		web.clickOn(LoginPage.loginButton());
		web.verifyDisplayOf(DashboardPage.dashboardHeading());
		web.quitBrowser();
		
	}
	
	@Test
	public void verifyLoginWithInvalidData()
	{
		web.launchBrowser("Chrome");
		web.maximizeBrowser();
		web.navigateTo("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
		web.verifyDisplayOf(LoginPage.loginHeading());
		web.enterInto(LoginPage.userNameTextBox(), "Admin");
		web.enterInto(LoginPage.passwordTextBox(), "admin");
		web.clickOn(LoginPage.loginButton());
		web.verifyDisplayOf(LoginPage.invalidCredentialsText());
		web.quitBrowser();
		
	}
	
	@Test
	public void verifyLoginWithoutData()
	{
		web.launchBrowser("Chrome");
		web.maximizeBrowser();
		web.navigateTo("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
		web.verifyDisplayOf(LoginPage.loginHeading());
		web.clickOn(LoginPage.loginButton());
		web.verifyDisplayOf(LoginPage.userNameRequiredText());
		web.verifyDisplayOf(LoginPage.passwordRequiredText());
		web.quitBrowser();
		
	}
}
