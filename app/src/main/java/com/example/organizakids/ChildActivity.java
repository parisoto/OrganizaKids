package com.example.organizakids;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ChildActivity extends AppCompatActivity {

    private long childId;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child);

        childId = getIntent().getLongExtra("child_id", 0L);
        if (childId == 0L) {
            // fallback: se você já salva no SessionManager
            childId = new com.example.organizakids.session.SessionManager(this).getChildId();
        }

        BottomNavigationView nav = findViewById(R.id.navChild);
        nav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.child_tasks) {
                openTasks();
                return true;
            } else if (item.getItemId() == R.id.child_store) {
                openStore();
                return true;
            }
            return false;
        });

        // Aba inicial
        nav.setSelectedItemId(R.id.child_tasks);
    }

    private void openTasks() {
        ChildTasksFragment f = ChildTasksFragment.newInstance(childId);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.childContainer, f)
                .commit();
    }

    private void openStore() {
        LojaFragment f = LojaFragment.newInstanceForChild(childId); // método abaixo
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.childContainer, f)
                .commit();
    }
}