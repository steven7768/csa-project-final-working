public class DayReportTester {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        int before = DayReport.getReportsCreated();

        // constructors + the static counter
        DayReport plain = new DayReport(1);
        check("short constructor defaults to Cloudy", plain.getWeather().equals("Cloudy"));
        check("day number is kept", plain.getDayNumber() == 1);
        check("hour array has one slot per hour", plain.getCustomersPerHour().length == DayReport.HOURS_TRACKED);
        check("new report starts with 0 meals", plain.getMealsSold() == 0);

        DayReport sunny = new DayReport(2, "Sunny");
        check("static counter went up by 2", DayReport.getReportsCreated() == before + 2);

        // recording hours
        sunny.recordHour(0, 4, 4, 8.0);
        sunny.recordHour(1, 9, 6, 8.0);
        check("meals add up across hours", sunny.getMealsSold() == 10);
        check("money is meals times price", sunny.getMoneyEarned() == 80.0);
        check("total customers adds up", sunny.getTotalCustomers() == 13);
        check("busiest hour is 12:00", sunny.getBusiestHour() == 12);

        sunny.recordHour(99, 5, 5, 8.0); // out of range on purpose
        check("a bad hour is ignored, not a crash", sunny.getMealsSold() == 10);
        sunny.recordHour(-1, 5, 5, 8.0);
        check("a negative hour is ignored too", sunny.getMealsSold() == 10);

        // mutators
        check("new report is not sold out", !sunny.isSoldOut());
        sunny.markSoldOut();
        check("markSoldOut sticks", sunny.isSoldOut());
        sunny.setWeather("Stormy");
        check("setWeather changes the label", sunny.getWeather().equals("Stormy"));

        // comparing this to another report
        check("80 beats 0", sunny.beat(plain));
        check("0 does not beat 80", !plain.beat(sunny));
        check("any day beats a missing day", sunny.beat(null));

        // works with the truck
        FoodTruck truck = new FoodTruck("Tester", 50.0);
        sunny.finishDay(truck);
        check("finishDay copies the truck's cash", sunny.getEndingCash() == 50.0);
        check("finishDay copies the truck's stars", sunny.getEndingStars() == 3.0);
        plain.finishDay(null);
        check("finishDay(null) doesn't crash", plain.getEndingCash() == 0.0);

        // the season math, with a null gap for a day nobody played
        DayReport[] season = new DayReport[4];
        season[0] = plain; // 0 meals, $0
        season[1] = sunny; // 10 meals, $80
        season[2] = null; // never played
        DayReport third = new DayReport(3, "Rainy");
        third.recordHour(0, 5, 5, 4.0); // 5 meals, $20
        season[3] = third;

        check("totalMeals skips nulls", DayReport.totalMeals(season) == 15);
        check("averageEarnings uses played days only", DayReport.averageEarnings(season) == 100.0 / 3);
        check("bestDay finds the biggest earner", DayReport.bestDay(season) == sunny);
        check("countWeather counts Rainy", DayReport.countWeather(season, "Rainy") == 1);
        check("countWeather counts Stormy", DayReport.countWeather(season, "Stormy") == 1);
        check("countWeather returns 0 when none match", DayReport.countWeather(season, "Sunny") == 0);
        check("findDay finds day 3", DayReport.findDay(season, 3) == third);
        check("findDay returns null for a day not in the log", DayReport.findDay(season, 9) == null);

        DayReport[] empty = new DayReport[3];
        check("totalMeals of an empty season is 0", DayReport.totalMeals(empty) == 0);
        check("averageEarnings of an empty season is 0", DayReport.averageEarnings(empty) == 0.0);
        check("bestDay of an empty season is null", DayReport.bestDay(empty) == null);

        // maxIndex on a plain int array
        int[] counts = {3, 7, 7, 2};
        check("maxIndex finds the first biggest", DayReport.maxIndex(counts) == 1);
        check("maxIndex of all zeros is 0", DayReport.maxIndex(new int[5]) == 0);

        // the truck's season log
        FoodTruck logger = new FoodTruck("Logger", 100.0);
        check("season array is one slot per day", logger.getSeason().length == FoodTruck.SEASON_DAYS);
        check("nothing logged yet", logger.getDaysLogged() == 0);
        check("logging a day works", logger.logDay(sunny));
        check("logging null fails", !logger.logDay(null));
        check("days logged went up once", logger.getDaysLogged() == 1);

        for (int i = 1; i < FoodTruck.SEASON_DAYS; i++) {
            logger.logDay(new DayReport(i));
        }
        check("log fills up at SEASON_DAYS", !logger.logDay(new DayReport(99)));

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
    }

    public static void check(String description, boolean result) {
        if (result) {
            System.out.println("  PASS: " + description);
            passed++;
        } else {
            System.out.println("  FAIL: " + description);
            failed++;
        }
    }
}
