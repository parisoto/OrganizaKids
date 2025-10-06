package com.example.organizakids;

import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Task;
import java.util.List;

public class ChildTasksFragment extends Fragment {

    private static final String ARG_CHILD = "arg_child";

    public static ChildTasksFragment newInstance(long childId){
        Bundle b = new Bundle();
        b.putLong(ARG_CHILD, childId);
        ChildTasksFragment f = new ChildTasksFragment();
        f.setArguments(b);
        return f;
    }

    private long childId;
    private RecyclerView rv;
    private TextView tvEmpty;
    private TasksAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inf.inflate(R.layout.fragment_child_tasks, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        rv = v.findViewById(R.id.rvTasks);
        tvEmpty = v.findViewById(R.id.tvEmpty);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TasksAdapter();
        rv.setAdapter(adapter);

        childId = getArguments() != null ? getArguments().getLong(ARG_CHILD, 0L) : 0L;

        LiveData<List<Task>> live = AppDatabase.getInstance(requireContext())
                .taskDao()
                .getActiveByChildLive(childId);

        live.observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}