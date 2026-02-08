package com.homework.pages;

import com.homework.components.Popups;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class WallpaperDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Popups popups;

    private final By downloadButtons = By.xpath("//button[contains(normalize-space(.),'Download')]");
    private final By preparingDownloadTitle = By.xpath("//*[contains(normalize-space(.),'Preparing your download')]");

    public WallpaperDetailsPage(WebDriver driver, WebDriverWait wait, Popups popups) {
        this.driver = driver;
        this.wait = wait;
        this.popups = popups;
    }

    public void clickVisibleDownloadButton() {
        popups.closePopupsIfPresent();

        wait.until(d -> d.findElements(downloadButtons).size() > 0);
        WebElement visible = findVisibleDisplayedEnabled(downloadButtons);

        if (visible == null) {
            throw new AssertionError("Could not find a visible Download button (all candidates are hidden).");
        }

        popups.safeClick(visible);
        popups.closePopupsIfPresent();
    }

    public boolean tryWaitForPreparingModal(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout)
                    .until(ExpectedConditions.visibilityOfElementLocated(preparingDownloadTitle));
            return true;
        } catch (TimeoutException ignored) {
            return false;
        }
    }

    private WebElement findVisibleDisplayedEnabled(By locator) {
        List<WebElement> candidates = driver.findElements(locator);

        for (WebElement el : candidates) {
            try {
                if (el.isDisplayed() && el.isEnabled()) return el;
            } catch (StaleElementReferenceException ignored) { }
        }

        // retry once (rerender)
        candidates = driver.findElements(locator);
        for (WebElement el : candidates) {
            try {
                if (el.isDisplayed() && el.isEnabled()) return el;
            } catch (StaleElementReferenceException ignored) { }
        }

        return null;
    }
}
