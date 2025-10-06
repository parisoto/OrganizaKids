package com.example.organizakids;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.example.organizakids.session.SessionManager;


public class CadastrousuarioActivity2 extends AppCompatActivity {

    private TextInputLayout tilNome, tilEmail, tilSenha, tilConfirm, tilFamilyCode, tilPin;
    private TextInputEditText etNome, etEmail, etSenha, etConfirm, etFamilyCode, etPin;
    private MaterialButton btnCriarConta;
    private ProgressBar progress;
    private TextView tvFamilyCode;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cadastrousuario2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        tilNome    = findViewById(R.id.tilNome);
        tilEmail   = findViewById(R.id.tilEmail);
        tilSenha   = findViewById(R.id.tilSenha);
        tilConfirm = findViewById(R.id.tilConfirm);
        tilFamilyCode = findViewById(R.id.tilFamilyCode);
        tilPin        = findViewById(R.id.tilPin);

        etNome     = findViewById(R.id.etNome);
        etEmail    = findViewById(R.id.etEmail);
        etSenha    = findViewById(R.id.etSenha);
        etConfirm  = findViewById(R.id.etConfirm);
        etFamilyCode = findViewById(R.id.etFamilyCode);
        etPin        = findViewById(R.id.etPin);

        btnCriarConta = findViewById(R.id.btnCriarConta);
        progress      = findViewById(R.id.progress);
        tvFamilyCode  = findViewById(R.id.tvFamilyCode);

        btnCriarConta.setOnClickListener(v -> criarContaLocal());
    }

    private void criarContaLocal() {
        clearErrors();

        String nome  = textOf(etNome);
        String email = textOf(etEmail);
        String senha = textOf(etSenha);
        String conf  = textOf(etConfirm);
        String familyCode = textOf(etFamilyCode);
        String pin        = textOf(etPin);

        boolean ok = true;
        if (nome.isEmpty()) { tilNome.setError("Informe seu nome"); ok = false; }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Informe um e-mail válido"); ok = false;
        }
        if (senha.length() < 6) { tilSenha.setError("Mínimo 6 caracteres"); ok = false; }
        if (!senha.equals(conf)) { tilConfirm.setError("As senhas não coincidem"); ok = false; }

        if (familyCode.isEmpty()) {
            familyCode = gerarCodigoFamilia6();
            etFamilyCode.setText(familyCode);
        } else if (familyCode.length() != 6) {
            tilFamilyCode.setError("Código deve ter 6 dígitos"); ok = false;
        }

        if (pin.isEmpty()) {
            pin = gerarPin4();
            etPin.setText(pin);
        } else if (pin.length() != 4) {
            tilPin.setError("PIN deve ter 4 dígitos"); ok = false;
        }

        if (!ok) return;

        setLoading(true);

        SessionManager sm = new SessionManager(this);
        sm.saveParentLocal(nome, email, senha, familyCode, pin);

        setLoading(false);
        tvFamilyCode.setText("Código da família: " + familyCode + " | PIN: " + pin);
        Toast.makeText(this, "Conta criada (offline)!", Toast.LENGTH_SHORT).show();

        startActivity(new Intent(this, CadastroCriancaActivity.class));
        finish();
    }

    private void setLoading(boolean loading) {
        btnCriarConta.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        tilNome.setEnabled(!loading);
        tilEmail.setEnabled(!loading);
        tilSenha.setEnabled(!loading);
        tilConfirm.setEnabled(!loading);
        tilFamilyCode.setEnabled(!loading);
        tilPin.setEnabled(!loading);
    }

    private void clearErrors() {
        tilNome.setError(null);
        tilEmail.setError(null);
        tilSenha.setError(null);
        tilConfirm.setError(null);
        tilFamilyCode.setError(null);
        tilPin.setError(null);
    }

    private String textOf(TextInputEditText et) {
        return et == null || et.getText() == null ? "" : et.getText().toString().trim();
    }

    private String gerarCodigoFamilia6() {
        int n = (int) (Math.random() * 900000) + 100000;
        return String.valueOf(n);
    }
    private String gerarPin4() {
        int n = (int) (Math.random() * 9000) + 1000;
        return String.valueOf(n);
    }
}