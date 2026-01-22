package com.speedelevator.payment.model;

public class Payment {

    private int id;
    private int amount;
    private String date;
    private String remark;

    public Payment(int id, int amount, String date, String remark) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.remark = remark;
    }

    public int getId() { return id; }
    public int getAmount() { return amount; }
    public String getDate() { return date; }
    public String getRemark() { return remark; }
}

