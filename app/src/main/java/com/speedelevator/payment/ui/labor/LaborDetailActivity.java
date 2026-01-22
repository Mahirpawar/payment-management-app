package com.speedelevator.payment.ui.labor;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;

import java.util.Calendar;
import com.speedelevator.payment.model.Payment;
import java.util.List;
import android.widget.Toast;

public class LaborDetailActivity extends AppCompatActivity {

    int laborId;

    TextView txtName, txtSalary, txtPaid, txtBalance;
    RecyclerView recyclerPayments;
    FloatingActionButton fabAddPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_labor_detail);

        laborId = getIntent().getIntExtra("labor_id", -1);

        txtName = findViewById(R.id.txtName);
        txtSalary = findViewById(R.id.txtSalary);
        txtPaid = findViewById(R.id.txtPaid);
        txtBalance = findViewById(R.id.txtBalance);

        recyclerPayments = findViewById(R.id.recyclerPayments);
        fabAddPayment = findViewById(R.id.fabAddPayment);

        recyclerPayments.setLayoutManager(new LinearLayoutManager(this));
        fabAddPayment.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddPayoutActivity.class);
            intent.putExtra("labor_id", laborId);
            startActivity(intent);
        });
        findViewById(R.id.btnExport).setOnClickListener(v -> {
            try {
                DBHelper db = new DBHelper(this);
                db.exportLaborPaymentsCSV(
                        this,
                        laborId,
                        Calendar.getInstance().get(Calendar.MONTH) + 1,
                        Calendar.getInstance().get(Calendar.YEAR)
                );
            } catch (Exception e) {
                Toast.makeText(this, "Export failed", Toast.LENGTH_SHORT).show();
            }
        });






        loadLaborDetails();
    }

    private void loadLaborDetails() {

        DBHelper db = new DBHelper(this);

        String name = db.getLaborName(laborId);
        int salary = db.getLaborSalary(laborId);

        int month = Calendar.getInstance().get(Calendar.MONTH) + 1;
        int year = Calendar.getInstance().get(Calendar.YEAR);

        int totalPaid = db.getTotalPaidForLabor(laborId, month, year);
        int balance = totalPaid - salary;

        txtName.setText(name);
        txtSalary.setText("Monthly Salary: ₹" + salary);
        txtPaid.setText("Paid This Month: ₹" + totalPaid);

        if (balance < 0) {
            txtBalance.setText("Remaining: ₹" + Math.abs(balance));
            txtBalance.setTextColor(Color.GREEN);
        } else if (balance > 0) {
            txtBalance.setText("Advance: ₹" + balance);
            txtBalance.setTextColor(Color.RED);
        } else {
            txtBalance.setText("Salary Settled");
            txtBalance.setTextColor(Color.WHITE);
        }
        List<Payment> payments = db.getPaymentsForLabor(laborId, month, year);
        PaymentAdapter adapter = new PaymentAdapter(
                payments,
                db,
                this::loadLaborDetails
        );
        recyclerPayments.setAdapter(adapter);


    }
    @Override
    protected void onResume() {
        super.onResume();
        loadLaborDetails();
    }

}
