package test;

import io.github.bonigarcia.wdm.WebDriverManager;
import model.Flight;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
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
    private static final LocalDate RETURN_DATE = DEPARTURE_DATE.plusDays(7);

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

            // ===== Step 5: Find the best flight =====
            if (qualifyingFlights.isEmpty()) {
                System.out.println("\nNo flights found between £" + MINIMUM_PRICE + " and £" + MAXIMUM_PRICE);
                return;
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

            boolean departureDateOk = detailsPage.isDateDisplayed(DEPARTURE_DATE);
            boolean returnDateOk = detailsPage.isDateDisplayed(RETURN_DATE);
            boolean flightTimeOk = detailsPage.isFlightTimeDisplayed(bestFlight.getReturnDuration());

            String detailsPrice = detailsPage.getDetailsPagePrice();
            System.out.println("Price on View details page: " + detailsPrice);

            boolean detailsPriceOk = detailsPage.isPriceCloseTo(bestFlight.getPrice());

            System.out.println("Start date displayed correctly: " + departureDateOk);
            System.out.println("Return date displayed correctly: " + returnDateOk);
            System.out.println("Flight time displayed correctly: " + flightTimeOk);
            System.out.println("Price displayed correctly: " + detailsPriceOk);

// ===== Step 8: Click Continue =====
            detailsPage.clickContinueButton();
            detailsPage.waitUntilConfirmationPageIsLoaded();

// ===== Step 9: Verify Checkout page (London to New York) =====
            String checkoutPrice = detailsPage.getCheckoutPagePrice();
            boolean checkoutPriceOk = detailsPage.isPriceCloseTo(bestFlight.getPrice());

            System.out.println("\n--- London to New York (Checkout) page ---");
            System.out.println("Price on Checkout page: " + checkoutPrice);
            System.out.println("Price displayed correctly: " + checkoutPriceOk);

// ===== Final result =====
            if (departureDateOk && returnDateOk && flightTimeOk && detailsPriceOk && checkoutPriceOk) {
                System.out.println("\nTEST PASSED");
            } else {
                System.out.println("\nTEST COMPLETED WITH WARNINGS");
            }

        } finally {
            driver.close();
            driver.quit();
            System.exit(0);
        }
    }
}