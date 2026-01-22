package com.speedelevator.payment.ui.labor;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.speedelevator.payment.R;

import java.util.Arrays;
import com.speedelevator.payment.db.DBHelper;
import com.speedelevator.payment.model.Labor;
import java.util.List;



public class LaborListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_labor_list);

        recyclerView = findViewById(R.id.recyclerLabor);
        fabAdd = findViewById(R.id.fabAddLabor);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddLaborActivity.class))
        );
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadLabors();
    }

    private void loadLabors() {
        DBHelper dbHelper = new DBHelper(this);
        List<Labor> laborList = dbHelper.getAllLabors();

        LaborAdapter adapter = new LaborAdapter(this, laborList);
        recyclerView.setAdapter(adapter);
    }


}

