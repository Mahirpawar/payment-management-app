package com.speedelevator.payment.ui.labor;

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

public class AddPayoutActivity extends AppCompatActivity {

    int laborId;
    int selectedDay, selectedMonth, selectedYear;

    TextView txtDate;
    EditText edtAmount, edtRemark;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_payout);

        laborId = getIntent().getIntExtra("labor_id", -1);

        txtDate = findViewById(R.id.txtDate);
        edtAmount = findViewById(R.id.edtAmount);
        edtRemark = findViewById(R.id.edtRemark);
        btnSave = findViewById(R.id.btnSavePayment);

        Calendar cal = Calendar.getInstance();
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedYear = cal.get(Calendar.YEAR);

        updateDateText();

        txtDate.setOnClickListener(v -> openDatePicker());
        btnSave.setOnClickListener(v -> savePayment());
    }

    private void updateDateText() {
        txtDate.setText("Date: " + selectedDay + "/" + selectedMonth + "/" + selectedYear);
    }

    private void openDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDay = dayOfMonth;
                    selectedMonth = month + 1;
                    selectedYear = year;
                    updateDateText();
                },
                selectedYear,
                selectedMonth - 1,
                selectedDay
        );
        dialog.show();
    }

    private void savePayment() {

        String amountStr = edtAmount.getText().toString().trim();
        String remark = edtRemark.getText().toString().trim();

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        int amount = Integer.parseInt(amountStr);

        DBHelper db = new DBHelper(this);
        db.insertLaborPayment(
                laborId,
                amount,
                selectedDay + "/" + selectedMonth + "/" + selectedYear,
                remark,
                selectedMonth,
                selectedYear
        );

        Toast.makeText(this, "Payment added", Toast.LENGTH_SHORT).show();
        finish();
    }
}
