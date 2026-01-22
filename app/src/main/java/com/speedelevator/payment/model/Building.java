package com.speedelevator.payment.model;

public class Building {
    private int extraAmount;

    private int id;
    private String name;
    private int monthlyAmc;
    private boolean received;

    public Building(int id, String name, int monthlyAmc, boolean received, int extraAmount) {
        this.id = id;
        this.name = name;
        this.monthlyAmc = monthlyAmc;
        this.received = received;
        this.extraAmount = extraAmount;
    }
    public int getExtraAmount() {
        return extraAmount;
    }



    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getMonthlyAmc() {
        return monthlyAmc;
    }

    public boolean isReceived() {
        return received;
    }

    public void setReceived(boolean received) {
        this.received = received;
    }
}
