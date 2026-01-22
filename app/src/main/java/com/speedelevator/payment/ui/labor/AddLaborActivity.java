package com.speedelevator.payment.ui.labor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddLaborActivity extends AppCompatActivity {

    EditText edtName, edtSalary;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_labor);

        edtName = findViewById(R.id.edtName);
        edtSalary = findViewById(R.id.edtSalary);
        btnSave = findViewById(R.id.btnSaveLabor);

        btnSave.setOnClickListener(v -> saveLabor());
    }

    private void saveLabor() {

        String name = edtName.getText().toString().trim();
        String salaryStr = edtSalary.getText().toString().trim();

        if (name.isEmpty() || salaryStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int salary = Integer.parseInt(salaryStr);

        String startDate = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        DBHelper dbHelper = new DBHelper(this);
        dbHelper.insertLabor(name, salary, startDate);

        Toast.makeText(this, "Labor added successfully", Toast.LENGTH_SHORT).show();
        finish(); // Go back to list
    }
}
