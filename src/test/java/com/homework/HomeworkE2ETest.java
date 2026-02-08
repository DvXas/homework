package com.homework;

import com.homework.components.Popups;
import com.homework.pages.WallpaperDetailsPage;
import com.homework.pages.WallpapersPage;
import com.homework.utils.Downloads;
import com.homework.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;

public class HomeworkE2ETest {

    private WebDriver driver;
    private WebDriverWait wait;

    private Path downloadDir;
    private String baseUrl;

    private Popups popups;
    private WallpapersPage wallpapersPage;
    private WallpaperDetailsPage detailsPage;

    @BeforeClass
    public void setUp() throws Exception {
        baseUrl = System.getenv("BASE_URL");
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException(
                    "BASE_URL environment variable is not set. " +
                            "Set it in Windows Environment Variables and restart IntelliJ/terminal."
            );
        }

        downloadDir = Path.of("downloads");
        Downloads.ensureExists(downloadDir);

        // clear downloads at the start of run
        Downloads.clearDirectory(downloadDir);

        driver = DriverFactory.createChrome(downloadDir);
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));

        popups = new Popups(driver, wait);

        wallpapersPage = new WallpapersPage(driver, wait, popups, baseUrl);
        detailsPage = new WallpaperDetailsPage(driver, wait, popups);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        try {
            if (driver != null) driver.quit();
        } finally {
            try {
                if (downloadDir != null) Downloads.clearDirectory(downloadDir);
            } catch (Exception ignored) { }
        }
    }

    @BeforeMethod
    public void openWallpapersPage() {
        wallpapersPage.open();
    }

    // ----------------------------------------------------------------
    // TEST 1: Search wallpapers by keyword + verify /find/cats + results exist
    // ----------------------------------------------------------------
    @Test
    public void searchWallpapersByKeyword() {
        wallpapersPage.search("cats");

        wait.until(ExpectedConditions.urlContains("/find/cats"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/find/cats"),
                "Expected URL to contain /find/cats but was: " + driver.getCurrentUrl());

        Assert.assertTrue(wallpapersPage.cardsCount() > 0,
                "Expected at least 1 wallpaper card after searching cats.");
    }

    // ----------------------------------------------------------------
    // TEST 2: Identify free vs premium by crown icon
    // ----------------------------------------------------------------
    @Test
    public void identifyFreeVsPremiumByCrown() {
        wallpapersPage.search("cats");

        int premium = wallpapersPage.premiumCount();
        int free = wallpapersPage.freeCount();

        System.out.println("Detected premium cards: " + premium);
        System.out.println("Detected free cards: " + free);

        Assert.assertTrue(free > 0, "Expected at least one FREE wallpaper card (no crown).");
    }

    // ----------------------------------------------------------------
    // TEST 3: Download FREE wallpaper and verify file downloaded
    // ----------------------------------------------------------------
    @Test
    public void downloadFreeWallpaperAndVerify() throws Exception {
        wallpapersPage.search("cats");

        wait.until(ExpectedConditions.urlContains("/find/cats"));

        Assert.assertTrue(wallpapersPage.cardsCount() > 0, "No cards found after search.");

        Set<String> before = Downloads.listFilenames(downloadDir);

        // open detail page for first free card
        wallpapersPage.openFirstFreeCard();

        // click visible download button
        detailsPage.clickVisibleDownloadButton();

        // Optional: observe modal quickly, but don't fail if it disappears
        if (detailsPage.tryWaitForPreparingModal(Duration.ofSeconds(5))) {
            System.out.println("------------------------------------------------------------");
            System.out.println("Preparing your download modal appeared.");
        } else {
            System.out.println("Preparing modal not observed (may be hidden/closed). Continuing with file verification...");
        }

        var downloaded = Downloads.waitForNewDownload(downloadDir, before, Duration.ofSeconds(120));
        Assert.assertTrue(Files.exists(downloaded), "Downloaded file should exist.");
        Assert.assertTrue(Files.size(downloaded) > 0, "Downloaded file should not be empty.");

        System.out.println("------------------TEST RESULTS------------------------------");
        System.out.println("Downloaded file: " + downloaded.toAbsolutePath());
    }
}
