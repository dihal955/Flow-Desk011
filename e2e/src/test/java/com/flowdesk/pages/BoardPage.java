package com.flowdesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BoardPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By ANY_ADD_CARD = By.xpath("//button[contains(normalize-space(.), 'Add a card')]");
    private static final By TASK_TITLE_INPUT = By.id("task-title");
    private static final By TASK_PRIORITY_SELECT = By.id("task-priority");
    private static final By CREATE_TASK_BTN = By.xpath("//button[contains(normalize-space(.), 'Create task')]");
    private static final By MEMBERS_BTN = By.xpath("//button[contains(normalize-space(.), 'Members')]");
    private static final By MODAL_TITLE = By.id("task-title"); // exists only when modal is open

    public BoardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(180));
    }

    public void waitForLoad() {
        wait.until(ExpectedConditions.urlContains("/projects/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(ANY_ADD_CARD));
    }

    public void addTaskToColumn(String columnLabel, String title, String priority) {
        // Click the "Add a card" button for the specified column
        By addBtn = By.xpath("//div[.//h3[normalize-space(.)='" + columnLabel + "']]"
                + "//button[contains(normalize-space(.), 'Add a card')]");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(addBtn));
        btn.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(TASK_TITLE_INPUT));
        driver.findElement(TASK_TITLE_INPUT).sendKeys(title);

        new Select(driver.findElement(TASK_PRIORITY_SELECT)).selectByValue(priority);

        driver.findElement(CREATE_TASK_BTN).click();

        // Wait for modal to close
        wait.until(ExpectedConditions.invisibilityOfElementLocated(TASK_TITLE_INPUT));
        // Wait for the new card to appear
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h4[normalize-space(.)='" + title + "']")));
    }

    public boolean isTaskVisibleInColumn(String title, String columnLabel) {
        By xpath = By.xpath("//div[.//h3[normalize-space(.)='" + columnLabel + "']]"
                + "//h4[normalize-space(.)='" + title + "']");
        return !driver.findElements(xpath).isEmpty();
    }

    public boolean isTaskVisibleAnywhere(String title) {
        By xpath = By.xpath("//h4[normalize-space(.)='" + title + "']");
        return !driver.findElements(xpath).isEmpty();
    }

    public String getTaskPriorityBadge(String title) {
        By badge = By.xpath("//div[contains(@class,'bg-white') and .//h4[normalize-space(.)='" + title + "']]"
                + "//span[contains(@class,'rounded')][contains(@class,'border')]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(badge)).getText();
    }

    public void openTask(String title) {
        By taskCard = By.xpath("//div[contains(@class,'bg-white') and .//h4[normalize-space(.)='" + title + "']]");
        WebElement card = wait.until(ExpectedConditions.elementToBeClickable(taskCard));
        card.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(TASK_TITLE_INPUT));
    }

    public void openMembersModal() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(MEMBERS_BTN));
        btn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h2[normalize-space(.)='Members']")));
    }

    public void dragTaskToColumn(String title, String targetColumn) {
        String bg = switch (targetColumn) {
            case "To do" -> "bg-zinc-100";
            case "In progress" -> "bg-blue-50";
            case "Completed" -> "bg-emerald-50";
            default -> throw new IllegalArgumentException("Unknown column: " + targetColumn);
        };

        By sourceLocator = By.xpath("//div[contains(@class,'bg-white') and .//h4[normalize-space(.)='" + title + "']]");
        // Drop onto the column div itself (has min-h-[500px]) — not the inner space-y-2 container,
        // because if the target column is empty, space-y-2 has height 0 and moveToElement fails.
        By targetLocator = By.xpath("//div[contains(@class,'" + bg + "') and .//h3[normalize-space(.)='" + targetColumn + "']]");

        WebElement source = wait.until(ExpectedConditions.visibilityOfElementLocated(sourceLocator));
        WebElement target = wait.until(ExpectedConditions.visibilityOfElementLocated(targetLocator));

        new Actions(driver)
                .clickAndHold(source)
                .moveByOffset(20, 0)
                .pause(Duration.ofMillis(300))
                .moveToElement(target, 0, 0)
                .pause(Duration.ofMillis(300))
                .release()
                .perform();

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'" + bg + "') and .//h3[normalize-space(.)='" + targetColumn + "']]"
                            + "//h4[normalize-space(.)='" + title + "']")));
        } catch (Exception e) {
            throw new AssertionError("Drag of '" + title + "' to '" + targetColumn + "' did not stick", e);
        }
    }
}