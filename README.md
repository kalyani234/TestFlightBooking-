# Booking.com Flights Automation

Selenium WebDriver automation using Page Object Model for the Booking.com flights search scenario.

## Scenario Covered

1. Open https://flights.booking.com/
2. Select **Round trip**
3. From **London All airports** → **New York All airports**
4. Select future departure and return dates
5. Enable **Direct flights only**
6. Search for flights
7. Sort by **Fastest**
8. Find the flight with the **minimum return journey time** whose price is between **£700 – £1000**
9. Click **View details**
10. Verify on the **Your flight to New York** page:
    - Start date
    - Return date
    - Flight time
    - Price
11. Click **Continue**
12. Verify the price on the **London to New York** (Checkout) page


### Folder Explanation

| Folder / File | Purpose |
|---------------|---------|
| `base/` | Common base class shared by all page objects |
| `model/` | Data classes (e.g. Flight) |
| `pages/` | Page Object classes – one class per page |
| `test/` | Test class that runs the scenario |
| `utils/` | Helper classes (waits, etc.) |
| `pom.xml` | Maven project configuration and dependencies |

## Prerequisites

- Java 17
- Maven 3.6+
- Google Chrome browser

## Setup & Run

### Clone the repository
```git clone https://github.com/kalyani234/TestFlightBooking-.git
   cd TestFlightBooking
```

### Compile and run
```mvn clean compile exec:java -Dexec.mainClass="test.FlightBookingTest"
```

### Test Results 
<img width="609" height="445" alt="image" src="https://github.com/user-attachments/assets/afa3c077-5ef0-4fba-813d-9b4bdeaee20e" />
