package io.eliotesta98.seleniumutils.objects;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Span {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String component;
    private final String parentSelector;

    public Span(WebDriver driver, WebDriverWait wait, String component) {
        this(driver, wait, component, null);
    }

    public Span(WebDriver driver, WebDriverWait wait, String component, String parentSelector) {
        this.driver = driver;
        this.wait = wait;
        this.component = component;
        this.parentSelector = parentSelector;
    }

    public WebElement getSpan() {
        try {
            return wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(component)));
        } catch (TimeoutException e) {
            System.out.println("Span not found... Continue Execution!");
            return null;
        }
    }

    public String getText() {
        try {
            WebElement element;
            if (parentSelector != null && !parentSelector.isEmpty()) {
                WebElement parent = driver.findElement(By.cssSelector(parentSelector));
                element = parent.findElement(By.cssSelector(component));
            } else {
                element = driver.findElement(By.cssSelector(component));
            }
            return element.getText().strip();
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    public void printSpan() {
        System.out.println(getText());
    }
}
