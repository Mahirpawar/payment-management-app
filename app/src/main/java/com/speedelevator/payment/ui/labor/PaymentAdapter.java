package com.speedelevator.payment.ui.labor;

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
import com.speedelevator.payment.model.Payment;

import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private List<Payment> paymentList;
    private DBHelper db;
    private Runnable refreshCallback;

    // ✅ CORRECT CONSTRUCTOR
    public PaymentAdapter(
            List<Payment> paymentList,
            DBHelper db,
            Runnable refreshCallback
    ) {
        this.paymentList = paymentList;
        this.db = db;
        this.refreshCallback = refreshCallback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Payment payment = paymentList.get(position);

        holder.txtAmount.setText("₹" + payment.getAmount());
        holder.txtDate.setText(payment.getDate());

        if (payment.getRemark() == null || payment.getRemark().isEmpty()) {
            holder.txtRemark.setVisibility(View.GONE);
        } else {
            holder.txtRemark.setVisibility(View.VISIBLE);
            holder.txtRemark.setText(payment.getRemark());
        }

        // 🗑 DELETE PAYMENT
        holder.btnDeletePayment.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Payment")
                    .setMessage("Do you really want to delete this payment?")
                    .setPositiveButton("YES", (d, w) -> {
                        db.deleteLaborPayment(payment.getId());
                        refreshCallback.run(); // refresh UI + balance
                    })
                    .setNegativeButton("NO", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    // ✅ VIEW HOLDER
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAmount, txtDate, txtRemark;
        ImageView btnDeletePayment;

        ViewHolder(View itemView) {
            super(itemView);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtRemark = itemView.findViewById(R.id.txtRemark);
            btnDeletePayment = itemView.findViewById(R.id.btnDeletePayment);
        }
    }
}
