package com.example.organizakids;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Child;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class ChildrenListFragment extends Fragment {

    private RecyclerView rv;
    private FloatingActionButton fabAdd;
    private ChildrenAdapter adapter;
    private final List<Child> data = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_children_list, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        rv = v.findViewById(R.id.rvChildren);
        fabAdd = v.findViewById(R.id.fabAddChild);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ChildrenAdapter(data, new ChildrenAdapter.OnChildActions() {
            @Override public void onClick(@NonNull Child child) {
                // se quiser abrir perfil da criança, etc.
                Toast.makeText(requireContext(), "Selecionou: " + child.nome, Toast.LENGTH_SHORT).show();
            }
            @Override public void onEdit(@NonNull Child child) {
                EditChildFragment f = EditChildFragment.newInstance(child.id);
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout2, f)
                        .addToBackStack(null)
                        .commit();
            }
            @Override public void onDelete(@NonNull Child child) {
                new Thread(() -> {
                    AppDatabase.getInstance(requireContext()).childDao().delete(child);
                    loadChildren(); // recarrega
                }).start();
            }
        });
        rv.setAdapter(adapter);

        fabAdd.setOnClickListener(v1 -> {
            // abre o AddChildFragment
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frameLayout2, new AddChildFragment())
                    .addToBackStack(null)
                    .commit();
        });

        loadChildren();
    }

    private void loadChildren() {
        new Thread(() -> {
            List<Child> list = AppDatabase.getInstance(requireContext()).childDao().getAll();
            requireActivity().runOnUiThread(() -> {
                data.clear();
                if (list != null) data.addAll(list);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }
}
