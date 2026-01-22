package com.speedelevator.payment.model;

public class MaintenanceHistoryItem {

    public static final int TYPE_EXTRA = 1;
    public static final int TYPE_PAYMENT = 2;

    private int id;        // 🔥 REQUIRED
    private int type;
    private int amount;
    private String date;
    private String remark;

    public MaintenanceHistoryItem(
            int id,
            int type,
            int amount,
            String date,
            String remark
    ) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.remark = remark;
    }

    // 🔥 REQUIRED GETTERS
    public int getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    public String getRemark() {
        return remark;
    }
}
