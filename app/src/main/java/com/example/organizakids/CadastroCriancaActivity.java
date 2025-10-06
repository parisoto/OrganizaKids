package com.example.organizakids;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class CadastroCriancaActivity extends AppCompatActivity {
    private long childId = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_crianca);

        // pega do Intent (quando veio do login do filho)
        childId = getIntent().getLongExtra("child_id", 0L);

        BottomNavigationView bnv = findViewById(R.id.bottomNavigationView);

        // primeiro fragment
        if (savedInstanceState == null) {
            replaceFragment(new MenuFragment(), childId);
        }

        bnv.setOnItemSelectedListener(item -> {
            Fragment f = null;
            int id = item.getItemId();
            if (id == R.id.menu)    f = new MenuFragment();
            if (id == R.id.tarefas) f = new TarefasFragment();
            if (id == R.id.loja)    f = new LojaFragment();
            if (id == R.id.addtarefas) f = new AddtarefaFragment();
            if (id == R.id.perfil)  f = new PerfilFragment();

            if (f != null) {
                replaceFragment(f, childId);
                return true;
            }
            return false;
        });
    }

    private void replaceFragment(@NonNull Fragment f, long childId) {
        if (childId > 0) {
            Bundle b = new Bundle();
            b.putLong("child_id", childId);
            f.setArguments(b);
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameLayout2, f)
                .commit();
    }
}