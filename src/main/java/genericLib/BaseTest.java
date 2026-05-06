package genericLib;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;

import repo.Pages.DashboardPage;
import repo.Pages.LoginPage;
import utilitiesLib.AndroidUtilities;
import utilitiesLib.CommonUtilities;
import utilitiesLib.DesktopUtilities;
import utilitiesLib.IosUtilities;
import utilitiesLib.WebUtilities;

public class BaseTest {

	//Utilities
	public WebUtilities web=new WebUtilities();
	public AndroidUtilities and=new AndroidUtilities();
	public IosUtilities ios=new IosUtilities();
	public DesktopUtilities win=new DesktopUtilities();
	public CommonUtilities util=new CommonUtilities();
	
	
	private long testStartTime;

    @BeforeMethod
    public void startTimer(java.lang.reflect.Method method) {
        testStartTime = System.currentTimeMillis();
        System.out.println("▶️ Starting Test: " + method.getName());
    }
	
	@AfterMethod
	public void tearDown(ITestResult result)
	{
		long duration = System.currentTimeMillis() - testStartTime;
        String testName = result.getName();
        String timeTaken = formatDuration(duration);

        if (result.getStatus() == ITestResult.FAILURE) {
            String path = web.capture(testName);
            System.out.println("❌ Test Failed:   " + testName);
            System.out.println("📸 Screenshot saved at: " + path);
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            System.out.println("✅ Test Passed:   " + testName);
        } else if (result.getStatus() == ITestResult.SKIP) {
            System.out.println("⚠️ Test Skipped:  " + testName);
        }

        System.out.println("⏱️ Time Taken:    " + timeTaken);
        System.out.println("─".repeat(50));
	}
	
	private String formatDuration(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis % 60000) / 1000;
        long ms      = millis % 1000;

        if (minutes > 0) {
            return String.format("%dm %ds %dms", minutes, seconds, ms);
        } else if (seconds > 0) {
            return String.format("%ds %dms", seconds, ms);
        } else {
            return String.format("%dms", ms);
        }
    }
	
	@AfterSuite
	public void updateLocatorPriorities() {
	    LocatorPriorityUpdater.updateExcel(ConstantData.webElementExcelPath);
	}
	
}
