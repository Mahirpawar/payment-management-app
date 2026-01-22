package com.speedelevator.payment.model;

public class Labor {

    private int id;
    private String name;
    private int monthlySalary;

    public Labor(int id, String name, int monthlySalary) {
        this.id = id;
        this.name = name;
        this.monthlySalary = monthlySalary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMonthlySalary() {
        return monthlySalary;
    }
}
