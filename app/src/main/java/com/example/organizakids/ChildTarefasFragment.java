package com.example.organizakids;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Task;
import com.example.organizakids.session.SessionManager;

import java.util.List;

public class ChildTarefasFragment extends Fragment {

    private RecyclerView rv;
    private TasksAdapter adapter; // Adapter das tarefas

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_child_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        rv = v.findViewById(R.id.recyclerTasks);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TasksAdapter();
        rv.setAdapter(adapter);

        // Pega o ID do filho logado da sessão
        long childId = new SessionManager(requireContext()).getChildId();

        // Carrega as tarefas desse filho
        loadTasks(childId);
    }

    /** Carrega as tarefas do banco para o filho logado */
    private void loadTasks(long childId) {
        new Thread(() -> {
            List<Task> tasks = AppDatabase.getInstance(requireContext())
                    .taskDao()
                    .getByChildId(childId);

            requireActivity().runOnUiThread(() -> {
                adapter.submit(tasks);
            });
        }).start();
    }
}