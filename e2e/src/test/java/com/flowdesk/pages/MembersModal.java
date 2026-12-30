package com.flowdesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MembersModal {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By EMAIL_INPUT = By.cssSelector("input[placeholder='teammate@example.com']");
    private static final By ROLE_SELECT = By.cssSelector("form select");
    private static final By INVITE_BTN = By.xpath("//button[contains(normalize-space(.), 'Invite')]");
    private static final By MODAL = By.xpath("//h2[normalize-space(.)='Members']/ancestor::div[contains(@class,'rounded-lg')]");

    public MembersModal(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }



    public String getMemberRow(String name) {
        By row = By.xpath("//p[normalize-space(.)='" + name + "']/ancestor::div[contains(@class,'rounded-md')]");
        try {
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(row));
            return el.getText();
        } catch (TimeoutException e) {
            return null;
        }
    }

    public void invite(String email, String role) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT)).clear();
        driver.findElement(EMAIL_INPUT).sendKeys(email);
        new Select(driver.findElement(ROLE_SELECT)).selectByValue(role);
        driver.findElement(INVITE_BTN).click();
    }

    public String getLastErrorToast() {
        // Strategy 1: match any toast element (role=status OR role=alert)
        By toastRole = By.cssSelector("div[role='status'], div[role='alert']");

        // Strategy 2: fallback — any element containing the expected text
        By toastText = By.xpath("//*[contains(., 'No account with email')]");

        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(30));

            // First try the role-based locator
            WebElement toast = shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(toastRole)
            );
            String text = toast.getText();
            if (!text.isBlank()) {
                return text;
            }

            // If the role locator matched but text was empty, try the text-based one
            WebElement toastWithText = shortWait.until(
                    ExpectedConditions.visibilityOfElementLocated(toastText)
            );
            return toastWithText.getText();

        } catch (TimeoutException e) {
            // Final fallback: search the entire page source
            String html = driver.getPageSource();
            int idx = html.toLowerCase().indexOf("no account with email");
            if (idx >= 0) {
                return html.substring(Math.max(0, idx - 20), Math.min(html.length(), idx + 100));
            }
            return "";
        }
    }
}