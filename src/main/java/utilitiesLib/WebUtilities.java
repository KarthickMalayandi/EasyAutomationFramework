package utilitiesLib;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import genericLib.ConstantData;
import genericLib.LocatorUsageTracker;

public class WebUtilities {

	WebDriver driver;

	public WebElement findElement(Map<String, Object> ele) {

	    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

	    WebDriverWait wait =
	            new WebDriverWait(driver, Duration.ofSeconds(20));

	    // Extract metadata once, outside the loop
	    String sheetName = String.valueOf(ele.get("sheetName"));
	    String sno       = String.valueOf(ele.get("sno"));
	    String eleName   = String.valueOf(ele.get("eleName"));
	    String eleType   = String.valueOf(ele.get("eleType"));

	    try {

	        return wait.until(d -> {

	            int i = 1;

	            while (true) {

	                String key = "loc" + i;

	                if (!ele.containsKey(key)) break;

	                try {

	                    System.out.println("Trying locator: " + key);

	                    WebElement element =
	                            d.findElement((By) ele.get(key));

	                    System.out.println("Success using locator: " + key);

	                    // ✅ Record which locator worked
	                    LocatorUsageTracker.recordSuccess(
	                            sheetName, sno, eleName, eleType, i
	                    );

	                    return element;

	                } catch (Exception e) {

	                    System.out.println(
	                            "Failed using locator: " + key
	                            + " | Reason: " + e.getClass().getSimpleName()
	                    );

	                    // ✅ NEW: Record which locator failed → updater will push it to last
	                    LocatorUsageTracker.recordFailure(
	                            sheetName, sno, eleName, eleType, i
	                    );
	                }

	                i++;
	            }

	            return null;
	        });

	    } catch (TimeoutException e) {

	        throw new RuntimeException(
	                "Element not found using all locators: "
	                + ele.get("eleName") + " | " + ele.get("eleType")
	        );

	    } finally {

	        driver.manage().timeouts().implicitlyWait(
	                Duration.ofSeconds(ConstantData.wait)
	        );
	    }
	}

	public String capture(String testName) {

		File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

		String timestamp = LocalDateTime.now()
				.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

		String path = "./screenshots/"+ testName + "_" + timestamp + ".png";

		try {
			Files.createDirectories(new File("screenshots").toPath());
			Files.copy(src.toPath(), new File(path).toPath());
		} catch (IOException e) {
			e.printStackTrace();
		}

		return path;
	}

	public void launchBrowser(String browser)
	{
		switch (browser.toLowerCase()) {
		case "chrome":
			driver = new ChromeDriver();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConstantData.wait));
			break;
		case "edge":
			driver = new EdgeDriver();
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConstantData.wait));
			break;
		default:
			break;
		}
	}

	public void launchHeadlessBrowser(String browser)
	{
		switch (browser) {
		case "chrome":
			ChromeOptions opt= new ChromeOptions();
			opt.addArguments("--headless");
			driver = new ChromeDriver(opt);
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConstantData.wait));
			break;
		case "edge":
			EdgeOptions eopt = new EdgeOptions();
			eopt.addArguments("--headless");
			driver = new EdgeDriver(eopt);
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConstantData.wait));
			break;
		default:
			break;
		}
	}

	public void maximizeBrowser()
	{
		driver.manage().window().maximize();
	}

	public void minimizeBrowser()
	{
		driver.manage().window().minimize();
	}

	public void setImplicitWait(int seconds)
	{
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(seconds));
	}

	public void navigateTo(String url)
	{
		long start = System.nanoTime();

		driver.get(url);

		long end = System.nanoTime();

		double seconds = (end - start) / 1_000_000_000.0;

		System.out.println("Time taken to navigate: " + seconds + " seconds");
	}

	public void verifyDisplayOf(Map<String, Object> ele)
	{
		long start = System.nanoTime();
		
		findElement(ele).isDisplayed();
		
		long end = System.nanoTime();

		double seconds = (end - start) / 1_000_000_000.0;

		System.out.println("Time taken to verify: " + seconds + " seconds");
	}

	public void clickOn(Map<String, Object> ele)
	{
		long start = System.nanoTime();
		
		findElement(ele).click();
		
		long end = System.nanoTime();

		double seconds = (end - start) / 1_000_000_000.0;

		System.out.println("Time taken to click: " + seconds + " seconds");
	}

	public void enterInto(Map<String, Object> ele, String input)
	{
		long start = System.nanoTime();
		
		findElement(ele).sendKeys(input);
		
		long end = System.nanoTime();

		double seconds = (end - start) / 1_000_000_000.0;

		System.out.println("Time taken to enter: " + seconds + " seconds");
	}

	public void quitBrowser()
	{
		driver.quit();
	}
}
