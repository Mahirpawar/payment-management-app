package com.speedelevator.payment.ui.maintenance;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.speedelevator.payment.R;
import com.speedelevator.payment.db.DBHelper;
import com.speedelevator.payment.model.MaintenanceHistoryItem;

import java.util.List;

public class MaintenanceHistoryAdapter
        extends RecyclerView.Adapter<MaintenanceHistoryAdapter.VH> {

    private List<MaintenanceHistoryItem> list;
    private DBHelper db;
    private Runnable refreshCallback;

    public MaintenanceHistoryAdapter(
            List<MaintenanceHistoryItem> list,
            DBHelper db,
            Runnable refreshCallback
    ) {
        this.list = list;
        this.db = db;
        this.refreshCallback = refreshCallback;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_maintenance_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {

        MaintenanceHistoryItem item = list.get(pos);

        if (item.getType() == MaintenanceHistoryItem.TYPE_PAYMENT) {
            h.txtTitle.setText("RECEIVED PAYMENT");
            h.txtTitle.setTextColor(0xFF27AE60);
        } else {
            h.txtTitle.setText("EXTRA CHARGE");
            h.txtTitle.setTextColor(0xFFE67E22);
        }

        h.txtAmount.setText("₹" + item.getAmount());
        h.txtDate.setText(item.getDate());
        h.txtRemark.setText(item.getRemark() == null ? "" : item.getRemark());

        // DELETE ACTION
        h.btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Entry")
                    .setMessage("Do you really want to delete this entry?")
                    .setPositiveButton("YES", (d, w) -> {

                        if (item.getType() == MaintenanceHistoryItem.TYPE_EXTRA) {
                            db.deleteExtraChargeById(item.getId());
                        } else {
                            db.deleteMaintenancePaymentById(item.getId());
                        }

                        refreshCallback.run();
                    })
                    .setNegativeButton("NO", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView txtTitle, txtAmount, txtDate, txtRemark;
        ImageView btnDelete;

        VH(View v) {
            super(v);
            txtTitle = v.findViewById(R.id.txtTitle);
            txtAmount = v.findViewById(R.id.txtAmount);
            txtDate = v.findViewById(R.id.txtDate);
            txtRemark = v.findViewById(R.id.txtRemark);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
