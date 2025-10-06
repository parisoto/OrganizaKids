package com.example.organizakids;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.organizakids.data.Reward;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class RewardsAdapter extends RecyclerView.Adapter<RewardsAdapter.VH> {

    public interface OnRedeemClick {
        void onClick(@NonNull Reward reward);
    }

    private final List<Reward> data = new ArrayList<>();
    private int balance = 0;
    private final OnRedeemClick listener;

    public RewardsAdapter(@NonNull List<Reward> initial, int balance, @NonNull OnRedeemClick l) {
        if (initial != null) data.addAll(initial);
        this.balance = balance;
        this.listener = l;
    }

    public void submit(@NonNull List<Reward> list) {
        data.clear();
        data.addAll(list);
        notifyDataSetChanged();
    }

    public void setBalance(int newBalance) {
        this.balance = newBalance;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reward, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Reward r = data.get(position);

        h.tvTitle.setText(r.title == null ? "" : r.title);
        h.tvDesc.setText(r.description == null ? "" : r.description);
        h.tvCost.setText(String.valueOf(r.costPoints));

        boolean canRedeem = balance >= r.costPoints;
        h.btnRedeem.setEnabled(canRedeem);
        h.btnRedeem.setAlpha(canRedeem ? 1f : 0.5f);

        h.btnRedeem.setOnClickListener(v -> {
            if (listener != null) listener.onClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvCost;
        MaterialButton btnRedeem;

        VH(@NonNull View v) {
            super(v);
            // >>> IDs esperados no item_reward.xml <<<
            tvTitle   = v.findViewById(R.id.tvRewardTitle);
            tvDesc    = v.findViewById(R.id.tvRewardDesc);
            tvCost    = v.findViewById(R.id.tvRewardCost);
            btnRedeem = v.findViewById(R.id.btnRedeem);
        }
    }
}