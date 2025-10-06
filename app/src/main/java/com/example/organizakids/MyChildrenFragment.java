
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

public class MyChildrenFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Pode trocar depois para o layout real da lista de crianças
        return inflater.inflate(R.layout.fragment_my_children, container, false);
    }

    public static class AddChildFragment extends Fragment {

        private ShapeableImageView imgAvatar;
        private TextInputLayout tilNome, tilIdade;
        private TextInputEditText etNome, etIdade;
        private MaterialButton btnPick, btnAdd;
        private Uri pickedImageUri;

        private String avatarUriStr;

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
            // limpar erros
            tilNome.setError(null);
            tilIdade.setError(null);

            String nome = textOf(etNome);
            String idadeStr = textOf(etIdade);

            boolean ok = true;
            if (nome.isEmpty()) { tilNome.setError("Informe o nome"); ok = false; }

            int idade = 0;
            try { idade = Integer.parseInt(idadeStr); } catch (Exception ignored) {}
            if (idade <= 0) { tilIdade.setError("Idade inválida"); ok = false; }

            if (!ok) return;

            Child c = new Child();
            c.nome = nome;
            c.idade = idade;
            c.avatarUri = null; // <-- não temos imagem aqui
            c.familyCode = null;
            c.pin = null;

            // salvar no Room (thread)
            new Thread(() -> {
                long newId = AppDatabase.getInstance(requireContext())
                        .childDao()
                        .insert(c);

                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(),
                            "Criança adicionada! ID=" + newId,
                            Toast.LENGTH_SHORT).show();

                    // voltar ao Menu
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
}
