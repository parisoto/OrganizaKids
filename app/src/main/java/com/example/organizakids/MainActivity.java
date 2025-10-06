package com.example.organizakids;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Child;
import com.example.organizakids.session.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextView tvRegister;

    // Seleção de papel
    private ChipGroup chipGroupRole;
    private Chip chipParent, chipChild;

    // Grupo Pais (email/senha)
    private View groupParent, groupChild;
    private TextInputLayout tilEmail, tilSenha;
    private TextInputEditText etEmail, etSenha;

    // Grupo Filho (código/pin)
    private TextInputLayout tilFamilyCode, tilPin;
    private TextInputEditText etFamilyCode, etPin;

    private MaterialButton btnLogin;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Chips
        chipGroupRole = findViewById(R.id.chipGroupRole);
        chipParent    = findViewById(R.id.chipParent);
        chipChild     = findViewById(R.id.chipChild);

        // Grupos de UI
        groupParent   = findViewById(R.id.groupParent);
        groupChild    = findViewById(R.id.groupChild);

        // Pais
        tilEmail      = findViewById(R.id.tilEmail);
        tilSenha      = findViewById(R.id.tilSenha);
        etEmail       = findViewById(R.id.etEmail);
        etSenha       = findViewById(R.id.etSenha);

        // Filho
        tilFamilyCode = findViewById(R.id.tilFamilyCode);
        tilPin        = findViewById(R.id.tilPin);
        etFamilyCode  = findViewById(R.id.etFamilyCode);
        etPin         = findViewById(R.id.etPin);

        btnLogin      = findViewById(R.id.btnLogin);
        progress      = findViewById(R.id.progress);
        tvRegister    = findViewById(R.id.tvRegister);

        // Alternar UI conforme papel
        chipGroupRole.setOnCheckedChangeListener((group, checkedId) -> toggleRoleUI());
        toggleRoleUI();

        findViewById(R.id.tvForgot).setOnClickListener(v -> onForgotPassword());
        findViewById(R.id.tvRegister).setOnClickListener(v -> onRegister());

        // Entrar com o botão principal
        btnLogin.setOnClickListener(v -> tryLogin());

        // Botão atalho "Entrar como Filho" (era o btnScanQr)
        View btnScanQr = findViewById(R.id.btnScanQr);
        if (btnScanQr != null) {
            btnScanQr.setOnClickListener(v -> loginAsChildShortcut());
        }
    }

    /** Alterna entre UI de Pais e de Filho */
    private void toggleRoleUI() {
        boolean isParent = chipParent.isChecked();

        groupParent.setVisibility(isParent ? View.VISIBLE : View.GONE);
        groupChild.setVisibility(isParent ? View.GONE   : View.VISIBLE);

        if (tvRegister != null) {
            tvRegister.setVisibility(isParent ? View.VISIBLE : View.GONE);
        }
        btnLogin.setText(isParent ? "Entrar" : "Entrar como Filho");
    }

    /** Clique do botão principal */
    private void tryLogin() {
        clearErrors();
        boolean isParent = chipParent.isChecked();
        if (isParent) {
            loginAsParentLocal();
        } else {
            loginAsChildRoom();
        }
    }

    /** Fluxo PAI/MÃE – valida contra os dados salvos localmente. */
    private void loginAsParentLocal() {
        String email = safe(etEmail);
        String pass  = safe(etSenha);

        boolean ok = true;
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Informe um e-mail válido");
            ok = false;
        }
        if (pass.isEmpty() || pass.length() < 6) {
            tilSenha.setError("Senha deve ter pelo menos 6 caracteres");
            ok = false;
        }
        if (!ok) return;

        setLoading(true);

        SessionManager sm = new SessionManager(this);
        String savedEmail = sm.getParentEmail();
        String savedPass  = sm.getParentPassword();

        if (savedEmail == null || savedPass == null) {
            setLoading(false);
            Toast.makeText(this, "Nenhuma conta de responsável encontrada. Crie sua conta primeiro.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, CadastrousuarioActivity2.class));
            return;
        }

        if (!email.equalsIgnoreCase(savedEmail) || !pass.equals(savedPass)) {
            setLoading(false);
            tilEmail.setError("E-mail e/ou senha inválidos");
            tilSenha.setError("E-mail e/ou senha inválidos");
            return;
        }

        setLoading(false);
        Toast.makeText(this, "Bem-vindo!", Toast.LENGTH_SHORT).show();
        Intent i = new Intent(MainActivity.this, CadastroCriancaActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    /** Fluxo FILHO – valida (código/pin) no Room e abre a área da criança. */
    private void loginAsChildRoom() {
        String code = etFamilyCode.getText() == null ? "" : etFamilyCode.getText().toString().trim();
        String pin  = etPin.getText() == null ? "" : etPin.getText().toString().trim();

        boolean ok = true;
        if (code.length() != 6) { tilFamilyCode.setError("Código deve ter 6 dígitos"); ok = false; }
        if (pin.length()  != 4) { tilPin.setError("PIN deve ter 4 dígitos"); ok = false; }
        if (!ok) return;

        setLoading(true);

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            Child c = db.childDao().getByFamilyAndPin(code, pin);

            runOnUiThread(() -> {
                setLoading(false);
                if (c == null) {
                    tilFamilyCode.setError("Código/PIN inválidos");
                    tilPin.setError("Código/PIN inválidos");
                    return;
                }

                // ✅ só cria uma vez
                SessionManager sm = new SessionManager(MainActivity.this);
                sm.loginAsChild(c.id, c.familyCode);

                Intent i = new Intent(MainActivity.this, ChildActivity.class);
                i.putExtra("child_id", c.id);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            });
        }).start();
    }

    /** Atalho do botão “Entrar como Filho” (btnScanQr) */
    private void loginAsChildShortcut() {
        String code = etFamilyCode.getText() == null ? "" : etFamilyCode.getText().toString().trim();
        String pin  = etPin.getText() == null ? "" : etPin.getText().toString().trim();

        if (code.length() != 6) { tilFamilyCode.setError("Código deve ter 6 dígitos"); return; }
        if (pin.length()  != 4) { tilPin.setError("PIN deve ter 4 dígitos"); return; }

        loginAsChildRoom();
    }

    // Helpers
    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        tilEmail.setEnabled(!loading);
        tilSenha.setEnabled(!loading);
        tilFamilyCode.setEnabled(!loading);
        tilPin.setEnabled(!loading);
        chipGroupRole.setEnabled(!loading);
        chipParent.setEnabled(!loading);
        chipChild.setEnabled(!loading);
    }

    private void clearErrors() {
        tilEmail.setError(null);
        tilSenha.setError(null);
        tilFamilyCode.setError(null);
        tilPin.setError(null);
    }

    private String safe(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void onForgotPassword() {
        Toast.makeText(this, "Recuperação de senha (implementar)", Toast.LENGTH_SHORT).show();
    }

    private void onRegister() {
        startActivity(new Intent(this, CadastrousuarioActivity2.class));
    }
}