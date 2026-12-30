package com.flowdesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Navbar {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By USER_NAME_SPAN = By.cssSelector("nav span.text-blue-200");
    private static final By SIGN_OUT_BTN = By.xpath("//button[contains(normalize-space(.), 'Sign out')]");

    public Navbar(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public String getUserDisplayName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(USER_NAME_SPAN)).getText();
    }

    public void clickSignOut() {
        wait.until(ExpectedConditions.elementToBeClickable(SIGN_OUT_BTN)).click();
    }
}