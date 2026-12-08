package velopoint.strategy;

public class StandardPricing implements PricingStrategy {
    public String getName() { return "Стандарт"; }
    public int calculate(int pricePerHour, int hours) {
        if (pricePerHour <= 0 || hours <= 0) throw new IllegalArgumentException("Цена и часы должны быть больше нуля.");
        return Math.multiplyExact(pricePerHour, hours);
    }
}
