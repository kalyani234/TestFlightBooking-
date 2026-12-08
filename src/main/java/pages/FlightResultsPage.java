package pages;

import base.BasePage;
import model.Flight;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the flight search results page.
 */
public class FlightResultsPage extends BasePage {

    // ===== Locators =====
    private final By viewDetailsButtons = By.xpath("//button[contains(.,'View details')]");
    private final By nextPageButton = By.xpath("//button[@aria-label='Next']");
    private final By sortByDropdown = By.xpath("//button[contains(@class,'Chip-module__root') and contains(.,'Sort by')]");
    private final By fastestOption = By.xpath("//button[@role='menuitem' and .//div[text()='Fastest']]");

    public FlightResultsPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilResultsAreLoaded() {
        wait.waitUntilVisible(viewDetailsButtons);
        System.out.println("Flight results loaded");
    }

    public void sortResultsByFastest() {
        wait.click(sortByDropdown);
        wait.click(fastestOption);
        System.out.println("Sorted by: Fastest");
        waitUntilResultsAreLoaded();
    }

    /**
     * Reads all flights currently visible on the page.
     */
    public List<Flight> getFlightsOnCurrentPage(int currentPageNumber) {
        List<Flight> flights = new ArrayList<>();
        List<WebElement> buttons = driver.findElements(viewDetailsButtons);

        for (int i = 0; i < buttons.size(); i++) {
            try {
                WebElement flightCard = buttons.get(i).findElement(
                        By.xpath("./ancestor::div[contains(@class,'Box-module__root')][1]"));

                String duration = extractReturnDuration(flightCard);
                double price = extractPrice(flightCard);

                if (price > 0 && !duration.isEmpty()) {
                    flights.add(new Flight(price, duration, currentPageNumber, i));
                }
            } catch (Exception e) {
                // Skip stale or incomplete cards
            }
        }
        return flights;
    }

    public boolean isNextPageAvailable() {
        List<WebElement> buttons = driver.findElements(nextPageButton);
        return !buttons.isEmpty() && buttons.get(0).isEnabled();
    }

    public void goToNextPage() {
        String previousFirstCard = getFirstCardText();
        wait.click(nextPageButton);

        // Wait until the page content changes
        wait.until(driver -> !getFirstCardText().equals(previousFirstCard));
        waitUntilResultsAreLoaded();
    }

    public void navigateToPage(int targetPageNumber) {
        System.out.println("Navigating to page " + targetPageNumber);

        By firstPageButton = By.xpath("//button[normalize-space()='1']");

        if (!driver.findElements(firstPageButton).isEmpty()) {
            wait.click(firstPageButton);
            waitUntilResultsAreLoaded();
        }

        int currentPage = 1;
        while (currentPage < targetPageNumber && isNextPageAvailable()) {
            goToNextPage();
            currentPage++;
            System.out.println("Moved to page " + currentPage);
        }

        // Make sure results are fully loaded before returning
        waitUntilResultsAreLoaded();
    }

    /**
     * Clicks View details for the flight that matches the expected price.
     */
    public void clickViewDetailsByPrice(double expectedPrice) {
        wait.waitUntilVisible(viewDetailsButtons);

        List<WebElement> buttons = driver.findElements(viewDetailsButtons);
        System.out.println("View details buttons found: " + buttons.size());

        for (WebElement button : buttons) {
            try {
                WebElement card = button.findElement(
                        By.xpath("./ancestor::div[contains(@class,'Box-module__root')][1]"));

                double price = extractPrice(card);

                // Allow small difference due to rounding
                if (Math.abs(price - expectedPrice) <= 2) {
                    wait.click(button);
                    System.out.println("Clicked View details for price: £" + price);
                    return;
                }
            } catch (Exception ignored) {
                // Skip this card if something goes wrong
            }
        }

        throw new RuntimeException("Could not find a flight with price close to £" + expectedPrice);
    }

    private String extractReturnDuration(WebElement flightCard) {
        List<WebElement> durationElements = flightCard.findElements(
                By.cssSelector("[data-testid='flight_card_segment_duration_1']"));
        return durationElements.isEmpty() ? "" : durationElements.get(0).getText().trim();
    }

    private double extractPrice(WebElement flightCard) {
        List<WebElement> priceElements = flightCard.findElements(
                By.cssSelector("[data-testid='upt_price']"));
        if (priceElements.isEmpty()) return -1;
        return Double.parseDouble(priceElements.get(0).getText().replaceAll("[^0-9.]", ""));
    }

    private String getFirstCardText() {
        List<WebElement> buttons = driver.findElements(viewDetailsButtons);
        if (buttons.isEmpty()) return "";
        try {
            return buttons.get(0).findElement(
                    By.xpath("./ancestor::div[contains(@class,'Box-module__root')][1]")
            ).getText();
        } catch (Exception e) {
            return "";
        }
    }
}