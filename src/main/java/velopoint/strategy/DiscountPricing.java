package velopoint.strategy;

public class DiscountPricing implements PricingStrategy {
    public String getName() { return "Льготный (-10%)"; }
    public int calculate(int pricePerHour, int hours) {
        int normal = new StandardPricing().calculate(pricePerHour, hours);
        return Math.toIntExact((long) normal * 90 / 100);
    }
}
