package velopoint.model;

import velopoint.model.*;
import velopoint.dao.*;
import velopoint.service.*;
import velopoint.controller.*;
import velopoint.view.*;
import velopoint.strategy.*;
import velopoint.thread.*;

public class Rental {
    private int id;
    private Customer customer;
    private Bicycle bicycle;
    private int hours;
    private int cost;
    private String status;
    private Payment payment;

    public Rental(int id, Customer customer, Bicycle bicycle, int hours) {
        this.id = id;
        this.customer = customer;
        this.bicycle = bicycle;
        this.hours = hours;
        payment = new Payment(bicycle.getPricePerHour(), hours);
        cost = payment.getAmount();
        status = "Ожидает оплаты";
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Bicycle getBicycle() {
        return bicycle;
    }

    public int getHours() {
        return hours;
    }

    public int getCost() {
        return cost;
    }

    public String getStatus() {
        return status;
    }

    public Payment getPayment() {
        return payment;
    }

    public void activate() {
        status = "Активна";
    }

    public void complete() {
        status = "Завершена";
    }
}
