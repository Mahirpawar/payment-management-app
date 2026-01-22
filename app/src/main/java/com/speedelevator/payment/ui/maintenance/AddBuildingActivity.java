package com.speedelevator.payment.ui.maintenance;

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

public class AddBuildingActivity extends AppCompatActivity {

    EditText edtName, edtAmc;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_building);

        edtName = findViewById(R.id.edtBuildingName);
        edtAmc = findViewById(R.id.edtAmcAmount);
        btnSave = findViewById(R.id.btnSaveBuilding);

        btnSave.setOnClickListener(v -> saveBuilding());
    }

    private void saveBuilding() {

        String name = edtName.getText().toString().trim();
        String amcStr = edtAmc.getText().toString().trim();

        if (name.isEmpty() || amcStr.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int amc = Integer.parseInt(amcStr);

        String startDate = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        DBHelper db = new DBHelper(this);
        db.insertBuilding(name, amc, startDate);

        Toast.makeText(this, "Building added", Toast.LENGTH_SHORT).show();
        finish();
    }
}
