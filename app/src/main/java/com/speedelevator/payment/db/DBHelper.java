package com.speedelevator.payment.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;

import com.speedelevator.payment.model.Labor;
import android.content.ContentValues;
import com.speedelevator.payment.model.MaintenancePayment;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

import com.speedelevator.payment.model.Payment;
import com.speedelevator.payment.model.Building;
import com.speedelevator.payment.model.ExtraCharge;

import java.io.File;
import java.io.FileWriter;
import com.speedelevator.payment.utils.ExportUtils;


public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "speed_elevator.db";
    private static final int DB_VERSION = 3;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }
    public List<Labor> getAllLabors() {

        List<Labor> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, name, monthly_salary FROM labor ORDER BY name",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int salary = cursor.getInt(2);

                list.add(new Labor(id, name, salary));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return list;
    }
    public void insertLabor(String name, int salary, String startDate) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("monthly_salary", salary);
        values.put("start_date", startDate);

        db.insert("labor", null, values);
        db.close();
    }
    public String getLaborName(int laborId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT name FROM labor WHERE id=?",
                new String[]{String.valueOf(laborId)}
        );
        String name = "";
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        db.close();
        return name;
    }

    public int getLaborSalary(int laborId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT monthly_salary FROM labor WHERE id=?",
                new String[]{String.valueOf(laborId)}
        );
        int salary = 0;
        if (c.moveToFirst()) salary = c.getInt(0);
        c.close();
        db.close();
        return salary;
    }

    public int getTotalPaidForLabor(int laborId, int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(amount) FROM labor_payment WHERE labor_id=? AND month=? AND year=?",
                new String[]{
                        String.valueOf(laborId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );
        int total = 0;
        if (c.moveToFirst() && !c.isNull(0)) total = c.getInt(0);
        c.close();
        db.close();
        return total;
    }
    public void insertLaborPayment(
            int laborId,
            int amount,
            String date,
            String remark,
            int month,
            int year
    ) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("labor_id", laborId);
        values.put("amount", amount);
        values.put("date", date);
        values.put("remark", remark);
        values.put("month", month);
        values.put("year", year);

        db.insert("labor_payment", null, values);
        db.close();
    }

    public List<Payment> getPaymentsForLabor(int laborId, int month, int year) {

        List<Payment> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id, amount, date, remark FROM labor_payment " +
                        "WHERE labor_id=? AND month=? AND year=? ORDER BY id DESC",
                new String[]{
                        String.valueOf(laborId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        if (c.moveToFirst()) {
            do {
                int amount = c.getInt(0);
                String date = c.getString(1);
                String remark = c.getString(2);

                list.add(new Payment(
                        c.getInt(0),   // id
                        c.getInt(1),   // amount
                        c.getString(2),
                        c.getString(3)
                ));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }
    public void deleteLaborPayment(int paymentId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("labor_payment", "id=?",
                new String[]{String.valueOf(paymentId)});
        db.close();
    }

    public int getDashboardTotalSet(int month, int year) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT " +
                        "IFNULL(SUM(b.monthly_amc),0) + " +
                        "IFNULL((" +
                        "   SELECT SUM(amount) FROM extra_charge " +
                        "   WHERE month=? AND year=?" +
                        "),0) " +
                        "FROM building b",
                new String[]{
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);

        c.close();
        db.close();
        return total;
    }
    public int getDashboardTotalReceived(int month, int year) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT IFNULL(SUM(amount),0) FROM maintenance_payment " +
                        "WHERE month=? AND year=?",
                new String[]{
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);

        c.close();
        db.close();
        return total;
    }
    public void deleteFullMaintenancePayment(
            int buildingId,
            int month,
            int year
    ) {
        SQLiteDatabase db = getWritableDatabase();

        db.delete(
                "maintenance_payment",
                "building_id=? AND month=? AND year=? AND remark=?",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year),
                        "Full payment"
                }
        );

        db.close();
    }

    public int getTotalAMCSetForMonth(int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(monthly_amc) FROM building",
                null
        );
        int total = 0;
        if (c.moveToFirst() && !c.isNull(0)) total = c.getInt(0);
        c.close();
        db.close();
        return total;
    }

    public int getTotalAMCReceivedForMonth(int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(b.monthly_amc) FROM building b " +
                        "JOIN building_month_status s ON b.id=s.building_id " +
                        "WHERE s.month=? AND s.year=? AND s.is_received=1",
                new String[]{String.valueOf(month), String.valueOf(year)}
        );
        int total = 0;
        if (c.moveToFirst() && !c.isNull(0)) total = c.getInt(0);
        c.close();
        db.close();
        return total;
    }

    public List<Building> getBuildingsForMonth(int month, int year) {

        List<Building> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT " +
                        "b.id, b.name, b.monthly_amc, " +
                        "IFNULL(s.is_received,0), " +
                        "IFNULL((" +
                        "   SELECT SUM(ec.amount) FROM extra_charge ec " +
                        "   WHERE ec.building_id = b.id AND ec.month=? AND ec.year=?" +
                        "),0) AS extra_total " +
                        "FROM building b " +
                        "LEFT JOIN building_month_status s " +
                        "ON b.id = s.building_id AND s.month=? AND s.year=?",
                new String[]{
                        String.valueOf(month),
                        String.valueOf(year),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        if (c.moveToFirst()) {
            do {
                list.add(new Building(
                        c.getInt(0),      // id
                        c.getString(1),   // name
                        c.getInt(2),      // monthly AMC
                        c.getInt(3) == 1, // received
                        c.getInt(4)       // extra amount
                ));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }

    public void updateBuildingMonthStatus(
            int buildingId,
            int month,
            int year,
            boolean isReceived
    ) {

        SQLiteDatabase db = getWritableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id FROM building_month_status " +
                        "WHERE building_id=? AND month=? AND year=?",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        ContentValues values = new ContentValues();
        values.put("building_id", buildingId);
        values.put("month", month);
        values.put("year", year);
        values.put("is_received", isReceived ? 1 : 0);

        if (c.moveToFirst()) {
            // update existing row
            int id = c.getInt(0);
            db.update(
                    "building_month_status",
                    values,
                    "id=?",
                    new String[]{String.valueOf(id)}
            );
        } else {
            // insert new row
            db.insert("building_month_status", null, values);
        }

        c.close();
        db.close();
    }
    public String getBuildingName(int buildingId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT name FROM building WHERE id=?",
                new String[]{String.valueOf(buildingId)}
        );
        String name = "";
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        db.close();
        return name;
    }

    public int getBuildingAmc(int buildingId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT monthly_amc FROM building WHERE id=?",
                new String[]{String.valueOf(buildingId)}
        );
        int amc = 0;
        if (c.moveToFirst()) amc = c.getInt(0);
        c.close();
        db.close();
        return amc;
    }

    public boolean isBuildingReceived(int buildingId, int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT is_received FROM building_month_status " +
                        "WHERE building_id=? AND month=? AND year=?",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );
        boolean received = false;
        if (c.moveToFirst()) received = c.getInt(0) == 1;
        c.close();
        db.close();
        return received;
    }

    public int getExtraChargesForMonth(int buildingId, int month, int year) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(amount) FROM extra_charge " +
                        "WHERE building_id=? AND month=? AND year=?",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );
        int total = 0;
        if (c.moveToFirst() && !c.isNull(0)) total = c.getInt(0);
        c.close();
        db.close();
        return total;
    }
    public void insertExtraCharge(
            int buildingId,
            int amount,
            String date,
            String remark,
            int month,
            int year
    ) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("building_id", buildingId);
        values.put("amount", amount);
        values.put("date", date);
        values.put("remark", remark);
        values.put("month", month);
        values.put("year", year);

        db.insert("extra_charge", null, values);
        db.close();
    }
    public List<ExtraCharge> getExtraCharges(int buildingId, int month, int year) {

        List<ExtraCharge> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id, amount, date, remark FROM extra_charge " +
                        "WHERE building_id=? AND month=? AND year=? ORDER BY id DESC",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        if (c.moveToFirst()) {
            do {
                list.add(new ExtraCharge(
                                c.getInt(0),  // id
                                c.getInt(1),  // amount
                                c.getString(2),
                                c.getString(3)

                ));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }
    public void initializeMonthIfNeeded(int month, int year) {

        SQLiteDatabase db = getWritableDatabase();

        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM building_month_status WHERE month=? AND year=?",
                new String[]{String.valueOf(month), String.valueOf(year)}
        );

        boolean alreadyInitialized = false;
        if (c.moveToFirst()) {
            alreadyInitialized = c.getInt(0) > 0;
        }
        c.close();

        if (!alreadyInitialized) {

            Cursor buildings = db.rawQuery(
                    "SELECT id FROM building",
                    null
            );

            if (buildings.moveToFirst()) {
                do {
                    ContentValues values = new ContentValues();
                    values.put("building_id", buildings.getInt(0));
                    values.put("month", month);
                    values.put("year", year);
                    values.put("is_received", 0); // default = pending

                    db.insert("building_month_status", null, values);
                } while (buildings.moveToNext());
            }

            buildings.close();
        }

        db.close();
    }
    public int getTotalMaintenanceSetForMonth(int month, int year) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT " +
                        "IFNULL(SUM(b.monthly_amc),0) + " +
                        "IFNULL((" +
                        "   SELECT SUM(amount) FROM extra_charge " +
                        "   WHERE month=? AND year=?" +
                        "),0) " +
                        "FROM building b",
                new String[]{
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);

        c.close();
        db.close();
        return total;
    }

    public void exportLaborPaymentsCSV(
            Context context,
            int laborId,
            int month,
            int year
    ) throws IOException {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT l.name, p.amount, p.date, p.remark " +
                        "FROM labor_payment p " +
                        "JOIN labor l ON p.labor_id=l.id " +
                        "WHERE p.labor_id=? AND p.month=? AND p.year=?",
                new String[]{
                        String.valueOf(laborId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        File file = ExportUtils.createExportFile(
                context,
                "labor_payments_" + month + "_" + year + ".csv"
        );

        FileWriter writer = new FileWriter(file);
        writer.append("Labor Name,Amount,Date,Remark\n");

        if (c.moveToFirst()) {
            do {
                writer.append(c.getString(0)).append(",");
                writer.append(c.getInt(1) + "").append(",");
                writer.append(c.getString(2)).append(",");
                writer.append(c.getString(3) == null ? "" : c.getString(3));
                writer.append("\n");
            } while (c.moveToNext());
        }

        writer.flush();
        writer.close();
        c.close();
        db.close();

        ExportUtils.shareFile(context, file);
    }
    public void exportMaintenanceSummaryCSV(
            Context context,
            int month,
            int year
    ) throws IOException {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT b.name, b.monthly_amc, " +
                        "IFNULL(s.is_received,0) " +
                        "FROM building b " +
                        "LEFT JOIN building_month_status s " +
                        "ON b.id=s.building_id AND s.month=? AND s.year=?",
                new String[]{
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        File file = ExportUtils.createExportFile(
                context,
                "maintenance_summary_" + month + "_" + year + ".csv"
        );

        FileWriter writer = new FileWriter(file);
        writer.append("Building Name,AMC,Received\n");

        if (c.moveToFirst()) {
            do {
                writer.append(c.getString(0)).append(",");
                writer.append(c.getInt(1) + "").append(",");
                writer.append(c.getInt(2) == 1 ? "YES" : "NO");
                writer.append("\n");
            } while (c.moveToNext());
        }

        writer.flush();
        writer.close();
        c.close();
        db.close();

        ExportUtils.shareFile(context, file);
    }

    public int getTotalMaintenanceReceivedForMonth(int month, int year) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT " +
                        "IFNULL(SUM(b.monthly_amc),0) + " +
                        "IFNULL((" +
                        "   SELECT SUM(ec.amount) FROM extra_charge ec " +
                        "   JOIN building_month_status s2 " +
                        "   ON ec.building_id = s2.building_id " +
                        "   WHERE ec.month=? AND ec.year=? AND s2.is_received=1" +
                        "),0) " +
                        "FROM building b " +
                        "JOIN building_month_status s " +
                        "ON b.id=s.building_id " +
                        "WHERE s.month=? AND s.year=? AND s.is_received=1",
                new String[]{
                        String.valueOf(month),
                        String.valueOf(year),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);

        c.close();
        db.close();
        return total;
    }
    public void insertMaintenancePayment(
            int buildingId,
            int amount,
            String date,
            String remark,
            int month,
            int year
    ) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("building_id", buildingId);
        cv.put("amount", amount);
        cv.put("date", date);
        cv.put("remark", remark);
        cv.put("month", month);
        cv.put("year", year);

        db.insert("maintenance_payment", null, cv);
        db.close();
    }


    public int getTotalMaintenanceReceivedForBuilding(
            int buildingId,
            int month,
            int year
    ) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT IFNULL(SUM(amount),0) FROM maintenance_payment " +
                        "WHERE building_id=? AND month=? AND year=?",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);

        c.close();
        db.close();
        return total;
    }
    public List<MaintenancePayment> getMaintenancePayments(
            int buildingId,
            int month,
            int year
    ) {
        List<MaintenancePayment> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id, amount, date, remark FROM maintenance_payment " +
                        "WHERE building_id=? AND month=? AND year=? ORDER BY id DESC",
                new String[]{
                        String.valueOf(buildingId),
                        String.valueOf(month),
                        String.valueOf(year)
                }
        );

        if (c.moveToFirst()) {
            do {
                list.add(new MaintenancePayment(
                        c.getInt(0),  // id
                        c.getInt(1),
                        c.getString(2),
                        c.getString(3)
                ));
            } while (c.moveToNext());
        }

        c.close();
        db.close();
        return list;
    }
    public void deleteBuildingCompletely(int buildingId) {

        SQLiteDatabase db = getWritableDatabase();

        // Delete maintenance payments
        db.delete("maintenance_payment", "building_id=?",
                new String[]{String.valueOf(buildingId)});

        // Delete extra charges
        db.delete("extra_charge", "building_id=?",
                new String[]{String.valueOf(buildingId)});

        // Delete month status
        db.delete("building_month_status", "building_id=?",
                new String[]{String.valueOf(buildingId)});

        // Finally delete building
        db.delete("building", "id=?",
                new String[]{String.valueOf(buildingId)});

        db.close();
    }


    public void deleteExtraChargeById(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("extra_charge", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteMaintenancePaymentById(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("maintenance_payment", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }


    public void insertBuilding(String name, int monthlyAmc, String startDate) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("monthly_amc", monthlyAmc);
        values.put("start_date", startDate);

        db.insert("building", null, values);
        db.close();
    }






    @Override
    public void onCreate(SQLiteDatabase db) {

        // LABOR TABLE
        db.execSQL(
                "CREATE TABLE labor (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "monthly_salary INTEGER NOT NULL," +
                        "start_date TEXT" +
                        ")"
        );

        // LABOR PAYMENT TABLE
        db.execSQL(
                "CREATE TABLE labor_payment (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "labor_id INTEGER," +
                        "amount INTEGER," +
                        "date TEXT," +
                        "remark TEXT," +
                        "month INTEGER," +
                        "year INTEGER," +
                        "FOREIGN KEY(labor_id) REFERENCES labor(id)" +
                        ")"
        );

        // BUILDING TABLE
        db.execSQL(
                "CREATE TABLE building (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT," +
                        "monthly_amc INTEGER," +
                        "start_date TEXT" +
                        ")"
        );

        // BUILDING MONTH STATUS TABLE
        db.execSQL(
                "CREATE TABLE building_month_status (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "building_id INTEGER," +
                        "month INTEGER," +
                        "year INTEGER," +
                        "is_received INTEGER DEFAULT 0," +
                        "FOREIGN KEY(building_id) REFERENCES building(id)" +
                        ")"
        );

        // EXTRA CHARGES TABLE
        db.execSQL(
                "CREATE TABLE extra_charge (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "building_id INTEGER," +
                        "amount INTEGER," +
                        "date TEXT," +
                        "remark TEXT," +
                        "month INTEGER," +
                        "year INTEGER," +
                        "FOREIGN KEY(building_id) REFERENCES building(id)" +
                        ")"
        );
        db.execSQL(
                "CREATE TABLE maintenance_payment (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "building_id INTEGER," +
                        "amount INTEGER," +
                        "date TEXT," +
                        "remark TEXT," +
                        "month INTEGER," +
                        "year INTEGER," +
                        "FOREIGN KEY(building_id) REFERENCES building(id)" +
                        ")"
        );

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            // Add maintenance payment table (partial payment support)
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS maintenance_payment (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "building_id INTEGER," +
                            "amount INTEGER," +
                            "date TEXT," +
                            "month INTEGER," +
                            "year INTEGER," +
                            "FOREIGN KEY(building_id) REFERENCES building(id)" +
                            ")"
            );
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE maintenance_payment ADD COLUMN remark TEXT");
        }

    }

}
