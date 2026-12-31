package com.flowdesk.pages;

import com.flowdesk.steps.Hooks;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("button[type='submit']");
    private static final By SIGN_UP_LINK = By.xpath("//a[normalize-space(.)='Sign up']");
    private static final By DEMO_BUTTON = By.xpath("//button[contains(normalize-space(.), 'Try the live demo')]");
    private static final By ERROR_BANNER = By.xpath("//div[contains(@class,'text-red-600')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(180));
    }

    public void open() {
        driver.get(Hooks.BASE_URL + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL));
    }

    public void waitForLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL));
    }

    public void login(String email, String password) {
        driver.findElement(EMAIL).clear();
        driver.findElement(EMAIL).sendKeys(email);
        driver.findElement(PASSWORD).clear();
        driver.findElement(PASSWORD).sendKeys(password);
        driver.findElement(SUBMIT).click();
    }

    public void clickSignUp() {
        driver.findElement(SIGN_UP_LINK).click();
    }

    public void clickDemo() {
        driver.findElement(DEMO_BUTTON).click();
    }

    public String getErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_BANNER)).getText();
    }
}