package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.util.List;

/**
 * Page Object for the flight search form on Booking.com.
 */
public class FlightSearchPage extends BasePage {

    // ===== Locators =====
    private final By acceptCookiesButton = By.xpath("//button[normalize-space()='Accept']");
    private final By roundTripRadioButton = By.cssSelector("input[data-ui-name='input_search_type_roundtrip']");
    private final By originAirportButton = By.xpath("//button[contains(@data-ui-name,'input_location_from')]");
    private final By destinationAirportButton = By.xpath("//button[contains(@data-ui-name,'input_location_to')]");
    private final By airportSearchInput = By.cssSelector("input[data-ui-name='input_text_autocomplete']");
    private final By travelDatesButton = By.cssSelector("button[data-ui-name='button_date_segment_0']");
    private final By directFlightsOnlyCheckbox = By.xpath("//div[contains(text(),'Direct flights only')]");
    private final By searchFlightsButton = By.cssSelector("button[data-ui-name='button_search_submit']");
    private final By selectedAirportChips = By.xpath(
            "//button[contains(@class,'Chip-module__root--selected') and .//span[contains(@class,'Chip-module__trigger')]]");

    public FlightSearchPage(WebDriver driver) {
        super(driver);
    }

    public void acceptCookiesIfPresent() {
        try {
            wait.click(acceptCookiesButton);
            wait.waitUntilInvisible(By.id("onetrust-policy"));
            System.out.println("Cookies accepted");
        } catch (Exception e) {
            System.out.println("No cookie banner found");
        }
    }

    public boolean isRoundTripSelected() {
        return driver.findElement(roundTripRadioButton).isSelected();
    }

    public void selectOriginAirport(String cityName, String optionXpath) {
        selectAirport(originAirportButton, cityName, optionXpath);
        System.out.println("Origin selected: " + cityName);
    }

    public void selectDestinationAirport(String cityName, String optionXpath) {
        selectAirport(destinationAirportButton, cityName, optionXpath);
        System.out.println("Destination selected: " + cityName);
    }

    private void selectAirport(By airportButton, String cityName, String optionXpath) {
        wait.click(airportButton);
        clearPreviousAirportSelections();

        WebElement searchBox = wait.waitUntilVisible(airportSearchInput);
        searchBox.clear();
        searchBox.sendKeys(cityName);

        wait.click(By.xpath(optionXpath));
    }

    private void clearPreviousAirportSelections() {
        while (true) {
            List<WebElement> chips = driver.findElements(selectedAirportChips);
            WebElement chipToRemove = null;

            for (WebElement chip : chips) {
                if (chip.isDisplayed()) {
                    chipToRemove = chip;
                    break;
                }
            }

            if (chipToRemove == null) {
                break;
            }

            int countBefore = driver.findElements(selectedAirportChips).size();
            wait.click(chipToRemove);

            // Wait until one chip is removed
            wait.waitUntilInvisible(selectedAirportChips);
        }
    }

    public void selectTravelDates(LocalDate departureDate, LocalDate returnDate) {
        wait.click(travelDatesButton);

        By departureDateLocator = By.cssSelector("[data-date='" + departureDate + "']");
        By returnDateLocator = By.cssSelector("[data-date='" + returnDate + "']");

        // Navigate months if needed
        for (int attempt = 0; attempt < 12 && driver.findElements(departureDateLocator).isEmpty(); attempt++) {
            List<WebElement> nextMonthButtons = driver.findElements(
                    By.xpath("//button[contains(@aria-label,'Next')]"));
            if (nextMonthButtons.isEmpty()) break;
            wait.click(nextMonthButtons.get(0));
        }

        wait.click(departureDateLocator);
        wait.click(returnDateLocator);

        // Close calendar if a Done button exists
        List<WebElement> doneButtons = driver.findElements(
                By.xpath("//button[contains(.,'Done') or contains(.,'Apply')]"));
        if (!doneButtons.isEmpty()) {
            wait.click(doneButtons.get(0));
        }

        System.out.println("Travel dates selected: " + driver.findElement(travelDatesButton).getText());
    }

    public void selectDirectFlightsOnly() {
        wait.click(directFlightsOnlyCheckbox);
        System.out.println("Direct flights only selected");
    }

    public void clickSearchButton() {
        wait.click(searchFlightsButton);
        System.out.println("Search button clicked");
    }
}