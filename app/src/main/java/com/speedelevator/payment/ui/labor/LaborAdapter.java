package com.speedelevator.payment.ui.labor;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.speedelevator.payment.R;
import com.speedelevator.payment.model.Labor;

import java.util.List;
import android.content.Intent;

public class LaborAdapter extends RecyclerView.Adapter<LaborAdapter.ViewHolder> {

    Context context;
    List<Labor> laborList;

    public LaborAdapter(Context context, List<Labor> laborList) {
        this.context = context;
        this.laborList = laborList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_labor, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Labor labor = laborList.get(position);

        holder.txtName.setText(labor.getName());
        holder.txtSalary.setText("Salary: ₹" + labor.getMonthlySalary() + " / month");

        holder.txtBalance.setText("Tap to view details");
        holder.txtBalance.setTextColor(Color.GRAY);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, LaborDetailActivity.class);
            intent.putExtra("labor_id", labor.getId());
            context.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return laborList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtSalary, txtBalance;

        ViewHolder(View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtSalary = itemView.findViewById(R.id.txtSalary);
            txtBalance = itemView.findViewById(R.id.txtBalance);
        }
    }
}
