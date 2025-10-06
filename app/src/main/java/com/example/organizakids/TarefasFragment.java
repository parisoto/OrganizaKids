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
import com.example.organizakids.data.Points;
import com.example.organizakids.data.PointsDao;


import java.util.Collections;
import java.util.List;

public class TarefasFragment extends Fragment {
    private android.widget.TextView tvSaldo, tvGanhos, tvGastos;

    // ===== Views do histórico de pontos =====
    private RecyclerView rvPoints;
    private PointsAdapter pointsAdapter;

    public TarefasFragment() { /* construtor vazio */ }

    public static TarefasFragment newInstance(String param1, String param2) {
        // se você não usa mais os params, pode remover esse factory method
        TarefasFragment fragment = new TarefasFragment();
        Bundle args = new Bundle();
        // args.putString("ARG_PARAM1", param1);
        // args.putString("ARG_PARAM2", param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // inicializações não ligadas à View (se precisar)
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflar o layout existente do fragmento de tarefas
        return inflater.inflate(R.layout.fragment_tarefas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvSaldo  = view.findViewById(R.id.tvSaldo);
        tvGanhos = view.findViewById(R.id.tvGanhos);
        tvGastos = view.findViewById(R.id.tvGastos);

        // ======= HISTÓRICO DE PONTOS =======
        rvPoints = view.findViewById(R.id.rvPoints);
        if (rvPoints != null) {
            rvPoints.setLayoutManager(new LinearLayoutManager(requireContext()));
            pointsAdapter = new PointsAdapter();
            rvPoints.setAdapter(pointsAdapter);
            loadPoints(); // carrega ao abrir
        }

        // ======= AQUI você mantém seu código atual da lista de tarefas =======
        // ex.: setupRecyclerViewTarefas(); carregarTarefasDoDia(); etc.
    }

    // ==================== HISTÓRICO (DAO) ====================

    /** Atualiza a lista do histórico de pontos (UI thread-safe). */
    private void loadPoints() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            PointsDao dao = db.pointsDao();
            final java.util.List<Points> list = dao.getAll();

            final int saldo  = dao.getBalance();
            final int ganhos = dao.getTotalGains();
            final int gastos = dao.getTotalSpends();

            requireActivity().runOnUiThread(() -> {
                if (pointsAdapter != null) pointsAdapter.submit(list);
                if (tvSaldo  != null) tvSaldo.setText(String.valueOf(saldo));
                if (tvGanhos != null) tvGanhos.setText(String.valueOf(ganhos));
                if (tvGastos != null) tvGastos.setText(String.valueOf(gastos));
            });
        }).start();
    }


    /**
     * Grava um lançamento de pontos e atualiza a lista.
     * amount positivo = ganho (tarefa concluída)
     * amount negativo = gasto (resgate de recompensa)
     */
    private void addPoints(int amount, String description) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            PointsDao dao = db.pointsDao();
            dao.insert(new Points(amount, description, System.currentTimeMillis()));
            final List<Points> list = dao.getAll();

            requireActivity().runOnUiThread(() -> {
                if (pointsAdapter != null) pointsAdapter.submit(list);
            });
        }).start();
    }

    // ==================== GANCHOS PARA SUA LÓGICA DE TAREFAS ====================

    /**
     * Chame este método quando uma tarefa for marcada como concluída.
     * Exemplo de uso:
     * onTaskCompleted(task.title, task.points);
     */
    public void onTaskCompleted(@NonNull String taskTitle, int taskPoints) {

        addPoints(taskPoints, "Tarefa concluída: " + taskTitle);


    }


    public void onRewardRedeemed(@NonNull String rewardTitle, int costPoints) {
        addPoints(-Math.abs(costPoints), "Recompensa: " + rewardTitle);
    }
}
