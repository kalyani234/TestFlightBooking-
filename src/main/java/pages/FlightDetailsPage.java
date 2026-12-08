package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Page Object for the flight details and checkout pages.
 */
public class FlightDetailsPage extends BasePage {

    // ===== Locators =====
    private final By continueButton = By.cssSelector("[data-testid='flight_details_inner_modal_select_button'] button");
    private final By detailsPagePrice = By.cssSelector("[data-testid='flight_details_inner_modal_footer'] [data-testid='upt_price']");
    private final By checkoutPagePrice = By.cssSelector("[data-testid='upb_price-total']");

    public FlightDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilDetailsPageIsLoaded() {
        // Wait for Continue button first
        wait.waitUntilVisible(continueButton);

        // Extra wait for the price to fully load
        wait.waitUntilVisible(detailsPagePrice);
        System.out.println("Details page fully loaded");
    }

    public String getFullPageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    /**
     * Gets the price shown on the View details page.
     */
    public String getDetailsPagePrice() {
        return wait.waitUntilVisible(detailsPagePrice).getText().trim();
    }

    /**
     * Gets the total price shown on the Checkout page.
     */
    public String getCheckoutPagePrice() {
        return wait.waitUntilVisible(checkoutPagePrice).getText().trim();
    }

    /**
     * Checks if the departure or return date appears on the page.
     */
    public boolean isDateDisplayed(LocalDate expectedDate) {
        String pageText = getFullPageText();
        String day = String.valueOf(expectedDate.getDayOfMonth());
        String month = expectedDate.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

        return pageText.contains(day + " " + month)
                || pageText.contains(month + " " + day);
    }

    /**
     * Checks if the flight duration appears on the page.
     */
    public boolean isFlightTimeDisplayed(String expectedDuration) {
        String pageText = getFullPageText();
        return pageText.contains(expectedDuration)
                || pageText.contains(expectedDuration.replace(" ", ""));
    }

    /**
     * Checks if a price close to the expected value appears on the page.
     * Handles rounding differences like £1075 vs £1074.52
     */
    public boolean isPriceCloseTo(double expectedPrice) {
        String pageText = getFullPageText().replace(",", "");
        int rounded = (int) Math.round(expectedPrice);

        return pageText.contains(String.valueOf(rounded))
                || pageText.contains(String.valueOf(rounded - 1))
                || pageText.contains(String.valueOf(rounded + 1));
    }

    public void clickContinueButton() {
        wait.click(continueButton);
        System.out.println("Clicked Continue");
    }

    public void waitUntilConfirmationPageIsLoaded() {
        // Wait for the page heading
        By checkoutHeading = By.xpath("//*[contains(.,'London to New York')]");
        wait.waitUntilVisible(checkoutHeading);
        System.out.println("Checkout page heading loaded");

        // Extra wait for the price
        wait.waitUntilVisible(checkoutPagePrice);
        System.out.println("Checkout page price loaded");
    }


}