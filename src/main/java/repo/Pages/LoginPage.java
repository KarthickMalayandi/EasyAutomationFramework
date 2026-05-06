package repo.Pages;

import java.util.Map;

import genericLib.ConstantData;
import genericLib.LocatorUtilities;

public class LoginPage {
	
	static String xlFilePath=ConstantData.webElementExcelPath;
	static String sheetName="LoginPage";

	public static Map<String, Object> loginHeading()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Login", "Heading");
		
	}
	
	public static Map<String, Object> userNameTextBox()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Username", "TextBox");
		
	}
	
	public static Map<String, Object> passwordTextBox()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Password", "TextBox");
		
	}
	
	public static Map<String, Object> loginButton()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Login", "Button");
		
	}
	
	public static Map<String, Object> invalidCredentialsText()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Invalid Credentials", "Text");
		
	}
	
	public static Map<String, Object> userNameRequiredText()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Username Required", "Text");
		
	}
	
	public static Map<String, Object> passwordRequiredText()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Password Required", "Text");
		
	}
}
