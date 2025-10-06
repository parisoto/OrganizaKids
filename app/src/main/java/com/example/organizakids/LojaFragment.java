package com.example.organizakids;


import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Points;               // ✅ IMPORTANTE
import com.example.organizakids.data.PointsDao;            // ✅ IMPORTANTE
import com.example.organizakids.data.Reward;               // ✅ IMPORTANTE
import com.example.organizakids.data.RewardHistory;        // ✅ IMPORTANTE
import com.example.organizakids.data.RewardHistoryDao;     // ✅ IMPORTANTE

import com.example.organizakids.net.ApiClient;
import com.example.organizakids.net.ApiService;
import com.example.organizakids.net.dto.BaseResponse;
import com.example.organizakids.net.dto.RedeemRequest;
import com.example.organizakids.net.dto.RewardsListResponse;
import com.example.organizakids.session.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class LojaFragment extends Fragment {

    private TextView tvSaldoLoja;
    private RecyclerView rvLoja;
    private FloatingActionButton fabAdd;
    private RewardsAdapter adapter;

    private long childId = 0L;
    private boolean isParent = false;

    public LojaFragment() {
        super(R.layout.fragment_loja);
    }

    public static LojaFragment newInstanceForChild(long childId){
        LojaFragment f = new LojaFragment();
        Bundle b = new Bundle();
        b.putLong("child_id", childId);
        f.setArguments(b);
        return f;
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        tvSaldoLoja = v.findViewById(R.id.tvSaldoLoja);
        rvLoja      = v.findViewById(R.id.rvLoja);
        fabAdd      = v.findViewById(R.id.fabAddReward); // se existir no layout

        rvLoja.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RewardsAdapter(new ArrayList<>(), 0, this::onRedeemClicked);
        rvLoja.setAdapter(adapter);

        // Papel e childId
        SessionManager sm = new SessionManager(requireContext());
        isParent = "PARENT".equals(sm.getRole());

        // childId vindo por argumento tem prioridade; se não vier e for filho, pega da sessão
        childId = getArguments() != null ? getArguments().getLong("child_id", 0L) : 0L;
        if (!isParent && childId == 0L) childId = sm.getChildId();

        // Se for pai e houver botão de criar recompensa, mostre-o
        if (fabAdd != null) fabAdd.setVisibility(isParent ? View.VISIBLE : View.GONE);

        loadData(); // lê saldo e recompensas
    }

    private void loadData() {
        // Saldo local (Room)
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            int balance = db.pointsDao().getBalance();
            requireActivity().runOnUiThread(() -> {
                tvSaldoLoja.setText(String.valueOf(balance));
                adapter.setBalance(balance);
            });
        }).start();

        // Lista de recompensas: tenta API, senão Room
        ApiService api = ApiClient.get();
        String token = new SessionManager(requireContext()).getToken();
        String bearer = token == null ? "" : "Bearer " + token;

        api.getRewards(bearer).enqueue(new retrofit2.Callback<RewardsListResponse>() {
            @Override
            public void onResponse(retrofit2.Call<RewardsListResponse> call,
                                   retrofit2.Response<RewardsListResponse> resp) {
                if (!isAdded()) return;
                if (resp.isSuccessful() && resp.body() != null && resp.body().success) {
                    List<Reward> list = new ArrayList<>();
                    for (RewardsListResponse.RewardDto d : resp.body().rewards) {
                        Reward r = new Reward(d.title, d.description, d.costPoints);
                        r.id = d.id;
                        list.add(r);
                    }
                    adapter.submit(list);
                } else {
                    loadRewardsFromRoom();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<RewardsListResponse> call, Throwable t) {
                if (!isAdded()) return;
                loadRewardsFromRoom();
            }
        });
    }

    private void loadRewardsFromRoom() {
        new Thread(() -> {
            List<Reward> rewards = AppDatabase.getInstance(requireContext())
                    .rewardDao()
                    .getAll();
            requireActivity().runOnUiThread(() -> adapter.submit(rewards));
        }).start();
    }

    /** Clique em “Resgatar” (filho). */
    private void onRedeemClicked(@NonNull Reward r) {
        if (isParent) {
            Toast.makeText(requireContext(),
                    "Pais não resgatam; use o app do filho.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        redeemReward(r, childId);
    }

    /** Tenta resgatar via API; se falhar, aplica localmente no Room. */
    private void redeemReward(@NonNull Reward r, long childId) {
        ApiService api = ApiClient.get();
        RedeemRequest body = new RedeemRequest();
        body.childId = childId;
        body.rewardId = r.id;

        String token = new SessionManager(requireContext()).getToken();
        String bearer = token == null ? "" : "Bearer " + token;

        api.redeem(bearer, body)
                .enqueue(new retrofit2.Callback<BaseResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<BaseResponse> call,
                                           retrofit2.Response<BaseResponse> resp) {
                        if (resp.isSuccessful() && resp.body() != null && resp.body().success) {
                            applyRedeemLocally(r, childId);
                        } else {
                            Toast.makeText(requireContext(),
                                    "Falha ao resgatar (" + resp.code() + ")",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<BaseResponse> call, Throwable t) {
                        // offline: aplica local (simplificado)
                        applyRedeemLocally(r, childId);
                    }
                });
    }

    /** Debita pontos e registra histórico no Room; atualiza a UI. */
    private void applyRedeemLocally(@NonNull Reward r, long childId) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            PointsDao pDao = db.pointsDao();
            RewardHistoryDao hDao = db.rewardHistoryDao();

            int saldo = pDao.getBalance();
            if (saldo < r.costPoints) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Saldo insuficiente", Toast.LENGTH_SHORT).show());
                return;
            }

            // lançamento negativo
            pDao.insert(new Points(
                    -r.costPoints,
                    "Recompensa: " + r.title,
                    System.currentTimeMillis()
            ));

            // histórico
            hDao.insert(new RewardHistory(
                    childId, r.id, r.title, r.costPoints, System.currentTimeMillis()
            ));

            int novo = pDao.getBalance();
            requireActivity().runOnUiThread(() -> {
                adapter.setBalance(novo);
                tvSaldoLoja.setText(String.valueOf(novo));
                Toast.makeText(requireContext(),
                        "Resgatado: " + r.title, Toast.LENGTH_SHORT).show();
            });
        }).start();
    }
    }