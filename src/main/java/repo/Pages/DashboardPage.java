package repo.Pages;

import java.util.Map;

import genericLib.ConstantData;
import genericLib.LocatorUtilities;

public class DashboardPage {
	
	static String xlFilePath=ConstantData.webElementExcelPath;
	static String sheetName="DashboardPage";

	public static Map<String, Object> dashboardHeading()
	{
		return LocatorUtilities.getElementLocators(xlFilePath, sheetName, "Dashboard", "Heading");
		
	}
	
}
