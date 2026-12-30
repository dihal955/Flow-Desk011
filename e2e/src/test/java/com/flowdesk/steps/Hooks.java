package com.flowdesk.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

public class Hooks {

    public static final String BASE_URL =
            System.getProperty("base.url", "https://flow-desk011.vercel.app");
    public static final String API_URL =
            System.getProperty("api.url", "https://flowdesk-backend-06rf.onrender.com");

    public static WebDriver driver;

    // State shared between steps within a scenario
    public static String currentEmail;
    public static String currentPassword;
    public static String currentName;
    public static String currentProjectName;
    public static String currentProjectKey;

    @Before
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(120));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed() && driver instanceof TakesScreenshot screenshot) {
            byte[] bytes = screenshot.getScreenshotAs(OutputType.BYTES);
            scenario.attach(bytes, "image/png", "failure-" + scenario.getName());
        }
        if (driver != null) {
            driver.quit();
        }
    }
}