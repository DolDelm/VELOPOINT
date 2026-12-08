package velopoint.strategy;

public interface PricingStrategy {
    String getName();
    int calculate(int pricePerHour, int hours);
}
