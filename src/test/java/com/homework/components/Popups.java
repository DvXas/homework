package com.homework.components;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.stream.Collectors;

public class Popups {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Vignette ad close button
    private final By vignetteDismissButton = By.cssSelector("#dismiss-button, div#dismiss-button");
    private final By vignetteCloseByAria = By.cssSelector("[aria-label='Close ad'], [aria-label='Close Ad']");

    // Safer ad close candidates (avoid generic X/Close text)
    private final By adCloseCandidates = By.xpath(
            "//*[@aria-label='Close ad' or @aria-label='Close Ad' " +
                    "or @id='dismiss-button' or @id='close-button' " +
                    "or contains(@class,'close-button') or contains(@class,'dismiss')]"
    );

    // Cookie accept candidates
    private final By cookieAcceptCandidates = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'accept')]" +
                    " | //button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'agree')]" +
                    " | //*[@role='button' and (contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'accept')" +
                    "     or contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'agree'))]"
    );

    public Popups(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void closePopupsIfPresent() {
        for (int pass = 0; pass < 4; pass++) {
            boolean didSomething = false;

            didSomething |= clickFirstVisibleInMainDoc(cookieAcceptCandidates);
            didSomething |= closeVignetteIfPresent();

            if (!didSomething) return;
            sleep(250);
        }
    }

    public void safeClick(WebElement el) {
        closePopupsIfPresent();
        jsScrollIntoView(el);

        try {
            wait.until(ExpectedConditions.elementToBeClickable(el)).click();
        } catch (ElementClickInterceptedException | TimeoutException | StaleElementReferenceException e) {
            closePopupsIfPresent();
            try {
                jsClick(el);
            } catch (WebDriverException ignored) {
                closePopupsIfPresent();
                jsClick(el);
            }
        }

        closePopupsIfPresent();
    }

    // ---------------- internal ----------------

    private boolean clickFirstVisibleInMainDoc(By locator) {
        safeDefaultContent();
        return clickFirstVisible(driver, locator);
    }

    private boolean closeVignetteIfPresent() {
        safeDefaultContent();

        if (clickFirstVisible(driver, adCloseCandidates)) return true;

        List<WebElement> iframes = driver.findElements(By.cssSelector("iframe"));

        List<WebElement> adFrames = iframes.stream()
                .filter(this::looksLikeAdFrame)
                .collect(Collectors.toList());

        if (scanFramesForClose(adFrames)) return true;
        if (scanFramesForClose(iframes)) return true;

        return false;
    }

    private boolean looksLikeAdFrame(WebElement iframe) {
        try {
            String src = iframe.getAttribute("src");
            if (src == null) src = "";
            src = src.toLowerCase();
            return src.contains("googlesyndication")
                    || src.contains("doubleclick")
                    || src.contains("googleadservices")
                    || src.contains("googleads")
                    || src.contains("adservice");
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private boolean scanFramesForClose(List<WebElement> frames) {
        for (WebElement frame : frames) {
            if (!switchToFrameSafe(frame)) continue;

            try {
                if (tryClickVignetteCloseInCurrentContext()) {
                    safeDefaultContent();
                    return true;
                }

                List<WebElement> nested = driver.findElements(By.cssSelector("iframe"));
                for (WebElement nf : nested) {
                    if (!switchToFrameSafe(nf)) continue;

                    try {
                        if (tryClickVignetteCloseInCurrentContext()) {
                            safeDefaultContent();
                            return true;
                        }
                    } finally {
                        try { driver.switchTo().parentFrame(); } catch (WebDriverException ignored) { }
                    }
                }
            } finally {
                safeDefaultContent();
            }
        }
        return false;
    }

    private boolean tryClickVignetteCloseInCurrentContext() {
        if (clickFirstVisible(driver, vignetteDismissButton)) return true;
        if (clickFirstVisible(driver, vignetteCloseByAria)) return true;
        return clickFirstVisible(driver, adCloseCandidates);
    }

    private boolean switchToFrameSafe(WebElement frame) {
        try {
            driver.switchTo().frame(frame);
            return true;
        } catch (WebDriverException e) {
            return false;
        }
    }

    private void safeDefaultContent() {
        try { driver.switchTo().defaultContent(); } catch (WebDriverException ignored) { }
    }

    private boolean clickFirstVisible(WebDriver context, By locator) {
        List<WebElement> els = context.findElements(locator);

        for (WebElement el : els) {
            try {
                if (!el.isDisplayed() || !el.isEnabled()) continue;

                WebElement clickable = el;

                List<WebElement> btnAnc = el.findElements(By.xpath("./ancestor::button[1]"));
                if (!btnAnc.isEmpty()) clickable = btnAnc.get(0);
                else {
                    List<WebElement> roleBtn = el.findElements(By.xpath("./ancestor::*[@role='button'][1]"));
                    if (!roleBtn.isEmpty()) clickable = roleBtn.get(0);
                }

                jsScrollIntoView(clickable);

                try {
                    clickable.click();
                } catch (WebDriverException e) {
                    jsClick(clickable);
                }
                return true;

            } catch (StaleElementReferenceException ignored) { }
        }

        return false;
    }

    private void jsScrollIntoView(WebElement el) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        } catch (WebDriverException ignored) { }
    }

    private void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) { }
    }
}
