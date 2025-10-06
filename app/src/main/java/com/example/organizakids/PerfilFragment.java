package com.example.organizakids;

import android.os.Bundle;
import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.organizakids.net.ApiClient;
import com.example.organizakids.net.ApiService;
import com.example.organizakids.net.dto.ProfileResponse;
import com.example.organizakids.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilFragment extends Fragment {

    private TextView tvNome, tvEmail, tvCodigo, tvErro, tvLoading;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        tvNome    = v.findViewById(R.id.tvNome);
        tvEmail   = v.findViewById(R.id.tvEmail);
        tvCodigo  = v.findViewById(R.id.tvCodigo);
        tvErro    = v.findViewById(R.id.tvErro);
        tvLoading = v.findViewById(R.id.tvLoading);
        carregarPerfil();
    }

    private void carregarPerfil() {
        mostrarLoading(true, null);

        SessionManager sm = new SessionManager(requireContext());
        String token = sm.getToken(); // pega o token salvo

        ApiService api = ApiClient.get();
        api.getProfile("Bearer " + (token == null ? "" : token))
                .enqueue(new Callback<ProfileResponse>() {
                    @Override public void onResponse(Call<ProfileResponse> call,
                                                     Response<ProfileResponse> resp) {
                        if (!isAdded()) return;
                        if (resp.isSuccessful() && resp.body()!=null) {
                            ProfileResponse p = resp.body();
                            mostrarLoading(false, null);
                            tvNome.setText(p.name);
                            tvEmail.setText(p.email);
                            tvCodigo.setText(p.familyCode);
                        } else {
                            mostrarLoading(false, "Não foi possível carregar o perfil (" + resp.code() + ").");
                        }
                    }
                    @Override public void onFailure(Call<ProfileResponse> call, Throwable t) {
                        if (!isAdded()) return;
                        mostrarLoading(false, "Falha de rede: " + t.getMessage());
                    }
                });
    }

    private void mostrarLoading(boolean loading, @Nullable String erro) {
        tvLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        tvErro.setVisibility(erro != null ? View.VISIBLE : View.GONE);
        if (erro != null) tvErro.setText(erro);
    }
}