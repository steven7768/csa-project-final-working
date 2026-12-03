public class DayReport {

    // static counter
    private static int reportsCreated = 0;

    public static final int HOURS_TRACKED = 8;
    public static final int OPENING_HOUR = 11;// 11am (24hr)

    // fields
    private int dayNumber;
    private String weather;
    private int[] customersPerHour; // one slot per hour
    private int mealsSold;
    private double moneyEarned;
    private double endingCash;
    private double endingStars;
    private boolean soldOut;

    // weather comes later
    public DayReport(int dayNumber) {
        this(dayNumber, "Cloudy");
    }

    // the other just calls this
    public DayReport(int dayNumber, String weather) {
        this.dayNumber = dayNumber;
        this.weather = weather;
        this.customersPerHour = new int[HOURS_TRACKED]; // every slot starts at 0
        this.mealsSold = 0;
        this.moneyEarned = 0.0;
        this.endingCash = 0.0;
        this.endingStars = 0.0;
        this.soldOut = false;
        reportsCreated++;
    }

    // getters
    // what day this is
    public int getDayNumber() {
        return dayNumber;
    }

    // Sunny Cloudy Rainy or Stormy
    public String getWeather() {
        return weather;
    }

    // meals that went out the window today
    public int getMealsSold() {
        return mealsSold;
    }

    // cash taken in today before the permit
    public double getMoneyEarned() {
        return moneyEarned;
    }

    // cash the truck closed with
    public double getEndingCash() {
        return endingCash;
    }

    // stars the truck closed with
    public double getEndingStars() {
        return endingStars;
    }

    // did the kits run out
    public boolean isSoldOut() {
        return soldOut;
    }

    // hour by hour crowd sizes
    public int[] getCustomersPerHour() {
        return customersPerHour;
    }

    // setters
    // a downpour turns a rainy day Stormy
    public void setWeather(String weather) {
        this.weather = weather;
    }

    // remember the kits ran out
    public void markSoldOut() {
        soldOut = true;
    }

    // saves one hour of the shift
    public void recordHour(int hour, int customers, int served, double price) {
        if (hour >= 0 && hour < customersPerHour.length) {
            customersPerHour[hour] = customers;
            mealsSold += served;
            moneyEarned += served * price;
        }
    }

    // copies the truck's closing numbers in here
    public void finishDay(FoodTruck truck) {
        if (truck != null) {
            this.endingCash = truck.getMoney();
            this.endingStars = truck.getReputation();
        }
    }

    // everyone who walked up today
    public int getTotalCustomers() {
        int total = 0;
        for (int count : customersPerHour) { // enhanced for
            total += count;
        }
        return total;
    }

    // clock hour with the biggest crowd, 13 = 1pm
    public int getBusiestHour() {
        return OPENING_HOUR + maxIndex(customersPerHour);
    }

    // this report vs another one (a missing day loses)
    public boolean beat(DayReport other) {
        return other == null || this.moneyEarned > other.moneyEarned;
    }

    // one line for the season table
    public String toString() {
        String line = String.format("Day %d  %-7s %3d meals  $%7.2f", dayNumber, weather, mealsSold, moneyEarned);
        if (soldOut) {
            line += "  (sold out)";
        }
        return line;
    }

    // season math, static because it runs on an array someone hands over, not on my own fields
    // how many reports got built this run
    public static int getReportsCreated() {
        return reportsCreated;
    }

    // where the biggest number sits
    public static int maxIndex(int[] values) {
        int best = 0;

        for (int i = 1; i < values.length; i++) { // standard for
            if (values[i] > values[best]) {
                best = i;
            }
        }
        return best;
    }

    // adds up meals from the days that got played
    public static int totalMeals(DayReport[] reports) {
        int total = 0;

        for (DayReport r : reports) {
            if (r != null) { // days you never played are still null
                total += r.getMealsSold();
            }
        }
        return total;
    }

    // average money per played day
    public static double averageEarnings(DayReport[] reports) {
        double total = 0.0;
        int days = 0;

        for (DayReport r : reports) {
            if (r != null) {
                total += r.getMoneyEarned();
                days++;
            }
        }

        if (days == 0) {
            return 0.0; // no dividing by zero
        }
        return total / days;
    }

    // biggest earner, null if nothing got played
    public static DayReport bestDay(DayReport[] reports) {
        DayReport best = null;

        for (DayReport r : reports) {
            if (r != null && r.beat(best)) {
                best = r;
            }
        }
        return best;
    }

    // how many played days had this weather
    public static int countWeather(DayReport[] reports, String weather) {
        int count = 0;

        for (DayReport r : reports) {
            if (r != null && r.getWeather().equals(weather)) {
                count++;
            }
        }
        return count;
    }

    // looks one day back up

    public static DayReport findDay(DayReport[] reports, int dayNumber) {
        for (int i = 0; i < reports.length; i++) { // standard for
            if (reports[i] != null && reports[i].getDayNumber() == dayNumber) {
                return reports[i];
            }
        }
        return null;
    }
}
