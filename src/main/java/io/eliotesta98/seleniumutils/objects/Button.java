package io.eliotesta98.seleniumutils.objects;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Button {
    private final WebDriverWait wait;
    private final By locator;

    public Button(WebDriverWait wait, By locator) {
        this.wait = wait;
        this.locator = locator;
    }

    public Button(WebDriverWait wait) {
        this(wait, null);
    }

    public WebElement getButton() {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            System.out.println("Button not found... Continue Execution!");
            return null;
        }
    }

    public WebElement getButtonElement(WebElement element) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(element));
        } catch (TimeoutException e) {
            System.out.println("Button not found... Continue Execution!");
            return null;
        }
    }

    public void clickButton() {
        WebElement button = getButton();
        if (button == null) {
            return;
        }
        button.click();
        System.out.println("Button Clicked");
    }

    public void clickButton(WebElement element) {
        WebElement button = getButtonElement(element);
        if (button == null) {
            return;
        }
        button.click();
        System.out.println("Button Clicked");
    }
}
