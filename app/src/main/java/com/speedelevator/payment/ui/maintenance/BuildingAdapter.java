package com.speedelevator.payment.ui.maintenance;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;
import com.speedelevator.payment.model.Building;

import java.util.Calendar;
import java.util.List;

public class BuildingAdapter extends RecyclerView.Adapter<BuildingAdapter.ViewHolder> {

    Context context;
    DBHelper db;
    List<Building> buildingList;
    int month, year;
    Runnable refreshCallback;

    public BuildingAdapter(Context context,
                           List<Building> buildingList,
                           int month,
                           int year,
                           Runnable refreshCallback) {

        this.context = context;
        this.buildingList = buildingList;
        this.month = month;
        this.year = year;
        this.refreshCallback = refreshCallback;
        this.db = new DBHelper(context);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_building, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Building building = buildingList.get(position);

        int amc = building.getMonthlyAmc();
        int extra = building.getExtraAmount();

        int received = db.getTotalMaintenanceReceivedForBuilding(
                building.getId(),
                month,
                year
        );

        int remainingExtra = Math.max(extra - received, 0);
        int remainingAmc = Math.max(amc - Math.max(received - extra, 0), 0);
        int pending = remainingExtra + remainingAmc;

        holder.txtName.setText(building.getName());

        if (extra > 0) {
            holder.txtAmc.setText(
                    "AMC: ₹" + amc + " | Extra: ₹" + extra
            );
        } else {
            holder.txtAmc.setText("AMC: ₹" + amc);
        }

        // Prevent auto trigger
        holder.checkReceived.setOnCheckedChangeListener(null);

        boolean hasFullPayment = received >= (amc + extra);

        holder.checkReceived.setOnCheckedChangeListener(null);
        holder.checkReceived.setChecked(hasFullPayment);
        holder.checkReceived.setEnabled(true); // ✅ ALWAYS ENABLED


        holder.checkReceived.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked && pending > 0) {
                // RECEIVE FULL PAYMENT
                db.insertMaintenancePayment(
                        building.getId(),
                        pending,
                        getTodayDate(),
                        "Full payment",
                        month,
                        year
                );

            } else if (!isChecked) {
                // UNDO FULL PAYMENT (mistake click)
                db.deleteFullMaintenancePayment(
                        building.getId(),
                        month,
                        year
                );
            }

            refreshCallback.run();
        });


        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BuildingDetailActivity.class);
            intent.putExtra("building_id", building.getId());
            intent.putExtra("month", month);
            intent.putExtra("year", year);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return buildingList.size();
    }

    private String getTodayDate() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.DAY_OF_MONTH) + "/"
                + (cal.get(Calendar.MONTH) + 1) + "/"
                + cal.get(Calendar.YEAR);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtAmc;
        CheckBox checkReceived;

        ViewHolder(View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtBuildingName);
            txtAmc = itemView.findViewById(R.id.txtAmc);
            checkReceived = itemView.findViewById(R.id.checkReceived);
        }
    }
}
