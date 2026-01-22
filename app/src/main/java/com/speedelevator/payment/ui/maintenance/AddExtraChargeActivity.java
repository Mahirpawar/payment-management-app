package com.speedelevator.payment.ui.maintenance;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;

import java.util.Calendar;

public class AddExtraChargeActivity extends AppCompatActivity {

    int buildingId, month, year;
    int day;

    TextView txtDate;
    EditText edtAmount, edtRemark;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_extra_charge);

        buildingId = getIntent().getIntExtra("building_id", -1);
        month = getIntent().getIntExtra("month", -1);
        year = getIntent().getIntExtra("year", -1);

        txtDate = findViewById(R.id.txtDate);
        edtAmount = findViewById(R.id.edtAmount);
        edtRemark = findViewById(R.id.edtRemark);
        btnSave = findViewById(R.id.btnSaveExtra);

        Calendar cal = Calendar.getInstance();
        day = cal.get(Calendar.DAY_OF_MONTH);
        txtDate.setText(day + "/" + month + "/" + year);

        txtDate.setOnClickListener(v -> openDatePicker());
        btnSave.setOnClickListener(v -> saveExtra());
    }

    private void openDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    year = y;
                    month = m + 1;
                    day = d;
                    txtDate.setText(day + "/" + month + "/" + year);
                },
                year,
                month - 1,
                day
        );
        dialog.show();
    }

    private void saveExtra() {

        String amountStr = edtAmount.getText().toString().trim();
        String remark = edtRemark.getText().toString().trim();

        if (amountStr.isEmpty() || remark.isEmpty()) {
            Toast.makeText(this, "Enter amount & remark", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amountStr);

        DBHelper db = new DBHelper(this);
        db.insertExtraCharge(
                buildingId,
                amount,
                day + "/" + month + "/" + year,
                remark,
                month,
                year
        );

        Toast.makeText(this, "Extra charge added", Toast.LENGTH_SHORT).show();
        finish();
    }
}
