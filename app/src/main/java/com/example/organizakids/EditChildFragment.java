package com.example.organizakids;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.organizakids.data.AppDatabase;
import com.example.organizakids.data.Child;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class EditChildFragment extends Fragment {

    private static final String ARG_CHILD_ID = "arg_child_id";

    public static EditChildFragment newInstance(long childId) {
        EditChildFragment f = new EditChildFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_CHILD_ID, childId);
        f.setArguments(b);
        return f;
    }

    private long childId;
    private Child current;

    private ShapeableImageView imgAvatar;
    private TextInputLayout tilNome, tilIdade, tilCode, tilPin;
    private TextInputEditText etNome, etIdade, etCode, etPin;
    private MaterialButton btnPick, btnSave, btnGenCodePin;

    private String avatarUriStr;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    avatarUriStr = uri.toString();
                    if (imgAvatar != null) imgAvatar.setImageURI(uri);
                }
            });

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_child, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        imgAvatar    = v.findViewById(R.id.imgAvatar);
        tilNome      = v.findViewById(R.id.tilNome);
        tilIdade     = v.findViewById(R.id.tilIdade);
        tilCode      = v.findViewById(R.id.tilFamilyCode);
        tilPin       = v.findViewById(R.id.tilPin);
        etNome       = v.findViewById(R.id.etNome);
        etIdade      = v.findViewById(R.id.etIdade);
        etCode       = v.findViewById(R.id.etFamilyCode);
        etPin        = v.findViewById(R.id.etPin);
        btnPick      = v.findViewById(R.id.btnPickPhoto);
        btnSave      = v.findViewById(R.id.btnSave);
        btnGenCodePin= v.findViewById(R.id.btnGenCodePin);

        if (getArguments()!=null) {
            childId = getArguments().getLong(ARG_CHILD_ID, 0L);
        }

        btnPick.setOnClickListener(v1 ->
                pickImage.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build())
        );

        btnGenCodePin.setOnClickListener(v12 -> {
            String code = generateCode6();
            String pin  = generatePin4();
            etCode.setText(code);
            etPin.setText(pin);
        });

        btnSave.setOnClickListener(v13 -> onSave());

        loadChild();
    }

    private void loadChild() {
        new Thread(() -> {
            current = AppDatabase.getInstance(requireContext()).childDao().getById(childId);
            requireActivity().runOnUiThread(() -> {
                if (current == null) {
                    Toast.makeText(requireContext(), "Criança não encontrada", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                    return;
                }
                etNome.setText(current.nome);
                etIdade.setText(String.valueOf(current.idade));
                etCode.setText(current.familyCode);
                etPin.setText(current.pin);
                avatarUriStr = current.avatarUri;

                if (!TextUtils.isEmpty(current.avatarUri)) {
                    imgAvatar.setImageURI(Uri.parse(current.avatarUri));
                } else {
                    imgAvatar.setImageResource(R.drawable.ic_child_default);
                }
            });
        }).start();
    }

    private void onSave() {
        tilNome.setError(null); tilIdade.setError(null);

        String nome = textOf(etNome);
        String idadeStr = textOf(etIdade);
        String code = textOf(etCode);
        String pin = textOf(etPin);

        boolean ok = true;
        if (nome.isEmpty()) { tilNome.setError("Informe o nome"); ok = false; }

        int idade = 0;
        try { idade = Integer.parseInt(idadeStr); } catch (Exception ignored) {}
        if (idade <= 0) { tilIdade.setError("Idade inválida"); ok = false; }
        if (!ok) return;

        // 🔒 Cópias finais para usar dentro do Runnable
        final String fNome   = nome;
        final int    fIdade  = idade;
        final String fAvatar = avatarUriStr;
        final String fCode   = code.isEmpty() ? null : code;
        final String fPin    = pin.isEmpty() ? null : pin;
        final com.example.organizakids.data.Child fCurrent = current;

        new Thread(new Runnable() {
            @Override
            public void run() {
                // Atualiza o objeto usando as cópias finais
                fCurrent.nome = fNome;
                fCurrent.idade = fIdade;
                fCurrent.avatarUri = fAvatar;
                fCurrent.familyCode = fCode;
                fCurrent.pin = fPin;

                AppDatabase.getInstance(requireContext()).childDao().update(fCurrent);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Dados salvos", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                });
            }
        }).start();
    }
    private String textOf(TextInputEditText et) {
        return et.getText()==null ? "" : et.getText().toString().trim();
    }

    private String generateCode6() {
        int n = (int) (Math.random()*900000)+100000;
        return String.valueOf(n);
    }
    private String generatePin4() {
        int n = (int) (Math.random()*9000)+1000;
        return String.valueOf(n);
    }
}
