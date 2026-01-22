package com.speedelevator.payment.ui.maintenance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.speedelevator.payment.R;
import com.speedelevator.payment.model.ExtraCharge;

import java.util.List;

public class ExtraChargeAdapter extends RecyclerView.Adapter<ExtraChargeAdapter.ViewHolder> {

    List<ExtraCharge> list;

    public ExtraChargeAdapter(List<ExtraCharge> list) {
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_extra_charge, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int position) {
        ExtraCharge e = list.get(position);
        h.txtAmount.setText("₹" + e.getAmount());
        h.txtDate.setText(e.getDate());
        h.txtRemark.setText(e.getRemark());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtAmount, txtDate, txtRemark;
        ViewHolder(View v) {
            super(v);
            txtAmount = v.findViewById(R.id.txtAmount);
            txtDate = v.findViewById(R.id.txtDate);
            txtRemark = v.findViewById(R.id.txtRemark);
        }
    }
}
