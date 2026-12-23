package io.eliotesta98.seleniumutils.objects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class LinkList {
    private final WebDriverWait wait;
    private final By locator;
    private List<WebElement> links;

    public LinkList(WebDriverWait wait, String component) {
        this(wait, By.cssSelector(component));
    }

    public LinkList(WebDriverWait wait, By locator) {
        this.wait = wait;
        this.locator = locator;
    }

    public void waitLinks() {
        links = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        System.out.println("Links Found: " + links.size());
    }

    public void printLinks() {
        for (WebElement link : links) {
            System.out.println("-------------------");
            System.out.println(link.getText());
            System.out.println("-------------------");
            break;
        }
    }

    public void clickLink(int index) {
        WebElement element = links.get(index);
        new Button(wait).clickButton(element);
    }
}
