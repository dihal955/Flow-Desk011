package com.flowdesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TaskModal {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By TITLE_INPUT = By.id("task-title");
    private static final By STATUS_SELECT = By.id("task-status");
    private static final By SAVE_BTN = By.xpath(
            "//button[normalize-space(.)='Save changes'] | //button[normalize-space(.)='Create task']");
    private static final By DELETE_BTN = By.xpath("//button[contains(normalize-space(.), 'Delete')]");

    public TaskModal(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public void changeTitle(String newTitle) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(TITLE_INPUT));
        input.click();
        // Select all + delete — works with React-controlled inputs (unlike .clear())
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.DELETE);
        input.sendKeys(newTitle);
        clickSave();
    }
    public void changeStatus(String statusLabel) {
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(STATUS_SELECT)))
                .selectByVisibleText(statusLabel);
    }

    public void clickSave() {
        driver.findElement(SAVE_BTN).click();
        // Wait for modal to close
        wait.until(ExpectedConditions.invisibilityOfElementLocated(TITLE_INPUT));
    }

    public void clickDelete() {
        wait.until(ExpectedConditions.elementToBeClickable(DELETE_BTN)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(TITLE_INPUT));
    }
}
