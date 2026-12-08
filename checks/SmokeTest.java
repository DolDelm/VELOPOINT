import velopoint.model.*;
import velopoint.service.*;
import velopoint.strategy.*;

public class SmokeTest {
    public static void main(String[] args) throws Exception {
        PricingStrategy normal = new StandardPricing();
        PricingStrategy discount = new DiscountPricing();
        if (normal.calculate(1000, 3) != 3000) throw new AssertionError("standard");
        if (discount.calculate(1000, 3) != 2700) throw new AssertionError("discount");
        Station station = new Station("Test");
        station.addBicycle(new Bicycle(1, "City", 1000, true));
        station.addBicycle(new MountainBike(2, "Mountain", 1500, true, 18));
        if (station.getBicycleCount() != 2) throw new AssertionError("list");
        if (!station.findBicycle(2).getName().equals("Mountain")) throw new AssertionError("map");
        if (station.getTypes().size() != 2) throw new AssertionError("set");
        try {
            station.addBicycle(new Bicycle(2, "Duplicate", 1000, true));
            throw new AssertionError("duplicate");
        } catch (RentalException expected) { }
        System.out.println("Smoke tests passed: List, Map, Set, Strategy");
    }
}
