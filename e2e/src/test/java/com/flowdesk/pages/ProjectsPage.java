package com.flowdesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProjectsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By NEW_PROJECT_BTN = By.xpath("//button[contains(normalize-space(.), 'New project')]");
    private static final By MODAL_NAME_INPUT = By.id("proj-name");
    private static final By MODAL_KEY_INPUT = By.id("proj-key");
    private static final By CREATE_PROJECT_BTN = By.xpath("//button[contains(normalize-space(.), 'Create project')]");
    private static final By MODAL_ERROR = By.xpath("//form//div[contains(@class,'text-red-600')]");

    public ProjectsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(180));
    }

    public void waitForLoad() {
        wait.until(ExpectedConditions.urlContains("/projects"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(NEW_PROJECT_BTN));
    }

    public void createProject(String name, String key) {
        driver.findElement(NEW_PROJECT_BTN).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_NAME_INPUT));
        driver.findElement(MODAL_NAME_INPUT).clear();
        driver.findElement(MODAL_NAME_INPUT).sendKeys(name);
        driver.findElement(MODAL_KEY_INPUT).clear();
        driver.findElement(MODAL_KEY_INPUT).sendKeys(key);
        driver.findElement(CREATE_PROJECT_BTN).click();

        // Wait for the outcome of the POST:
        //   - Success: modal closes (React navigates to /projects/:id)
        //   - Failure: modal stays open with an error message
        wait.until(d -> d.findElements(MODAL_NAME_INPUT).isEmpty()
                || !d.findElements(MODAL_ERROR).isEmpty());
    }

    public boolean isProjectVisible(String projectName) {
        By card = By.xpath("//h3[normalize-space(.)='" + projectName + "']");
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(card)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean hasAnyProject() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//h3")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isModalOpen() {
        return !driver.findElements(MODAL_NAME_INPUT).isEmpty();
    }

    public String getModalErrorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL_ERROR)).getText();
    }
}