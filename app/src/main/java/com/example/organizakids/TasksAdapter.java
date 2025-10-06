package com.example.organizakids;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.organizakids.data.Task;
import java.util.ArrayList;
import java.util.List;

public class TasksAdapter extends RecyclerView.Adapter<TasksAdapter.VH> {
    private final List<Task> data = new ArrayList<>();

    public void submit(List<Task> list){
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        View view = LayoutInflater.from(p.getContext()).inflate(R.layout.item_task_simple, p, false);
        return new VH(view);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        Task t = data.get(i);
        h.tvTitle.setText(t.title);
        h.tvDesc.setText(t.description == null ? "" : t.description);
        h.tvPoints.setText(t.points + " pts");
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvPoints;
        VH(View v){
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvDesc  = v.findViewById(R.id.tvDesc);
            tvPoints= v.findViewById(R.id.tvPoints);
        }
    }
}