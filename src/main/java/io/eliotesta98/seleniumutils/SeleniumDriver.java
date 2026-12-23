package io.eliotesta98.seleniumutils;

import io.eliotesta98.seleniumutils.objects.Button;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SeleniumDriver implements AutoCloseable {
    private WebDriver driver;
    private WebDriverWait wait;

    public SeleniumDriver() {
        this(true, 5);
    }

    public SeleniumDriver(boolean headless, long timeoutSeconds) {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("-new-instance");
        if (headless) {
            options.addArguments("-headless");
        } else {
            options.addArguments("--incognito");
        }

        // Limita i processi content (default: fino a 8 in base alla CPU)
        options.addPreference("dom.ipc.processCount", 1);
        options.addPreference("dom.ipc.processCount.webIsolated", 1);   // Fission
        options.addPreference("dom.ipc.processCount.file", 1);
        options.addPreference("dom.ipc.processCount.web", 1);

        // Disabilita il pre-launch di processi content
        options.addPreference("dom.ipc.processPrelaunch.enabled", false);

        // Disabilita la site isolation (Fission): taglia molti processi,
        options.addPreference("privacy.fission.autostart", false);
        options.addPreference("fission.autostart", false);  // nome legacy, per versioni più vecchie

        // Riduce il bfcache (pagine tenute in memoria)
        options.addPreference("browser.sessionhistory.max_total_viewers", 1);

        // Disabilita web workers e service workers (thread aggiuntivi)
        options.addPreference("dom.workers.enabled", false);
        options.addPreference("dom.serviceWorkers.enabled", false);

        // Limita le connessioni di rete parallele (thread networking)
        options.addPreference("network.http.max-connections", 32);
        options.addPreference("network.http.max-persistent-connections-per-server", 4);

        // Media: meno decoder = meno thread
        options.addPreference("media.hardware-video-decoding.force-enabled", false);
        options.addPreference("media.normandy.enabled", false);  // telemetry/experiments
        options.addPreference("toolkit.telemetry.enabled", false);

        this.driver = new FirefoxDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    public WebDriver getDriver() {
        return driver;
    }

    public WebDriverWait getWait() {
        return wait;
    }

    @Override
    public void close() {
        driver.quit();
        System.out.println("Closing...");
    }

    public void open(String cookieButton, String url) {
        driver.get(url);
        currentPageInfos();
        if (cookieButton == null) {
            return;
        }
        rejectCookies(cookieButton);
    }

    private void rejectCookies(String component) {
        System.out.println("Rejecting cookies...");
        new Button(wait, By.id(component)).clickButton();
        System.out.println("Cookies Rejected!");
    }

    public void currentPageInfos() {
        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Title: " + driver.getTitle());
    }
}
