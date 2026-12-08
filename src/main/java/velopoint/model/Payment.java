package velopoint.model;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

import java.util.Scanner;

public class Payment {
    private int amount;
    private boolean paid;

    public Payment(int pricePerHour, int hours) {
        amount = calculateCost(pricePerHour, hours);
        paid = false;
    }

    public int getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public int calculateCost(int pricePerHour, int hours) {
        return pricePerHour * hours;
    }

    public boolean confirmPayment(Scanner scanner) {
        System.out.println("Стоимость аренды: " + amount + " тенге.");
        while (true) {
            System.out.print("Подтвердить оплату? (1 - да, 0 - нет): ");
            if (!scanner.hasNextLine()) {
                return false;
            }
            String answer = scanner.nextLine().trim();
            if (answer.equals("1") || answer.equalsIgnoreCase("д") || answer.equalsIgnoreCase("да")) {
                paid = true;
                System.out.println("Оплата подтверждена.");
                return true;
            }
            if (answer.equals("0") || answer.equalsIgnoreCase("н") || answer.equalsIgnoreCase("нет")) {
                return false;
            }
            System.out.println("Введите 1 для подтверждения оплаты или 0 для отказа.");
        }
    }
}
