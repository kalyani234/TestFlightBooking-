package pages;
import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class FlightDetailsPage extends BasePage {

    private final By continueButton = By.cssSelector("[data-testid='flight_details_inner_modal_select_button'] button");
    private final By detailsPagePrice = By.cssSelector("[data-testid='flight_details_inner_modal_footer'] [data-testid='upt_price']");
    private final By fareCards = By.cssSelector("[data-testid^='fare_switcher_radio_card_']");
    private final By upgradeContinueButton = By.cssSelector("button[data-testid='upsell_continue']");
    private final By checkoutPagePrice = By.cssSelector("[data-testid='upb_price-total']");

    public FlightDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilDetailsPageIsLoaded() {
        wait.waitUntilVisible(continueButton);
        wait.waitUntilVisible(detailsPagePrice);
        System.out.println("Details page fully loaded");
    }

    public String getDetailsPagePrice() {
        return wait.waitUntilVisible(detailsPagePrice).getText().trim();
    }

    public void clickContinueButton() {
        wait.click(continueButton);
        System.out.println("Clicked initial Continue");
    }

    public void waitUntilFareCardsAreLoaded() {
        wait.until(driver -> !driver.findElements(fareCards).isEmpty());
        System.out.println("Fare selection page loaded");
        System.out.println("Fare cards found: " + driver.findElements(fareCards).size());
    }

    public double selectCheapestFare(double minPrice, double maxPrice) {
        waitUntilFareCardsAreLoaded();
        List<WebElement> cards = driver.findElements(fareCards);
        double cheapestPrice = Double.MAX_VALUE;
        WebElement selectedContinueButton = null;
        String selectedFareName = "";

        for (WebElement card : cards) {

            try {
                WebElement priceElement = card.findElement(By.cssSelector("[data-testid='upt_price']"));
                String priceText = priceElement.getText();
                double price = Double.parseDouble(priceText.replaceAll("[^0-9.]", ""));
                String cardText = card.getText();
                System.out.println("Fare option: " + cardText.replace("\n", " | "));
                System.out.println("Fare price: £" + price);
                if (price >= minPrice
                        && price <= maxPrice
                        && price < cheapestPrice) {

                    WebElement continueButton = card.findElement(By.cssSelector("button[data-testid^='branded_fare_cta_']"));
                    cheapestPrice = price;
                    selectedContinueButton = continueButton;
                    selectedFareName = cardText.split("\n")[0];
                }
            } catch (Exception e) {
                System.out.println("Could not read fare card: " + e.getMessage());
            }
        }

        if (selectedContinueButton == null) {
            throw new RuntimeException("No fare found between £" + minPrice + " and £" + maxPrice);
        }

        System.out.println("\n========== SELECTED FARE ==========");
        System.out.println("Fare: " + selectedFareName);
        System.out.println("Price: £" + cheapestPrice);
        wait.waitUntilClickable(selectedContinueButton);
        selectedContinueButton.click();
        System.out.println("Clicked selected fare Continue");
        return cheapestPrice;
    }


    public void handleUpgradePopupIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(8));
            WebElement upgradeButton = shortWait.until(ExpectedConditions.elementToBeClickable(upgradeContinueButton));
            upgradeButton.click();
            System.out.println("Clicked Continue on upgrade popup");
        } catch (TimeoutException e) {
            System.out.println("No upgrade popup displayed");
        }
    }


    public void waitUntilConfirmationPageIsLoaded() {
        wait.waitUntilVisible(checkoutPagePrice);
    }

    public String getCheckoutPagePrice() {
        return wait.waitUntilVisible(checkoutPagePrice)
                .getText()
                .trim();
    }

    public double getCheckoutPriceAsDouble() {
        String priceText = getCheckoutPagePrice();
        return Double.parseDouble(priceText.replaceAll("[^0-9.]", ""));
    }
}
