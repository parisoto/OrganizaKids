package com.example.organizakids;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.example.organizakids.data.Reward;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.organizakids.data.AppDatabase;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;


public class AddRewardFragment extends Fragment {

    private TextInputLayout tilTitle, tilDesc, tilCost;
    private TextInputEditText etTitle, etDesc, etCost;
    private MaterialButton btnSave, btnCancel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_reward, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        tilTitle = v.findViewById(R.id.tilTitle);
        tilDesc  = v.findViewById(R.id.tilDesc);
        tilCost  = v.findViewById(R.id.tilCost);

        etTitle  = v.findViewById(R.id.etTitle);
        etDesc   = v.findViewById(R.id.etDesc);
        etCost   = v.findViewById(R.id.etCost);

        btnSave  = v.findViewById(R.id.btnSaveReward);
        btnCancel= v.findViewById(R.id.btnCancelReward);

        btnSave.setOnClickListener(view -> onSave());
        btnCancel.setOnClickListener(view -> requireActivity()
                .getSupportFragmentManager().popBackStack());
    }

    private void onSave() {
        clearErrors();

        String title = textOf(etTitle);
        String desc  = textOf(etDesc);
        String costS = textOf(etCost);

        boolean ok = true;
        if (TextUtils.isEmpty(title)) {
            tilTitle.setError("Informe o título");
            ok = false;
        }

        int cost = 0;
        try { cost = Integer.parseInt(costS); } catch (Exception ignored) {}
        if (cost <= 0) {
            tilCost.setError("Informe um custo em pontos maior que zero");
            ok = false;
        }

        if (!ok) return;

        // Cria a entidade diretamente (sem DTO)
        Reward r = new Reward(title, desc, cost);

        // Persiste no Room em thread separada
        new Thread(() -> {
            AppDatabase.getInstance(requireContext())
                    .rewardDao()
                    .insert(r);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Recompensa adicionada!", Toast.LENGTH_SHORT).show();
                // Volta para a tela anterior (ex.: LojaFragment recarrega lista no onResume)
                requireActivity().getSupportFragmentManager().popBackStack();
            });
        }).start();
    }

    private void clearErrors() {
        tilTitle.setError(null);
        tilDesc.setError(null);
        tilCost.setError(null);
    }

    private String textOf(TextInputEditText et) {
        return et == null || et.getText() == null ? "" : et.getText().toString().trim();
    }
}