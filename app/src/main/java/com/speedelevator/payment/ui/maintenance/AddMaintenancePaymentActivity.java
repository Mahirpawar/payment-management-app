package com.speedelevator.payment.ui.maintenance;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;

import java.util.Calendar;

public class AddMaintenancePaymentActivity extends AppCompatActivity {

    int buildingId, month, year;
    EditText edtAmount, edtRemark;
    Button btnPickDate, btnSave;

    String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_maintenance_payment);

        buildingId = getIntent().getIntExtra("building_id", -1);
        month = getIntent().getIntExtra("month", -1);
        year = getIntent().getIntExtra("year", -1);

        edtAmount = findViewById(R.id.edtAmount);
        edtRemark = findViewById(R.id.edtRemark);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSave = findViewById(R.id.btnSavePayment);

        // Default date = today
        Calendar cal = Calendar.getInstance();
        selectedDate = cal.get(Calendar.DAY_OF_MONTH) + "/"
                + (cal.get(Calendar.MONTH) + 1) + "/"
                + cal.get(Calendar.YEAR);

        btnPickDate.setText("DATE: " + selectedDate);

        btnPickDate.setOnClickListener(v -> openDatePicker());
        btnSave.setOnClickListener(v -> savePayment());
    }

    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();

        new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    selectedDate = d + "/" + (m + 1) + "/" + y;
                    btnPickDate.setText("DATE: " + selectedDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void savePayment() {

        String amt = edtAmount.getText().toString().trim();
        String remark = edtRemark.getText().toString().trim();

        if (amt.isEmpty()) {
            Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amt);

        DBHelper db = new DBHelper(this);
        db.insertMaintenancePayment(
                buildingId,
                amount,
                selectedDate,
                remark,
                month,
                year
        );

        Toast.makeText(this, "Payment added", Toast.LENGTH_SHORT).show();
        finish();
    }
}
