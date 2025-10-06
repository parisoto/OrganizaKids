package com.example.organizakids;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.organizakids.data.Points;

import java.util.ArrayList;
import java.util.List;

public class PointsAdapter extends RecyclerView.Adapter<PointsAdapter.VH> {

    private final List<Points> data;

    // construtor sem argumentos (seu Fragment usa este)
    public PointsAdapter() {
        this.data = new ArrayList<>();
    }

    // opcional: caso queira criar passando lista
    public PointsAdapter(List<Points> initial) {
        this.data = initial != null ? new ArrayList<>(initial) : new ArrayList<>();
    }

    public void submit(List<Points> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_points, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Points p = data.get(pos);
        h.tvDesc.setText(p.description != null ? p.description : "");
        h.tvValue.setText(String.valueOf(p.value));
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDesc, tvValue;
        VH(@NonNull View itemView) {
            super(itemView);
            tvDesc  = itemView.findViewById(R.id.tvDesc);
            tvValue = itemView.findViewById(R.id.tvValue);
        }
    }
}