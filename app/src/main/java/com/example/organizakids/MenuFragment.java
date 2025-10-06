package com.example.organizakids;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MenuFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        v.findViewById(R.id.btnAddChild).setOnClickListener(view ->
                navigate(new AddChildFragment()));

        v.findViewById(R.id.btnMyChildren).setOnClickListener(view ->
                navigate(new MyChildrenFragment())); // se ainda não tiver, pode criar um stub

        v.findViewById(R.id.btnHistory).setOnClickListener(view ->
                navigate(new ChildHistoryFragment())); // ou seu fragmento de histórico existente

        v.findViewById(R.id.btnStore).setOnClickListener(view -> {
            LojaFragment f = new LojaFragment();
            // Se você passa o child_id pelo Intent ao entrar na activity:
            long childId = requireActivity().getIntent().getLongExtra("child_id", 0L);
            Bundle b = new Bundle();
            b.putLong("child_id", childId);
            f.setArguments(b);
            navigate(f);
        });

        v.findViewById(R.id.btnSettings).setOnClickListener(view ->
                navigate(new SettingsFragment())); // se não existir ainda, crie um stub
    }

    private void navigate(@NonNull Fragment dest) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameLayout2, dest)
                .addToBackStack(dest.getClass().getSimpleName())
                .commit();
    }
}
