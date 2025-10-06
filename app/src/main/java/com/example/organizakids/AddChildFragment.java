package com.example.organizakids;

import android.net.Uri;
import android.os.Bundle;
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

public class AddChildFragment extends Fragment {

    private ShapeableImageView imgAvatar;
    private TextInputLayout tilNome, tilIdade;
    private TextInputEditText etNome, etIdade;
    private MaterialButton btnPick, btnAdd;
    private Uri pickedImageUri;

    // Photo Picker (sem permissão extra)
    private final ActivityResultLauncher<PickVisualMediaRequest> pickImage =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    pickedImageUri = uri;
                    if (imgAvatar != null) imgAvatar.setImageURI(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_child, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        imgAvatar = v.findViewById(R.id.imgAvatar);
        tilNome   = v.findViewById(R.id.tilNome);
        tilIdade  = v.findViewById(R.id.tilIdade);
        etNome    = v.findViewById(R.id.etNome);
        etIdade   = v.findViewById(R.id.etIdade);
        btnPick   = v.findViewById(R.id.btnPickPhoto);
        btnAdd    = v.findViewById(R.id.btnAddChild);

        btnPick.setOnClickListener(view ->
                pickImage.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build())
        );

        btnAdd.setOnClickListener(view -> onAdd());
    }

    private void onAdd() {
        tilNome.setError(null);
        tilIdade.setError(null);

        String nome = textOf(etNome);
        String idadeStr = textOf(etIdade);

        int idadeTmp = 0;
        try { idadeTmp = Integer.parseInt(idadeStr); } catch (Exception ignored) {}

        if (nome.isEmpty()) { tilNome.setError("Informe o nome"); return; }
        if (idadeTmp <= 0) { tilIdade.setError("Idade inválida"); return; }

        final String fNome = nome;
        final int fIdade = idadeTmp;
        final String fAvatar = pickedImageUri != null ? pickedImageUri.toString() : null;

// pega familyCode da sessão do responsável
        final String fFamilyCode = new com.example.organizakids.session.SessionManager(requireContext()).getFamilyCode();

// gera pin aleatório (ou você pode deixar o pai definir)
        final String fPin = String.valueOf((int)(Math.random() * 9000) + 1000);

        new Thread(() -> {
            Child c = new Child();
            c.nome = fNome;
            c.idade = fIdade;
            c.avatarUri = fAvatar;
            c.familyCode = fFamilyCode;
            c.pin = fPin;

            long newId = com.example.organizakids.data.AppDatabase
                    .getInstance(requireContext())
                    .childDao()
                    .insert(c);

            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(),
                        "Criança adicionada! PIN: " + fPin,
                        Toast.LENGTH_LONG).show();

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.frameLayout2, new MenuFragment())
                        .commit();
            });
        }).start();
    }

    private String textOf(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}