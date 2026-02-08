package com.homework.pages;

import com.homework.components.Popups;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class WallpapersPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Popups popups;
    private final String baseUrl;

    private final By searchInput = By.cssSelector("input[placeholder*='Search']");
    private final By wallpaperCardAnchors = By.cssSelector("a[href^='/wallpapers/']");
    private final By premiumCrownInCard = By.cssSelector("span[style*='premium']");

    public WallpapersPage(WebDriver driver, WebDriverWait wait, Popups popups, String baseUrl) {
        this.driver = driver;
        this.wait = wait;
        this.popups = popups;
        this.baseUrl = baseUrl;
    }

    public void open() {
        String url = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        driver.get(url + "/wallpapers");
        popups.closePopupsIfPresent();
    }

    public void search(String keyword) {
        popups.closePopupsIfPresent();

        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        popups.safeClick(input);

        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(keyword);
        input.sendKeys(Keys.ENTER);

        popups.closePopupsIfPresent();
        wait.until(d -> d.findElements(wallpaperCardAnchors).size() > 0);
    }

    public int cardsCount() {
        popups.closePopupsIfPresent();
        wait.until(d -> d.findElements(wallpaperCardAnchors).size() > 0);
        return driver.findElements(wallpaperCardAnchors).size();
    }

    public List<WebElement> cards() {
        popups.closePopupsIfPresent();
        wait.until(d -> d.findElements(wallpaperCardAnchors).size() > 0);
        return driver.findElements(wallpaperCardAnchors);
    }

    public boolean isPremiumCard(WebElement anchor) {
        return !anchor.findElements(premiumCrownInCard).isEmpty();
    }

    public int premiumCount() {
        int count = 0;
        for (WebElement a : cards()) if (isPremiumCard(a)) count++;
        return count;
    }

    public int freeCount() {
        int count = 0;
        for (WebElement a : cards()) if (!isPremiumCard(a)) count++;
        return count;
    }

    public void openFirstFreeCard() {
        List<WebElement> anchors = cards();
        WebElement free = null;

        for (WebElement a : anchors) {
            if (!isPremiumCard(a)) {
                free = a;
                break;
            }
        }

        if (free == null) {
            throw new AssertionError("No free wallpaper found to open (try different keyword).");
        }

        popups.safeClick(free);
        popups.closePopupsIfPresent();
    }
}
