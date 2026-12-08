package model;

/**
 * Represents a single flight option from the search results.
 */
public class Flight {

    private final double price;
    private final String returnDuration;
    private final int pageNumber;
    private final int positionOnPage;

    public Flight(double price, String returnDuration, int pageNumber, int positionOnPage) {
        this.price = price;
        this.returnDuration = returnDuration;
        this.pageNumber = pageNumber;
        this.positionOnPage = positionOnPage;
    }

    public double getPrice() {
        return price;
    }

    public String getReturnDuration() {
        return returnDuration;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPositionOnPage() {
        return positionOnPage;
    }

    /**
     * Converts duration text like "6h 50m" into total minutes.
     */
    public double getDurationInMinutes() {
        double totalMinutes = 0;
        for (String part : returnDuration.split(" ")) {
            if (part.contains("h")) {
                totalMinutes += Double.parseDouble(part.replace("h", "").trim()) * 60;
            } else if (part.contains("m")) {
                totalMinutes += Double.parseDouble(part.replace("m", "").trim());
            }
        }
        return totalMinutes;
    }

    @Override
    public String toString() {
        return String.format("Price: £%.0f | Duration: %s | Page: %d | Position: %d",
                price, returnDuration, pageNumber, positionOnPage + 1);
    }
}