package test;

import io.github.bonigarcia.wdm.WebDriverManager;
import model.Flight;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import pages.FlightDetailsPage;
import pages.FlightResultsPage;
import pages.FlightSearchPage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Main test class for the Booking.com flights scenario.
 */
public class FlightBookingTest {

    private static final double MINIMUM_PRICE = 700.0;
    private static final double MAXIMUM_PRICE = 1000.0;

    private static final LocalDate DEPARTURE_DATE = LocalDate.now().plusDays(30);
    private static final LocalDate RETURN_DATE = DEPARTURE_DATE.plusDays(2);

    public static void main(String[] args) {

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-infobars");
        options.addArguments("--incognito");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-extensions");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--user-data-dir=/tmp/chrome-fresh-" + System.currentTimeMillis());

        WebDriver driver = new ChromeDriver(options);

        try {
            FlightSearchPage searchPage = new FlightSearchPage(driver);
            FlightResultsPage resultsPage = new FlightResultsPage(driver);
            FlightDetailsPage detailsPage = new FlightDetailsPage(driver);

            // ===== Step 1: Open website and accept cookies =====
            driver.get("https://flights.booking.com/");
            searchPage.acceptCookiesIfPresent();

            System.out.println("Round trip selected: " + searchPage.isRoundTripSelected());

            // ===== Step 2: Select airports =====
            searchPage.selectOriginAirport("London",
                    "//li[@role='option'][contains(.,'London') and contains(.,'All airports')]");

            searchPage.selectDestinationAirport("New York",
                    "//li[@role='option'][contains(.,'NYC') and contains(.,'New York') and contains(.,'All airports')]");

            // ===== Step 3: Select dates and filters =====
            searchPage.selectTravelDates(DEPARTURE_DATE, RETURN_DATE);
            searchPage.selectDirectFlightsOnly();
            searchPage.clickSearchButton();

            // ===== Step 4: Process results =====
            resultsPage.waitUntilResultsAreLoaded();
            resultsPage.sortResultsByFastest();

            List<Flight> qualifyingFlights = new ArrayList<>();
            int currentPage = 1;

            while (true) {
                System.out.println("\n========== PAGE " + currentPage + " ==========");
                List<Flight> flightsOnPage = resultsPage.getFlightsOnCurrentPage(currentPage);
                System.out.println("Flights on this page: " + flightsOnPage.size());

                for (Flight flight : flightsOnPage) {
                    if (flight.getPrice() >= MINIMUM_PRICE && flight.getPrice() <= MAXIMUM_PRICE) {
                        qualifyingFlights.add(flight);
                        System.out.println(flight);
                    }
                }

                if (!resultsPage.isNextPageAvailable()) {
                    System.out.println("Reached last page");
                    break;
                }

                resultsPage.goToNextPage();
                currentPage++;
            }


            Flight bestFlight = qualifyingFlights.stream()
                    .min(Comparator.comparingDouble(Flight::getDurationInMinutes))
                    .orElseThrow();

            System.out.println("\n========== BEST FLIGHT FOUND ==========");
            System.out.println(bestFlight);

            // ===== Step 6: Open the best flight =====
            resultsPage.navigateToPage(bestFlight.getPageNumber());
            resultsPage.clickViewDetailsByPrice(bestFlight.getPrice());

            // ===== Step 7: Verify "Your flight to New York" page =====
            detailsPage.waitUntilDetailsPageIsLoaded();
            System.out.println("\n--- Your flight to New York page ---");
            String detailsPrice = detailsPage.getDetailsPagePrice();
            System.out.println("Price on View details page: " + detailsPrice);

             // ===== Step 8: Click initial Continue =====
            detailsPage.clickContinueButton();

             // ===== Step 9: Wait for four fare cards =====
            detailsPage.waitUntilFareCardsAreLoaded();

            // ===== Step 10: Select cheapest fare between £700 and £1000 =====
            System.out.println("\n========== FARE SELECTION ==========");
            double selectedFarePrice =
                    detailsPage.selectCheapestFare(
                            MINIMUM_PRICE,
                            MAXIMUM_PRICE
                    );

                // Assertion 1: Verify selected fare is within budget
            Assert.assertTrue(
                    selectedFarePrice >= MINIMUM_PRICE
                            && selectedFarePrice <= MAXIMUM_PRICE,
                    "Selected fare is outside the required price range."
            );

                // ===== Step 11: Handle upgrade popup =====
            detailsPage.handleUpgradePopupIfPresent();

                // ===== Step 12: Wait for final checkout page =====
            detailsPage.waitUntilConfirmationPageIsLoaded();

            // ===== Step 13: Verify final checkout price =====
            double finalPrice = detailsPage.getCheckoutPriceAsDouble();


            // Assertion 2: Checkout price must be positive
            Assert.assertTrue(
                    finalPrice > 0,
                    "Checkout price is missing or invalid."
            );

            // Assertion 3 : Checkout price must match selected fare
            Assert.assertEquals(
                    finalPrice,
                    selectedFarePrice,
                    0.02,
                    "Final checkout price does not match selected fare."
            );

            System.out.println("\n========== TEST PASSED ==========");
            System.out.println("Selected fare: £" + selectedFarePrice);
            System.out.println("Checkout price: £" + finalPrice);

        } finally {
            driver.close();
            driver.quit();
            System.exit(0);
        }
    }
}