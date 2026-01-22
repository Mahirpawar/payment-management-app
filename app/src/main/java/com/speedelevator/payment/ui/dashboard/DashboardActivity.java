package com.speedelevator.payment.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.speedelevator.payment.R;
import com.speedelevator.payment.ui.labor.LaborListActivity;
import com.speedelevator.payment.ui.maintenance.MaintenanceDashboardActivity;
import android.view.View;
import com.speedelevator.payment.db.DBHelper;
import com.speedelevator.payment.utils.MonthUtils;


public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DBHelper db = new DBHelper(this);
        db.initializeMonthIfNeeded(
                MonthUtils.getCurrentMonth(),
                MonthUtils.getCurrentYear()
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.cardLabor).setOnClickListener(v ->
                startActivity(new Intent(this, LaborListActivity.class)));

        findViewById(R.id.cardMaintenance).setOnClickListener(v ->
                startActivity(new Intent(this, MaintenanceDashboardActivity.class)));
    }
}
