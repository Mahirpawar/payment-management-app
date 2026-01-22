package com.speedelevator.payment.ui.maintenance;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;

import java.util.Calendar;
import android.widget.Toast;
public class MaintenanceDashboardActivity extends AppCompatActivity {

    TextView txtTotalSet, txtTotalReceived, txtTotalPending;
    RecyclerView recyclerBuildings;

    int month, year;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance_dashboard);

        txtTotalSet = findViewById(R.id.txtTotalSet);
        txtTotalReceived = findViewById(R.id.txtTotalReceived);
        txtTotalPending = findViewById(R.id.txtTotalPending);
        recyclerBuildings = findViewById(R.id.recyclerBuildings);


        recyclerBuildings.setLayoutManager(new LinearLayoutManager(this));

        Calendar cal = Calendar.getInstance();
        month = cal.get(Calendar.MONTH) + 1;
        year = cal.get(Calendar.YEAR);
        findViewById(R.id.fabAddBuilding).setOnClickListener(v ->
                startActivity(new Intent(this, AddBuildingActivity.class))
        );
        findViewById(R.id.btnExportMaintenance).setOnClickListener(v -> {
            try {
                DBHelper db = new DBHelper(this);
                db.exportMaintenanceSummaryCSV(this, month, year);
            } catch (Exception e) {
                Toast.makeText(this, "Export failed", Toast.LENGTH_SHORT).show();
            }
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboard();
    }

    private void loadDashboard() {

        DBHelper db = new DBHelper(this);

        int totalSet = db.getDashboardTotalSet(month, year);
        int totalReceived = db.getDashboardTotalReceived(month, year);
        int totalPending = totalSet - totalReceived;

        txtTotalSet.setText("₹ " + totalSet);
        txtTotalReceived.setText("₹ " + totalReceived);
        txtTotalPending.setText("₹ " + totalPending);

        recyclerBuildings.setAdapter(
                new BuildingAdapter(
                        this,
                        db.getBuildingsForMonth(month, year),
                        month,
                        year,
                        this::loadDashboard
                )
        );
    }

}
