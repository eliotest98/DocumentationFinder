package io.eliotesta98.seleniumutils.objects;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Link {
    private final WebDriverWait wait;
    private final By locator;

    public Link(WebDriverWait wait, By locator) {
        this.wait = wait;
        this.locator = locator;
    }

    public WebElement getLink() {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            System.out.println("Link not found... Continue Execution!");
            return null;
        }
    }

    public void clickLink() {
        WebElement link = getLink();
        if (link == null) {
            return;
        }
        link.click();
        System.out.println("Button Clicked");
    }
}
