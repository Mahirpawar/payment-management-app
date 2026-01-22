package com.speedelevator.payment.ui.maintenance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.widget.ImageView;
import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;
import com.speedelevator.payment.model.ExtraCharge;
import com.speedelevator.payment.model.MaintenancePayment;
import com.speedelevator.payment.model.MaintenanceHistoryItem;
import java.util.ArrayList;
import java.util.List;

public class BuildingDetailActivity extends AppCompatActivity {

    int buildingId, month, year;

    DBHelper db;

    TextView txtName, txtAmc, txtExtra, txtTotalDue;
    Button btnAddExtra, btnAddPayment;

    RecyclerView recyclerExtras;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_building_detail);

        // DB
        db = new DBHelper(this);
        ImageView btnDeleteBuilding = findViewById(R.id.btnDeleteBuilding);

        // Intent data
        buildingId = getIntent().getIntExtra("building_id", -1);
        month = getIntent().getIntExtra("month", -1);
        year = getIntent().getIntExtra("year", -1);

        // UI references
        txtName = findViewById(R.id.txtBuildingName);
        txtAmc = findViewById(R.id.txtMonthlyAmc);
        txtExtra = findViewById(R.id.txtExtraCharges);
        txtTotalDue = findViewById(R.id.txtTotalDue);


        btnAddExtra = findViewById(R.id.btnAddExtra);
        btnAddPayment = findViewById(R.id.btnAddPayment);

        recyclerExtras = findViewById(R.id.recyclerExtras);
        recyclerExtras.setLayoutManager(new LinearLayoutManager(this));
        btnDeleteBuilding.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Site")
                    .setMessage("Do you really want to delete this site?\n\nAll maintenance records will be permanently removed.")
                    .setPositiveButton("YES", (d, w) -> {

                        db.deleteBuildingCompletely(buildingId);

                        // Go back safely
                        finish();
                    })
                    .setNegativeButton("NO", null)
                    .show();
        });


        // Add Extra Charge
        btnAddExtra.setOnClickListener(v -> {
            Intent i = new Intent(this, AddExtraChargeActivity.class);
            i.putExtra("building_id", buildingId);
            i.putExtra("month", month);
            i.putExtra("year", year);
            startActivity(i);
        });

        // Add Partial Payment
        btnAddPayment.setOnClickListener(v -> {
            Intent i = new Intent(this, AddMaintenancePaymentActivity.class);
            i.putExtra("building_id", buildingId);
            i.putExtra("month", month);
            i.putExtra("year", year);
            startActivity(i);
        });

        loadDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDetails();
    }

    private void loadDetails() {

        // -------- BASIC INFO --------
        String name = db.getBuildingName(buildingId);
        int amc = db.getBuildingAmc(buildingId);
        int extra = db.getExtraChargesForMonth(buildingId, month, year);
        int received = db.getTotalMaintenanceReceivedForBuilding(buildingId, month, year);

        // -------- ACCOUNTING RULE --------
        // Received → Extra → AMC
        int remainingExtra = Math.max(extra - received, 0);
        int remainingAmc = Math.max(amc - Math.max(received - extra, 0), 0);
        int totalPending = remainingExtra + remainingAmc;

        // -------- UI UPDATE --------
        txtName.setText(name);
        txtExtra.setText("Extra Remaining: ₹" + remainingExtra);
        txtAmc.setText("AMC Remaining: ₹" + remainingAmc);
        txtTotalDue.setText("TOTAL PENDING: ₹" + totalPending);



        // -------- MERGED HISTORY LIST --------
        List<MaintenanceHistoryItem> history = new ArrayList<>();

        // 1️⃣ RECEIVED PAYMENTS (GREEN)
        List<MaintenancePayment> payments =
                db.getMaintenancePayments(buildingId, month, year);

        for (MaintenancePayment p : payments) {
            history.add(new MaintenanceHistoryItem(
                    p.getId(),                                  // 🔥 REQUIRED
                    MaintenanceHistoryItem.TYPE_PAYMENT,
                    p.getAmount(),
                    p.getDate(),
                    p.getRemark()
            ));

        }

        // 2️⃣ EXTRA CHARGES (ORANGE)
        List<ExtraCharge> extras =
                db.getExtraCharges(buildingId, month, year);

        for (ExtraCharge e : extras) {
            history.add(new MaintenanceHistoryItem(
                    e.getId(),                                  // 🔥 ID
                    MaintenanceHistoryItem.TYPE_EXTRA,
                    e.getAmount(),
                    e.getDate(),
                    e.getRemark()
            ));

        }

        // -------- SET ADAPTER --------
        recyclerExtras.setAdapter(
                new MaintenanceHistoryAdapter(
                        history,
                        db,
                        this::loadDetails
                )
        );

    }

}
