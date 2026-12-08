package base;

import org.openqa.selenium.WebDriver;
import utils.WaitHelper;

/**
 * Base class for all page objects.
 * Provides driver and wait helper to child pages.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitHelper wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
    }
}